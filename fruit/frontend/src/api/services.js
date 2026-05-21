import api from './axiosInstance';

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  me: () => api.get('/auth/me'),
};

export const fruitBoxApi = {
  getAll: (page = 0, size = 20) => api.get(`/fruit-boxes?page=${page}&size=${size}`),
  getById: (id) => api.get(`/fruit-boxes/${id}`),
  create: (data) => api.post('/fruit-boxes', data),
  update: (id, data) => api.put(`/fruit-boxes/${id}`, data),
  deactivate: (id) => api.put(`/fruit-boxes/${id}/deactivate`),
};

export const subscriptionApi = {
  create: (data) => api.post('/subscriptions/subscribe', data),
  getMySubscriptions: (page = 0, size = 10) =>
    api.get(`/subscriptions/my-subscriptions?page=${page}&size=${size}`),
  getAllSubscriptions: (page = 0, size = 20) =>
    api.get(`/subscriptions/admin/all?page=${page}&size=${size}`),
  cancel: (id) => api.put(`/subscriptions/${id}/cancel`),
};

export const orderApi = {
  getMyOrders: (page = 0, size = 20) =>
    api.get(`/orders/my-orders?page=${page}&size=${size}`),
  getAllOrders: (page = 0, size = 20) =>
    api.get(`/orders/admin/all?page=${page}&size=${size}`),
};

export const notificationApi = {
  getMyNotifications: (page = 0, size = 20) =>
    api.get(`/notifications?page=${page}&size=${size}`),
  markAsRead: (id) => api.put(`/notifications/${id}/read`),
};

export const userApi = {
  getAllUsers: (page = 0, size = 20) =>
    api.get(`/admin/users?page=${page}&size=${size}`),
  getUserById: (id) =>
    api.get(`/admin/users/${id}`),
};

export const analyticsApi = {
  getSummary: () => api.get('/admin/analytics/summary'),
  getSubscriptionChart: () => api.get('/admin/analytics/subscriptions-chart'),
  getOrderStats: () => api.get('/admin/analytics/orders'),
};

export const reportApi = {
  downloadPreparationReport: () =>
    api.get('/admin/reports/preparation', {
      responseType: 'blob',
      headers: { Accept: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' },
    }),
};

export const paymentApi = {
  updateStatus: (subscriptionId, data) =>
    api.put(`/payments/subscriptions/${subscriptionId}/status`, data),
  getBySubscription: (subscriptionId) =>
    api.get(`/payments/subscriptions/${subscriptionId}`),
  getPending: (page = 0, size = 20) =>
    api.get(`/payments/admin/pending?page=${page}&size=${size}`),
};

export const adminDashboardApi = {
  getStats: () => api.get('/admin/dashboard/stats'),
  getTodaysOrders: () => api.get('/admin/dashboard/orders/today'),
  markOrderPaid: (orderId) => api.put(`/admin/dashboard/orders/${orderId}/pay`),
};
