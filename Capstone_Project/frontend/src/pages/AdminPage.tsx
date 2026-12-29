import React, { useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { LoadingSpinner, StatusBadge } from '../components/UI';
import type { ApiResponse, AuditLog, Department, PageResponse, PaymentRecord } from '../types';

export function AdminPage() {
  const { hasRole } = useAuth();
  const toast = useToast();
  const [tab, setTab] = useState<'users' | 'departments' | 'audit' | 'payments'>('users');
  const [loading, setLoading] = useState(true);
  const [users, setUsers] = useState<any[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [audits, setAudits] = useState<AuditLog[]>([]);
  const [payments, setPayments] = useState<PaymentRecord[]>([]);
  const [deptForm, setDeptForm] = useState({ code: '', name: '', headOfDepartment: '' });

  const load = async () => {
    setLoading(true);
    try {
      const [uRes, dRes, pRes] = await Promise.all([
        api.get<ApiResponse<PageResponse<any>>>('/users', { params: { size: 50 } }),
        api.get<ApiResponse<Department[]>>('/departments'),
        api.get<ApiResponse<PaymentRecord[]>>('/payments'),
      ]);
      setUsers(uRes.data.data.items || []);
      setDepartments(dRes.data.data || []);
      setPayments(pRes.data.data || []);
      if (hasRole('ADMIN')) {
        const aRes = await api.get<ApiResponse<PageResponse<AuditLog>>>('/audit-logs', { params: { size: 40 } });
        setAudits(aRes.data.data.items || []);
      }
    } catch (err) {
      toast.error(extractError(err, 'Failed to load administration data'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const toggleStatus = async (u: any) => {
    try {
      await api.patch(`/users/${u.id}/status`, { active: !u.active });
      toast.success(`User ${u.active ? 'deactivated' : 'activated'}`);
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to update status'));
    }
  };

  const addDepartment = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/departments', deptForm);
      toast.success('Department added');
      setDeptForm({ code: '', name: '', headOfDepartment: '' });
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to add department'));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Administration & Governance</h1>
          <p>Manage user accounts, departments, system audit logs, and optional sandbox fee transactions</p>
        </div>
      </div>

      <div className="tabs">
        <button className={`tab-btn ${tab === 'users' ? 'active' : ''}`} onClick={() => setTab('users')}>Users ({users.length})</button>
        <button className={`tab-btn ${tab === 'departments' ? 'active' : ''}`} onClick={() => setTab('departments')}>Departments ({departments.length})</button>
        {hasRole('ADMIN') && <button className={`tab-btn ${tab === 'audit' ? 'active' : ''}`} onClick={() => setTab('audit')}>Audit Logs ({audits.length})</button>}
        <button className={`tab-btn ${tab === 'payments' ? 'active' : ''}`} onClick={() => setTab('payments')}>Payments ({payments.length})</button>
      </div>

      {tab === 'users' && (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Dept</th><th>Status</th>{hasRole('ADMIN') && <th>Action</th>}</tr></thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td><strong>{u.fullName}</strong></td>
                    <td>{u.email}</td>
                    <td><span className="badge badge-primary">{u.role}</span></td>
                    <td>{u.department || '-'}</td>
                    <td><StatusBadge status={u.active ? 'ACTIVE' : 'SUSPENDED'} /></td>
                    {hasRole('ADMIN') && (
                      <td>
                        <button className={`btn btn-sm ${u.active ? 'btn-danger' : 'btn-success'}`} onClick={() => toggleStatus(u)}>
                          {u.active ? 'Deactivate' : 'Activate'}
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'departments' && (
        <div className="grid-2" style={{ alignItems: 'start' }}>
          <div className="card">
            <div className="table-wrap">
              <table>
                <thead><tr><th>Code</th><th>Department Name</th><th>Head of Dept</th></tr></thead>
                <tbody>
                  {departments.map((d) => (
                    <tr key={d.id}><td><strong>{d.code}</strong></td><td>{d.name}</td><td>{d.headOfDepartment || '-'}</td></tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
          {hasRole('ADMIN') && (
            <div className="card">
              <div className="card-header"><h3>Add Department</h3></div>
              <div className="card-body">
                <form onSubmit={addDepartment} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  <div className="form-group"><label className="form-label">Code</label><input className="form-input" required value={deptForm.code} onChange={(e) => setDeptForm({ ...deptForm, code: e.target.value })} placeholder="BT" /></div>
                  <div className="form-group"><label className="form-label">Full Name</label><input className="form-input" required value={deptForm.name} onChange={(e) => setDeptForm({ ...deptForm, name: e.target.value })} /></div>
                  <div className="form-group"><label className="form-label">Head of Department</label><input className="form-input" value={deptForm.headOfDepartment} onChange={(e) => setDeptForm({ ...deptForm, headOfDepartment: e.target.value })} /></div>
                  <button type="submit" className="btn btn-primary btn-sm"><Plus size={14} /> Add Department</button>
                </form>
              </div>
            </div>
          )}
        </div>
      )}

      {tab === 'audit' && hasRole('ADMIN') && (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead><tr><th>Time</th><th>Actor</th><th>Service</th><th>Action</th><th>Description</th></tr></thead>
              <tbody>
                {audits.map((a) => (
                  <tr key={a.id}>
                    <td style={{ fontSize: 12 }}>{new Date(a.createdAt).toLocaleString()}</td>
                    <td><strong>{a.actorEmail}</strong></td>
                    <td><span className="badge badge-neutral">{a.serviceName}</span></td>
                    <td>{a.action}</td>
                    <td style={{ fontSize: 13 }}>{a.description}</td>
                  </tr>
                ))}
                {audits.length === 0 && <tr><td colSpan={5} style={{ textAlign: 'center', color: '#64748b' }}>No audit entries yet</td></tr>}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'payments' && (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead><tr><th>Ref</th><th>Purpose</th><th>Payer</th><th>Amount</th><th>Mode</th><th>Status</th></tr></thead>
              <tbody>
                {payments.map((p) => (
                  <tr key={p.id}>
                    <td><strong>{p.transactionRef}</strong></td>
                    <td>{p.purpose}</td>
                    <td>{p.payerEmail}</td>
                    <td>{p.currency} {p.amount.toFixed(2)}</td>
                    <td>{p.mode}</td>
                    <td><StatusBadge status={p.status} /></td>
                  </tr>
                ))}
                {payments.length === 0 && <tr><td colSpan={6} style={{ textAlign: 'center', color: '#64748b' }}>No optional fee payments recorded (drives are zero-fee by default)</td></tr>}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
