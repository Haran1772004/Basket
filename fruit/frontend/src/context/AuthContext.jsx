import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../api/services';
import { refreshAccessToken } from '../api/axiosInstance';
import toast from 'react-hot-toast';

const USER_STORAGE_KEY = 'userProfile';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const parseJwt = (token) => {
    try {
      const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(window.atob(base64));
    } catch {
      return null;
    }
  };

  const userFromPayload = (payload) => ({
    email: payload.sub || payload.email,
    role: payload.role,
    name: payload.name || payload.sub,
    userId: payload.userId,
  });

  const userFromApi = (apiUser) => ({
    email: apiUser.email,
    role: apiUser.role,
    name: apiUser.firstName
      ? `${apiUser.firstName} ${apiUser.lastName || ''}`.trim()
      : apiUser.username,
    userId: apiUser.id,
  });

  const persistUser = (userData) => {
    setUser(userData);
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(userData));
  };

  useEffect(() => {
    const restore = async () => {
      const storedProfile = localStorage.getItem(USER_STORAGE_KEY);
      if (storedProfile) {
        try {
          setUser(JSON.parse(storedProfile));
        } catch {
          localStorage.removeItem(USER_STORAGE_KEY);
        }
      }

      const token = localStorage.getItem('accessToken');
      if (token) {
        const payload = parseJwt(token);
        if (payload && payload.exp * 1000 > Date.now()) {
          persistUser(userFromPayload(payload));
        } else {
          const refreshed = await refreshAccessToken();
          if (refreshed) {
            const newToken = localStorage.getItem('accessToken');
            const newPayload = parseJwt(newToken);
            if (newPayload) {
              persistUser(userFromPayload(newPayload));
            }
          } else {
            setUser(null);
            localStorage.removeItem('accessToken');
            localStorage.removeItem(USER_STORAGE_KEY);
          }
        }
      } else if (localStorage.getItem('refreshToken')) {
        const refreshed = await refreshAccessToken();
        if (refreshed) {
          const newToken = localStorage.getItem('accessToken');
          const newPayload = parseJwt(newToken);
          if (newPayload) {
            persistUser(userFromPayload(newPayload));
          }
        }
      } else {
        setUser(null);
      }
      setLoading(false);
    };

    restore();

    const onStorage = (e) => {
      if (e.key === 'accessToken' || e.key === 'refreshToken' || e.key === USER_STORAGE_KEY) {
        restore();
      }
      if (e.key === null && !localStorage.getItem('accessToken')) {
        setUser(null);
      }
    };
    window.addEventListener('storage', onStorage);
    return () => window.removeEventListener('storage', onStorage);
  }, []);

  const navigate = useNavigate();

  const login = useCallback(async (credentials) => {
    const { data } = await authApi.login(credentials);
    const { accessToken, refreshToken, user: apiUser } = data.data;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);

    const userData = apiUser ? userFromApi(apiUser) : userFromPayload(parseJwt(accessToken));
    persistUser(userData);
    return userData;
  }, []);

  const register = useCallback(async (formData) => {
    const { data } = await authApi.register(formData);
    return data;
  }, []);

  const logout = useCallback(async () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem(USER_STORAGE_KEY);
    setUser(null);
    toast.success('Logged out successfully');
    try {
      navigate('/login', { replace: true });
    } catch {
      window.location.href = '/login';
    }
  }, [navigate]);

  const isAdmin = user?.role === 'ADMIN';
  const isCustomer = user?.role === 'CUSTOMER';

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, isAdmin, isCustomer }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};
