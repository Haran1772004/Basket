import { useLanguage } from '../context/LanguageContext';
import { Phone, Mail, MapPin, MessageCircle, Facebook, Instagram, Twitter } from 'lucide-react';
import auroLogo from '../assets/auro_logo.png';
import './Footer.css';

export default function Footer() {
  const { t, language } = useLanguage();

  return (
    <footer className="footer">
      <div className="footer-container">

        {/* Brand Section */}
        <div className="footer-section">
          <div className="footer-brand-row">
            <img src={auroLogo} alt="Auro Box" className="footer-logo-img" />
            <h3 className="footer-brand">ஆரோ Box</h3>
          </div>
          <p className="footer-tagline">
            {language === 'TA'
              ? 'புதிய காய்கறிகள் & பழங்கள் — உங்கள் வீட்டு வாசலில் வழங்குகிறோம்'
              : 'Fresh vegetables & fruits delivered right to your doorstep, every day.'}
          </p>
          <div className="social-links">
            <a href="#" title="Facebook" aria-label="Facebook"><Facebook size={20} /></a>
            <a href="#" title="Instagram" aria-label="Instagram"><Instagram size={20} /></a>
            <a href="#" title="Twitter" aria-label="Twitter"><Twitter size={20} /></a>
          </div>
        </div>

        {/* Contact Section */}
        <div className="footer-section">
          <h4>{t('contactUs')}</h4>

          <a href="tel:+919999999999" className="contact-item contact-link">
            <Phone size={18} />
            <span>+91 99999 99999</span>
          </a>

          <a href="https://wa.me/919999999999" target="_blank" rel="noopener noreferrer" className="contact-item contact-link">
            <MessageCircle size={18} />
            <span>WhatsApp: +91 99999 99999</span>
          </a>

          <a href="mailto:support@aurobox.in" className="contact-item contact-link">
            <Mail size={18} />
            <span>support@aurobox.in</span>
          </a>

          <div className="contact-item">
            <MapPin size={18} />
            <span>{language === 'TA' ? 'சென்னை, தமிழ்நாடு, இந்தியா' : 'Chennai, Tamil Nadu, India'}</span>
          </div>
        </div>

        {/* Links Section */}
        <div className="footer-section">
          <h4>{t('followUs')}</h4>
          <ul className="footer-links">
            <li><a href="#">{t('aboutUs')}</a></li>
            <li><a href="#">{t('privacyPolicy')}</a></li>
            <li><a href="#">{t('termsConditions')}</a></li>
          </ul>
        </div>

        {/* Promotion Points */}
        <div className="footer-section">
          <div className="feature-box">
            <div className="feature-item">
              <div className="feature-icon">🌱</div>
              <div className="feature-text">
                <h5>{t('promotion1')}</h5>
                <p>{t('promotion1Desc')}</p>
              </div>
            </div>
            <div className="feature-item">
              <div className="feature-icon">🚚</div>
              <div className="feature-text">
                <h5>{t('promotion2')}</h5>
                <p>{t('promotion2Desc')}</p>
              </div>
            </div>
            <div className="feature-item">
              <div className="feature-icon">💰</div>
              <div className="feature-text">
                <h5>{t('promotion3')}</h5>
                <p>{t('promotion3Desc')}</p>
              </div>
            </div>
          </div>
        </div>

      </div>

      <div className="footer-divider"></div>
      <div className="footer-bottom">
        <p>&copy; {new Date().getFullYear()} ஆரோ Box. {language === 'TA' ? 'அனைத்து உரிமைகளும் பாதுகாக்கப்பட்டவை.' : 'All rights reserved.'}</p>
        <p className="footer-bottom-sub">
          {language === 'TA'
            ? 'தினசரி புதிய பழங்கள் & காய்கறிகள் — ₹25 முதல்'
            : 'Fresh Fruits & Vegetables Daily — Starting at Rs.25'}
        </p>
      </div>
    </footer>
  );
}