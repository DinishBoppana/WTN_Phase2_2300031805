import React, { useEffect, useState } from 'react';
import { Plus, CheckCircle2, XCircle, SlidersHorizontal, Send, Calendar, MapPin } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, LoadingSpinner, Modal, StatusBadge } from '../components/UI';
import type { ApiResponse, Company, EligibilityCriteria, PlacementDrive } from '../types';

export function DrivesPage() {
  const { hasRole } = useAuth();
  const toast = useToast();
  const [drives, setDrives] = useState<PlacementDrive[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState<'all' | 'eligible' | 'ineligible'>('all');

  const [showCreate, setShowCreate] = useState(false);
  const [criteriaDrive, setCriteriaDrive] = useState<PlacementDrive | null>(null);
  const [applyDrive, setApplyDrive] = useState<PlacementDrive | null>(null);
  const [coverNote, setCoverNote] = useState('');

  const [driveForm, setDriveForm] = useState({
    companyId: 0, companyName: '', title: '', jobRole: '', jobDescription: '',
    packageLpa: 12, location: 'Bengaluru', employmentType: 'FULL_TIME',
    applicationDeadline: '', driveDate: '', vacancies: 10, registrationFee: 0, status: 'PUBLISHED',
  });

  const [criteriaForm, setCriteriaForm] = useState<EligibilityCriteria>({
    driveId: 0, minCgpa: 7.0, allowedDepartments: 'CSE,IT,ECE,AIDS', graduationYear: 2027,
    maxBacklogs: 0, minTenthPercent: 60, minTwelfthPercent: 60, requiredSkills: '', allowAlreadyPlaced: false,
  });

  const load = async () => {
    setLoading(true);
    try {
      if (hasRole('STUDENT')) {
        const res = await api.get<ApiResponse<PlacementDrive[]>>('/workflows/student/drives');
        setDrives(res.data.data || []);
      } else {
        const [dRes, cRes] = await Promise.all([
          api.get<ApiResponse<PlacementDrive[]>>('/drives/all'),
          api.get<ApiResponse<Company[]>>('/companies/approved'),
        ]);
        setDrives(dRes.data.data || []);
        const comps = cRes.data.data || [];
        setCompanies(comps);
        if (comps.length > 0 && driveForm.companyId === 0) {
          setDriveForm((f) => ({ ...f, companyId: comps[0].id, companyName: comps[0].name }));
        }
      }
    } catch (err) {
      toast.error(extractError(err, 'Failed to load placement drives'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleCreateDrive = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const selected = companies.find((c) => c.id === Number(driveForm.companyId));
      await api.post('/drives', {
        ...driveForm,
        companyId: Number(driveForm.companyId),
        companyName: selected?.name || driveForm.companyName,
      });
      toast.success('Placement drive created!');
      setShowCreate(false);
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to create drive'));
    }
  };

  const openCriteria = async (d: PlacementDrive) => {
    setCriteriaDrive(d);
    try {
      const res = await api.get<ApiResponse<EligibilityCriteria>>(`/eligibility/criteria/${d.id}`);
      setCriteriaForm(res.data.data);
    } catch {
      setCriteriaForm({
        driveId: d.id, driveTitle: d.title, minCgpa: 7.0, allowedDepartments: 'CSE,IT,ECE,AIDS',
        graduationYear: 2027, maxBacklogs: 0, minTenthPercent: 60, minTwelfthPercent: 60,
        requiredSkills: '', allowAlreadyPlaced: false,
      });
    }
  };

  const saveCriteria = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!criteriaDrive) return;
    try {
      await api.post('/eligibility/criteria', { ...criteriaForm, driveId: criteriaDrive.id, driveTitle: criteriaDrive.title });
      toast.success('Eligibility criteria saved! Students are evaluated dynamically.');
      setCriteriaDrive(null);
    } catch (err) {
      toast.error(extractError(err, 'Failed to save eligibility criteria'));
    }
  };

  const publishDrive = async (id: number) => {
    try {
      await api.patch(`/drives/${id}/status`, { status: 'PUBLISHED' });
      toast.success('Drive published & Kafka notification dispatched!');
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to publish drive'));
    }
  };

  const submitApplication = async () => {
    if (!applyDrive) return;
    try {
      await api.post(`/workflows/student/apply/${applyDrive.id}`, { coverNote });
      toast.success(`Application submitted to ${applyDrive.companyName}!`);
      setApplyDrive(null);
      setCoverNote('');
      load();
    } catch (err) {
      toast.error(extractError(err, 'Application blocked'));
    }
  };

  const filteredDrives = hasRole('STUDENT')
    ? drives.filter((d) => tab === 'all' ? true : tab === 'eligible' ? d.eligibility?.eligible : !d.eligibility?.eligible)
    : drives;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Placement Drives & Eligibility</h1>
          <p>
            {hasRole('STUDENT')
              ? 'View published drives with live eligibility verification and clear qualification reasons'
              : 'Create, publish, and configure dynamic eligibility criteria for campus placement drives'}
          </p>
        </div>
        {hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && (
          <button className="btn btn-primary" onClick={() => setShowCreate(true)}>
            <Plus size={16} /> Create Placement Drive
          </button>
        )}
      </div>

      {hasRole('STUDENT') && (
        <div className="tabs">
          <button className={`tab-btn ${tab === 'all' ? 'active' : ''}`} onClick={() => setTab('all')}>All Drives ({drives.length})</button>
          <button className={`tab-btn ${tab === 'eligible' ? 'active' : ''}`} onClick={() => setTab('eligible')}>
            Eligible ({drives.filter((d) => d.eligibility?.eligible).length})
          </button>
          <button className={`tab-btn ${tab === 'ineligible' ? 'active' : ''}`} onClick={() => setTab('ineligible')}>
            Ineligible ({drives.filter((d) => !d.eligibility?.eligible).length})
          </button>
        </div>
      )}

      {loading ? <LoadingSpinner /> : filteredDrives.length === 0 ? (
        <EmptyState title="No placement drives in this view" description="Check back soon for new campus recruitment drives." />
      ) : (
        <div className="grid-2">
          {filteredDrives.map((d) => (
            <div key={d.id} className="drive-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12 }}>
                <div>
                  <div style={{ fontSize: 12.5, fontWeight: 700, color: '#2563eb' }}>{d.companyName}</div>
                  <h3 style={{ fontSize: 16.5, fontWeight: 800, marginTop: 2 }}>{d.title}</h3>
                  <div style={{ fontSize: 13, color: '#475569' }}>{d.jobRole} • {d.employmentType.replace('_', ' ')}</div>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <div style={{ fontSize: 18, fontWeight: 800, color: '#059669' }}>{d.packageLpa} LPA</div>
                  <StatusBadge status={hasRole('STUDENT') ? (d.alreadyApplied ? 'APPLIED' : d.eligibility?.eligible ? 'ELIGIBLE' : 'INELIGIBLE') : d.status} />
                </div>
              </div>

              {d.jobDescription && <p style={{ fontSize: 13, color: '#475569' }}>{d.jobDescription}</p>}

              <div style={{ display: 'flex', gap: 14, flexWrap: 'wrap', fontSize: 12.5, color: '#64748b' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}><MapPin size={13} /> {d.location || 'TBD'}</span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}><Calendar size={13} /> Deadline: {d.applicationDeadline || 'Open'}</span>
                <span>Vacancies: <strong>{d.vacancies}</strong></span>
                <span>Fee: <strong>{d.registrationFee > 0 ? `₹${d.registrationFee}` : 'Free'}</strong></span>
              </div>

              {hasRole('STUDENT') && d.eligibility && (
                <div style={{ background: d.eligibility.eligible ? '#ecfdf5' : '#fef2f2', borderRadius: 9, padding: 12 }}>
                  <div style={{ fontWeight: 700, fontSize: 12.5, color: d.eligibility.eligible ? '#065f46' : '#991b1b', marginBottom: 4 }}>
                    {d.eligibility.eligible ? 'You meet all eligibility criteria' : 'Not eligible — Reasons:'}
                  </div>
                  <ul className="reason-list">
                    {(d.eligibility.eligible ? d.eligibility.passedChecks.slice(0, 3) : d.eligibility.reasons).map((r, i) => (
                      <li key={i} className={d.eligibility!.eligible ? 'pass' : 'fail'}>
                        {d.eligibility!.eligible ? <CheckCircle2 size={13} /> : <XCircle size={13} />} {r}
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              <div style={{ display: 'flex', gap: 8, marginTop: 'auto', paddingTop: 6, flexWrap: 'wrap' }}>
                {hasRole('STUDENT') ? (
                  <button
                    className="btn btn-primary btn-sm"
                    disabled={d.alreadyApplied || !d.eligibility?.eligible}
                    onClick={() => setApplyDrive(d)}
                  >
                    <Send size={13} /> {d.alreadyApplied ? 'Already Applied' : d.eligibility?.eligible ? 'Apply Now' : 'Ineligible'}
                  </button>
                ) : (
                  <>
                    <button className="btn btn-secondary btn-sm" onClick={() => openCriteria(d)}>
                      <SlidersHorizontal size={13} /> Eligibility Criteria
                    </button>
                    {d.status === 'DRAFT' && hasRole('ADMIN', 'PLACEMENT_OFFICER') && (
                      <button className="btn btn-success btn-sm" onClick={() => publishDrive(d.id)}>Publish Drive</button>
                    )}
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {showCreate && (
        <Modal title="Create Placement Drive" onClose={() => setShowCreate(false)} large>
          <form onSubmit={handleCreateDrive} className="form-grid">
            <div className="form-group">
              <label className="form-label">Approved Company *</label>
              <select className="form-select" required value={driveForm.companyId} onChange={(e) => setDriveForm({ ...driveForm, companyId: Number(e.target.value) })}>
                {companies.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Drive Title *</label>
              <input className="form-input" required value={driveForm.title} onChange={(e) => setDriveForm({ ...driveForm, title: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Job Role *</label>
              <input className="form-input" required value={driveForm.jobRole} onChange={(e) => setDriveForm({ ...driveForm, jobRole: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Package (LPA) *</label>
              <input type="number" step="0.5" className="form-input" required value={driveForm.packageLpa} onChange={(e) => setDriveForm({ ...driveForm, packageLpa: Number(e.target.value) })} />
            </div>
            <div className="form-group">
              <label className="form-label">Location</label>
              <input className="form-input" value={driveForm.location} onChange={(e) => setDriveForm({ ...driveForm, location: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Vacancies</label>
              <input type="number" min="1" className="form-input" value={driveForm.vacancies} onChange={(e) => setDriveForm({ ...driveForm, vacancies: Number(e.target.value) })} />
            </div>
            <div className="form-group">
              <label className="form-label">Application Deadline</label>
              <input type="date" className="form-input" value={driveForm.applicationDeadline} onChange={(e) => setDriveForm({ ...driveForm, applicationDeadline: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Drive Date</label>
              <input type="date" className="form-input" value={driveForm.driveDate} onChange={(e) => setDriveForm({ ...driveForm, driveDate: e.target.value })} />
            </div>
            <div className="form-group full">
              <label className="form-label">Job Description</label>
              <textarea className="form-textarea" value={driveForm.jobDescription} onChange={(e) => setDriveForm({ ...driveForm, jobDescription: e.target.value })} />
            </div>
            <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Create Drive</button>
            </div>
          </form>
        </Modal>
      )}

      {criteriaDrive && (
        <Modal title={`Eligibility Criteria — ${criteriaDrive.companyName}`} onClose={() => setCriteriaDrive(null)}>
          <form onSubmit={saveCriteria} className="form-grid">
            <div className="form-group">
              <label className="form-label">Minimum CGPA</label>
              <input type="number" step="0.1" min="0" max="10" className="form-input" value={criteriaForm.minCgpa} onChange={(e) => setCriteriaForm({ ...criteriaForm, minCgpa: Number(e.target.value) })} />
            </div>
            <div className="form-group">
              <label className="form-label">Max Active Backlogs</label>
              <input type="number" min="0" className="form-input" value={criteriaForm.maxBacklogs} onChange={(e) => setCriteriaForm({ ...criteriaForm, maxBacklogs: Number(e.target.value) })} />
            </div>
            <div className="form-group full">
              <label className="form-label">Allowed Departments (comma separated, or ALL)</label>
              <input className="form-input" value={criteriaForm.allowedDepartments} onChange={(e) => setCriteriaForm({ ...criteriaForm, allowedDepartments: e.target.value })} />
            </div>
            <div className="form-group">
              <label className="form-label">Graduation Year</label>
              <input type="number" className="form-input" value={criteriaForm.graduationYear || 2027} onChange={(e) => setCriteriaForm({ ...criteriaForm, graduationYear: Number(e.target.value) })} />
            </div>
            <div className="form-group">
              <label className="form-label">Min 10th % / 12th %</label>
              <div style={{ display: 'flex', gap: 8 }}>
                <input type="number" className="form-input" value={criteriaForm.minTenthPercent} onChange={(e) => setCriteriaForm({ ...criteriaForm, minTenthPercent: Number(e.target.value) })} />
                <input type="number" className="form-input" value={criteriaForm.minTwelfthPercent} onChange={(e) => setCriteriaForm({ ...criteriaForm, minTwelfthPercent: Number(e.target.value) })} />
              </div>
            </div>
            <div className="form-group full">
              <label style={{ display: 'flex', alignItems: 'center', gap: 8, cursor: 'pointer' }}>
                <input type="checkbox" checked={criteriaForm.allowAlreadyPlaced} onChange={(e) => setCriteriaForm({ ...criteriaForm, allowAlreadyPlaced: e.target.checked })} />
                Allow already placed students to apply
              </label>
            </div>
            <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" className="btn btn-secondary" onClick={() => setCriteriaDrive(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save Criteria</button>
            </div>
          </form>
        </Modal>
      )}

      {applyDrive && (
        <Modal
          title={`Apply to ${applyDrive.companyName}`}
          onClose={() => setApplyDrive(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setApplyDrive(null)}>Cancel</button>
              <button className="btn btn-primary" onClick={submitApplication}>Confirm & Submit Application</button>
            </>
          }
        >
          <p style={{ marginBottom: 12 }}>
            You are applying for <strong>{applyDrive.title}</strong> ({applyDrive.packageLpa} LPA).
            Your eligibility has been verified against your live academic record.
          </p>
          <div className="form-group">
            <label className="form-label">Optional Cover Note</label>
            <textarea className="form-textarea" value={coverNote} onChange={(e) => setCoverNote(e.target.value)} placeholder="Highlight relevant projects, internships, or skills..." />
          </div>
        </Modal>
      )}
    </div>
  );
}
