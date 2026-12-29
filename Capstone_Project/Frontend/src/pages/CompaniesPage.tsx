import React, { useEffect, useState } from 'react';
import { Plus, Search, CheckCircle, XCircle, Globe, MapPin } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, LoadingSpinner, Modal, StatusBadge } from '../components/UI';
import type { ApiResponse, Company, PageResponse } from '../types';

export function CompaniesPage() {
  const { hasRole } = useAuth();
  const toast = useToast();
  const [companies, setCompanies] = useState<Company[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({
    name: '', industry: '', location: '', website: '', description: '',
    recruiterName: '', recruiterEmail: '', recruiterPhone: '', companySize: '100-500',
  });

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<ApiResponse<PageResponse<Company>>>('/companies', {
        params: { search, status: statusFilter, size: 50 },
      });
      setCompanies(res.data.data.items);
    } catch (err) {
      toast.error(extractError(err, 'Failed to load companies'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [statusFilter]);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/companies', form);
      toast.success('Company registered successfully!');
      setShowModal(false);
      setForm({ name: '', industry: '', location: '', website: '', description: '', recruiterName: '', recruiterEmail: '', recruiterPhone: '', companySize: '100-500' });
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to register company'));
    }
  };

  const handleApproval = async (id: number, status: 'APPROVED' | 'REJECTED') => {
    try {
      await api.patch(`/companies/${id}/approval`, { status, remarks: `Marked ${status} by Placement Cell` });
      toast.success(`Company ${status.toLowerCase()}!`);
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to update approval'));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Partner Companies & Verification</h1>
          <p>Register recruiting companies, review profiles, and approve organizations for placement drives</p>
        </div>
        {hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && (
          <button className="btn btn-primary" onClick={() => setShowModal(true)}>
            <Plus size={16} /> Register Company
          </button>
        )}
      </div>

      <div className="card">
        <div className="card-header">
          <div className="toolbar" style={{ width: '100%' }}>
            <div className="search-box">
              <Search size={16} />
              <input className="form-input" placeholder="Search company, industry, location..." value={search}
                onChange={(e) => setSearch(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && load()} />
            </div>
            <select className="form-select" style={{ width: 160 }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="">All Status</option>
              <option value="APPROVED">Approved</option>
              <option value="PENDING">Pending</option>
              <option value="REJECTED">Rejected</option>
            </select>
            <button className="btn btn-secondary btn-sm" onClick={load}>Search</button>
          </div>
        </div>

        {loading ? <LoadingSpinner /> : companies.length === 0 ? (
          <EmptyState title="No companies found" description="Register a recruiting partner to get started." />
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Company</th><th>Industry</th><th>Location</th><th>Recruiter</th><th>History</th><th>Status</th>{hasRole('ADMIN', 'PLACEMENT_OFFICER') && <th>Actions</th>}</tr>
              </thead>
              <tbody>
                {companies.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <div style={{ fontWeight: 700 }}>{c.name}</div>
                      {c.website && <a href={c.website} target="_blank" rel="noreferrer" style={{ fontSize: 12, color: '#2563eb', display: 'inline-flex', alignItems: 'center', gap: 4 }}><Globe size={12} /> Website</a>}
                    </td>
                    <td>{c.industry}</td>
                    <td><span style={{ display: 'inline-flex', alignItems: 'center', gap: 4, fontSize: 13 }}><MapPin size={13} color="#64748b" />{c.location}</span></td>
                    <td>
                      <div style={{ fontSize: 13, fontWeight: 600 }}>{c.recruiterName || '-'}</div>
                      <div style={{ fontSize: 12, color: '#64748b' }}>{c.recruiterEmail}</div>
                    </td>
                    <td>{c.drivesConducted} drives • {c.totalHires} hires</td>
                    <td><StatusBadge status={c.approvalStatus} /></td>
                    {hasRole('ADMIN', 'PLACEMENT_OFFICER') && (
                      <td>
                        <div style={{ display: 'flex', gap: 6 }}>
                          {c.approvalStatus !== 'APPROVED' && (
                            <button className="btn btn-success btn-sm" onClick={() => handleApproval(c.id, 'APPROVED')}>
                              <CheckCircle size={13} /> Approve
                            </button>
                          )}
                          {c.approvalStatus === 'PENDING' && (
                            <button className="btn btn-danger btn-sm" onClick={() => handleApproval(c.id, 'REJECTED')}>
                              <XCircle size={13} /> Reject
                            </button>
                          )}
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {showModal && (
        <Modal title="Register Recruiting Company" onClose={() => setShowModal(false)}>
          <form onSubmit={handleCreate} className="form-grid">
            <div className="form-group">
              <label className="form-label">Company Name *</label>
              <input className="form-input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Industry *</label>
              <input className="form-input" required value={form.industry} onChange={(e) => setForm({ ...form, industry: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Headquarters / Location *</label>
              <input className="form-input" required value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Website</label>
              <input className="form-input" value={form.website} onChange={(e) => setForm({ ...form, website: e.target.value })} placeholder="https://company.com" />
            </div>
            <div className="form-group">
              <label className="form-label">Recruiter Name</label>
              <input className="form-input" value={form.recruiterName} onChange={(e) => setForm({ ...form, recruiterName: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Recruiter Email</label>
              <input type="email" className="form-input" value={form.recruiterEmail} onChange={(e) => setForm({ ...form, recruiterEmail: e.target.value })} />
            </div>
            <div className="form-group full">
              <label className="form-label">Company Description</label>
              <textarea className="form-textarea" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            </div>
            <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Register Company</button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
