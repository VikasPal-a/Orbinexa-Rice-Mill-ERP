import React, { useEffect, useState } from 'react';
import { Card, CardContent, Grid, Typography, Alert, Box } from '@mui/material';
import { erpApi } from '../api/erpApi';

const fmt = (val) => Number(val || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 });

export const DashboardPage = () => {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => { erpApi.getDashboard().then(setData).catch((e) => setError(e.message)); }, []);
  if (error) return <Alert severity="error">{error}</Alert>;
  if (!data) return <Typography>Loading dashboard...</Typography>;

  const kpis = [
    { label: 'Total Purchases', value: `₹${fmt(data.totalPurchases)}` },
    { label: 'Supplier Pending Pay', value: `₹${fmt(data.pendingPayments)}` },
    { label: 'Total Sales (Incl. GST)', value: `₹${fmt(data.totalSales)}` },
    { label: 'Customer Pending Collect', value: `₹${fmt(data.pendingCollections)}` },
    { label: 'Orders Waiting Approval', value: data.pendingOrders },
    { label: 'Receipts Waiting QC', value: data.pendingQc }
  ];

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Executive Overview</Typography>
        <Grid container spacing={2}>{kpis.map((k) => (<Grid item xs={12} sm={6} md={4} key={k.label}><Box sx={{ p: 2, borderRadius: 2, bgcolor: '#f3f6f2' }}><Typography variant="caption" color="text.secondary">{k.label}</Typography><Typography variant="h5" color="primary" fontWeight={700}>{k.value}</Typography></Box></Grid>))}</Grid>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Current Warehouse Stock</Typography>
        <Grid container spacing={2}>{(data.stock || []).map((s) => (<Grid item xs={6} sm={3} key={s.materialId}><Box sx={{ p: 2, border: '1px solid #d8dfd5', borderRadius: 2 }}><Typography variant="body2" color="text.secondary">{s.name}</Typography><Typography variant="h6" color="primary" fontWeight={700}>{fmt(s.balance)} {s.unit || 'Kg'}</Typography></Box></Grid>))}</Grid>
      </CardContent></Card>
    </Box>
  );
};
