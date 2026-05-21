import { useEffect, useState } from 'react';
import { paymentApi, subscriptionApi } from '../../api/services';
import { CreditCard, RefreshCw, CheckCircle } from 'lucide-react';
import toast from 'react-hot-toast';

const PAYMENT_MODES = ['CASH', 'UPI', 'BANK_TRANSFER', 'CHEQUE'];

export default function AdminPaymentsPage() {
  const [subs, setSubs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);

  const fetchData = () => {
    setLoading(true);
    subscriptionApi.getAllSubscriptions(0, 50)
      .then((res) => setSubs(res.data.data?.content || []))
      .catch((err) => toast.error(err.response?.data?.message || 'Failed to load subscriptions'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchData(); }, []);

  const handleMarkPaid = async (sub) => {
    setUpdatingId(sub.id);
    try {
      await paymentApi.updateStatus(sub.id, {
        paymentStatus: 'PAID',
        paymentMethod: 'CASH',
        amount: sub.price ?? sub.pricePerDelivery,
        notes: 'Marked paid by admin',
      });
      toast.success(`Payment marked as PAID for ${sub.customerName || sub.id}`);
      fetchData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update payment');
    } finally {
      setUpdatingId(null);
    }
  };

  const pending = subs.filter((s) => s.paymentStatus !== 'PAID');
  const paid = subs.filter((s) => s.paymentStatus === 'PAID');

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Payment Management</h1>
          <p className="page-subtitle">Update payment status for offline collections</p>
        </div>
        <div className="flex gap-sm">
          <span className="badge badge-warning">{pending.length} Pending</span>
          <span className="badge badge-success">{paid.length} Paid</span>
          <button className="btn btn-outline btn-sm" onClick={fetchData}><RefreshCw size={14} /></button>
        </div>
      </div>

      {loading ? (
        <div className="loader-overlay"><div className="spinner" /></div>
      ) : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>Customer</th>
                <th>Fruit Box</th>
                <th>Plan</th>
                <th>Amount</th>
                <th>Payment Status</th>
                <th>Sub Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {subs.map((s) => (
                <tr key={s.id}>
                  <td style={{ fontWeight: 600 }}>{s.customerName || s.customerEmail || '—'}</td>
                  <td>{s.fruitBoxName || `Box #${s.fruitBoxId}`}</td>
                  <td><span className="badge badge-accent">{s.subscriptionType}</span></td>
                  <td style={{ color: 'var(--primary)', fontWeight: 700 }}>₹{s.price || '—'}</td>
                  <td>
                    <span className={`badge ${s.paymentStatus === 'PAID' ? 'badge-success' : 'badge-warning'}`}>
                      {s.paymentStatus || 'PENDING'}
                    </span>
                  </td>
                  <td>
                    <span className={`badge ${s.status === 'ACTIVE' ? 'badge-success' : 'badge-error'}`}>
                      {s.status}
                    </span>
                  </td>
                  <td>
                    {s.paymentStatus !== 'PAID' ? (
                      <button
                        id={`btn-mark-paid-${s.id}`}
                        className="btn btn-primary btn-sm"
                        onClick={() => handleMarkPaid(s)}
                        disabled={updatingId === s.id}
                      >
                        {updatingId === s.id
                          ? <span className="spinner" style={{ width: 14, height: 14 }} />
                          : <CheckCircle size={13} />}
                        Mark Paid
                      </button>
                    ) : (
                      <span style={{ color: 'var(--text-muted)', fontSize: '0.78rem' }}>Collected ✓</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
