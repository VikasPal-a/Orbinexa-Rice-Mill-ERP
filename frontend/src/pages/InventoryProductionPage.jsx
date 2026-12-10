import React, { useEffect, useState, useMemo, useCallback } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Alert, Chip, Grid, TextField, MenuItem } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { ErpDataGrid } from '../components/ErpDataGrid';
import { useServerGrid } from '../hooks/useServerGrid';
import { erpApi } from '../api/erpApi';

export const InventoryProductionPage = () => {
  const [stock, setStock] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const prodGrid = useServerGrid(erpApi.getProductionOrdersPaged, { status: '' }, 10);
  const ledgerGrid = useServerGrid(erpApi.getStockLedgerPaged, { transactionType: '' }, 10);

  const loadStock = useCallback(async () => {
    try {
      const s = await erpApi.getStock();
      setStock(s || []);
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  }, []);

  useEffect(() => { loadStock(); }, [loadStock]);

  const refreshAll = () => {
    loadStock();
    prodGrid.refresh();
    ledgerGrid.refresh();
  };

  const getTypeChipColor = (type) => {
    switch (type) {
      case 'GRN_IN': case 'MILLS_PROD_IN': case 'SALES_RETURN': return 'success';
      case 'DC_OUT': case 'MILLS_PROD_OUT': case 'PURCHASE_RETURN': return 'error';
      default: return 'default';
    }
  };

  const prodCols = useMemo(() => [
    { headerName: 'Prod No', field: 'prodNo', cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'prodDate', maxWidth: 115 },
    { headerName: 'Paddy (Kg)', field: 'paddyQty', type: 'numericColumn' },
    { headerName: 'Rice (Kg)', field: 'riceQty', type: 'numericColumn' },
    { headerName: 'Bran (Kg)', field: 'branQty', type: 'numericColumn' },
    { headerName: 'Husk (Kg)', field: 'huskQty', type: 'numericColumn' },
    { headerName: 'Status', field: 'status', maxWidth: 120, cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'DONE' ? 'success' : 'error'} /> },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      maxWidth: 120,
      cellRenderer: (p) => p.data.status === 'DONE' ? (
        <Button size="small" color="error" variant="outlined" onClick={async () => { await erpApi.cancelProductionOrder(p.data.id); refreshAll(); }}>
          Cancel
        </Button>
      ) : null
    }
  ], []);

  const ledgerCols = useMemo(() => [
    { headerName: 'Time', field: 'createdAt', minWidth: 130, valueFormatter: (p) => p.value ? String(p.value).replace('T', ' ').slice(0, 16) : '-' },
    { headerName: 'Movement Type', field: 'transactionType', minWidth: 135, cellRenderer: (p) => <Chip size="small" label={p.value || 'MOVEMENT'} color={getTypeChipColor(p.value)} /> },
    { headerName: 'Material', valueGetter: (p) => p.data.material?.name || '-', cellStyle: { fontWeight: 600 } },
    {
      headerName: 'Qty Delta',
      field: 'quantityDelta',
      maxWidth: 110,
      cellRenderer: (p) => (
        <Typography variant="body2" fontWeight={700} color={Number(p.value) >= 0 ? 'success.main' : 'error.main'}>
          {Number(p.value) >= 0 ? `+${p.value}` : p.value}
        </Typography>
      )
    },
    { headerName: 'Reference Doc', field: 'referenceNo', minWidth: 145 },
    { headerName: 'Party', valueGetter: (p) => p.data.partyName || '-' },
    { headerName: 'Warehouse', valueGetter: (p) => p.data.warehouseName || 'Main Warehouse' },
    { headerName: 'Vehicle No', valueGetter: (p) => p.data.vehicleNumber || '-' },
    { headerName: 'Remarks', valueGetter: (p) => p.data.remarks || '-', flex: 1.5 }
  ], []);

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Typography variant="h5" fontWeight={600}>Inventory & Rice Milling Production</Typography>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}

      <Card variant="outlined"><CardContent>
        <Typography variant="h6" gutterBottom>Current Stock Balances</Typography>
        <Grid container spacing={1.5}>
          {stock.map((s) => (
            <Grid item xs={6} sm={3} key={s.materialId}>
              <Box sx={{ p: 1.5, bgcolor: '#f3f6f2', borderRadius: 1.5, border: '1px solid #d8dfd5' }}>
                <Typography variant="caption" color="text.secondary">{s.name}</Typography>
                <Typography variant="h6" color="primary" fontWeight={700}>
                  {Number(s.balance || 0).toLocaleString('en-IN')} {s.unit || 'Kg'}
                </Typography>
              </Box>
            </Grid>
          ))}
        </Grid>
      </CardContent></Card>

      <Card variant="outlined"><CardContent>
        <Typography variant="h6" gutterBottom>New Milling Production Order</Typography>
        <DynamicFormikForm
          inline
          fields={[
            { name: 'paddyQty', label: 'Paddy Input (Kg)', type: 'number' },
            { name: 'riceQty', label: 'Milled Rice Output (Kg)', type: 'number' },
            { name: 'branQty', label: 'Rice Bran (Kg)', type: 'number' },
            { name: 'huskQty', label: 'Husk (Kg)', type: 'number' }
          ]}
          initialValues={{ paddyQty: '', riceQty: 0, branQty: 0, huskQty: 0 }}
          validationSchema={Yup.object({ paddyQty: Yup.number().moreThan(0).required(), riceQty: Yup.number().min(0).required(), branQty: Yup.number().min(0).required(), huskQty: Yup.number().min(0).required() })}
          onSubmit={async (vals, { resetForm }) => {
            try {
              await erpApi.createProductionOrder({ paddyQty: Number(vals.paddyQty), riceQty: Number(vals.riceQty), branQty: Number(vals.branQty), huskQty: Number(vals.huskQty) });
              setMsg({ type: 'success', text: 'Milling production saved to Inventory Ledger' });
              resetForm();
              refreshAll();
            } catch (e) { setMsg({ type: 'error', text: e.response?.data?.message || e.message }); }
          }}
          submitLabel="Produce"
        />
      </CardContent></Card>

      <Card variant="outlined"><CardContent>
        <ErpDataGrid
          title="Production Orders"
          rowData={prodGrid.rows}
          columnDefs={prodCols}
          exportFileName="production-orders"
          serverSide
          page={prodGrid.page}
          pageSize={prodGrid.size}
          totalElements={prodGrid.totalElements}
          totalPages={prodGrid.totalPages}
          onPageChange={prodGrid.setPage}
          onPageSizeChange={prodGrid.setSize}
          searchValue={prodGrid.search}
          onSearchChange={prodGrid.setSearch}
          filterControls={
            <TextField select size="small" label="Status" value={prodGrid.filters.status || ''} onChange={(e) => prodGrid.setFilter('status', e.target.value)} sx={{ width: 130 }}>
              <MenuItem value="">All</MenuItem>
              <MenuItem value="DONE">DONE</MenuItem>
              <MenuItem value="CANCELLED">CANCELLED</MenuItem>
            </TextField>
          }
        />
      </CardContent></Card>

      <Card variant="outlined"><CardContent>
        <ErpDataGrid
          title="Complete Inventory Movement Ledger (P2P + Milling + O2C)"
          rowData={ledgerGrid.rows}
          columnDefs={ledgerCols}
          exportFileName="inventory-ledger"
          serverSide
          page={ledgerGrid.page}
          pageSize={ledgerGrid.size}
          totalElements={ledgerGrid.totalElements}
          totalPages={ledgerGrid.totalPages}
          onPageChange={ledgerGrid.setPage}
          onPageSizeChange={ledgerGrid.setSize}
          searchValue={ledgerGrid.search}
          onSearchChange={ledgerGrid.setSearch}
          filterControls={
            <TextField select size="small" label="Movement Type" value={ledgerGrid.filters.transactionType || ''} onChange={(e) => ledgerGrid.setFilter('transactionType', e.target.value)} sx={{ width: 165 }}>
              <MenuItem value="">All Movements</MenuItem>
              <MenuItem value="GRN_IN">GRN_IN (Purchase)</MenuItem>
              <MenuItem value="DC_OUT">DC_OUT (Sales Dispatch)</MenuItem>
              <MenuItem value="MILLS_PROD_IN">MILLS_PROD_IN</MenuItem>
              <MenuItem value="MILLS_PROD_OUT">MILLS_PROD_OUT</MenuItem>
              <MenuItem value="PURCHASE_RETURN">PURCHASE_RETURN</MenuItem>
              <MenuItem value="SALES_RETURN">SALES_RETURN</MenuItem>
              <MenuItem value="ADJUSTMENT">ADJUSTMENT</MenuItem>
            </TextField>
          }
        />
      </CardContent></Card>
    </Box>
  );
};
