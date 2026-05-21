import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { subscriptionApi } from '../../api/services';
import toast from 'react-hot-toast';
import { Package, CalendarCheck, Clock, TrendingUp, ArrowRight, Leaf } from 'lucide-react';
import { format } from 'date-fns';

const StatusBadge = ({ status }) => {
  const map = {
    ACTIVE: 'badge-success',
    EXPIRED: 'badge-error',
    CANCELLED: 'badge-warning',
    PENDING: 'badge-info',
  };
  return <span className={`badge ${map[status] || 'badge-info'}`}>{status}</span>;
};

export default function CustomerDashboard() {
  const { user } = useAuth();
  const [subscriptions, setSubscriptions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    subscriptionApi.getMySubscriptions(0, 5)
      .then((res) => setSubscriptions(res.data.data?.content || []))
      .catch((err) => toast.error(err.response?.data?.message || 'Failed to load subscriptions'))
      .finally(() => setLoading(false));
  }, []);

  const active = subscriptions.filter((s) => s.status === 'ACTIVE');
  const greeting = () => {
    const h = new Date().getHours();
    if (h < 12) return 'Good morning';
    if (h < 17) return 'Good afternoon';
    return 'Good evening';
  };

  return (
    <div className="animate-fade-in">
      {/* Hero greeting */}
      <div className="dashboard-hero">
        <div>
          <h1 className="page-title">
            {greeting()}, {user?.name?.split(' ')[0] || 'there'} 👋
          </h1>
          <p className="page-subtitle">Here's your subscription overview for today.</p>
        </div>
        <Link to="/catalog" className="btn btn-primary">
          <Package size={16} /> Browse Catalog
        </Link>
      </div>

      {/* Stat cards */}
      <div className="grid-stats mb-lg">
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'rgba(34,197,94,0.12)' }}>
            <CalendarCheck size={22} color="var(--primary)" />
          </div>
          <div>
            <div className="stat-value">{subscriptions.length}</div>
            <div className="stat-label">Total Subscriptions</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'rgba(59,130,246,0.12)' }}>
            <TrendingUp size={22} color="var(--info)" />
          </div>
          <div>
            <div className="stat-value">{active.length}</div>
            <div className="stat-label">Active Now</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'rgba(249,115,22,0.12)' }}>
            <Clock size={22} color="var(--accent)" />
          </div>
          <div>
            <div className="stat-value">
              {active[0]
                ? format(new Date(active[0].endDate), 'dd MMM')
                : '—'}
            </div>
            <div className="stat-label">Next Expiry</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'rgba(168,85,247,0.12)' }}>
            <Leaf size={22} color="#a855f7" />
          </div>
          <div>
            <div className="stat-value">
              {active.length > 0 ? active[0].subscriptionType : 'None'}
            </div>
            <div className="stat-label">Current Plan</div>
          </div>
        </div>
      </div>

      {/* Recent subscriptions */}
      <div className="card">
        <div className="flex items-center justify-between mb-md">
          <h3>Recent Subscriptions</h3>
          <Link to="/my-subscriptions" className="btn btn-ghost btn-sm">
            View all <ArrowRight size={14} />
          </Link>
        </div>

        {loading ? (
          <div className="loader-overlay"><div className="spinner" /></div>
        ) : subscriptions.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">🍎</div>
            <h4>No subscriptions yet</h4>
            <p className="text-muted">Browse our catalog and subscribe to your favourite fruit box!</p>
            <Link to="/catalog" className="btn btn-primary btn-sm">Explore Catalog</Link>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Fruit Box</th>
                  <th>Plan</th>
                  <th>Start</th>
                  <th>End</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {subscriptions.map((s) => (
                  <tr key={s.id}>
                    <td style={{ fontWeight: 600 }}>{s.fruitBoxName || `Box #${s.fruitBoxId}`}</td>
                    <td>
                      <span className="badge badge-accent">{s.subscriptionType}</span>
                    </td>
                    <td>{s.startDate ? format(new Date(s.startDate), 'dd MMM yyyy') : '—'}</td>
                    <td>{s.endDate ? format(new Date(s.endDate), 'dd MMM yyyy') : '—'}</td>
                    <td><StatusBadge status={s.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
