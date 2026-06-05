import api from './api';

/**
 * Service to interact with Spring Boot Admin Analytics endpoints.
 */
const analyticsApi = {
  // Get dashboard KPIs
  getSalesDashboard: (startDate, endDate) => {
    return api.get('/admin/analytics/dashboard', { params: { startDate, endDate } });
  },

  // Get product-wise table breakdown
  getItemWiseSales: (startDate, endDate) => {
    return api.get('/admin/analytics/item-wise', { params: { startDate, endDate } });
  },

  // Get payment breakdown
  getPaymentAnalytics: (startDate, endDate) => {
    return api.get('/admin/analytics/payments', { params: { startDate, endDate } });
  },

  // Get order statuses breakdown
  getOrderAnalytics: (startDate, endDate) => {
    return api.get('/admin/analytics/orders', { params: { startDate, endDate } });
  },

  // Get top 10 selling products
  getTopSellingProducts: (startDate, endDate, limit = 10) => {
    return api.get('/admin/analytics/top-selling', { params: { startDate, endDate, limit } });
  },

  // Get top revenue generating products
  getTopRevenueProducts: (startDate, endDate, limit = 10) => {
    return api.get('/admin/analytics/top-revenue', { params: { startDate, endDate, limit } });
  },

  // Get category-wise sales
  getCategorySales: (startDate, endDate) => {
    return api.get('/admin/analytics/category-sales', { params: { startDate, endDate } });
  },

  // Charts
  getDailySalesChart: (startDate, endDate) => {
    return api.get('/admin/analytics/charts/daily', { params: { startDate, endDate } });
  },

  getWeeklySalesChart: (weeks = 8) => {
    return api.get('/admin/analytics/charts/weekly', { params: { weeks } });
  },

  getMonthlySalesChart: (months = 6) => {
    return api.get('/admin/analytics/charts/monthly', { params: { months } });
  },

  getPaymentMethodDistribution: (startDate, endDate) => {
    return api.get('/admin/analytics/charts/payment-method', { params: { startDate, endDate } });
  },

  // Inventory tracking
  getInventoryTracking: () => {
    return api.get('/admin/analytics/inventory');
  },

  getLowStockAlerts: () => {
    return api.get('/admin/analytics/inventory/low-stock');
  },

  // File exports - retrieves binary files
  exportReport: async (type, startDate, endDate) => {
    const token = localStorage.getItem('drinkmart_token');
    const url = `http://localhost:8080/admin/analytics/export/${type}?startDate=${startDate}&endDate=${endDate}`;
    
    // Fetch using native fetch with Auth header and parse as blob
    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    if (!response.ok) {
      throw new Error(`Export failed with status: ${response.status}`);
    }

    return response.blob();
  }
};

export default analyticsApi;
