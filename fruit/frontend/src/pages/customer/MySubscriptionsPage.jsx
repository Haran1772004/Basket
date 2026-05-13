import { useEffect, useState } from 'react';
import { subscriptionApi } from '../../api/services';
import { format } from 'date-fns';
import { RefreshCw, XCircle } from 'lucide-react';
import toast from 'react-hot-toast';

const StatusBadge = ({ status }) => {
  const map = { ACTIVE: 'badge-success', EXPIRED: 'badge-error', CANCELLED: 'badge-warning', PENDING: 'badge-info' };
  return <span className={`badge ${map[status] || 'badge-info'}`}>{status}</span>;
};

export default function MySubscriptionsPage() {
  const [subscriptions, setSubscriptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const fetchSubs = (p = 0) => {
    setLoading(true);
    subscriptionApi.getMySubscriptions(p, 10)
      .then((res) => {
        const d = res.data.data;
        setSubscriptions(d?.content || []);
        setTotalPages(d?.totalPages || 0);
      })
      .catch(() => toast.error('Failed to load subscriptions'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchSubs(page); }, [page]);

  const handleCancel = async (id) => {
    if (!window.confirm('Are you sure you want to cancel this subscription?')) return;
    try {
      await subscriptionApi.cancel(id);
      toast.success('Subscription cancelled');
      fetchSubs(page);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to cancel');
    }
  };

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">My Subscriptions</h1>
          <p className="page-subtitle">Manage all your active and past subscriptions</p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={() => fetchSubs(page)}>
          <RefreshCw size={15} /> Refresh
        </button>
      </div>

      {loading ? (
        <div className="loader-overlay"><div className="spinner" /></div>
      ) : subscriptions.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">📦</div>
          <h4>No subscriptions found</h4>
          <p className="text-muted">Go to the catalog to subscribe to a fruit box!</p>
        </div>
      ) : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Fruit Box</th>
                  <th>Plan</th>
                  <th>Start Date</th>
                  <th>End Date</th>
                  <th>Payment</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {subscriptions.map((s, i) => (
                  <tr key={s.id}>
                    <td style={{ color: 'var(--text-muted)' }}>{page * 10 + i + 1}</td>
                    <td style={{ fontWeight: 600 }}>{s.fruitBoxName || `Box #${s.fruitBoxId}`}</td>
                    <td><span className="badge badge-accent">{s.subscriptionType}</span></td>
                    <td>{s.startDate ? format(new Date(s.startDate), 'dd MMM yyyy') : '—'}</td>
                    <td>{s.endDate ? format(new Date(s.endDate), 'dd MMM yyyy') : '—'}</td>
                    <td>
                      <span className={`badge ${s.paymentStatus === 'PAID' ? 'badge-success' : 'badge-warning'}`}>
                        {s.paymentStatus || 'PENDING'}
                      </span>
                    </td>
                    <td><StatusBadge status={s.status} /></td>
                    <td>
                      {s.status === 'ACTIVE' && (
                        <button
                          id={`btn-cancel-sub-${s.id}`}
                          className="btn btn-danger btn-sm"
                          onClick={() => handleCancel(s.id)}
                        >
                          <XCircle size={13} /> Cancel
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {totalPages > 1 && (
            <div className="pagination">
              <button className="btn btn-ghost btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>
                ← Prev
              </button>
              <span className="page-info">Page {page + 1} of {totalPages}</span>
              <button className="btn btn-ghost btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>
                Next →
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
