import { useEffect, useState } from 'react';
import { History, Search } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, LoadingSpinner, Modal, StatusBadge } from '../components/UI';
import type { ApiResponse, ApplicationStatus, PageResponse, PlacementApplication } from '../types';

const STATUSES: ApplicationStatus[] = [
  'APPLIED', 'UNDER_REVIEW', 'APTITUDE_TEST', 'TECHNICAL_TEST',
  'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED', 'WITHDRAWN',
];

export function ApplicationsPage() {
  const { hasRole } = useAuth();
  const toast = useToast();
  const [apps, setApps] = useState<PlacementApplication[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [selected, setSelected] = useState<PlacementApplication | null>(null);
  const [updating, setUpdating] = useState<PlacementApplication | null>(null);
  const [newStatus, setNewStatus] = useState<ApplicationStatus>('UNDER_REVIEW');
  const [remarks, setRemarks] = useState('');

  const load = async () => {
    setLoading(true);
    try {
      if (hasRole('STUDENT')) {
        const res = await api.get<ApiResponse<PlacementApplication[]>>('/applications/mine');
        setApps(res.data.data || []);
      } else {
        const params: Record<string, string | number> = { size: 50 };
        if (search) params.search = search;
        if (statusFilter) params.status = statusFilter;
        const res = await api.get<ApiResponse<PageResponse<PlacementApplication>>>('/applications', { params });
        setApps(res.data.data.items || []);
      }
    } catch (err) {
      toast.error(extractError(err, 'Failed to load applications'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [statusFilter]);

  const handleUpdateStatus = async () => {
    if (!updating) return;
    try {
      await api.patch(`/applications/${updating.id}/status`, { status: newStatus, remarks });
      toast.success(`Application moved to ${newStatus}`);
      setUpdating(null);
      setRemarks('');
      load();
    } catch (err) {
      toast.error(extractError(err, 'Status update failed'));
    }
  };

  const handleWithdraw = async (id: number) => {
    try {
      await api.post(`/applications/${id}/withdraw`);
      toast.success('Application withdrawn');
      load();
    } catch (err) {
      toast.error(extractError(err, 'Could not withdraw application'));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>{hasRole('STUDENT') ? 'My Applications & Selection Status' : 'Candidate Applications Pipeline'}</h1>
          <p>Track applications across every recruitment round with full audit history</p>
        </div>
      </div>

      <div className="card">
        {!hasRole('STUDENT') && (
          <div className="card-header">
            <div className="toolbar" style={{ width: '100%' }}>
              <div className="search-box">
                <Search size={16} />
                <input className="form-input" placeholder="Search student, company, or drive..." value={search}
                  onChange={(e) => setSearch(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && load()} />
              </div>
              <select className="form-select" style={{ width: 190 }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
                <option value="">All Statuses</option>
                {STATUSES.map((s) => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
              </select>
              <button className="btn btn-secondary btn-sm" onClick={load}>Filter</button>
            </div>
          </div>
        )}

        {loading ? <LoadingSpinner /> : apps.length === 0 ? (
          <EmptyState title="No applications yet" description="Submitted placement applications will appear here." />
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Company & Drive</th>
                  {!hasRole('STUDENT') && <th>Candidate</th>}
                  <th>Package</th>
                  <th>Status</th>
                  <th>Applied</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {apps.map((a) => (
                  <tr key={a.id}>
                    <td>
                      <div style={{ fontWeight: 700 }}>{a.companyName}</div>
                      <div style={{ fontSize: 12.5, color: '#475569' }}>{a.driveTitle}</div>
                    </td>
                    {!hasRole('STUDENT') && (
                      <td>
                        <div style={{ fontWeight: 600 }}>{a.studentName}</div>
                        <div style={{ fontSize: 12, color: '#64748b' }}>{a.department} • CGPA {a.studentCgpa?.toFixed(2) ?? '-'}</div>
                      </td>
                    )}
                    <td><strong>{a.packageLpa ? `${a.packageLpa} LPA` : '-'}</strong></td>
                    <td><StatusBadge status={a.status} /></td>
                    <td style={{ fontSize: 12.5, color: '#64748b' }}>{new Date(a.appliedAt).toLocaleDateString()}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => setSelected(a)}>
                          <History size={13} /> Timeline
                        </button>
                        {hasRole('STUDENT') && !['SELECTED', 'REJECTED', 'WITHDRAWN'].includes(a.status) && (
                          <button className="btn btn-danger btn-sm" onClick={() => handleWithdraw(a.id)}>Withdraw</button>
                        )}
                        {hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && (
                          <button className="btn btn-primary btn-sm" onClick={() => { setUpdating(a); setNewStatus(a.status); setRemarks(a.remarks || ''); }}>
                            Update
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selected && (
        <Modal title={`Application Timeline — ${selected.companyName}`} onClose={() => setSelected(null)}>
          <div style={{ marginBottom: 14 }}>
            <strong>{selected.driveTitle}</strong> • Candidate: {selected.studentName} ({selected.studentEmail})
          </div>
          <div className="timeline">
            {(selected.history || []).map((h) => (
              <div key={h.id} className="timeline-item">
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <StatusBadge status={h.toStatus} />
                  <span style={{ fontSize: 12, color: '#64748b' }}>{new Date(h.changedAt).toLocaleString()}</span>
                </div>
                <div style={{ fontSize: 12.5, color: '#475569', marginTop: 3 }}>
                  {h.notes || 'Status updated'} — <em>{h.changedBy}</em>
                </div>
              </div>
            ))}
          </div>
        </Modal>
      )}

      {updating && (
        <Modal
          title={`Update Application Status — ${updating.studentName}`}
          onClose={() => setUpdating(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setUpdating(null)}>Cancel</button>
              <button className="btn btn-primary" onClick={handleUpdateStatus}>Save Status</button>
            </>
          }
        >
          <div className="form-group" style={{ marginBottom: 14 }}>
            <label className="form-label">New Status</label>
            <select className="form-select" value={newStatus} onChange={(e) => setNewStatus(e.target.value as ApplicationStatus)}>
              {STATUSES.map((s) => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">Remarks / Feedback</label>
            <textarea className="form-textarea" value={remarks} onChange={(e) => setRemarks(e.target.value)} />
          </div>
        </Modal>
      )}
    </div>
  );
}
