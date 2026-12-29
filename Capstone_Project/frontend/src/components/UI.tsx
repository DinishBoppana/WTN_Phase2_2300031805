import React from 'react';
import { X, Inbox } from 'lucide-react';

export function StatusBadge({ status }: { status?: string }) {
  const s = (status || 'UNKNOWN').toUpperCase();
  let cls = 'badge-neutral';
  if (['APPROVED', 'SELECTED', 'PLACED', 'PUBLISHED', 'PASSED', 'CONFIRMED', 'DELIVERED', 'ACTIVE', 'ELIGIBLE', 'SANDBOX_PAID', 'WAIVED'].includes(s)) {
    cls = 'badge-success';
  } else if (['PENDING', 'DRAFT', 'UNDER_REVIEW', 'APPLIED', 'SCHEDULED', 'RESCHEDULED', 'APTITUDE_TEST', 'TECHNICAL_TEST'].includes(s)) {
    cls = 'badge-warning';
  } else if (['REJECTED', 'FAILED', 'CANCELLED', 'WITHDRAWN', 'SUSPENDED', 'INELIGIBLE', 'ABSENT', 'BLOCKED'].includes(s)) {
    cls = 'badge-danger';
  } else if (['INTERVIEW_SCHEDULED', 'COMPLETED', 'ONGOING', 'NEXT_ROUND'].includes(s)) {
    cls = 'badge-info';
  }
  return <span className={`badge ${cls}`}>{s.replace(/_/g, ' ')}</span>;
}

export function StatCard({
  label, value, sub, icon, color = '#2563eb', bg = '#eff6ff',
}: {
  label: string; value: string | number; sub?: string; icon: React.ReactNode; color?: string; bg?: string;
}) {
  return (
    <div className="stat-card">
      <div>
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
        {sub && <div className="stat-sub">{sub}</div>}
      </div>
      <div className="stat-icon" style={{ background: bg, color }}>{icon}</div>
    </div>
  );
}

export function Modal({
  title, onClose, children, footer, large = false,
}: {
  title: string; onClose: () => void; children: React.ReactNode; footer?: React.ReactNode; large?: boolean;
}) {
  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className={`modal ${large ? 'modal-lg' : ''}`} onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3>{title}</h3>
          <button className="btn btn-ghost btn-sm" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>
        <div className="modal-body">{children}</div>
        {footer && <div className="modal-footer">{footer}</div>}
      </div>
    </div>
  );
}

export function LoadingSpinner({ label = 'Loading data...' }: { label?: string }) {
  return (
    <div style={{ padding: '48px 16px', textAlign: 'center', color: '#64748b' }}>
      <div className="spinner" />
      <div style={{ marginTop: 12, fontSize: 13 }}>{label}</div>
    </div>
  );
}

export function EmptyState({ title, description, action }: { title: string; description: string; action?: React.ReactNode }) {
  return (
    <div className="empty-state">
      <Inbox size={38} style={{ opacity: 0.45, margin: '0 auto' }} />
      <h4>{title}</h4>
      <p style={{ fontSize: 13, marginBottom: action ? 14 : 0 }}>{description}</p>
      {action}
    </div>
  );
}

export function Pagination({
  page, totalPages, totalElements, onPageChange,
}: {
  page: number; totalPages: number; totalElements: number; onPageChange: (p: number) => void;
}) {
  if (totalElements === 0) return null;
  return (
    <div className="pagination">
      <span>Showing page {page + 1} of {Math.max(1, totalPages)} ({totalElements} records)</span>
      <div style={{ display: 'flex', gap: 8 }}>
        <button className="btn btn-secondary btn-sm" disabled={page <= 0} onClick={() => onPageChange(page - 1)}>
          Previous
        </button>
        <button className="btn btn-secondary btn-sm" disabled={page + 1 >= totalPages} onClick={() => onPageChange(page + 1)}>
          Next
        </button>
      </div>
    </div>
  );
}
