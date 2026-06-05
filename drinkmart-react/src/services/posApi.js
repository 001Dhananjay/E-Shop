import api from './api';

/**
 * Service to interact with Spring Boot POS and Audit Log endpoints.
 */
const posApi = {
  // Process an offline POS checkout sale
  createPosSale: (saleRequest) => {
    return api.post('/admin/pos/sale', saleRequest);
  },

  // Get all stock audit logs
  getAuditLogs: () => {
    return api.get('/admin/stock/audit-logs');
  },

  // Get stock audit logs for a specific product
  getProductAuditLogs: (productId) => {
    return api.get(`/admin/stock/audit-logs/product/${productId}`);
  }
};

export default posApi;
