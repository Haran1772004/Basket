import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Leaf, Eye, EyeOff, UserPlus } from 'lucide-react';
import toast from 'react-hot-toast';
import './Auth.css';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    name: '', email: '', password: '', phone: '', address: '', deliveryTime: '',
  });
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const validate = () => {
    const errs = {};
    if (!form.name.trim()) errs.name = 'Name is required';
    if (!form.email.trim()) errs.email = 'Email is required';
    else if (!/\S+@\S+\.\S+/.test(form.email)) errs.email = 'Invalid email';
    if (!form.password) errs.password = 'Password required';
    else if (form.password.length < 8) errs.password = 'Minimum 8 characters';
    if (!form.phone.trim()) errs.phone = 'Phone is required';
    else if (!/^\+?[\d\s\-]{10,}$/.test(form.phone)) errs.phone = 'Invalid phone';
    if (!form.address.trim()) errs.address = 'Address is required';
    if (!form.deliveryTime) errs.deliveryTime = 'Preferred delivery time required';
    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    setLoading(true);
    try {
      await register(form);
      toast.success('Account created! Please sign in.');
      navigate('/login');
    } catch (err) {
      const msg = err.response?.data?.message || 'Registration failed. Try again.';
      toast.error(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-bg">
        <div className="auth-blob blob-1" />
        <div className="auth-blob blob-2" />
      </div>

      <div className="auth-card auth-card-wide animate-slide-up">
        <div className="auth-logo">
          <Leaf size={28} />
          <span>FruitBasket</span>
        </div>
        <h1 className="auth-title">Create your account</h1>
        <p className="auth-subtitle">Start your fresh fruit subscription today</p>

        <form onSubmit={handleSubmit} className="auth-form" noValidate>
          <div className="form-grid-2">
            <div className="form-group">
              <label className="form-label" htmlFor="reg-name">Full Name</label>
              <input id="reg-name" type="text" className={`form-control ${errors.name ? 'error' : ''}`}
                placeholder="John Doe" value={form.name} onChange={set('name')} />
              {errors.name && <span className="form-error">{errors.name}</span>}
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="reg-phone">Phone Number</label>
              <input id="reg-phone" type="tel" className={`form-control ${errors.phone ? 'error' : ''}`}
                placeholder="+91 98765 43210" value={form.phone} onChange={set('phone')} />
              {errors.phone && <span className="form-error">{errors.phone}</span>}
            </div>
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="reg-email">Email Address</label>
            <input id="reg-email" type="email" className={`form-control ${errors.email ? 'error' : ''}`}
              placeholder="you@example.com" value={form.email} onChange={set('email')} />
            {errors.email && <span className="form-error">{errors.email}</span>}
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="reg-password">Password</label>
            <div className="input-wrapper">
              <input id="reg-password" type={showPassword ? 'text' : 'password'}
                className={`form-control ${errors.password ? 'error' : ''}`}
                placeholder="Min 8 characters" value={form.password} onChange={set('password')} />
              <button type="button" className="input-icon-btn" onClick={() => setShowPassword(!showPassword)}>
                {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
              </button>
            </div>
            {errors.password && <span className="form-error">{errors.password}</span>}
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="reg-address">Delivery Address</label>
            <textarea id="reg-address" className={`form-control ${errors.address ? 'error' : ''}`}
              placeholder="Your full delivery address" rows={2}
              value={form.address} onChange={set('address')} />
            {errors.address && <span className="form-error">{errors.address}</span>}
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="reg-delivery-time">Preferred Delivery Time</label>
            <select id="reg-delivery-time" className={`form-control ${errors.deliveryTime ? 'error' : ''}`}
              value={form.deliveryTime} onChange={set('deliveryTime')}>
              <option value="">Select a time slot</option>
              <option value="MORNING_6_8">Morning 6:00 – 8:00 AM</option>
              <option value="MORNING_8_10">Morning 8:00 – 10:00 AM</option>
              <option value="AFTERNOON_12_2">Afternoon 12:00 – 2:00 PM</option>
              <option value="EVENING_5_7">Evening 5:00 – 7:00 PM</option>
            </select>
            {errors.deliveryTime && <span className="form-error">{errors.deliveryTime}</span>}
          </div>

          <button id="btn-register" type="submit" className="btn btn-primary w-full btn-lg" disabled={loading}>
            {loading ? <span className="spinner" style={{width:18,height:18}} /> : <UserPlus size={18} />}
            {loading ? 'Creating account...' : 'Create Account'}
          </button>
        </form>

        <p className="auth-link">
          Already have an account? <Link to="/login">Sign in →</Link>
        </p>
      </div>
    </div>
  );
}
