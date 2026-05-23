import { useState } from 'react';
import auroLogo from '../../assets/auro_logo.png';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import { registerSchema } from '../../schemas/authSchemas';
import { Eye, EyeOff, UserPlus, Globe } from 'lucide-react';
import Footer from '../../components/Footer';
import toast from 'react-hot-toast';
import './Auth.css';

export default function RegisterPage() {
  const { register: registerUser } = useAuth();
  const { t, language, toggleLanguage } = useLanguage();
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      username: '',
      email: '',
      phone: '',
      password: '',
      confirmPassword: '',
      firstName: '',
      lastName: '',
      deliveryAddress: '',
      city: '',
      postalCode: '',
    },
  });

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      const { confirmPassword, ...registerData } = data;
      await registerUser(registerData);
      toast.success('Account created! Please sign in.');
      navigate('/login', { replace: true });
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed. Try again.');
    } finally {
      setLoading(false);
    }
  };

  const fieldError = (name) => errors[name]?.message;

  return (
    <div className="auth-page-wrapper">
      <div className="auth-page">
        {/* Language Toggle */}
        <button 
          onClick={toggleLanguage}
          className="language-toggle"
          title={language === 'EN' ? 'Switch to Tamil' : 'Switch to English'}
        >
          <Globe size={18} />
          <span>{language}</span>
        </button>

        <div className="auth-bg">
          <div className="auth-blob blob-1" />
          <div className="auth-blob blob-2" />
        </div>

        <div className="auth-card auth-card-wide animate-slide-up">
          <div className="auth-logo">
            <img src={auroLogo} alt="Auro Box" className="auth-logo-img" />
            <span>{t('appName')}</span>
          </div>
          <h1 className="auth-title">{t('register')}</h1>
          <p className="auth-subtitle">{t('registerDesc')}</p>

          <form onSubmit={handleSubmit(onSubmit)} className="auth-form" noValidate>
            <div className="form-group">
              <label className="form-label" htmlFor="reg-username">Username</label>
              <input
                id="reg-username"
                type="text"
                className={`form-control ${fieldError('username') ? 'error' : ''}`}
                placeholder="your_username"
                {...register('username')}
              />
              {fieldError('username') && <span className="form-error">{fieldError('username')}</span>}
            </div>

            <div className="form-grid-2">
              <div className="form-group">
                <label className="form-label" htmlFor="reg-firstName">{t('firstName')}</label>
                <input
                  id="reg-firstName"
                  type="text"
                  className={`form-control ${fieldError('firstName') ? 'error' : ''}`}
                  placeholder="John"
                  {...register('firstName')}
                />
                {fieldError('firstName') && <span className="form-error">{fieldError('firstName')}</span>}
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="reg-lastName">{t('lastName')}</label>
                <input
                  id="reg-lastName"
                  type="text"
                  className={`form-control ${fieldError('lastName') ? 'error' : ''}`}
                  placeholder="Doe"
                  {...register('lastName')}
                />
                {fieldError('lastName') && <span className="form-error">{fieldError('lastName')}</span>}
              </div>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="reg-email">{t('email')}</label>
              <input
                id="reg-email"
                type="email"
                className={`form-control ${fieldError('email') ? 'error' : ''}`}
                placeholder="you@example.com"
                {...register('email')}
              />
              {fieldError('email') && <span className="form-error">{fieldError('email')}</span>}
            </div>

            <div className="form-grid-2">
              <div className="form-group">
                <label className="form-label" htmlFor="reg-phone">{t('phone')}</label>
                <input
                  id="reg-phone"
                  type="tel"
                  className={`form-control ${fieldError('phone') ? 'error' : ''}`}
                  placeholder="9876543210"
                  {...register('phone')}
                />
                {fieldError('phone') && <span className="form-error">{fieldError('phone')}</span>}
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="reg-postalCode">Postal Code</label>
                <input
                  id="reg-postalCode"
                  type="text"
                  className={`form-control ${fieldError('postalCode') ? 'error' : ''}`}
                  placeholder="123456"
                  {...register('postalCode')}
                />
                {fieldError('postalCode') && <span className="form-error">{fieldError('postalCode')}</span>}
              </div>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="reg-password">{t('password')}</label>
              <div className="input-wrapper">
                <input
                  id="reg-password"
                  type={showPassword ? 'text' : 'password'}
                  className={`form-control ${fieldError('password') ? 'error' : ''}`}
                  placeholder="Min 6 characters"
                  {...register('password')}
                />
                <button
                  type="button"
                  className="input-icon-btn"
                  onClick={() => setShowPassword(!showPassword)}
                  aria-label="Toggle password visibility"
                >
                  {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
              {fieldError('password') && <span className="form-error">{fieldError('password')}</span>}
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="reg-confirmPassword">{t('confirmPassword')}</label>
              <input
                id="reg-confirmPassword"
                type="password"
                className={`form-control ${fieldError('confirmPassword') ? 'error' : ''}`}
                placeholder="Repeat your password"
                {...register('confirmPassword')}
              />
              {fieldError('confirmPassword') && (
                <span className="form-error">{fieldError('confirmPassword')}</span>
              )}
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="reg-address">Delivery Address</label>
              <textarea
                id="reg-address"
                className={`form-control ${fieldError('deliveryAddress') ? 'error' : ''}`}
                placeholder="Your full delivery address"
                rows={2}
                {...register('deliveryAddress')}
              />
              {fieldError('deliveryAddress') && (
                <span className="form-error">{fieldError('deliveryAddress')}</span>
              )}
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="reg-city">City</label>
              <input
                id="reg-city"
                type="text"
                className={`form-control ${fieldError('city') ? 'error' : ''}`}
                placeholder="Your city"
                {...register('city')}
              />
              {fieldError('city') && <span className="form-error">{fieldError('city')}</span>}
            </div>

            <button id="btn-register" type="submit" className="btn btn-primary w-full btn-lg" disabled={loading}>
              {loading ? <span className="spinner" style={{ width: 18, height: 18 }} /> : <UserPlus size={18} />}
              {loading ? 'Creating account...' : t('registerBtn')}
            </button>
          </form>

          <p className="auth-link">
            {t('alreadyAccount')} <Link to="/login">{t('login')} →</Link>
          </p>
        </div>
      </div>
      <Footer />
    </div>
  );
}
