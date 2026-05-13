import { useEffect, useState } from 'react';
import { fruitBoxApi, subscriptionApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Package, Star, Clock } from 'lucide-react';
import toast from 'react-hot-toast';
import './Catalog.css';

const PLANS = [
  { type: 'DAILY', label: 'Daily', desc: 'Fresh delivery every morning', badge: 'badge-success' },
  { type: 'WEEKLY', label: 'Weekly', desc: 'Best value for regular families', badge: 'badge-info' },
  { type: 'MONTHLY', label: 'Monthly', desc: 'Maximum savings, monthly delivery', badge: 'badge-accent' },
];

function SubscribeModal({ box, onClose }) {
  const [plan, setPlan] = useState('DAILY');
  const [loading, setLoading] = useState(false);

  const handleSubscribe = async () => {
    setLoading(true);
    try {
      await subscriptionApi.create({ fruitBoxId: box.id, subscriptionType: plan });
      toast.success(`Subscribed to ${box.name} (${plan})! 🍃`);
      onClose(true);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Subscription failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={(e) => e.target === e.currentTarget && onClose(false)}>
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">Subscribe to {box.name}</h2>
          <button className="btn btn-ghost btn-sm" onClick={() => onClose(false)}>✕</button>
        </div>

        <p className="text-muted mb-md">{box.description}</p>

        <div className="price-tag mb-lg">
          <span className="price-amount">₹{box.price}</span>
          <span className="price-per">per delivery</span>
        </div>

        <h4 className="mb-md" style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
          Choose Your Plan
        </h4>

        <div className="plan-grid mb-lg">
          {PLANS.map(({ type, label, desc, badge }) => (
            <button
              key={type}
              className={`plan-card ${plan === type ? 'selected' : ''}`}
              onClick={() => setPlan(type)}
            >
              <span className={`badge ${badge} mb-sm`}>{label}</span>
              <p style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>{desc}</p>
            </button>
          ))}
        </div>

        <button
          id={`btn-subscribe-${box.id}`}
          className="btn btn-primary w-full"
          onClick={handleSubscribe}
          disabled={loading}
        >
          {loading ? <span className="spinner" style={{width:16,height:16}} /> : null}
          {loading ? 'Subscribing...' : `Subscribe — ₹${box.price}/${plan.toLowerCase()}`}
        </button>
      </div>
    </div>
  );
}

export default function CatalogPage() {
  const [boxes, setBoxes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedBox, setSelectedBox] = useState(null);

  useEffect(() => {
    fruitBoxApi.getAll()
      .then((res) => setBoxes(res.data.data?.content || res.data.data || []))
      .catch(() => toast.error('Failed to load catalog'))
      .finally(() => setLoading(false));
  }, []);

  const handleClose = (refreshed) => {
    setSelectedBox(null);
  };

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Fruit Box Catalog</h1>
          <p className="page-subtitle">Choose a box and pick your subscription plan</p>
        </div>
      </div>

      {loading ? (
        <div className="loader-overlay"><div className="spinner" /></div>
      ) : boxes.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">🛒</div>
          <h4>No fruit boxes available</h4>
          <p className="text-muted">Check back soon — new boxes are being added!</p>
        </div>
      ) : (
        <div className="catalog-grid">
          {boxes.filter(b => b.active !== false).map((box) => (
            <div key={box.id} className="fruit-box-card">
              <div className="fruit-box-image">
                <Package size={40} color="var(--primary)" />
              </div>
              <div className="fruit-box-body">
                <div className="flex items-center justify-between mb-sm">
                  <h3 className="fruit-box-name">{box.name}</h3>
                  <span className="price-chip">₹{box.price}</span>
                </div>
                <p className="fruit-box-desc">{box.description}</p>

                {box.items?.length > 0 && (
                  <div className="fruit-tags">
                    {box.items.slice(0, 4).map((item, i) => (
                      <span key={i} className="fruit-tag">{item.name || item}</span>
                    ))}
                    {box.items.length > 4 && (
                      <span className="fruit-tag more">+{box.items.length - 4}</span>
                    )}
                  </div>
                )}

                <div className="plan-badges">
                  {PLANS.map(({ type, label, badge }) => (
                    <span key={type} className={`badge ${badge}`}>{label}</span>
                  ))}
                </div>
              </div>
              <div className="fruit-box-footer">
                <button
                  id={`btn-view-box-${box.id}`}
                  className="btn btn-primary w-full"
                  onClick={() => setSelectedBox(box)}
                >
                  <Star size={15} /> Subscribe Now
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {selectedBox && <SubscribeModal box={selectedBox} onClose={handleClose} />}
    </div>
  );
}
