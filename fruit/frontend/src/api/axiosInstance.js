import axios from 'axios';

// IMPORTANT: Match the context-path from your application.properties
// Backend config: server.servlet.context-path=/api/v1
const BASE_URL = 'http://localhost:8080/api/v1'; 

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// ── Request Interceptor: attach JWT ──────────────────────────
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

// ── Response Interceptor: handle 401 / refresh ───────────────
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;

    // Check if error is 401 and we haven't retried yet
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true;
      const refreshToken = localStorage.getItem('refreshToken');

      if (!refreshToken) {
        localStorage.clear();
        window.location.href = '/login';
        return Promise.reject(error);
      }

      try {
        // Use the same versioned BASE_URL for refresh logic
        const { data } = await axios.post(`${BASE_URL}/auth/refresh`, { refreshToken });
        
        // Update storage with the new access token
        localStorage.setItem('accessToken', data.data.accessToken);
        
        // Update the original request header and retry
        original.headers.Authorization = `Bearer ${data.data.accessToken}`;
        return api(original);
      } catch (refreshError) {
        // If refresh fails, clear and redirect to login
        localStorage.clear();
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

export default api;