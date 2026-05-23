import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import { loginSchema } from '../../schemas/authSchemas';
import { Eye, EyeOff, LogIn, Globe } from 'lucide-react';
import auroLogo from '../../assets/auro_logo.png';
import Footer from '../../components/Footer';
import toast from 'react-hot-toast';
import './Auth.css';

export default function LoginPage() {
  const { login } = useAuth();
  const { t, language, toggleLanguage } = useLanguage();
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: '', password: '' },
  });

  const onSubmit = async (form) => {
    setLoading(true);
    try {
      const user = await login(form);
      toast.success('Welcome back!');
      navigate(user.role === 'ADMIN' ? '/admin' : '/dashboard', { replace: true });
    } catch (err) {
      toast.error(err.response?.data?.message || 'Login failed. Check your credentials.');
    } finally {
      setLoading(false);
    }
  };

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

        <div className="auth-card animate-slide-up">
          <div className="auth-logo">
            <img src={auroLogo} alt="Auro Box" className="auth-logo-img" />
            <span>{t('appName')}</span>
          </div>
          <h1 className="auth-title">{t('login')}</h1>
          <p className="auth-subtitle">{t('loginDesc')}</p>

          <form onSubmit={handleSubmit(onSubmit)} className="auth-form" noValidate>
            <div className="form-group">
              <label className="form-label" htmlFor="login-email">{t('email')}</label>
              <input
                id="login-email"
                type="email"
                className={`form-control ${errors.email ? 'error' : ''}`}
                placeholder="you@example.com"
                {...register('email')}
                autoComplete="email"
              />
              {errors.email && <span className="form-error">{errors.email.message}</span>}
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="login-password">{t('password')}</label>
              <div className="input-wrapper">
                <input
                  id="login-password"
                  type={showPassword ? 'text' : 'password'}
                  className={`form-control ${errors.password ? 'error' : ''}`}
                  placeholder={t('password')}
                  {...register('password')}
                  autoComplete="current-password"
                />
                <button
                  type="button"
                  className="toggle-password"
                  onClick={() => setShowPassword(!showPassword)}
                  tabIndex={-1}
                >
                  {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
              {errors.password && <span className="form-error">{errors.password.message}</span>}
            </div>

            <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
              {loading ? 'Signing in...' : <><LogIn size={16} /> {t('loginBtn')}</>}
            </button>
          </form>

          <p className="auth-footer">
            {t('noAccount')} <Link to="/register">{t('register')}</Link>
          </p>
        </div>
      </div>
      <Footer />
    </div>
  );
}
