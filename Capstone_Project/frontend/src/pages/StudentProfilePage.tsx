import React, { useEffect, useState } from 'react';
import { Upload, Download, Save, Plus, GraduationCap } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useToast } from '../context/ToastContext';
import { LoadingSpinner, StatusBadge } from '../components/UI';
import type { ApiResponse, Student } from '../types';

export function StudentProfilePage() {
  const toast = useToast();
  const [student, setStudent] = useState<Student | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [form, setForm] = useState<Partial<Student>>({});
  const [semForm, setSemForm] = useState({ semester: 4, sgpa: 8.5, credits: 22, backlogs: 0, academicYear: '2026-2027' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<ApiResponse<Student>>('/students/me');
      setStudent(res.data.data);
      setForm(res.data.data);
    } catch (err) {
      toast.error(extractError(err, 'Failed to load profile'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      const res = await api.put<ApiResponse<Student>>('/students/me', form);
      setStudent(res.data.data);
      setForm(res.data.data);
      toast.success('Profile updated & synced with eligibility engine');
    } catch (err) {
      toast.error(extractError(err, 'Could not update profile'));
    } finally {
      setSaving(false);
    }
  };

  const handleAddSemester = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await api.post<ApiResponse<Student>>('/students/me/academics', semForm);
      setStudent(res.data.data);
      setForm(res.data.data);
      toast.success('Semester record saved — CGPA automatically recalculated!');
    } catch (err) {
      toast.error(extractError(err, 'Could not save academic record'));
    }
  };

  const handleUploadResume = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    const fd = new FormData();
    fd.append('file', file);
    try {
      const res = await api.post<ApiResponse<Student>>('/students/me/resume', fd, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      setStudent(res.data.data);
      toast.success('Resume uploaded securely!');
    } catch (err) {
      toast.error(extractError(err, 'Resume upload failed'));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleDownloadResume = async () => {
    if (!student) return;
    try {
      const res = await api.get(`/students/${student.id}/resume`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = student.resumeFileName || 'resume.pdf';
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      toast.error(extractError(err, 'Resume download failed'));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Student Profile & Academic Records</h1>
          <p>Maintain accurate personal info, CGPA, semester history, skills, and resume for placement eligibility</p>
        </div>
        <StatusBadge status={student?.placementStatus} />
      </div>

      <div className="grid-2" style={{ alignItems: 'start' }}>
        <div className="card">
          <div className="card-header"><h3>Personal & Academic Details</h3></div>
          <div className="card-body">
            <form onSubmit={handleSaveProfile} className="form-grid">
              <div className="form-group">
                <label className="form-label">Full Name</label>
                <input className="form-input" value={form.fullName || ''} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Roll Number</label>
                <input className="form-input" value={form.rollNumber || ''} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} placeholder="UPMS2027CS001" />
              </div>
              <div className="form-group">
                <label className="form-label">Department</label>
                <select className="form-select" value={form.department || 'CSE'} onChange={(e) => setForm({ ...form, department: e.target.value })}>
                  {['CSE', 'IT', 'ECE', 'EEE', 'MECH', 'CIVIL', 'AIDS'].map((d) => <option key={d} value={d}>{d}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Graduation Year</label>
                <input type="number" className="form-input" value={form.graduationYear || 2027} onChange={(e) => setForm({ ...form, graduationYear: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">Phone</label>
                <input className="form-input" value={form.phone || ''} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">CGPA (0–10)</label>
                <input type="number" step="0.01" min="0" max="10" className="form-input" value={form.cgpa ?? 0} onChange={(e) => setForm({ ...form, cgpa: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">10th Percentage</label>
                <input type="number" step="0.1" min="0" max="100" className="form-input" value={form.tenthPercent ?? 0} onChange={(e) => setForm({ ...form, tenthPercent: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">12th Percentage</label>
                <input type="number" step="0.1" min="0" max="100" className="form-input" value={form.twelfthPercent ?? 0} onChange={(e) => setForm({ ...form, twelfthPercent: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">Active Backlogs</label>
                <input type="number" min="0" className="form-input" value={form.activeBacklogs ?? 0} onChange={(e) => setForm({ ...form, activeBacklogs: Number(e.target.value) })} />
              </div>
              <div className="form-group">
                <label className="form-label">History of Backlogs</label>
                <input type="number" min="0" className="form-input" value={form.historyOfBacklogs ?? 0} onChange={(e) => setForm({ ...form, historyOfBacklogs: Number(e.target.value) })} />
              </div>
              <div className="form-group full">
                <label className="form-label">Skills (comma separated)</label>
                <input className="form-input" value={form.skills || ''} onChange={(e) => setForm({ ...form, skills: e.target.value })} placeholder="Java, Spring Boot, React, MySQL" />
              </div>
              <div className="form-group full">
                <label className="form-label">Certifications</label>
                <input className="form-input" value={form.certifications || ''} onChange={(e) => setForm({ ...form, certifications: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">LinkedIn URL</label>
                <input className="form-input" value={form.linkedinUrl || ''} onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">GitHub URL</label>
                <input className="form-input" value={form.githubUrl || ''} onChange={(e) => setForm({ ...form, githubUrl: e.target.value })} />
              </div>
              <div className="form-group full">
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  <Save size={16} /> {saving ? 'Saving...' : 'Save Profile Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
          <div className="card">
            <div className="card-header"><h3>Resume Management</h3></div>
            <div className="card-body">
              <p style={{ fontSize: 13, color: '#475569', marginBottom: 14 }}>
                Upload PDF, DOC, or DOCX resume (max 5 MB). Stored securely outside the database.
              </p>
              {student?.resumeFileName ? (
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: 12, background: '#f8fafc', border: '1px solid #e2e8f0', borderRadius: 9, marginBottom: 14 }}>
                  <div>
                    <div style={{ fontWeight: 700, fontSize: 13 }}>{student.resumeFileName}</div>
                    <div style={{ fontSize: 11.5, color: '#64748b' }}>
                      {student.resumeSizeBytes ? `${Math.round(student.resumeSizeBytes / 1024)} KB` : ''}
                    </div>
                  </div>
                  <button className="btn btn-secondary btn-sm" onClick={handleDownloadResume}>
                    <Download size={14} /> Download
                  </button>
                </div>
              ) : (
                <div style={{ padding: 14, border: '1px dashed #cbd5e1', borderRadius: 9, marginBottom: 14, textAlign: 'center', color: '#64748b', fontSize: 13 }}>
                  No resume uploaded yet.
                </div>
              )}
              <label className="btn btn-primary btn-sm" style={{ cursor: 'pointer' }}>
                <Upload size={14} /> {uploading ? 'Uploading...' : student?.resumeFileName ? 'Replace Resume' : 'Upload Resume'}
                <input type="file" accept=".pdf,.doc,.docx" hidden onChange={handleUploadResume} disabled={uploading} />
              </label>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h3><GraduationCap size={16} style={{ verticalAlign: 'middle', marginRight: 6 }} />Semester SGPA History</h3>
              <span className="badge badge-primary">CGPA: {(student?.cgpa || 0).toFixed(2)}</span>
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Semester</th><th>SGPA</th><th>Credits</th><th>Backlogs</th><th>Year</th></tr>
                </thead>
                <tbody>
                  {(student?.academicRecords || []).map((r) => (
                    <tr key={r.semester}>
                      <td><strong>Sem {r.semester}</strong></td>
                      <td>{r.sgpa.toFixed(2)}</td>
                      <td>{r.credits}</td>
                      <td>{r.backlogs}</td>
                      <td>{r.academicYear || '-'}</td>
                    </tr>
                  ))}
                  {(!student?.academicRecords || student.academicRecords.length === 0) && (
                    <tr><td colSpan={5} style={{ textAlign: 'center', color: '#64748b' }}>No semester records yet</td></tr>
                  )}
                </tbody>
              </table>
            </div>
            <div className="card-body" style={{ borderTop: '1px solid #e2e8f0' }}>
              <form onSubmit={handleAddSemester} className="form-grid">
                <div className="form-group">
                  <label className="form-label">Semester</label>
                  <input type="number" min="1" max="8" className="form-input" value={semForm.semester} onChange={(e) => setSemForm({ ...semForm, semester: Number(e.target.value) })} />
                </div>
                <div className="form-group">
                  <label className="form-label">SGPA</label>
                  <input type="number" step="0.01" min="0" max="10" className="form-input" value={semForm.sgpa} onChange={(e) => setSemForm({ ...semForm, sgpa: Number(e.target.value) })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Credits</label>
                  <input type="number" min="1" className="form-input" value={semForm.credits} onChange={(e) => setSemForm({ ...semForm, credits: Number(e.target.value) })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Backlogs</label>
                  <input type="number" min="0" className="form-input" value={semForm.backlogs} onChange={(e) => setSemForm({ ...semForm, backlogs: Number(e.target.value) })} />
                </div>
                <div className="form-group full">
                  <button type="submit" className="btn btn-secondary btn-sm"><Plus size={14} /> Add / Update Semester & Recalculate CGPA</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
