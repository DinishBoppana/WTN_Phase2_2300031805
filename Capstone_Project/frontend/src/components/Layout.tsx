import React, { useEffect, useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard, User, Users, Building2, Briefcase, FileCheck2,
  ClipboardCheck, Bell, ShieldCheck, LogOut, GraduationCap, Menu, X, ChevronDown,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { api } from '../lib/api';
import type { ApiResponse } from '../types';

export function Layout({ children }: { children: React.ReactNode }) {
  const { user, logout, hasRole } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    api.get<ApiResponse<{ unreadCount: number }>>('/notifications/unread-count')
      .then((res) => setUnread(res.data.data.unreadCount || 0))
      .catch(() => {});
    const timer = setInterval(() => {
      api.get<ApiResponse<{ unreadCount: number }>>('/notifications/unread-count')
        .then((res) => setUnread(res.data.data.unreadCount || 0))
        .catch(() => {});
    }, 30000);
    return () => clearInterval(timer);
  }, []);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const initials = (user?.fullName || 'U')
    .split(' ')
    .slice(0, 2)
    .map((p) => p[0])
    .join('')
    .toUpperCase();

  return (
    <div className="app-shell">
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-logo"><GraduationCap size={22} /></div>
          <div style={{ minWidth: 0 }}>
            <div className="brand-title">University Placement Management System</div>
            <div className="brand-sub">Enterprise Campus Portal</div>
          </div>
          <button
            className="btn btn-ghost btn-sm mobile-menu-btn"
            style={{ color: '#cbd5e1', marginLeft: 'auto' }}
            onClick={() => setSidebarOpen(false)}
          >
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav" onClick={() => setSidebarOpen(false)}>
          <div className="nav-section">Workspace</div>
          <NavLink to="/dashboard" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <LayoutDashboard size={18} /> Dashboard & Analytics
          </NavLink>

          {hasRole('STUDENT') && (
            <NavLink to="/profile" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <User size={18} /> Profile & Academics
            </NavLink>
          )}

          {hasRole('ADMIN', 'PLACEMENT_OFFICER', 'RECRUITER') && (
            <NavLink to="/students" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Users size={18} /> Students Directory
            </NavLink>
          )}

          <div className="nav-section">Recruitment</div>
          <NavLink to="/companies" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <Building2 size={18} /> Companies
          </NavLink>
          <NavLink to="/drives" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <Briefcase size={18} /> Placement Drives
          </NavLink>
          <NavLink to="/applications" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <FileCheck2 size={18} /> Applications
          </NavLink>
          <NavLink to="/assessments" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <ClipboardCheck size={18} /> Tests & Interviews
          </NavLink>

          <div className="nav-section">System</div>
          <NavLink to="/notifications" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <Bell size={18} /> Notifications
            {unread > 0 && <span className="nav-badge">{unread}</span>}
          </NavLink>

          {hasRole('ADMIN', 'PLACEMENT_OFFICER') && (
            <NavLink to="/admin" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <ShieldCheck size={18} /> Administration
            </NavLink>
          )}
        </nav>

        <div className="sidebar-footer">
          <div className="avatar">{initials}</div>
          <div className="sidebar-user">
            <div className="sidebar-user-name">{user?.fullName}</div>
            <div className="sidebar-user-role">{user?.role.replace(/_/g, ' ')}</div>
          </div>
          <button
            className="btn btn-ghost btn-sm"
            style={{ color: '#94a3b8', padding: 6 }}
            onClick={handleLogout}
            title="Sign out"
          >
            <LogOut size={16} />
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button className="icon-btn mobile-menu-btn" onClick={() => setSidebarOpen(true)}>
              <Menu size={18} />
            </button>
            <div>
              <div className="topbar-title">University Placement Management System</div>
              <div className="topbar-subtitle">Academic Cycle 2026–2027 • {user?.role.replace(/_/g, ' ')} Portal</div>
            </div>
          </div>

          <div className="topbar-right">
            <button className="icon-btn" onClick={() => navigate('/notifications')} title="Notifications">
              <Bell size={18} />
              {unread > 0 && <span className="dot-badge">{unread > 9 ? '9+' : unread}</span>}
            </button>

            <button
              className="btn btn-secondary btn-sm"
              style={{ gap: 8 }}
              onClick={() => setProfileOpen((v) => !v)}
            >
              <span style={{ fontWeight: 700 }}>{initials}</span>
              <span style={{ maxWidth: 140, overflow: 'hidden', textOverflow: 'ellipsis' }}>{user?.fullName}</span>
              <ChevronDown size={14} />
            </button>

            {profileOpen && (
              <div className="profile-dropdown" onMouseLeave={() => setProfileOpen(false)}>
                <div style={{ padding: '8px 10px', borderBottom: '1px solid #e2e8f0', marginBottom: 4 }}>
                  <div style={{ fontWeight: 700, fontSize: 13 }}>{user?.fullName}</div>
                  <div style={{ fontSize: 11.5, color: '#64748b' }}>{user?.email}</div>
                </div>
                {hasRole('STUDENT') && (
                  <button className="dropdown-item" onClick={() => { setProfileOpen(false); navigate('/profile'); }}>
                    <User size={15} /> My Profile & Resume
                  </button>
                )}
                <button className="dropdown-item" onClick={() => { setProfileOpen(false); navigate('/notifications'); }}>
                  <Bell size={15} /> Notification Center
                </button>
                <button className="dropdown-item" style={{ color: '#dc2626' }} onClick={handleLogout}>
                  <LogOut size={15} /> Sign Out
                </button>
              </div>
            )}
          </div>
        </header>

        <main className="page-content">{children}</main>
      </div>
    </div>
  );
}
