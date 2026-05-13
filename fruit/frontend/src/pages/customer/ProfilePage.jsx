import { useAuth } from '../../context/AuthContext';
import { User, Mail, Phone, MapPin, Clock, Shield } from 'lucide-react';

export default function ProfilePage() {
  const { user, logout } = useAuth();

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <h1 className="page-title">My Profile</h1>
      </div>

      <div className="grid-2">
        {/* Profile card */}
        <div className="card">
          <div className="profile-avatar-section">
            <div className="profile-avatar">
              {(user?.name || user?.email || 'U')[0].toUpperCase()}
            </div>
            <div>
              <h2>{user?.name || user?.email}</h2>
              <span className="badge badge-success mt-sm">Customer</span>
            </div>
          </div>

          <hr style={{ border: 'none', borderTop: '1px solid var(--border)', margin: 'var(--space-lg) 0' }} />

          <div className="profile-info-list">
            <div className="profile-info-row">
              <Mail size={16} color="var(--text-muted)" />
              <div>
                <span className="profile-info-label">Email</span>
                <span className="profile-info-value">{user?.email || '—'}</span>
              </div>
            </div>
            <div className="profile-info-row">
              <Shield size={16} color="var(--text-muted)" />
              <div>
                <span className="profile-info-label">Role</span>
                <span className="profile-info-value">{user?.role || 'CUSTOMER'}</span>
              </div>
            </div>
          </div>
        </div>

        {/* Info card */}
        <div className="card">
          <h3 className="mb-md">Account Security</h3>
          <p className="text-muted" style={{ lineHeight: 1.7 }}>
            Your account is secured with industry-standard JWT authentication and bcrypt
            password hashing. All API requests require a valid, non-expired access token.
          </p>
          <div className="security-badges mt-md">
            <span className="badge badge-success">🔐 Password Encrypted</span>
            <span className="badge badge-info">🔑 JWT Session</span>
            <span className="badge badge-warning">🛡️ Role Protected</span>
          </div>

          <hr style={{ border: 'none', borderTop: '1px solid var(--border)', margin: 'var(--space-lg) 0' }} />

          <button id="btn-profile-logout" className="btn btn-danger w-full" onClick={logout}>
            Sign Out of Account
          </button>
        </div>
      </div>
    </div>
  );
}
