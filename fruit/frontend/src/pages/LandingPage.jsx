import { Link } from 'react-router-dom';
import { Phone, ArrowRight } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import Footer from '../components/Footer';
import auroLogo from '../assets/auro_logo.png';
import './Landing.css';

const packs = [
  { name: 'மினி பேக்', nameEN: 'Mini Pack', tag: 'MINI PACK', price: 25, unit: '/day', items: ['புதிய காய்கறிகள் - சிறிய பகுதி', 'தினசரி ஆரோக்கிய தொகுப்பு'], itemsEN: ['Fresh Vegetables - Small Portion', 'Daily Healthy Combo'] },
  { name: 'பேசிக் பேக்', nameEN: 'Basic Pack', tag: 'BASIC PACK', price: 60, unit: '/day', popular: true, items: ['2 காய்கறிகள்', '3 பழங்கள்', '1 முளைகட்டிய தானியம்'], itemsEN: ['2 Vegetables', '3 Fruits', '1 Sprouted Grain'] },
  { name: 'ஸ்டாண்டர்ட் பேக்', nameEN: 'Standard Pack', tag: 'STANDARD PACK', price: 90, unit: '/day', items: ['2 காய்கறிகள்', '4 பழங்கள்', '1 முளைகட்டிய தானியம்', 'முட்டை + நட்ஸ் & பேரீச்சை'], itemsEN: ['2 Vegetables', '4 Fruits', '1 Sprouted Grain', 'Egg + Nuts & Dates'] },
  { name: 'ராயல் பேக்', nameEN: 'Royal Pack', tag: 'ROYAL PACK', price: 120, unit: '/day', premium: true, items: ['2 காய்கறிகள்', '5 பழங்கள்', '1 முளைகட்டிய தானியம்', 'முட்டை + நட்ஸ் & பேரீச்சை'], itemsEN: ['2 Vegetables', '5 Fruits', '1 Sprouted Grain', 'Egg + Nuts & Dates'] },
];

export default function LandingPage() {
  const { t, language, toggleLanguage } = useLanguage();

  return (
    <div className="landing">
      {/* Marquee ticker moved to the very top so it stacks cleanly above the nav */}
      <div className="landing-ticker">
        <div className="ticker-inner">
          <span>🚚 காலை டெலிவரி</span>
          <span>🌿 100% இயற்கை</span>
          <span>💚 புதிய பழங்கள்</span>
          <span>🏠 வீட்டு வாசல் டெலிவரி</span>
          <span>🚚 Morning Delivery</span>
          <span>🌿 100% Natural</span>
          <span>💚 Fresh Fruits</span>
          <span>🏠 Doorstep Delivery</span>
          <span>🚚 காலை டெலிவரி</span>
          <span>🌿 100% இயற்கை</span>
          <span>💚 புதிய பழங்கள்</span>
          <span>🏠 வீட்டு வாசல் டெலிவரி</span>
          <span>🚚 Morning Delivery</span>
          <span>🌿 100% Natural</span>
        </div>
      </div>

      {/* Navbar */}
      <nav className="landing-nav">
        <div className="landing-logo">
          <img src={auroLogo} alt="Auro Box Logo" className="nav-logo-img" />
          <span>ஆரோ Box</span>
        </div>
        <div className="landing-nav-links">
          <button onClick={toggleLanguage} className="lang-toggle-btn">
            {language === 'EN' ? 'தமிழ்' : 'EN'}
          </button>
          <Link to="/login" className="btn btn-ghost btn-sm">{t('login')}</Link>
          <Link to="/register" className="btn btn-primary btn-sm">{t('register')} →</Link>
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
            <span className="badge badge-success pulse">● {language === 'TA' ? 'தினசரி புதிது' : 'Fresh Daily'}</span>
          </div>

          <h1 className="hero-title">
            {language === 'TA' ? (
              <>
                சாப்பிடு புதிதாக.<br />
                <span className="hero-highlight">வாழு ஆரோக்கியமாக.</span>
              </>
            ) : (
              <>
                Eat Fresh.<br />
                <span className="hero-highlight">Live Healthy.</span>
              </>
            )}
          </h1>

          <p className="hero-slogan">
            {language === 'TA' ? 'உங்கள் ஆரோக்கியம் — எங்கள் கடமை' : 'Your Health — Our Responsibility'}
          </p>

          <p className="hero-desc">
            {language === 'TA'
              ? 'புதும் புதிய காய்கறிகள், பழங்கள் & முளைகள் — தொடர்ந்து நாளும் உங்கள் வீட்டு வாசலில். வெறும் ₹25 முதல்.'
              : 'Fresh new vegetables, fruits & greens — delivered right to your doorstep, every single day. Starting at just ₹25.'}
          </p>

          <div className="hero-actions">
            <Link to="/register" className="btn btn-main-action btn-lg">
              <ArrowRight size={18} />
              {language === 'TA' ? 'இப்போதே தொடங்குங்கள்' : 'Get Started'}
            </Link>
            <Link to="/login" className="btn btn-outline btn-lg">
              {t('login')}
            </Link>
          </div>

          <div className="hero-stats">
            <div className="hero-stat">
              <strong>500+</strong>
              <span>{language === 'TA' ? 'மகிழ்ச்சியான குடும்பங்கள்' : 'Happy Families'}</span>
            </div>
            <div className="hero-divider" />
            <div className="hero-stat">
              <strong>100%</strong>
              <span>{language === 'TA' ? 'தினசரி புதிது' : 'Fresh Daily'}</span>
            </div>
            <div className="hero-divider" />
            <div className="hero-stat">
              <strong>₹25</strong>
              <span>{language === 'TA' ? 'தொடக்க விலை' : 'Starting Price'}</span>
            </div>
          </div>
        </div>

        {/* Hero visual */}
        <div className="hero-visual">
          <div className="hero-logo-card">
            <img src={auroLogo} alt="Auro Box" className="hero-logo-img" />
            <div className="hero-price-badge">
              <span className="old-price">₹90</span>
              <span className="price-tag">₹60<small>/day</small></span>
            </div>
          </div>
        </div>
      </section>

      {/* Packs Section */}
      <section className="landing-section">
        <div className="section-badge">{language === 'TA' ? 'எங்கள் பேக்குகள்' : 'OUR PACKS'}</div>
        <h2 className="section-title">
          {language === 'TA' ? 'ஆரோக்கிய பேக்குகள்' : 'Healthy Packs'}
        </h2>
        <p className="section-subtitle">
          {language === 'TA'
            ? 'உங்கள் குடும்பத்திற்கு ஏற்ற தினசரி பேக்கை தேர்வு செய்து இப்போதே பதிவு செய்யுங்கள்.'
            : 'Choose the daily pack that suits your family and subscribe instantly.'}
        </p>
        <div className="packs-grid">
          {packs.map((pack) => (
            <div key={pack.tag} className={`pack-card ${pack.popular ? 'pack-popular' : ''} ${pack.premium ? 'pack-premium' : ''}`}>
              {pack.popular && <div className="pack-ribbon">{language === 'TA' ? 'பிரபலம்' : 'Popular'}</div>}
              {pack.premium && <div className="pack-ribbon pack-ribbon-gold">{language === 'TA' ? 'ராயல்' : 'Premium'}</div>}
              <div className="pack-header">
                <div className="pack-icon">{pack.premium ? '👑' : pack.popular ? '⭐' : pack.price === 25 ? '🌿' : '✨'}</div>
                <div>
                  <div className="pack-tag">{pack.tag}</div>
                  <h3 className="pack-name">{language === 'TA' ? pack.name : pack.nameEN}</h3>
                </div>
              </div>
              <div className="pack-price">
                <span className="pack-price-amount">₹{pack.price}</span>
                <span className="pack-price-unit">{pack.unit}</span>
              </div>
              <ul className="pack-items">
                {(language === 'TA' ? pack.items : pack.itemsEN).map((item, i) => (
                  <li key={i}>✅ {item}</li>
                ))}
              </ul>
              <Link to="/register" className="btn btn-primary w-full">
                {language === 'TA' ? 'சந்தா தொடங்கு' : 'Subscribe Now'}
              </Link>
            </div>
          ))}
        </div>
      </section>

      {/* Why Auro Box */}
      <section className="landing-why">
        <div className="section-badge">WHY AURO BOX?</div>
        <h2 className="section-title">
          {language === 'TA' ? 'ஆரோக்கியமான தேர்வு' : 'The Healthy Choice'}
        </h2>
        <p className="section-subtitle">
          {language === 'TA'
            ? 'வெறும் உணவு மட்டுமல்ல — ஒரு ஆரோக்கியமான வாழ்க்கை முறையை உங்கள் வீட்டிற்கு கொண்டு வருகிறோம்.'
            : 'Not just food — a healthy lifestyle delivered to your home.'}
        </p>
        <div className="why-grid">
          <div className="why-card">
            <div className="why-icon">🌱</div>
            <h4>{language === 'TA' ? '100% புதிய & இயற்கை' : '100% Fresh & Natural'}</h4>
            <p>
              {language === 'TA'
                ? 'உயரும் பண்ணைகளிலிருந்து நேரடியாக — பூச்சிக்கொல்லி இல்லாத, எந்த சாயமும் இல்லை.'
                : 'Sourced directly from the best farms — pesticide-free, no preservatives, no compromise.'}
            </p>
          </div>
          <div className="why-card">
            <div className="why-icon">⚡</div>
            <h4>{language === 'TA' ? 'காலை டெலிவரி' : 'Morning Delivery'}</h4>
            <p>
              {language === 'TA'
                ? 'நீங்கள் எழுவதற்கு முன்பே உங்கள் வாசலில் புதிதாக வந்திருக்கும், எந்த தாமதமும் இல்லை.'
                : 'Fresh produce at your doorstep every morning before you start your day — no delays.'}
            </p>
          </div>
          <div className="why-card">
            <div className="why-icon">💰</div>
            <h4>{language === 'TA' ? 'மலிவான விலை' : 'Affordable Price'}</h4>
            <p>
              {language === 'TA'
                ? '₹25 முதல் ₹120 வரை — அனைவருக்கும் ஆரோக்கியம் கட்டுப்படியாகும்.'
                : '₹25 to ₹120 — Auro Box fits every budget. Easily affordable.'}
            </p>
          </div>
        </div>
      </section>

      {/* CTA Section */}
      <section className="landing-cta">
        <div className="cta-logo">
          <img src={auroLogo} alt="Auro Box" className="cta-logo-img" />
        </div>
        <div className="section-badge cta-badge">{language === 'TA' ? 'இன்றே தொடங்குங்கள்' : 'START TODAY'}</div>
        <h2>
          {language === 'TA' ? 'இப்போதே பதிவு செய்யுங்கள்!' : 'Register Now!'}
        </h2>
        <p>
          {language === 'TA'
            ? 'உங்கள் முதல் பேக்கை தினசரி வாசலில் பெறுவதற்கு இப்போதே கணக்கை உருவாக்கவும்.'
            : 'Create your account today to get your first fresh box delivered to your home.'}
        </p>
        <div className="cta-actions">
          <Link to="/register" className="btn btn-main-action btn-lg">
            <ArrowRight size={18} />
            {language === 'TA' ? 'இப்போதே தொடங்குங்கள்' : 'Get Started'}
          </Link>
          <a href="tel:+919999999999" className="btn btn-outline-white btn-lg">
            <Phone size={18} />
            {language === 'TA' ? 'அழைமுங்கள்' : 'Call Us'}
          </a>
        </div>
      </section>

      <Footer />
    </div>
  );
}