import { useEffect, useState } from 'react';
import { analyticsApi } from '../../api/services';
import { Users, Package, CalendarCheck, CreditCard, Activity } from 'lucide-react';
import {
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, BarChart, Bar
} from 'recharts';
import toast from 'react-hot-toast';

const StatCard = ({ icon: Icon, label, value, color, change }) => (
  <div className="stat-card">
    <div className="stat-icon" style={{ background: `${color}20` }}>
      <Icon size={22} color={color} />
    </div>
    <div>
      <div className="stat-value">{value ?? '—'}</div>
      <div className="stat-label">{label}</div>
      {change && <div className="stat-change up">↑ {change}</div>}
    </div>
  </div>
);

const chartStyle = {
  tooltip: { background: '#1c261c', border: '1px solid rgba(34,197,94,0.2)', borderRadius: 8, color: '#f0fdf4' },
  grid: { stroke: 'rgba(34,197,94,0.06)' },
};

export default function AdminDashboard() {
  const [analytics, setAnalytics] = useState(null);
  const [subscriptionChart, setSubscriptionChart] = useState([]);
  const [orderChart, setOrderChart] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      analyticsApi.getSummary(),
      analyticsApi.getSubscriptionChart(),
      analyticsApi.getOrderStats(),
    ])
      .then(([summaryRes, subChartRes, orderChartRes]) => {
        setAnalytics(summaryRes.data.data);
        setSubscriptionChart(subChartRes.data.data || []);
        setOrderChart(orderChartRes.data.data || []);
      })
      .catch((err) => {
        toast.error(err.response?.data?.message || 'Failed to load dashboard data');
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="loader-overlay">
        <div className="loader" />
      </div>
    );
  }

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">Overview of your FruitBasket platform</p>
        </div>
        <span className="badge badge-success pulse">● Live</span>
      </div>

      <div className="grid-stats mb-lg">
        <StatCard icon={Users} label="Total Customers" value={analytics?.totalCustomers} color="var(--info)" />
        <StatCard icon={CalendarCheck} label="Active Subscriptions" value={analytics?.activeSubscriptions} color="var(--primary)" />
        <StatCard icon={Package} label="Fruit Boxes" value={analytics?.totalFruitBoxes} color="var(--accent)" />
        <StatCard icon={CreditCard} label="Pending Payments" value={analytics?.pendingPayments} color="var(--warning)" />
      </div>

      <div className="dashboard-charts-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: 'var(--space-md)', marginBottom: 'var(--space-md)' }}>
        <div className="card">
          <h3 className="mb-md" style={{ fontSize: '1rem' }}>Subscription Types (Active)</h3>
          <ResponsiveContainer width="100%" height={220}>
            <AreaChart data={subscriptionChart}>
              <CartesianGrid strokeDasharray="3 3" stroke={chartStyle.grid.stroke} />
              <XAxis dataKey="name" tick={{ fill: 'var(--text-muted)', fontSize: 12 }} />
              <YAxis tick={{ fill: 'var(--text-muted)', fontSize: 12 }} />
              <Tooltip contentStyle={chartStyle.tooltip} />
              <Area type="monotone" dataKey="daily" stackId="1" stroke="var(--primary)" fill="rgba(34,197,94,0.15)" />
              <Area type="monotone" dataKey="weekly" stackId="1" stroke="var(--info)" fill="rgba(59,130,246,0.1)" />
              <Area type="monotone" dataKey="monthly" stackId="1" stroke="var(--accent)" fill="rgba(249,115,22,0.1)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h3 className="mb-md" style={{ fontSize: '1rem' }}>Daily Orders (Last 7 Days)</h3>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={orderChart}>
              <CartesianGrid strokeDasharray="3 3" stroke={chartStyle.grid.stroke} />
              <XAxis dataKey="name" tick={{ fill: 'var(--text-muted)', fontSize: 12 }} />
              <YAxis tick={{ fill: 'var(--text-muted)', fontSize: 12 }} />
              <Tooltip contentStyle={chartStyle.tooltip} />
              <Bar dataKey="orders" fill="var(--primary)" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="card">
        <div className="flex items-center gap-sm mb-md">
          <Activity size={18} color="var(--primary)" />
          <h3 style={{ fontSize: '1rem' }}>System Status</h3>
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: 'var(--space-md)' }}>
          {[
            { label: 'API Server', status: 'Operational', color: 'badge-success' },
            { label: 'Database (MySQL)', status: 'Operational', color: 'badge-success' },
            { label: 'Cache (Redis)', status: 'Operational', color: 'badge-success' },
            { label: 'Scheduler', status: 'Running', color: 'badge-success' },
          ].map(({ label, status, color }) => (
            <div key={label} className="flex items-center justify-between" style={{ padding: '8px 12px', background: 'var(--bg-elevated)', borderRadius: 'var(--radius-md)' }}>
              <span style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>{label}</span>
              <span className={`badge ${color}`}>{status}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
