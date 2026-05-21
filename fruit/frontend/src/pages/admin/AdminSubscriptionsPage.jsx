import { useEffect, useState } from 'react';
import { subscriptionApi, userApi } from '../../api/services';
import toast from 'react-hot-toast';
import { format } from 'date-fns';
import { RefreshCw, X } from 'lucide-react';

const StatusBadge = ({ status }) => {
  const map = { ACTIVE: 'badge-success', EXPIRED: 'badge-error', CANCELLED: 'badge-warning', PENDING: 'badge-info' };
  return <span className={`badge ${map[status] || 'badge-info'}`}>{status}</span>;
};

const CustomerDetailsModal = ({ customer, onClose }) => {
  if (!customer) return null;

  return (
    <div className="modal-overlay" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', position: 'fixed', top: 0, left: 0, width: '100%', height: '100%', backgroundColor: 'rgba(0, 0, 0, 0.7)', zIndex: 1000 }} onClick={onClose}>
      <div className="modal-content" style={{ backgroundColor: 'var(--bg-secondary)', borderRadius: 'var(--radius-lg)', padding: '32px', maxWidth: '500px', width: '90%', maxHeight: '80vh', overflowY: 'auto', position: 'relative' }} onClick={(e) => e.stopPropagation()}>
        <button
          onClick={onClose}
          style={{
            position: 'absolute',
            top: '16px',
            right: '16px',
            background: 'none',
            border: 'none',
            cursor: 'pointer',
            color: 'var(--text-muted)',
            fontSize: '24px'
          }}
        >
          <X size={24} />
        </button>

        <h2 style={{ fontSize: '1.5rem', fontWeight: 700, marginBottom: '24px', color: 'var(--text-primary)' }}>
          Customer Details
        </h2>

        <div style={{ display: 'grid', gap: '16px' }}>
          {/* Name */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Name:</span>
            <span style={{ color: 'var(--text-primary)' }}>
              {customer.firstName && customer.lastName
                ? `${customer.firstName} ${customer.lastName}`
                : customer.firstName || customer.lastName || customer.username || '—'}
            </span>
          </div>

          {/* Email */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Email:</span>
            <span style={{ color: 'var(--text-primary)', wordBreak: 'break-all' }}>{customer.email}</span>
          </div>

          {/* Phone */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Phone:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.phone || '—'}</span>
          </div>

          {/* Username */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Username:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.username}</span>
          </div>

          {/* Delivery Address */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Address:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.deliveryAddress || '—'}</span>
          </div>

          {/* City */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>City:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.city || '—'}</span>
          </div>

          {/* Postal Code */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Postal Code:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.postalCode || '—'}</span>
          </div>

          {/* Preferred Delivery Time */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Delivery Time:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.preferredDeliveryTime || '—'}</span>
          </div>

          {/* Status */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Status:</span>
            <span>
              <span className={`badge ${customer.status === 'ACTIVE' ? 'badge-success' : customer.status === 'SUSPENDED' ? 'badge-error' : 'badge-warning'}`}>
                {customer.status}
              </span>
            </span>
          </div>

          {/* Join Date */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Join Date:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.joinDate}</span>
          </div>

          {/* Last Login */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Last Login:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.lastLogin}</span>
          </div>

          {/* Updated At */}
          <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '8px' }}>
            <span style={{ fontWeight: 600, color: 'var(--text-muted)', minWidth: '140px' }}>Updated:</span>
            <span style={{ color: 'var(--text-primary)' }}>{customer.updatedAt}</span>
          </div>
        </div>

        <button
          onClick={onClose}
          className="btn btn-primary"
          style={{ marginTop: '24px', width: '100%' }}
        >
          Close
        </button>
      </div>
    </div>
  );
};

export default function AdminSubscriptionsPage() {
  const [subs, setSubs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filter, setFilter] = useState('ALL');
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [customerLoading, setCustomerLoading] = useState(false);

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

  const handleCustomerClick = (customerId) => {
    setCustomerLoading(true);
    userApi.getUserById(customerId)
      .then((res) => {
        setSelectedCustomer(res.data.data);
      })
      .catch((err) => {
        toast.error(err.response?.data?.message || 'Failed to load customer details');
      })
      .finally(() => setCustomerLoading(false));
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
                    <td
                      style={{
                        fontWeight: 600,
                        cursor: 'pointer',
                        color: 'var(--primary)',
                        textDecoration: 'underline',
                        transition: 'opacity var(--transition)'
                      }}
                      onClick={() => handleCustomerClick(s.customerId)}
                      onMouseEnter={(e) => e.target.style.opacity = '0.8'}
                      onMouseLeave={(e) => e.target.style.opacity = '1'}
                    >
                      {s.customerName || s.customerEmail || '—'}
                    </td>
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

      {customerLoading && (
        <div className="loader-overlay" style={{ zIndex: 999 }}>
          <div className="spinner" />
        </div>
      )}

      <CustomerDetailsModal
        customer={selectedCustomer}
        onClose={() => setSelectedCustomer(null)}
      />
    </div>
  );
}
