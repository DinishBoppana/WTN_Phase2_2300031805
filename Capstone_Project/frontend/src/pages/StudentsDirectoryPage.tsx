import { useEffect, useState } from 'react';
import { Search, Download } from 'lucide-react';
import { api, extractError } from '../lib/api';
import { useToast } from '../context/ToastContext';
import { EmptyState, LoadingSpinner, Pagination, StatusBadge } from '../components/UI';
import type { ApiResponse, PageResponse, Student } from '../types';

export function StudentsDirectoryPage() {
  const toast = useToast();
  const [data, setData] = useState<PageResponse<Student> | null>(null);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [department, setDepartment] = useState('');
  const [status, setStatus] = useState('');
  const [minCgpa, setMinCgpa] = useState('');
  const [page, setPage] = useState(0);

  const load = async () => {
    setLoading(true);
    try {
      const params: Record<string, string | number> = { page, size: 12 };
      if (search) params.search = search;
      if (department) params.department = department;
      if (status) params.status = status;
      if (minCgpa) params.minCgpa = minCgpa;
      const res = await api.get<ApiResponse<PageResponse<Student>>>('/students', { params });
      setData(res.data.data);
    } catch (err) {
      toast.error(extractError(err, 'Failed to load students'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [page, department, status]);

  const downloadResume = async (s: Student) => {
    try {
      const res = await api.get(`/students/${s.id}/resume`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = s.resumeFileName || 'resume.pdf';
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      toast.error(extractError(err, 'Resume not available'));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Students Directory</h1>
          <p>Search, filter, and review candidate academic records, skills, and placement statuses</p>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <div className="toolbar" style={{ width: '100%' }}>
            <div className="search-box">
              <Search size={16} />
              <input className="form-input" placeholder="Search by name, email, or roll no..." value={search}
                onChange={(e) => setSearch(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && (setPage(0), load())} />
            </div>
            <select className="form-select" style={{ width: 150 }} value={department} onChange={(e) => { setDepartment(e.target.value); setPage(0); }}>
              <option value="">All Depts</option>
              {['CSE', 'IT', 'ECE', 'EEE', 'MECH', 'CIVIL', 'AIDS'].map((d) => <option key={d} value={d}>{d}</option>)}
            </select>
            <select className="form-select" style={{ width: 150 }} value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
              <option value="">All Status</option>
              <option value="PLACED">Placed</option>
              <option value="UNPLACED">Unplaced</option>
            </select>
            <input type="number" step="0.1" className="form-input" style={{ width: 120 }} placeholder="Min CGPA" value={minCgpa} onChange={(e) => setMinCgpa(e.target.value)} />
            <button className="btn btn-primary btn-sm" onClick={() => { setPage(0); load(); }}>Filter</button>
          </div>
        </div>

        {loading ? <LoadingSpinner /> : !data?.items.length ? (
          <EmptyState title="No students match your filters" description="Try clearing the search or department filters." />
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Student</th><th>Roll No</th><th>Dept</th><th>CGPA</th><th>Backlogs</th><th>Skills</th><th>Status</th><th>Resume</th></tr>
                </thead>
                <tbody>
                  {data.items.map((s) => (
                    <tr key={s.id}>
                      <td>
                        <div style={{ fontWeight: 700 }}>{s.fullName}</div>
                        <div style={{ fontSize: 12, color: '#64748b' }}>{s.email}</div>
                      </td>
                      <td>{s.rollNumber || '-'}</td>
                      <td><span className="badge badge-neutral">{s.department}</span></td>
                      <td><strong>{s.cgpa.toFixed(2)}</strong></td>
                      <td>{s.activeBacklogs}</td>
                      <td style={{ maxWidth: 220, fontSize: 12, color: '#475569' }}>{s.skills || '-'}</td>
                      <td>
                        <StatusBadge status={s.placementStatus} />
                        {s.placedCompany && <div style={{ fontSize: 11, color: '#059669', marginTop: 2 }}>{s.placedCompany} ({s.placedPackageLpa} LPA)</div>}
                      </td>
                      <td>
                        {s.resumeFileName ? (
                          <button className="btn btn-secondary btn-sm" onClick={() => downloadResume(s)}>
                            <Download size={13} /> PDF
                          </button>
                        ) : <span style={{ fontSize: 12, color: '#94a3b8' }}>None</span>}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
          </>
        )}
      </div>
    </div>
  );
}
