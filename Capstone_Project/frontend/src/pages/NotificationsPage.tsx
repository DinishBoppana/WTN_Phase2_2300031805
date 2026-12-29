import React, { useEffect, useState } from 'react';
import { Bell, CheckCheck, Send } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, LoadingSpinner, StatusBadge } from '../components/UI';
import type { ApiResponse, AppNotification } from '../types';

export function NotificationsPage() {
  const { hasRole } = useAuth();
  const toast = useToast();
  const [items, setItems] = useState<AppNotification[]>([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState({ recipientEmail: 'ALL', title: '', message: '', category: 'SYSTEM' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<ApiResponse<AppNotification[]>>('/notifications/mine');
      setItems(res.data.data || []);
    } catch (err) {
      toast.error(extractError(err, 'Failed to load notifications'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const markRead = async (id: number) => {
    try {
      await api.patch(`/notifications/${id}/read`);
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, readFlag: true } : n)));
    } catch { /* ignore */ }
  };

  const markAllRead = async () => {
    try {
      await api.post('/notifications/mark-all-read');
      setItems((prev) => prev.map((n) => ({ ...n, readFlag: true })));
      toast.success('All notifications marked as read');
    } catch (err) {
      toast.error(extractError(err, 'Failed'));
    }
  };

  const sendBroadcast = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/notifications', form);
      toast.success('Notification dispatched!');
      setForm({ recipientEmail: 'ALL', title: '', message: '', category: 'SYSTEM' });
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to send notification'));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Notification Center</h1>
          <p>Event-driven alerts for drives, eligibility, applications, interviews, and final selections</p>
        </div>
        <button className="btn btn-secondary" onClick={markAllRead}><CheckCheck size={16} /> Mark All Read</button>
      </div>

      {hasRole('ADMIN', 'PLACEMENT_OFFICER') && (
        <div className="card" style={{ marginBottom: 20 }}>
          <div className="card-header"><h3>Send Announcement</h3></div>
          <div className="card-body">
            <form onSubmit={sendBroadcast} className="form-grid">
              <div className="form-group"><label className="form-label">Recipient Email (or ALL)</label><input className="form-input" required value={form.recipientEmail} onChange={(e) => setForm({ ...form, recipientEmail: e.target.value })} /></div>
              <div className="form-group"><label className="form-label">Title</label><input className="form-input" required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} /></div>
              <div className="form-group full"><label className="form-label">Message</label><textarea className="form-textarea" required value={form.message} onChange={(e) => setForm({ ...form, message: e.target.value })} /></div>
              <div className="form-group full"><button type="submit" className="btn btn-primary btn-sm"><Send size={14} /> Send Notification</button></div>
            </form>
          </div>
        </div>
      )}

      <div className="card">
        {loading ? <LoadingSpinner /> : items.length === 0 ? (
          <EmptyState title="You're all caught up" description="New placement notifications will appear here." />
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column' }}>
            {items.map((n) => (
              <div key={n.id} style={{
                padding: '16px 20px', borderBottom: '1px solid #e2e8f0',
                background: n.readFlag ? '#fff' : '#eff6ff',
                display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 16,
              }}>
                <div style={{ display: 'flex', gap: 12 }}>
                  <Bell size={18} color={n.readFlag ? '#64748b' : '#2563eb'} style={{ marginTop: 3, flexShrink: 0 }} />
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                      <strong>{n.title}</strong>
                      <StatusBadge status={n.category} />
                      <span style={{ fontSize: 11.5, color: '#64748b' }}>{new Date(n.createdAt).toLocaleString()}</span>
                    </div>
                    <p style={{ fontSize: 13.5, color: '#475569', marginTop: 4 }}>{n.message}</p>
                  </div>
                </div>
                {!n.readFlag && <button className="btn btn-secondary btn-sm" onClick={() => markRead(n.id)}>Mark Read</button>}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
