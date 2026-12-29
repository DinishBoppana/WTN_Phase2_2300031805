import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Users, Building2, Briefcase, Award, TrendingUp, CheckCircle2, Calendar, FileCheck2, ArrowRight,
} from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, PieChart, Pie, Cell, Legend,
} from 'recharts';
import { api, extractError } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { LoadingSpinner, StatCard, StatusBadge } from '../components/UI';
import type { ApiResponse, InterviewSchedule, PlacementApplication, PlacementDrive, Student } from '../types';

const COLORS = ['#2563eb', '#059669', '#d97706', '#7c3aed', '#0284c7', '#dc2626', '#64748b', '#0d9488'];

export function DashboardPage() {
  const { user, hasRole } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);

  // Admin / Officer / Recruiter analytics
  const [analytics, setAnalytics] = useState<any>(null);

  // Student dashboard data
  const [student, setStudent] = useState<Student | null>(null);
  const [drives, setDrives] = useState<PlacementDrive[]>([]);
  const [apps, setApps] = useState<PlacementApplication[]>([]);
  const [interviews, setInterviews] = useState<InterviewSchedule[]>([]);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        if (hasRole('STUDENT')) {
          const [sRes, dRes, aRes, iRes] = await Promise.all([
            api.get<ApiResponse<Student>>('/students/me'),
            api.get<ApiResponse<PlacementDrive[]>>('/workflows/student/drives'),
            api.get<ApiResponse<PlacementApplication[]>>('/applications/mine'),
            api.get<ApiResponse<InterviewSchedule[]>>('/interviews/mine'),
          ]);
          setStudent(sRes.data.data);
          setDrives(dRes.data.data || []);
          setApps(aRes.data.data || []);
          setInterviews(iRes.data.data || []);
        } else {
          const res = await api.get<ApiResponse<any>>('/analytics/dashboard');
          setAnalytics(res.data.data);
        }
      } catch (err) {
        toast.error(extractError(err, 'Failed to load dashboard data'));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [user?.role]);

  if (loading) return <LoadingSpinner label="Loading live dashboard metrics..." />;

  if (hasRole('STUDENT')) {
    const eligibleCount = drives.filter((d) => d.eligibility?.eligible).length;
    const selectedApp = apps.find((a) => a.status === 'SELECTED');
    return (
      <div>
        <div className="page-header">
          <div>
            <h1>Welcome back, {student?.fullName || user?.fullName}</h1>
            <p>
              {student?.rollNumber || 'Complete your roll number'} • {student?.department} • Batch {student?.graduationYear}
            </p>
          </div>
          <div style={{ display: 'flex', gap: 10 }}>
            <button className="btn btn-secondary" onClick={() => navigate('/profile')}>Update Profile</button>
            <button className="btn btn-primary" onClick={() => navigate('/drives')}>
              Explore Drives <ArrowRight size={15} />
            </button>
          </div>
        </div>

        <div className="grid-4">
          <StatCard label="Current CGPA" value={(student?.cgpa || 0).toFixed(2)} sub={`${student?.activeBacklogs || 0} active backlogs`} icon={<Award size={22} />} color="#2563eb" bg="#eff6ff" />
          <StatCard label="Eligible Drives" value={eligibleCount} sub={`out of ${drives.length} published`} icon={<CheckCircle2 size={22} />} color="#059669" bg="#ecfdf5" />
          <StatCard label="My Applications" value={apps.length} sub={selectedApp ? `Selected: ${selectedApp.companyName}` : 'Active pipeline'} icon={<FileCheck2 size={22} />} color="#4f46e5" bg="#eef2ff" />
          <StatCard label="Interviews" value={interviews.length} sub={`Status: ${student?.placementStatus || 'UNPLACED'}`} icon={<Calendar size={22} />} color="#d97706" bg="#fffbeb" />
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3>Recommended Eligible Drives</h3>
              <button className="btn btn-ghost btn-sm" onClick={() => navigate('/drives')}>View All</button>
            </div>
            <div className="card-body" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {drives.slice(0, 4).map((d) => (
                <div key={d.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: 12, border: '1px solid #e2e8f0', borderRadius: 10 }}>
                  <div>
                    <div style={{ fontWeight: 700 }}>{d.companyName}</div>
                    <div style={{ fontSize: 12.5, color: '#475569' }}>{d.title} • {d.packageLpa} LPA</div>
                  </div>
                  <StatusBadge status={d.alreadyApplied ? 'APPLIED' : d.eligibility?.eligible ? 'ELIGIBLE' : 'INELIGIBLE'} />
                </div>
              ))}
              {drives.length === 0 && <div style={{ color: '#64748b', fontSize: 13 }}>No published placement drives right now.</div>}
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h3>Upcoming Interviews</h3>
              <button className="btn btn-ghost btn-sm" onClick={() => navigate('/assessments')}>Manage Slots</button>
            </div>
            <div className="card-body" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {interviews.slice(0, 4).map((iv) => (
                <div key={iv.id} style={{ padding: 12, border: '1px solid #e2e8f0', borderRadius: 10 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <strong>{iv.companyName} — {iv.roundName}</strong>
                    <StatusBadge status={iv.outcome === 'PENDING' ? iv.status : iv.outcome} />
                  </div>
                  <div style={{ fontSize: 12.5, color: '#64748b', marginTop: 4 }}>
                    {new Date(iv.scheduledAt).toLocaleString()} • {iv.mode} • {iv.locationOrLink || 'TBD'}
                  </div>
                </div>
              ))}
              {interviews.length === 0 && <div style={{ color: '#64748b', fontSize: 13 }}>No interviews scheduled yet.</div>}
            </div>
          </div>
        </div>
      </div>
    );
  }

  const s = analytics?.students || {};
  const c = analytics?.companies || {};
  const d = analytics?.drives || {};
  const a = analytics?.applications || {};

  const deptData = Object.entries(s.departmentBreakdown || {}).map(([dept, v]: [string, any]) => ({
    department: dept,
    Total: v.total || 0,
    Placed: v.placed || 0,
  }));

  const statusData = Object.entries(a.statusDistribution || {})
    .filter(([, count]) => (count as number) > 0)
    .map(([name, value]) => ({ name: name.replace(/_/g, ' '), value }));

  const companyData = Object.entries(a.applicationsByCompany || {}).map(([company, appsCount]) => ({
    company,
    Applications: appsCount,
    Selected: (a.selectionsByCompany || {})[company] || 0,
  }));

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Placement Analytics Dashboard</h1>
          <p>Real-time metrics aggregated live across Student, Company, Placement, and Application microservices</p>
        </div>
        <div style={{ display: 'flex', gap: 10 }}>
          <button className="btn btn-secondary" onClick={() => navigate('/companies')}>Companies</button>
          <button className="btn btn-primary" onClick={() => navigate('/drives')}>Manage Drives</button>
        </div>
      </div>

      <div className="grid-4">
        <StatCard label="Registered Students" value={s.totalStudents ?? 0} sub={`${s.placedStudents ?? 0} placed • ${s.unplacedStudents ?? 0} unplaced`} icon={<Users size={22} />} color="#2563eb" bg="#eff6ff" />
        <StatCard label="Placement Rate" value={`${s.placementRate ?? 0}%`} sub={`Avg CGPA: ${s.averageCgpa ?? 0}`} icon={<TrendingUp size={22} />} color="#059669" bg="#ecfdf5" />
        <StatCard label="Partner Companies" value={c.totalCompanies ?? 0} sub={`${c.approvedCompanies ?? 0} approved • ${c.pendingCompanies ?? 0} pending`} icon={<Building2 size={22} />} color="#4f46e5" bg="#eef2ff" />
        <StatCard label="Highest Package" value={`${d.highestOfferedPackageLpa ?? 0} LPA`} sub={`Avg: ${d.averageOfferedPackageLpa ?? 0} LPA • ${d.totalDrives ?? 0} drives`} icon={<Briefcase size={22} />} color="#d97706" bg="#fffbeb" />
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-header"><h3>Department-Wise Placement Statistics</h3></div>
          <div className="card-body" style={{ height: 300 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={deptData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="department" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Legend />
                <Bar dataKey="Total" fill="#93c5fd" radius={[6, 6, 0, 0]} />
                <Bar dataKey="Placed" fill="#059669" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header"><h3>Application Status Distribution</h3></div>
          <div className="card-body" style={{ height: 300 }}>
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={statusData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={92} innerRadius={48} paddingAngle={3}>
                  {statusData.map((entry, idx) => (
                    <Cell key={entry.name} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3>Company-Wise Recruitment Pipeline</h3>
          <span className="badge badge-primary">{a.totalApplications ?? 0} Total Applications</span>
        </div>
        <div className="card-body" style={{ height: 280 }}>
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={companyData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="company" />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Legend />
              <Bar dataKey="Applications" fill="#2563eb" radius={[6, 6, 0, 0]} />
              <Bar dataKey="Selected" fill="#059669" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}
