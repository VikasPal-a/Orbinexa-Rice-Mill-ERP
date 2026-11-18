import axiosClient from './axiosClient';

export const erpApi = {
  login: (data) => axiosClient.post('/auth/login', data),
  getDashboard: () => axiosClient.get('/dashboard'),

  // Masters
  getParties: (type) => axiosClient.get(`/masters/parties/${type}`),
  saveParty: (data) => axiosClient.post('/masters/parties', data),
  toggleParty: (id) => axiosClient.patch(`/masters/parties/${id}/toggle`),
  getMaterials: () => axiosClient.get('/masters/materials'),
  saveMaterial: (data) => axiosClient.post('/masters/materials', data),
  toggleMaterial: (id) => axiosClient.patch(`/masters/materials/${id}/toggle`),
  getUnits: () => axiosClient.get('/masters/units'),
  saveUnit: (data) => axiosClient.post('/masters/units', data),
  toggleUnit: (id) => axiosClient.patch(`/masters/units/${id}/toggle`),
  getCategories: () => axiosClient.get('/masters/categories'),
  saveCategory: (data) => axiosClient.post('/masters/categories', data),
  toggleCategory: (id) => axiosClient.patch(`/masters/categories/${id}/toggle`),

  // Procurement - Requisitions (PR)
  getRequisitions: () => axiosClient.get('/procurement/requisitions'),
  createRequisition: (data) => axiosClient.post('/procurement/requisitions', data),
  updateRequisition: (id, data) => axiosClient.put(`/procurement/requisitions/${id}`, data),
  deleteRequisition: (id) => axiosClient.delete(`/procurement/requisitions/${id}`),
  approveRequisition: (id) => axiosClient.post(`/procurement/requisitions/${id}/approve`),
  cancelRequisition: (id) => axiosClient.post(`/procurement/requisitions/${id}/cancel`),
  convertRequisitionToPo: (id, data) => axiosClient.post(`/procurement/requisitions/${id}/convert`, data),

  // Procurement - Purchase Orders (PO)
  getPurchaseOrders: () => axiosClient.get('/procurement/orders'),
  createPurchaseOrder: (data) => axiosClient.post('/procurement/orders', data),
  updatePurchaseOrder: (id, data) => axiosClient.put(`/procurement/orders/${id}`, data),
  deletePurchaseOrder: (id) => axiosClient.delete(`/procurement/orders/${id}`),
  approvePurchaseOrder: (id) => axiosClient.post(`/procurement/orders/${id}/approve`),
  cancelPurchaseOrder: (id) => axiosClient.post(`/procurement/orders/${id}/cancel`),

  // Procurement - Goods Receipt (GRN)
  getGrns: () => axiosClient.get('/procurement/grn'),
  receiveGoods: (poId) => axiosClient.post(`/procurement/orders/${poId}/receive`),
  updateGrn: (id, data) => axiosClient.put(`/procurement/grn/${id}`, data),
  deleteGrn: (id) => axiosClient.delete(`/procurement/grn/${id}`),
  performQc: (grnId, accepted) => axiosClient.post(`/procurement/grn/${grnId}/qc?accepted=${accepted}`),

  // Procurement - Invoices & Returns
  getPurchaseInvoices: () => axiosClient.get('/procurement/invoices'),
  createPurchaseInvoice: (grnId) => axiosClient.post(`/procurement/grn/${grnId}/invoice`),
  cancelPurchaseInvoice: (id) => axiosClient.post(`/procurement/invoices/${id}/cancel`),
  getPurchaseReturns: () => axiosClient.get('/procurement/returns'),
  createPurchaseReturn: (data) => axiosClient.post('/procurement/returns', data),

  // Sales (O2C)
  getSalesOrders: () => axiosClient.get('/sales/orders'),
  createSalesOrder: (data) => axiosClient.post('/sales/orders', data),
  approveSalesOrder: (id) => axiosClient.post(`/sales/orders/${id}/approve`),
  cancelSalesOrder: (id) => axiosClient.post(`/sales/orders/${id}/cancel`),
  getChallans: () => axiosClient.get('/sales/challans'),
  deliverSalesOrder: (soId) => axiosClient.post(`/sales/orders/${soId}/deliver`),
  getSalesInvoices: () => axiosClient.get('/sales/invoices'),
  createSalesInvoice: (dcId) => axiosClient.post(`/sales/challans/${dcId}/invoice`),
  cancelSalesInvoice: (id) => axiosClient.post(`/sales/invoices/${id}/cancel`),

  // Inventory & Production
  getStock: () => axiosClient.get('/inventory/stock'),
  getStockLedger: () => axiosClient.get('/inventory/ledger'),
  adjustStock: (data) => axiosClient.post('/inventory/adjust', data),
  getProductionOrders: () => axiosClient.get('/inventory/production'),
  createProductionOrder: (data) => axiosClient.post('/inventory/production', data),
  cancelProductionOrder: (id) => axiosClient.post(`/inventory/production/${id}/cancel`),

  // Accounting
  getVouchers: () => axiosClient.get('/accounting/vouchers'),
  createVoucher: (data) => axiosClient.post('/accounting/vouchers', data),
  cancelVoucher: (id) => axiosClient.post(`/accounting/vouchers/${id}/cancel`),
  getJournals: () => axiosClient.get('/accounting/journals'),
  getFinancialSummary: () => axiosClient.get('/accounting/summary'),

  // Reports
  getReports: () => axiosClient.get('/reports'),
  runReport: (data) => axiosClient.post('/reports/run', data),

  // Admin
  getUsers: () => axiosClient.get('/admin/users'),
  createUser: (data) => axiosClient.post('/admin/users', data),
  toggleUser: (id) => axiosClient.patch(`/admin/users/${id}/toggle`),
  getRoles: () => axiosClient.get('/admin/roles'),
  getAuditLogs: () => axiosClient.get('/admin/audit')
};
