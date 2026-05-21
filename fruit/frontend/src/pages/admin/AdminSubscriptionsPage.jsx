import { useEffect, useState } from 'react';
import { subscriptionApi } from '../../api/services';
import toast from 'react-hot-toast';
import { format } from 'date-fns';
import { RefreshCw } from 'lucide-react';

const StatusBadge = ({ status }) => {
  const map = { ACTIVE: 'badge-success', EXPIRED: 'badge-error', CANCELLED: 'badge-warning', PENDING: 'badge-info' };
  return <span className={`badge ${map[status] || 'badge-info'}`}>{status}</span>;
};

export default function AdminSubscriptionsPage() {
  const [subs, setSubs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filter, setFilter] = useState('ALL');

  const fetchSubs = (p = 0) => {
    setLoading(true);
    subscriptionApi.getAllSubscriptions(p, 20)
      .then((res) => {
        const d = res.data.data;
        setSubs(d?.content || []);
        setTotalPages(d?.totalPages || 0);
      })
      .catch((err) => toast.error(err.response?.data?.message || 'Failed to load subscriptions'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchSubs(page); }, [page]);

  const filtered = filter === 'ALL' ? subs : subs.filter((s) => s.status === filter);

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Subscriptions</h1>
          <p className="page-subtitle">Manage all customer subscriptions</p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={() => fetchSubs(page)}>
          <RefreshCw size={14} /> Refresh
        </button>
      </div>

      {/* Filter tabs */}
      <div className="filter-tabs mb-lg" style={{ display: 'flex', gap: '8px', borderBottom: '1px solid var(--border)', paddingBottom: '12px' }}>
        {['ALL', 'ACTIVE', 'EXPIRED', 'CANCELLED'].map((f) => (
          <button
            key={f}
            className={`filter-tab ${filter === f ? 'active' : ''}`}
            onClick={() => setFilter(f)}
            style={{
              background: filter === f ? 'var(--primary-glow)' : 'transparent',
              color: filter === f ? 'var(--primary)' : 'var(--text-muted)',
              border: filter === f ? '1px solid var(--primary)' : '1px solid transparent',
              padding: '6px 16px',
              borderRadius: 'var(--radius-full)',
              fontSize: '0.85rem',
              fontWeight: 600,
              cursor: 'pointer',
              transition: 'all var(--transition)'
            }}
          >
            {f}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="loader-overlay"><div className="spinner" /></div>
      ) : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Customer</th>
                  <th>Fruit Box</th>
                  <th>Plan</th>
                  <th>Start</th>
                  <th>End</th>
                  <th>Payment</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((s, i) => (
                  <tr key={s.id}>
                    <td style={{ color: 'var(--text-muted)' }}>{page * 20 + i + 1}</td>
                    <td style={{ fontWeight: 600 }}>{s.customerName || s.customerEmail || '—'}</td>
                    <td>{s.fruitBoxName || `Box #${s.fruitBoxId}`}</td>
                    <td><span className="badge badge-accent">{s.subscriptionType}</span></td>
                    <td>{s.startDate ? format(new Date(s.startDate), 'dd MMM yy') : '—'}</td>
                    <td>{s.endDate ? format(new Date(s.endDate), 'dd MMM yy') : '—'}</td>
                    <td>
                      <span className={`badge ${s.paymentStatus === 'PAID' ? 'badge-success' : 'badge-warning'}`}>
                        {s.paymentStatus || 'PENDING'}
                      </span>
                    </td>
                    <td><StatusBadge status={s.status} /></td>
                  </tr>
                ))}
                {filtered.length === 0 && (
                  <tr>
                    <td colSpan={8} style={{ textAlign: 'center', padding: '32px', color: 'var(--text-muted)' }}>
                      No subscriptions found
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
          {totalPages > 1 && (
            <div className="pagination" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '16px', marginTop: '24px' }}>
              <button className="btn btn-ghost btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>← Prev</button>
              <span className="page-info" style={{ fontSize: '0.875rem', color: 'var(--text-muted)' }}>Page {page + 1} of {totalPages}</span>
              <button className="btn btn-ghost btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>Next →</button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
