import { Link } from 'react-router-dom';
import { Leaf, Package, CalendarCheck, Bell, Shield, TrendingUp, ChevronRight } from 'lucide-react';
import './Landing.css';

const features = [
  { icon: Package, title: 'Choose Your Box', desc: 'Select from a range of curated fruit & vegetable boxes priced ₹20–₹80.' },
  { icon: CalendarCheck, title: 'Pick Your Plan', desc: 'Subscribe daily, weekly, or monthly — flexible to your lifestyle.' },
  { icon: Bell, title: 'Never Miss a Delivery', desc: 'Automated SMS reminders when your subscription is about to expire.' },
  { icon: Shield, title: 'Secure & Trusted', desc: 'JWT-secured accounts with role-based access control and bcrypt passwords.' },
  { icon: TrendingUp, title: 'Admin Analytics', desc: 'Business owners get daily reports, analytics, and delivery schedules.' },
];

const boxes = [
  { name: 'Basic Fresh Box', price: 20, items: 'Banana, Apple, Guava', tag: 'STARTER' },
  { name: 'Family Combo Box', price: 50, items: 'Mango, Papaya, Grapes, Spinach', tag: 'POPULAR' },
  { name: 'Premium Veggie Box', price: 80, items: 'Broccoli, Carrot, Tomato, Lettuce, Capsicum', tag: 'PREMIUM' },
];

export default function LandingPage() {
  return (
    <div className="landing">
      {/* Navbar */}
      <nav className="landing-nav">
        <div className="landing-logo">
          <Leaf size={22} />
          <span>FruitBasket</span>
        </div>
        <div className="landing-nav-links">
          <Link to="/login" className="btn btn-ghost btn-sm">Sign In</Link>
          <Link to="/register" className="btn btn-primary btn-sm">Get Started →</Link>
        </div>
      </nav>

      {/* Hero */}
      <section className="landing-hero">
        <div className="hero-blobs">
          <div className="hero-blob b1" />
          <div className="hero-blob b2" />
          <div className="hero-blob b3" />
        </div>
        <div className="hero-content animate-slide-up">
          <div className="hero-badge">
            <span className="badge badge-success pulse">● Fresh Daily</span>
          </div>
          <h1 className="hero-title">
            Fresh Fruits<br />
            <span className="hero-highlight">Delivered to You</span>
          </h1>
          <p className="hero-desc">
            Subscribe to daily, weekly, or monthly curated fruit & vegetable boxes.
            Local, fresh, and affordable — starting at just ₹20.
          </p>
          <div className="hero-actions">
            <Link to="/register" className="btn btn-primary btn-lg">
              Start Your Subscription <ChevronRight size={18} />
            </Link>
            <Link to="/login" className="btn btn-outline btn-lg">
              Sign In
            </Link>
          </div>
          <div className="hero-stats">
            <div className="hero-stat"><strong>3</strong> Subscription Plans</div>
            <div className="hero-divider" />
            <div className="hero-stat"><strong>₹20</strong> Starting Price</div>
            <div className="hero-divider" />
            <div className="hero-stat"><strong>Daily</strong> Fresh Delivery</div>
          </div>
        </div>
      </section>

      {/* Boxes Preview */}
      <section className="landing-section">
        <h2 className="section-title">Our Fruit Boxes</h2>
        <p className="section-subtitle">Fresh produce curated for every family size and budget</p>
        <div className="boxes-grid">
          {boxes.map((b) => (
            <div key={b.name} className="landing-box-card">
              <div className="lbox-image">🥝</div>
              <div className="lbox-body">
                <div className="flex items-center justify-between mb-sm">
                  <span className={`badge ${b.tag === 'POPULAR' ? 'badge-accent' : b.tag === 'PREMIUM' ? 'badge-info' : 'badge-success'}`}>
                    {b.tag}
                  </span>
                  <span style={{ color: 'var(--primary)', fontWeight: 800, fontSize: '1.1rem' }}>₹{b.price}</span>
                </div>
                <h3 style={{ fontSize: '1rem', marginBottom: 4 }}>{b.name}</h3>
                <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{b.items}</p>
              </div>
              <div className="lbox-footer">
                <Link to="/register" className="btn btn-primary w-full btn-sm">Subscribe Now</Link>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Features */}
      <section className="landing-section" style={{ background: 'var(--bg-surface)', borderRadius: 'var(--radius-xl)', padding: 'var(--space-2xl)' }}>
        <h2 className="section-title">Why Choose FruitBasket?</h2>
        <div className="features-grid">
          {features.map(({ icon: Icon, title, desc }) => (
            <div key={title} className="feature-card">
              <div className="feature-icon">
                <Icon size={22} />
              </div>
              <h4>{title}</h4>
              <p>{desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* CTA */}
      <section className="landing-cta">
        <h2>Ready to start eating fresh?</h2>
        <p>Join hundreds of families getting daily fresh fruits delivered to their doorstep.</p>
        <Link to="/register" className="btn btn-primary btn-lg">
          Create Free Account <ChevronRight size={18} />
        </Link>
      </section>

      {/* Footer */}
      <footer className="landing-footer">
        <div className="landing-logo">
          <Leaf size={18} />
          <span>FruitBasket</span>
        </div>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.8rem' }}>
          © {new Date().getFullYear()} FruitBasket. Fresh. Local. Daily.
        </p>
      </footer>
    </div>
  );
}
