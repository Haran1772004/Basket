import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// Requires authentication
export const ProtectedRoute = () => {
  const { user, loading } = useAuth();
  if (loading) return <div className="page-loading">Loading...</div>;
  return user ? <Outlet /> : <Navigate to="/login" replace />;
};

// Requires ADMIN role
export const AdminRoute = () => {
  const { user, loading, isAdmin } = useAuth();
  if (loading) return <div className="page-loading">Loading...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return isAdmin ? <Outlet /> : <Navigate to="/dashboard" replace />;
};

// Requires CUSTOMER role
export const CustomerRoute = () => {
  const { user, loading, isCustomer } = useAuth();
  if (loading) return <div className="page-loading">Loading...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return isCustomer ? <Outlet /> : <Navigate to="/admin" replace />;
};

// Redirect logged-in users away from login/register
export const GuestRoute = () => {
  const { user, loading, isAdmin } = useAuth();
  if (loading) return <div className="page-loading">Loading...</div>;
  if (user) return <Navigate to={isAdmin ? '/admin' : '/dashboard'} replace />;
  return <Outlet />;
};
