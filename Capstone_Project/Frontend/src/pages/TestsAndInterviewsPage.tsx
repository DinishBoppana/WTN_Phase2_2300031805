import React, { useEffect, useState } from 'react';
import { Plus, CalendarCheck2 } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { EmptyState, LoadingSpinner, Modal, StatusBadge } from '../components/UI';
import type { ApiResponse, InterviewSchedule, InterviewSlot, PlacementDrive, SlotBooking, TestResult } from '../types';

export function TestsAndInterviewsPage() {
  const { hasRole } = useAuth();
  const toast = useToast();
  const [tab, setTab] = useState<'tests' | 'interviews' | 'slots'>('tests');
  const [loading, setLoading] = useState(true);
  const [tests, setTests] = useState<TestResult[]>([]);
  const [interviews, setInterviews] = useState<InterviewSchedule[]>([]);
  const [slots, setSlots] = useState<InterviewSlot[]>([]);
  const [bookings, setBookings] = useState<SlotBooking[]>([]);
  const [drives, setDrives] = useState<PlacementDrive[]>([]);

  const [showTestModal, setShowTestModal] = useState(false);
  const [showInterviewModal, setShowInterviewModal] = useState(false);
  const [testForm, setTestForm] = useState({ driveId: 1, studentId: 1, studentEmail: '', studentName: '', testType: 'APTITUDE', score: 80, maxScore: 100, resultStatus: 'PASSED', remarks: '' });
  const [ivForm, setIvForm] = useState({ driveId: 1, studentId: 1, studentEmail: '', studentName: '', roundName: 'Technical Interview', scheduledAt: '', mode: 'ONLINE', locationOrLink: '', interviewerName: '' });

  const load = async () => {
    setLoading(true);
    try {
      const [tRes, iRes, sRes, bRes, dRes] = await Promise.all([
        api.get<ApiResponse<TestResult[]>>(hasRole('STUDENT') ? '/test-results/mine' : '/test-results'),
        api.get<ApiResponse<InterviewSchedule[]>>(hasRole('STUDENT') ? '/interviews/mine' : '/interviews'),
        api.get<ApiResponse<InterviewSlot[]>>('/interview-slots'),
        api.get<ApiResponse<SlotBooking[]>>(hasRole('STUDENT') ? '/bookings/mine' : '/bookings'),
        api.get<ApiResponse<PlacementDrive[]>>('/drives/all'),
      ]);
      setTests(tRes.data.data || []);
      setInterviews(iRes.data.data || []);
      setSlots(sRes.data.data || []);
      setBookings(bRes.data.data || []);
      const dr = dRes.data.data || [];
      setDrives(dr);
      if (dr.length > 0) {
        setTestForm((f) => ({ ...f, driveId: dr[0].id }));
        setIvForm((f) => ({ ...f, driveId: dr[0].id }));
      }
    } catch (err) {
      toast.error(extractError(err, 'Failed to load assessments & interviews'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const recordTest = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/test-results', testForm);
      toast.success('Test result recorded & student notified!');
      setShowTestModal(false);
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to record test result'));
    }
  };

  const scheduleInterview = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/interviews', ivForm);
      toast.success('Interview scheduled & Kafka notification dispatched!');
      setShowInterviewModal(false);
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to schedule interview'));
    }
  };

  const updateOutcome = async (id: number, outcome: 'SELECTED' | 'REJECTED') => {
    try {
      await api.patch(`/interviews/${id}`, { status: 'COMPLETED', outcome, feedback: `Marked ${outcome}` });
      toast.success(`Candidate marked ${outcome}!`);
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to update outcome'));
    }
  };

  const bookSlot = async (slotId: number) => {
    try {
      await api.post(`/bookings/reserve/${slotId}`);
      toast.success('Interview slot reserved!');
      load();
    } catch (err) {
      toast.error(extractError(err, 'Slot booking failed'));
    }
  };

  const cancelBooking = async (bookingId: number) => {
    try {
      await api.post(`/bookings/${bookingId}/cancel`);
      toast.success('Slot booking cancelled');
      load();
    } catch (err) {
      toast.error(extractError(err, 'Failed to cancel booking'));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Tests, Interviews & Slot Booking</h1>
          <p>Manage aptitude & technical test results, interview schedules, final selections, and slot reservations</p>
        </div>
        {hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && (
          <div style={{ display: 'flex', gap: 10 }}>
            <button className="btn btn-secondary" onClick={() => setShowTestModal(true)}><Plus size={15} /> Record Test Score</button>
            <button className="btn btn-primary" onClick={() => setShowInterviewModal(true)}><Plus size={15} /> Schedule Interview</button>
          </div>
        )}
      </div>

      <div className="tabs">
        <button className={`tab-btn ${tab === 'tests' ? 'active' : ''}`} onClick={() => setTab('tests')}>Test Results ({tests.length})</button>
        <button className={`tab-btn ${tab === 'interviews' ? 'active' : ''}`} onClick={() => setTab('interviews')}>Interviews ({interviews.length})</button>
        <button className={`tab-btn ${tab === 'slots' ? 'active' : ''}`} onClick={() => setTab('slots')}>Interview Slot Booking ({slots.length})</button>
      </div>

      {tab === 'tests' && (
        <div className="card">
          {tests.length === 0 ? <EmptyState title="No test results yet" description="Aptitude and technical scores will appear here." /> : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Drive</th><th>Student</th><th>Type</th><th>Score</th><th>Result</th><th>Remarks</th></tr></thead>
                <tbody>
                  {tests.map((t) => (
                    <tr key={t.id}>
                      <td><strong>{t.driveTitle}</strong></td>
                      <td><div>{t.studentName}</div><div style={{ fontSize: 12, color: '#64748b' }}>{t.studentEmail}</div></td>
                      <td><span className="badge badge-primary">{t.testType}</span></td>
                      <td><strong>{t.score} / {t.maxScore}</strong></td>
                      <td><StatusBadge status={t.resultStatus} /></td>
                      <td style={{ fontSize: 13, color: '#475569' }}>{t.remarks || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {tab === 'interviews' && (
        <div className="card">
          {interviews.length === 0 ? <EmptyState title="No interviews scheduled" description="Scheduled interview rounds appear here." /> : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Company & Round</th><th>Student</th><th>Date & Time</th><th>Mode / Link</th><th>Status</th><th>Outcome</th>{hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && <th>Decision</th>}</tr></thead>
                <tbody>
                  {interviews.map((iv) => (
                    <tr key={iv.id}>
                      <td><strong>{iv.companyName}</strong><div style={{ fontSize: 12.5, color: '#475569' }}>{iv.roundName}</div></td>
                      <td><div>{iv.studentName}</div><div style={{ fontSize: 12, color: '#64748b' }}>{iv.studentEmail}</div></td>
                      <td>{new Date(iv.scheduledAt).toLocaleString()}</td>
                      <td style={{ fontSize: 12.5 }}>{iv.mode} • {iv.locationOrLink || 'TBD'}</td>
                      <td><StatusBadge status={iv.status} /></td>
                      <td><StatusBadge status={iv.outcome} /></td>
                      {hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && (
                        <td>
                          {iv.outcome === 'PENDING' && (
                            <div style={{ display: 'flex', gap: 6 }}>
                              <button className="btn btn-success btn-sm" onClick={() => updateOutcome(iv.id, 'SELECTED')}>Select</button>
                              <button className="btn btn-danger btn-sm" onClick={() => updateOutcome(iv.id, 'REJECTED')}>Reject</button>
                            </div>
                          )}
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {tab === 'slots' && (
        <div className="grid-2">
          <div className="card">
            <div className="card-header"><h3><CalendarCheck2 size={16} style={{ verticalAlign: 'middle', marginRight: 6 }} />Available Interview Slots</h3></div>
            <div className="card-body" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {slots.map((s) => (
                <div key={s.id} style={{ padding: 14, border: '1px solid #e2e8f0', borderRadius: 10, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}>
                  <div>
                    <div style={{ fontWeight: 700 }}>{s.companyName} — {s.driveTitle}</div>
                    <div style={{ fontSize: 12.5, color: '#64748b' }}>{new Date(s.slotTime).toLocaleString()} • {s.venueOrLink}</div>
                    <div style={{ fontSize: 12, marginTop: 2 }}>Availability: <strong>{s.capacity - s.bookedCount} / {s.capacity}</strong> seats left</div>
                  </div>
                  {hasRole('STUDENT') && (
                    <button className="btn btn-primary btn-sm" disabled={s.bookedCount >= s.capacity} onClick={() => bookSlot(s.id)}>
                      {s.bookedCount >= s.capacity ? 'Full' : 'Reserve'}
                    </button>
                  )}
                </div>
              ))}
            </div>
          </div>

          <div className="card">
            <div className="card-header"><h3>Confirmed Slot Reservations</h3></div>
            <div className="table-wrap">
              <table>
                <thead><tr><th>Ref</th><th>Company</th><th>Student</th><th>Status</th><th>Action</th></tr></thead>
                <tbody>
                  {bookings.map((b) => (
                    <tr key={b.id}>
                      <td><strong>{b.bookingRef}</strong></td>
                      <td>{b.companyName}</td>
                      <td>{b.studentName}</td>
                      <td><StatusBadge status={b.status} /></td>
                      <td>{b.status === 'CONFIRMED' && <button className="btn btn-danger btn-sm" onClick={() => cancelBooking(b.id)}>Cancel</button>}</td>
                    </tr>
                  ))}
                  {bookings.length === 0 && <tr><td colSpan={5} style={{ textAlign: 'center', color: '#64748b' }}>No slot reservations yet</td></tr>}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {showTestModal && (
        <Modal title="Record Test Result" onClose={() => setShowTestModal(false)}>
          <form onSubmit={recordTest} className="form-grid">
            <div className="form-group full">
              <label className="form-label">Drive</label>
              <select className="form-select" value={testForm.driveId} onChange={(e) => setTestForm({ ...testForm, driveId: Number(e.target.value) })}>
                {drives.map((d) => <option key={d.id} value={d.id}>{d.companyName} — {d.title}</option>)}
              </select>
            </div>
            <div className="form-group"><label className="form-label">Student Name *</label><input className="form-input" required value={testForm.studentName} onChange={(e) => setTestForm({ ...testForm, studentName: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Student Email *</label><input type="email" className="form-input" required value={testForm.studentEmail} onChange={(e) => setTestForm({ ...testForm, studentEmail: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Test Type</label><select className="form-select" value={testForm.testType} onChange={(e) => setTestForm({ ...testForm, testType: e.target.value })}><option>APTITUDE</option><option>TECHNICAL</option><option>CODING</option></select></div>
            <div className="form-group"><label className="form-label">Status</label><select className="form-select" value={testForm.resultStatus} onChange={(e) => setTestForm({ ...testForm, resultStatus: e.target.value })}><option>PASSED</option><option>FAILED</option><option>ABSENT</option></select></div>
            <div className="form-group"><label className="form-label">Score</label><input type="number" className="form-input" value={testForm.score} onChange={(e) => setTestForm({ ...testForm, score: Number(e.target.value) })} /></div>
            <div className="form-group"><label className="form-label">Max Score</label><input type="number" className="form-input" value={testForm.maxScore} onChange={(e) => setTestForm({ ...testForm, maxScore: Number(e.target.value) })} /></div>
            <div className="form-group full"><label className="form-label">Remarks</label><input className="form-input" value={testForm.remarks} onChange={(e) => setTestForm({ ...testForm, remarks: e.target.value })} /></div>
            <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowTestModal(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save Score</button>
            </div>
          </form>
        </Modal>
      )}

      {showInterviewModal && (
        <Modal title="Schedule Interview" onClose={() => setShowInterviewModal(false)}>
          <form onSubmit={scheduleInterview} className="form-grid">
            <div className="form-group full">
              <label className="form-label">Drive</label>
              <select className="form-select" value={ivForm.driveId} onChange={(e) => setIvForm({ ...ivForm, driveId: Number(e.target.value) })}>
                {drives.map((d) => <option key={d.id} value={d.id}>{d.companyName} — {d.title}</option>)}
              </select>
            </div>
            <div className="form-group"><label className="form-label">Student Name *</label><input className="form-input" required value={ivForm.studentName} onChange={(e) => setIvForm({ ...ivForm, studentName: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Student Email *</label><input type="email" className="form-input" required value={ivForm.studentEmail} onChange={(e) => setIvForm({ ...ivForm, studentEmail: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Round Name *</label><input className="form-input" required value={ivForm.roundName} onChange={(e) => setIvForm({ ...ivForm, roundName: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Scheduled Date & Time *</label><input type="datetime-local" className="form-input" required value={ivForm.scheduledAt} onChange={(e) => setIvForm({ ...ivForm, scheduledAt: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Mode</label><select className="form-select" value={ivForm.mode} onChange={(e) => setIvForm({ ...ivForm, mode: e.target.value })}><option>ONLINE</option><option>IN_PERSON</option></select></div>
            <div className="form-group"><label className="form-label">Venue / Meeting Link</label><input className="form-input" value={ivForm.locationOrLink} onChange={(e) => setIvForm({ ...ivForm, locationOrLink: e.target.value })} /></div>
            <div className="form-group full" style={{ flexDirection: 'row', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowInterviewModal(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Schedule</button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
