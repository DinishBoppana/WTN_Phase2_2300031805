import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { GraduationCap, ShieldCheck, Briefcase, BarChart3, Users } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractError } from '../lib/api';
import type { Role } from '../types';

const DEMO_ACCOUNTS = [
  { label: 'Admin', email: 'admin@upms.edu', pass: 'Admin@1234', desc: 'Full governance' },
  { label: 'Placement Officer', email: 'officer@upms.edu', pass: 'Officer@1234', desc: 'Drives & approvals' },
  { label: 'Recruiter', email: 'recruiter@techcorp.com', pass: 'Recruiter@1234', desc: 'TechCorp Global' },
  { label: 'Student', email: 'aarav.sharma@upms.edu', pass: 'Student@1234', desc: 'CSE • 8.92 CGPA' },
];

export function LoginPage() {
  const { login, register } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [submitting, setSubmitting] = useState(false);

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [role, setRole] = useState<Role>('STUDENT');
  const [department, setDepartment] = useState('CSE');
  const [phone, setPhone] = useState('');
  const [formError, setFormError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    setSubmitting(true);
    try {
      if (mode === 'login') {
        await login(email, password);
        toast.success('Signed in to University Placement Management System');
      } else {
        await register({ fullName, email, password, role, department, phone });
        toast.success('Account created successfully!');
      }
      navigate('/dashboard');
    } catch (err) {
      const msg = extractError(err, 'Authentication failed');
      setFormError(msg);
      toast.error(msg);
    } finally {
      setSubmitting(false);
    }
  };

  const quickFill = (accEmail: string, accPass: string) => {
    setMode('login');
    setEmail(accEmail);
    setPassword(accPass);
    setFormError('');
  };

  return (
    <div className="auth-page">
      <div className="auth-hero">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 40 }}>
            <div className="brand-logo" style={{ width: 46, height: 46 }}><GraduationCap size={26} /></div>
            <div>
              <div style={{ fontSize: 18, fontWeight: 800 }}>University Placement Management System</div>
              <div style={{ fontSize: 12.5, color: '#93c5fd' }}>Enterprise Microservices Recruitment Platform</div>
            </div>
          </div>

          <h1>Streamlined Campus Recruitment from Eligibility to Offer.</h1>
          <p>
            A unified platform connecting Students, Placement Officers, Recruiters, and Administrators
            with automated eligibility verification, event-driven notifications, interview scheduling,
            and live placement analytics.
          </p>

          <div className="auth-features">
            <div className="auth-feature">
              <ShieldCheck size={18} color="#60a5fa" style={{ marginBottom: 6 }} />
              <strong>Automated Eligibility</strong>
              <span>Real-time CGPA, backlog, and department rule verification.</span>
            </div>
            <div className="auth-feature">
              <Briefcase size={18} color="#60a5fa" style={{ marginBottom: 6 }} />
              <strong>End-to-End Drives</strong>
              <span>Drive publishing, assessments, interviews, and selections.</span>
            </div>
            <div className="auth-feature">
              <BarChart3 size={18} color="#60a5fa" style={{ marginBottom: 6 }} />
              <strong>Live Analytics</strong>
              <span>Database-backed placement rates, packages, and trends.</span>
            </div>
            <div className="auth-feature">
              <Users size={18} color="#60a5fa" style={{ marginBottom: 6 }} />
              <strong>Role-Based Security</strong>
              <span>JWT + BCrypt RBAC enforced across all 13 Spring Boot services.</span>
            </div>
          </div>
        </div>

        <div style={{ fontSize: 12, color: '#94a3b8', marginTop: 32 }}>
          © 2026 University Placement Management System • Powered by Spring Boot Microservices, Kafka, MySQL & React
        </div>
      </div>

      <div className="auth-form-side">
        <div className="auth-card">
          <div style={{ marginBottom: 20 }}>
            <h2 style={{ fontSize: 22, fontWeight: 800 }}>
              {mode === 'login' ? 'Sign In' : 'Create Account'}
            </h2>
            <p style={{ fontSize: 13, color: '#64748b', marginTop: 4 }}>
              Access the University Placement Management System portal
            </p>
          </div>

          <div className="tabs" style={{ marginBottom: 18 }}>
            <button type="button" className={`tab-btn ${mode === 'login' ? 'active' : ''}`} onClick={() => setMode('login')}>
              Sign In
            </button>
            <button type="button" className={`tab-btn ${mode === 'register' ? 'active' : ''}`} onClick={() => setMode('register')}>
              Register
            </button>
          </div>

          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 13 }}>
            {mode === 'register' && (
              <>
                <div className="form-group">
                  <label className="form-label">Full Name</label>
                  <input className="form-input" required value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="e.g., Rohan Mehta" />
                </div>
                <div className="form-grid">
                  <div className="form-group">
                    <label className="form-label">Role</label>
                    <select className="form-select" value={role} onChange={(e) => setRole(e.target.value as Role)}>
                      <option value="STUDENT">Student</option>
                      <option value="RECRUITER">Recruiter</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Department</label>
                    <select className="form-select" value={department} onChange={(e) => setDepartment(e.target.value)}>
                      <option value="CSE">CSE</option>
                      <option value="IT">IT</option>
                      <option value="ECE">ECE</option>
                      <option value="EEE">EEE</option>
                      <option value="MECH">MECH</option>
                      <option value="CIVIL">CIVIL</option>
                      <option value="AIDS">AIDS</option>
                    </select>
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Phone Number</label>
                  <input className="form-input" value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="+91-9876543210" />
                </div>
              </>
            )}

            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input type="email" className="form-input" required value={email} onChange={(e) => setEmail(e.target.value)} placeholder="name@upms.edu" />
            </div>
            <div className="form-group">
              <label className="form-label">Password</label>
              <input type="password" className="form-input" required minLength={8} value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Minimum 8 characters" />
            </div>

            {formError && <div className="form-error">{formError}</div>}

            <button type="submit" className="btn btn-primary" disabled={submitting} style={{ width: '100%', padding: 11, marginTop: 4 }}>
              {submitting ? 'Please wait...' : mode === 'login' ? 'Sign In to Portal' : 'Create Account'}
            </button>
          </form>

          <div style={{ marginTop: 22, paddingTop: 18, borderTop: '1px solid #e2e8f0' }}>
            <div style={{ fontSize: 11.5, fontWeight: 700, color: '#64748b', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
              Seeded Development Accounts (Click to Autofill)
            </div>
            <div className="demo-grid">
              {DEMO_ACCOUNTS.map((acc) => (
                <button key={acc.email} type="button" className="demo-btn" onClick={() => quickFill(acc.email, acc.pass)}>
                  <strong>{acc.label}</strong>
                  <span>{acc.desc}</span>
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
