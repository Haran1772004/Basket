import api from './axiosInstance';

// ─── Auth ─────────────────────────────────────────────────────
export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  refresh: (refreshToken) => api.post('/auth/refresh', { refreshToken }),
  logout: () => api.post('/auth/logout'),
};

// ─── Fruit Boxes ──────────────────────────────────────────────
export const fruitBoxApi = {
  getAll: (page = 0, size = 20) => api.get(`/fruit-boxes?page=${page}&size=${size}`),
  getById: (id) => api.get(`/fruit-boxes/${id}`),
  create: (data) => api.post('/fruit-boxes', data),
  update: (id, data) => api.put(`/fruit-boxes/${id}`, data),
  deactivate: (id) => api.delete(`/fruit-boxes/${id}`),
};

// ─── Subscriptions ────────────────────────────────────────────
export const subscriptionApi = {
  create: (data) => api.post('/subscriptions', data),
  getMySubscriptions: (page = 0, size = 10) =>
    api.get(`/subscriptions/my?page=${page}&size=${size}`),
  getAllSubscriptions: (page = 0, size = 20) =>
    api.get(`/subscriptions?page=${page}&size=${size}`),
  getById: (id) => api.get(`/subscriptions/${id}`),
  cancel: (id) => api.delete(`/subscriptions/${id}`),
};

// ─── Payments ─────────────────────────────────────────────────
export const paymentApi = {
  updateStatus: (subscriptionId, data) =>
    api.put(`/payments/subscriptions/${subscriptionId}`, data),
  getBySubscription: (subscriptionId) =>
    api.get(`/payments/subscriptions/${subscriptionId}`),
};

// ─── Admin Users ──────────────────────────────────────────────
export const userApi = {
  getAllUsers: (page = 0, size = 20) => api.get(`/users?page=${page}&size=${size}`),
  getUserById: (id) => api.get(`/users/${id}`),
};

// ─── Analytics ────────────────────────────────────────────────
export const analyticsApi = {
  getSummary: () => api.get('/analytics/summary'),
};

// ─── Reports ──────────────────────────────────────────────────
export const reportApi = {
  downloadPreparationReport: () =>
    api.get('/reports/preparation', {
      responseType: 'blob',
      headers: { Accept: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' },
    }),
};

// ─── Fruit Items ──────────────────────────────────────────────
export const fruitItemApi = {
  getAll: () => api.get('/fruit-items'),
  create: (data) => api.post('/fruit-items', data),
  update: (id, data) => api.put(`/fruit-items/${id}`, data),
  delete: (id) => api.delete(`/fruit-items/${id}`),
};
