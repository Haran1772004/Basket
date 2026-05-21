import axios from 'axios';

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config || {};
    const status = error.response?.status;

    if (status === 401 && !original._retry) {
      original._retry = true;

      const refreshToken = localStorage.getItem('refreshToken');
      if (!refreshToken) {
        localStorage.clear();
        window.location.href = '/login';
        return Promise.reject(error);
      }

      if (!api._isRefreshing) {
        api._isRefreshing = true;
        api._refreshSubscribers = [];

        try {
          const { data } = await axios.post(
            `${BASE_URL}/auth/refresh`,
            null,
            { headers: { Authorization: `Bearer ${refreshToken}` } }
          );
          const newAccessToken = data?.data?.accessToken;
          const newRefreshToken = data?.data?.refreshToken;
          if (newAccessToken) {
            localStorage.setItem('accessToken', newAccessToken);
            if (newRefreshToken) {
              localStorage.setItem('refreshToken', newRefreshToken);
            }
            api._refreshSubscribers.forEach((cb) => cb(null, newAccessToken));
            api._refreshSubscribers = [];
            api._isRefreshing = false;
            original.headers = original.headers || {};
            original.headers.Authorization = `Bearer ${newAccessToken}`;
            return api(original);
          }
          throw new Error('No access token in refresh response');
        } catch (refreshError) {
          api._refreshSubscribers.forEach((cb) => cb(refreshError));
          api._refreshSubscribers = [];
          api._isRefreshing = false;
          localStorage.clear();
          window.location.href = '/login';
          return Promise.reject(refreshError);
        }
      }

      return new Promise((resolve, reject) => {
        api._refreshSubscribers.push((err, token) => {
          if (err) return reject(err);
          original.headers = original.headers || {};
          original.headers.Authorization = `Bearer ${token}`;
          resolve(api(original));
        });
      });
    }

    return Promise.reject(error);
  }
);

export default api;

export const refreshAccessToken = async () => {
  const refreshToken = localStorage.getItem('refreshToken');
  if (!refreshToken) return false;

  try {
    const { data } = await axios.post(
      `${BASE_URL}/auth/refresh`,
      null,
      { headers: { Authorization: `Bearer ${refreshToken}` } }
    );
    const newAccessToken = data?.data?.accessToken;
    const newRefreshToken = data?.data?.refreshToken;
    if (newAccessToken) {
      localStorage.setItem('accessToken', newAccessToken);
      if (newRefreshToken) {
        localStorage.setItem('refreshToken', newRefreshToken);
      }
      return true;
    }
  } catch {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
  }
  return false;
};
