import React, { useEffect, useState, useCallback, useMemo } from 'react';
import {
  Box,
  Button,
  Card,
  CardContent,
  Typography,
  Alert,
  Chip,
  Stack,
  Tabs,
  Tab,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  MenuItem,
  IconButton,
  Tooltip,
  Grid
} from '@mui/material';
import ShoppingBagIcon from '@mui/icons-material/ShoppingBag';
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import ReceiptIcon from '@mui/icons-material/Receipt';
import AssignmentReturnIcon from '@mui/icons-material/AssignmentReturn';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import { ErpDataGrid } from '../components/ErpDataGrid';
import { useServerGrid } from '../hooks/useServerGrid';
import { erpApi } from '../api/erpApi';
import { useAuth } from '../context/AuthContext';

const fmt = (val) => Number(val || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

export const SalesPage = () => {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState('SO');

  const [customers, setCustomers] = useState([]);
  const [materials, setMaterials] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  // Server-side indexed grids for all 4 O2C tabs
  const soGrid = useServerGrid(erpApi.getSalesOrdersPaged, { status: '' }, 10);
  const dcGrid = useServerGrid(erpApi.getChallansPaged, { status: '' }, 10);
  const siGrid = useServerGrid(erpApi.getSalesInvoicesPaged, { status: '' }, 10);
  const srtGrid = useServerGrid(erpApi.getSalesReturnsPaged, {}, 10);

  const emptyOrderForm = {
    id: null,
    soNo: '',
    partyId: '',
    customerPoNo: '',
    expectedDeliveryDate: '',
    paymentTerms: 'Net 15 Days',
    placeOfSupply: 'Uttar Pradesh',
    shippingAddress: '',
    brokerName: '',
    freightTerms: 'Ex-Mill (To Pay)',
    remarks: '',
    materialId: '',
    quantity: '',
    bagCount: '',
    packagingType: '50 Kg Jute Bag',
    rate: '',
    discountPercent: '0',
    gstRate: '5'
  };
  const [soForm, setSoForm] = useState(emptyOrderForm);

  const [dispatchOpen, setDispatchOpen] = useState(false);
  const [dispatchData, setDispatchData] = useState({
    soId: null,
    soNo: '',
    customerName: '',
    vehicleNumber: '',
    driverName: '',
    driverPhone: '',
    transporterName: '',
    lrNumber: '',
    ewayBillNo: '',
    grossWeight: '',
    tareWeight: '',
    netWeight: '',
    bagCount: '',
    warehouseName: 'Main Warehouse',
    remarks: ''
  });

  const [invOpen, setInvOpen] = useState(false);
  const [invData, setInvData] = useState({
    dcId: null,
    dcNo: '',
    customerName: '',
    customerGstin: '',
    placeOfSupply: '',
    freightCharges: '0',
    dueDate: ''
  });

  // Sales Return (Create & Edit)
  const [retOpen, setRetOpen] = useState(false);
  const [retData, setRetData] = useState({ isEdit: false, id: null, invoiceId: null, invoiceNo: '', materialName: '', quantity: '', reason: '' });

  const [deleteConfirm, setDeleteConfirm] = useState({ open: false, id: null, code: '' });

  const loadAll = useCallback(async () => {
    try {
      const [cus, mats] = await Promise.all([
        erpApi.getParties('CUSTOMER').catch(() => []),
        erpApi.getMaterials().catch(() => [])
      ]);
      setCustomers(cus || []);
      setMaterials(mats || []);

      setSoForm((prev) => ({
        ...prev,
        partyId: prev.partyId || cus?.[0]?.id || '',
        materialId: prev.materialId || mats?.[1]?.id || mats?.[0]?.id || '',
        placeOfSupply: prev.placeOfSupply || cus?.[0]?.state || 'Uttar Pradesh',
        shippingAddress: prev.shippingAddress || cus?.[0]?.address || ''
      }));
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to load O2C data' });
    }
  }, []);

  const refreshGrids = useCallback(() => {
    soGrid.refresh();
    dcGrid.refresh();
    siGrid.refresh();
    srtGrid.refresh();
  }, [soGrid, dcGrid, siGrid, srtGrid]);

  useEffect(() => { loadAll(); }, [loadAll]);

  const runAction = async (fn, text) => {
    try {
      await fn();
      setMsg({ type: 'success', text });
      refreshGrids();
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || e.message || 'Action failed' });
    }
  };

  const handleCustomerChange = (partyId) => {
    const cus = customers.find((c) => Number(c.id) === Number(partyId));
    setSoForm((prev) => ({
      ...prev,
      partyId,
      placeOfSupply: cus?.state || prev.placeOfSupply || 'Uttar Pradesh',
      paymentTerms: cus?.paymentTerms || prev.paymentTerms,
      shippingAddress: cus?.address || ''
    }));
  };

  const handleSubmitSalesOrder = async (e) => {
    e.preventDefault();
    if (!soForm.partyId || !soForm.materialId || !soForm.quantity || !soForm.rate) {
      setMsg({ type: 'error', text: 'Customer, Material, Quantity and Rate are required' });
      return;
    }
    const payload = {
      partyId: Number(soForm.partyId),
      customerPoNo: soForm.customerPoNo || null,
      expectedDeliveryDate: soForm.expectedDeliveryDate || null,
      paymentTerms: soForm.paymentTerms || null,
      placeOfSupply: soForm.placeOfSupply || null,
      shippingAddress: soForm.shippingAddress || null,
      brokerName: soForm.brokerName || null,
      freightTerms: soForm.freightTerms || null,
      remarks: soForm.remarks || null,
      lines: [
        {
          materialId: Number(soForm.materialId),
          quantity: Number(soForm.quantity),
          rate: Number(soForm.rate),
          bagCount: soForm.bagCount ? Number(soForm.bagCount) : null,
          packagingType: soForm.packagingType || null,
          discountPercent: Number(soForm.discountPercent || 0),
          gstRate: Number(soForm.gstRate || 0)
        }
      ]
    };
    const isEdit = Boolean(soForm.id);
    await runAction(async () => {
      if (isEdit) await erpApi.updateSalesOrder(soForm.id, payload);
      else await erpApi.createSalesOrder(payload);
      setSoForm({
        ...emptyOrderForm,
        partyId: customers[0]?.id || '',
        materialId: materials[1]?.id || materials[0]?.id || '',
        placeOfSupply: customers[0]?.state || 'Uttar Pradesh'
      });
    }, isEdit ? `Sales Order ${soForm.soNo} updated` : 'Sales Order created successfully');
  };

  const handleEditSo = (so) => {
    const first = so.lines?.[0] || {};
    setSoForm({
      id: so.id,
      soNo: so.soNo,
      partyId: so.customer?.id || '',
      customerPoNo: so.customerPoNo || '',
      expectedDeliveryDate: so.expectedDeliveryDate || '',
      paymentTerms: so.paymentTerms || 'Net 15 Days',
      placeOfSupply: so.placeOfSupply || so.customer?.state || 'Uttar Pradesh',
      shippingAddress: so.shippingAddress || '',
      brokerName: so.brokerName || '',
      freightTerms: so.freightTerms || 'Ex-Mill (To Pay)',
      remarks: so.remarks || '',
      materialId: first.material?.id || '',
      quantity: first.quantity || '',
      bagCount: first.bagCount || '',
      packagingType: first.packagingType || '50 Kg Jute Bag',
      rate: first.rate || '',
      discountPercent: first.discountPercent ?? '0',
      gstRate: first.gstRate ?? '5'
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const openDispatchDialog = (so) => {
    const first = so.lines?.[0] || {};
    setDispatchData({
      soId: so.id,
      soNo: so.soNo,
      customerName: so.customer?.name || '',
      vehicleNumber: '',
      driverName: '',
      driverPhone: '',
      transporterName: '',
      lrNumber: '',
      ewayBillNo: '',
      grossWeight: '',
      tareWeight: '',
      netWeight: first.quantity || '',
      bagCount: first.bagCount || '',
      warehouseName: 'Main Warehouse',
      remarks: ''
    });
    setDispatchOpen(true);
  };

  const handleDispatchWeightChange = (gross, tare) => {
    let net = dispatchData.netWeight;
    if (gross !== '' && tare !== '') {
      const g = Number(gross), t = Number(tare);
      if (!isNaN(g) && !isNaN(t)) net = g - t > 0 ? (g - t).toFixed(3) : '0';
    }
    setDispatchData((p) => ({ ...p, grossWeight: gross, tareWeight: tare, netWeight: net }));
  };

  const handleExecuteDispatch = () => {
    const { soId, soNo, ...rest } = dispatchData;
    setDispatchOpen(false);
    runAction(async () => {
      await erpApi.deliverSalesOrder(soId, {
        ...rest,
        grossWeight: rest.grossWeight ? Number(rest.grossWeight) : null,
        tareWeight: rest.tareWeight ? Number(rest.tareWeight) : null,
        netWeight: rest.netWeight ? Number(rest.netWeight) : null,
        bagCount: rest.bagCount ? Number(rest.bagCount) : null
      });
      setTab('DC');
    }, `Delivery Challan generated for ${soNo} & Inventory Stock deducted`);
  };

  const openInvoiceDialog = (dc) => {
    setInvData({
      dcId: dc.id,
      dcNo: dc.dcNo,
      customerName: dc.salesOrder?.customer?.name || '',
      customerGstin: dc.salesOrder?.customer?.gstNumber || 'Unregistered',
      placeOfSupply: dc.salesOrder?.placeOfSupply || dc.salesOrder?.customer?.state || 'Uttar Pradesh',
      freightCharges: '0',
      dueDate: new Date(Date.now() + 15 * 86400000).toISOString().split('T')[0]
    });
    setInvOpen(true);
  };

  const handleExecuteInvoice = () => {
    const { dcId, dcNo, freightCharges, dueDate } = invData;
    setInvOpen(false);
    runAction(async () => {
      await erpApi.createSalesInvoice(dcId, { freightCharges: Number(freightCharges || 0), dueDate: dueDate || null });
      setTab('SI');
    }, `GST Tax Invoice posted for ${dcNo}. Collection tracked in Finance & Accounts.`);
  };

  const openReturnDialog = (inv) => {
    const first = inv.deliveryChallan?.lines?.[0] || {};
    setRetData({
      isEdit: false,
      id: null,
      invoiceId: inv.id,
      invoiceNo: inv.invoiceNo,
      materialName: first.material?.name || '',
      quantity: '',
      reason: ''
    });
    setRetOpen(true);
  };

  const openEditReturnDialog = (ret) => {
    setRetData({
      isEdit: true,
      id: ret.id,
      invoiceId: ret.salesInvoice?.id,
      invoiceNo: ret.salesInvoice?.invoiceNo || '',
      materialName: ret.material?.name || '',
      quantity: ret.quantity,
      reason: ret.reason || ''
    });
    setRetOpen(true);
  };

  const handleExecuteReturn = () => {
    if (!retData.quantity || Number(retData.quantity) <= 0) {
      setMsg({ type: 'error', text: 'Enter positive return quantity' });
      return;
    }
    setRetOpen(false);
    if (retData.isEdit) {
      runAction(() => erpApi.updateSalesReturn(retData.id, {
        invoiceId: retData.invoiceId,
        quantity: Number(retData.quantity),
        reason: retData.reason
      }), 'Sales Return updated & Inventory/GL adjusted');
    } else {
      runAction(async () => {
        await erpApi.createSalesReturn({
          invoiceId: retData.invoiceId,
          quantity: Number(retData.quantity),
          reason: retData.reason
        });
        setTab('RETURN');
      }, 'Sales Return created & Stock restored in Inventory');
    }
  };

  const selectedCustomer = customers.find((c) => Number(c.id) === Number(soForm.partyId));

  // AG Grid Column Definitions
  const soCols = useMemo(() => [
    { headerName: 'SO No', field: 'soNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'orderDate', maxWidth: 105 },
    {
      headerName: 'Customer (PO / Broker)',
      minWidth: 170,
      valueGetter: (p) => `${p.data.customer?.name || ''}${p.data.customerPoNo ? ` [PO:${p.data.customerPoNo}]` : ''}${p.data.brokerName ? ` (${p.data.brokerName})` : ''}`
    },
    { headerName: 'Place of Supply', valueGetter: (p) => p.data.placeOfSupply || p.data.customer?.state || '-', maxWidth: 130 },
    {
      headerName: 'Items / Bags / GST%',
      flex: 1.5,
      minWidth: 200,
      valueGetter: (p) => (p.data.lines || []).map((l) => `${l.material?.name}: ${l.quantity} Kg (${l.bagCount || '-'} Bags) @ ₹${l.rate} | GST ${l.gstRate || 0}%`).join(', ')
    },
    {
      headerName: 'Status',
      field: 'status',
      maxWidth: 110,
      cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'APPROVED' ? 'success' : p.value === 'DELIVERED' ? 'info' : 'default'} />
    },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 220,
      cellRenderer: (p) => (
        <Stack direction="row" spacing={0.5} alignItems="center">
          {p.data.status === 'DRAFT' && (
            <>
              <Tooltip title="Edit"><IconButton size="small" color="primary" onClick={() => handleEditSo(p.data)}><EditIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
              <Button size="small" variant="outlined" color="success" onClick={() => runAction(() => erpApi.approveSalesOrder(p.data.id), `SO ${p.data.soNo} Approved`)}>Approve</Button>
              <Button size="small" variant="outlined" color="warning" onClick={() => runAction(() => erpApi.cancelSalesOrder(p.data.id), `SO ${p.data.soNo} Cancelled`)}>Cancel</Button>
              <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => setDeleteConfirm({ open: true, id: p.data.id, code: p.data.soNo })}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
            </>
          )}
          {p.data.status === 'APPROVED' && (
            <Button size="small" variant="contained" startIcon={<LocalShippingIcon sx={{ fontSize: 14 }} />} onClick={() => openDispatchDialog(p.data)}>
              Dispatch (DC)
            </Button>
          )}
          {p.data.status === 'CANCELLED' && (
            <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => setDeleteConfirm({ open: true, id: p.data.id, code: p.data.soNo })}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
          )}
        </Stack>
      )
    }
  ], []);

  const dcCols = useMemo(() => [
    { headerName: 'DC No', field: 'dcNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'deliveryDate', maxWidth: 105 },
    { headerName: 'SO Ref', valueGetter: (p) => p.data.salesOrder?.soNo || '-', minWidth: 130 },
    { headerName: 'Customer', valueGetter: (p) => p.data.salesOrder?.customer?.name || '-', minWidth: 140 },
    { headerName: 'Vehicle / Transporter', valueGetter: (p) => `${p.data.vehicleNumber || '-'} ${p.data.transporterName ? `(${p.data.transporterName})` : ''}`, minWidth: 150 },
    { headerName: 'E-Way Bill / LR', valueGetter: (p) => `EWB: ${p.data.ewayBillNo || '-'} | LR: ${p.data.lrNumber || '-'}`, minWidth: 150 },
    { headerName: 'Net Wt / Bags', valueGetter: (p) => `${p.data.netWeight || '-'} Kg (${p.data.bagCount || '-'} Bags)`, maxWidth: 140 },
    { headerName: 'Status', field: 'status', maxWidth: 110, cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'INVOICED' ? 'success' : 'info'} /> },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 160,
      cellRenderer: (p) => p.data.status === 'DELIVERED' ? (
        <Button size="small" variant="contained" onClick={() => openInvoiceDialog(p.data)}>Generate GST Invoice</Button>
      ) : null
    }
  ], []);

  const siCols = useMemo(() => [
    { headerName: 'Invoice No', field: 'invoiceNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'invoiceDate', maxWidth: 105 },
    { headerName: 'Customer (GSTIN)', minWidth: 160, valueGetter: (p) => `${p.data.customer?.name || ''} (${p.data.customerGstin || p.data.customer?.gstNumber || 'N/A'})` },
    { headerName: 'Supply / Place', minWidth: 130, valueGetter: (p) => `${p.data.supplyType || 'INTRA_STATE'} (${p.data.placeOfSupply || '-'})` },
    { headerName: 'EWB / Vehicle', minWidth: 130, valueGetter: (p) => p.data.ewayBillNo || p.data.vehicleNumber || '-' },
    { headerName: 'Taxable (₹)', field: 'taxableAmount', maxWidth: 105, valueFormatter: (p) => `₹${fmt(p.value)}` },
    {
      headerName: 'GST Split',
      minWidth: 135,
      valueGetter: (p) => p.data.supplyType === 'INTER_STATE'
        ? `IGST: ₹${fmt(p.data.igstAmount)}`
        : `C: ₹${fmt(p.data.cgstAmount)} | S: ₹${fmt(p.data.sgstAmount)}`
    },
    { headerName: 'Grand Total', field: 'totalAmount', maxWidth: 115, cellStyle: { fontWeight: 700 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Status', field: 'status', maxWidth: 105, cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'POSTED' ? 'success' : 'error'} /> },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 160,
      cellRenderer: (p) => p.data.status === 'POSTED' ? (
        <Stack direction="row" spacing={0.5}>
          <Button size="small" variant="outlined" color="secondary" onClick={() => openReturnDialog(p.data)}>Return</Button>
          {Number(p.data.paidAmount || 0) === 0 && (
            <Button size="small" color="error" onClick={() => runAction(() => erpApi.cancelSalesInvoice(p.data.id), 'Invoice Reversed')}>Cancel</Button>
          )}
        </Stack>
      ) : null
    }
  ], []);

  const srtCols = useMemo(() => [
    { headerName: 'Return No', field: 'returnNo', minWidth: 145, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'returnDate', maxWidth: 105 },
    { headerName: 'Invoice Ref', valueGetter: (p) => p.data.salesInvoice?.invoiceNo || '-', minWidth: 140 },
    { headerName: 'Customer', valueGetter: (p) => p.data.salesInvoice?.customer?.name || '-', minWidth: 150 },
    { headerName: 'Material', valueGetter: (p) => p.data.material?.name || '-' },
    { headerName: 'Qty', field: 'quantity', maxWidth: 95 },
    { headerName: 'Credit Amt (₹)', field: 'amount', cellStyle: { fontWeight: 600 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Reason', valueGetter: (p) => p.data.reason || '-' },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      maxWidth: 95,
      cellRenderer: (p) => (
        <Tooltip title="Edit Sales Return">
          <IconButton size="small" color="primary" onClick={() => openEditReturnDialog(p.data)}>
            <EditIcon sx={{ fontSize: 16 }} />
          </IconButton>
        </Tooltip>
      )
    }
  ], []);

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Typography variant="h5" fontWeight={600}>
        Order-to-Cash (O2C) — Rice Dispatch & GST Billing
      </Typography>

      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}

      <Tabs value={tab} onChange={(e, val) => setTab(val)} variant="scrollable" scrollButtons="auto" sx={{ borderBottom: 1, borderColor: 'divider' }}>
        <Tab icon={<ShoppingBagIcon fontSize="small" />} iconPosition="start" label={`Sales Orders (${soGrid.totalElements})`} value="SO" />
        <Tab icon={<LocalShippingIcon fontSize="small" />} iconPosition="start" label={`Delivery Challans (${dcGrid.totalElements})`} value="DC" />
        <Tab icon={<ReceiptIcon fontSize="small" />} iconPosition="start" label={`GST Tax Invoices (${siGrid.totalElements})`} value="SI" />
        <Tab icon={<AssignmentReturnIcon fontSize="small" />} iconPosition="start" label={`Sales Returns (${srtGrid.totalElements})`} value="RETURN" />
      </Tabs>

      {tab === 'SO' && (
        <Stack spacing={2}>
          {hasPermission('SO') && (
            <Card variant="outlined"><CardContent>
              <Typography variant="h6" gutterBottom>
                {soForm.id ? `Edit Sales Order: ${soForm.soNo}` : 'New Sales Order (Industry GST & Dispatch Details)'}
              </Typography>
              <Box component="form" onSubmit={handleSubmitSalesOrder}>
                <Grid container spacing={1.5}>
                  <Grid item xs={12} sm={4}>
                    <TextField
                      select label="Customer / Wholesaler" value={soForm.partyId}
                      onChange={(e) => handleCustomerChange(e.target.value)} fullWidth required
                      helperText={selectedCustomer ? `GSTIN: ${selectedCustomer.gstNumber || 'N/A'} | State: ${selectedCustomer.state || 'N/A'}` : ''}
                    >
                      {customers.map((c) => (<MenuItem key={c.id} value={c.id}>{c.name} ({c.city || c.code})</MenuItem>))}
                    </TextField>
                  </Grid>
                  <Grid item xs={12} sm={4}>
                    <TextField label="Buyer PO / Reference No" value={soForm.customerPoNo} onChange={(e) => setSoForm({ ...soForm, customerPoNo: e.target.value })} fullWidth />
                  </Grid>
                  <Grid item xs={12} sm={4}>
                    <TextField label="Place of Supply (State)" value={soForm.placeOfSupply} onChange={(e) => setSoForm({ ...soForm, placeOfSupply: e.target.value })} fullWidth helperText="Same state = CGST+SGST, Other = IGST" />
                  </Grid>
                  <Grid item xs={12} sm={3}>
                    <TextField label="Expected Dispatch Date" type="date" InputLabelProps={{ shrink: true }} value={soForm.expectedDeliveryDate} onChange={(e) => setSoForm({ ...soForm, expectedDeliveryDate: e.target.value })} fullWidth />
                  </Grid>
                  <Grid item xs={12} sm={3}>
                    <TextField select label="Payment Terms" value={soForm.paymentTerms} onChange={(e) => setSoForm({ ...soForm, paymentTerms: e.target.value })} fullWidth>
                      <MenuItem value="Advance">100% Advance</MenuItem>
                      <MenuItem value="COD">Cash on Delivery</MenuItem>
                      <MenuItem value="Net 15 Days">Net 15 Days</MenuItem>
                      <MenuItem value="Net 30 Days">Net 30 Days</MenuItem>
                    </TextField>
                  </Grid>
                  <Grid item xs={12} sm={3}>
                    <TextField label="Broker / Dalal Name" value={soForm.brokerName} onChange={(e) => setSoForm({ ...soForm, brokerName: e.target.value })} fullWidth />
                  </Grid>
                  <Grid item xs={12} sm={3}>
                    <TextField select label="Freight Terms" value={soForm.freightTerms} onChange={(e) => setSoForm({ ...soForm, freightTerms: e.target.value })} fullWidth>
                      <MenuItem value="Ex-Mill (To Pay)">Ex-Mill (Buyer Pays)</MenuItem>
                      <MenuItem value="FOR (Mill Paid)">FOR (Mill Paid)</MenuItem>
                    </TextField>
                  </Grid>
                  <Grid item xs={12} sm={3}>
                    <TextField select label="Rice / Product" value={soForm.materialId} onChange={(e) => setSoForm({ ...soForm, materialId: e.target.value })} fullWidth required>
                      {materials.map((m) => (<MenuItem key={m.id} value={m.id}>{m.name} ({m.code})</MenuItem>))}
                    </TextField>
                  </Grid>
                  <Grid item xs={6} sm={1.5}><TextField label="Qty (Kg)" type="number" value={soForm.quantity} onChange={(e) => setSoForm({ ...soForm, quantity: e.target.value })} fullWidth required /></Grid>
                  <Grid item xs={6} sm={1.5}><TextField label="Bags" type="number" value={soForm.bagCount} onChange={(e) => setSoForm({ ...soForm, bagCount: e.target.value })} fullWidth /></Grid>
                  <Grid item xs={12} sm={2}>
                    <TextField select label="Packaging" value={soForm.packagingType} onChange={(e) => setSoForm({ ...soForm, packagingType: e.target.value })} fullWidth>
                      <MenuItem value="50 Kg Jute Bag">50 Kg Jute Bag</MenuItem>
                      <MenuItem value="25 Kg BOPP Bag">25 Kg BOPP Bag</MenuItem>
                      <MenuItem value="26 Kg PP Bag">26 Kg PP Bag</MenuItem>
                      <MenuItem value="Loose Bulk">Loose Bulk</MenuItem>
                    </TextField>
                  </Grid>
                  <Grid item xs={4} sm={1.5}><TextField label="Rate (₹)" type="number" value={soForm.rate} onChange={(e) => setSoForm({ ...soForm, rate: e.target.value })} fullWidth required /></Grid>
                  <Grid item xs={4} sm={1}><TextField label="Disc %" type="number" value={soForm.discountPercent} onChange={(e) => setSoForm({ ...soForm, discountPercent: e.target.value })} fullWidth /></Grid>
                  <Grid item xs={4} sm={1.5}>
                    <TextField select label="GST %" value={soForm.gstRate} onChange={(e) => setSoForm({ ...soForm, gstRate: e.target.value })} fullWidth>
                      <MenuItem value="0">0% (Exempt)</MenuItem>
                      <MenuItem value="5">5% (Rice)</MenuItem>
                      <MenuItem value="12">12%</MenuItem>
                      <MenuItem value="18">18%</MenuItem>
                    </TextField>
                  </Grid>
                  <Grid item xs={12} sm={6}><TextField label="Shipping / Delivery Godown Address" value={soForm.shippingAddress} onChange={(e) => setSoForm({ ...soForm, shippingAddress: e.target.value })} fullWidth /></Grid>
                  <Grid item xs={12} sm={6} display="flex" gap={1} alignItems="center">
                    <TextField label="Remarks / Milling Spec" value={soForm.remarks} onChange={(e) => setSoForm({ ...soForm, remarks: e.target.value })} fullWidth />
                    <Button type="submit" variant="contained" sx={{ whiteSpace: 'nowrap', px: 2.5 }}>{soForm.id ? 'Update SO' : 'Create SO'}</Button>
                    {soForm.id && <Button variant="outlined" onClick={() => setSoForm(emptyOrderForm)}>Cancel</Button>}
                  </Grid>
                </Grid>
              </Box>
            </CardContent></Card>
          )}
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="Sales Orders Register"
              rowData={soGrid.rows}
              columnDefs={soCols}
              exportFileName="sales-orders"
              serverSide
              page={soGrid.page}
              pageSize={soGrid.size}
              totalElements={soGrid.totalElements}
              totalPages={soGrid.totalPages}
              onPageChange={soGrid.setPage}
              onPageSizeChange={soGrid.setSize}
              searchValue={soGrid.search}
              onSearchChange={soGrid.setSearch}
              filterControls={
                <TextField select size="small" label="Status" value={soGrid.filters.status || ''} onChange={(e) => soGrid.setFilter('status', e.target.value)} sx={{ width: 135 }}>
                  <MenuItem value="">All Status</MenuItem>
                  <MenuItem value="DRAFT">DRAFT</MenuItem>
                  <MenuItem value="APPROVED">APPROVED</MenuItem>
                  <MenuItem value="DELIVERED">DELIVERED</MenuItem>
                  <MenuItem value="CANCELLED">CANCELLED</MenuItem>
                </TextField>
              }
            />
          </CardContent></Card>
        </Stack>
      )}

      {tab === 'DC' && (
        <Card variant="outlined"><CardContent>
          <ErpDataGrid
            title="Delivery Challans & Dispatch Weighbridge"
            rowData={dcGrid.rows}
            columnDefs={dcCols}
            exportFileName="delivery-challans"
            serverSide
            page={dcGrid.page}
            pageSize={dcGrid.size}
            totalElements={dcGrid.totalElements}
            totalPages={dcGrid.totalPages}
            onPageChange={dcGrid.setPage}
            onPageSizeChange={dcGrid.setSize}
            searchValue={dcGrid.search}
            onSearchChange={dcGrid.setSearch}
            filterControls={
              <TextField select size="small" label="Status" value={dcGrid.filters.status || ''} onChange={(e) => dcGrid.setFilter('status', e.target.value)} sx={{ width: 135 }}>
                <MenuItem value="">All Status</MenuItem>
                <MenuItem value="DELIVERED">DELIVERED</MenuItem>
                <MenuItem value="INVOICED">INVOICED</MenuItem>
              </TextField>
            }
          />
        </CardContent></Card>
      )}

      {tab === 'SI' && (
        <Card variant="outlined"><CardContent>
          <ErpDataGrid
            title="GST Tax Invoices"
            rowData={siGrid.rows}
            columnDefs={siCols}
            exportFileName="sales-invoices"
            serverSide
            page={siGrid.page}
            pageSize={siGrid.size}
            totalElements={siGrid.totalElements}
            totalPages={siGrid.totalPages}
            onPageChange={siGrid.setPage}
            onPageSizeChange={siGrid.setSize}
            searchValue={siGrid.search}
            onSearchChange={siGrid.setSearch}
            filterControls={
              <TextField select size="small" label="Status" value={siGrid.filters.status || ''} onChange={(e) => siGrid.setFilter('status', e.target.value)} sx={{ width: 130 }}>
                <MenuItem value="">All Status</MenuItem>
                <MenuItem value="POSTED">POSTED</MenuItem>
                <MenuItem value="CANCELLED">CANCELLED</MenuItem>
              </TextField>
            }
            rightToolbar={<Chip size="small" color="info" label="Collections managed in Finance & Accounts" />}
          />
        </CardContent></Card>
      )}

      {tab === 'RETURN' && (
        <Card variant="outlined"><CardContent>
          <ErpDataGrid
            title="Sales Returns (Credit Notes)"
            rowData={srtGrid.rows}
            columnDefs={srtCols}
            exportFileName="sales-returns"
            serverSide
            page={srtGrid.page}
            pageSize={srtGrid.size}
            totalElements={srtGrid.totalElements}
            totalPages={srtGrid.totalPages}
            onPageChange={srtGrid.setPage}
            onPageSizeChange={srtGrid.setSize}
            searchValue={srtGrid.search}
            onSearchChange={srtGrid.setSearch}
          />
        </CardContent></Card>
      )}

      {/* DISPATCH / DELIVERY CHALLAN MODAL */}
      <Dialog open={dispatchOpen} onClose={() => setDispatchOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>Dispatch Goods & Weighbridge Entry: {dispatchData.soNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">Dispatching to <strong>{dispatchData.customerName}</strong> — Stock will be deducted automatically in Inventory.</Alert>
            <Grid container spacing={1.5}>
              <Grid item xs={12} sm={4}><TextField label="Vehicle / Truck No" value={dispatchData.vehicleNumber} onChange={(e) => setDispatchData({ ...dispatchData, vehicleNumber: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={4}><TextField label="E-Way Bill No (12-digit)" value={dispatchData.ewayBillNo} onChange={(e) => setDispatchData({ ...dispatchData, ewayBillNo: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={4}><TextField label="LR / Bilty No" value={dispatchData.lrNumber} onChange={(e) => setDispatchData({ ...dispatchData, lrNumber: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={4}><TextField label="Transporter Name" value={dispatchData.transporterName} onChange={(e) => setDispatchData({ ...dispatchData, transporterName: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={4}><TextField label="Driver Name" value={dispatchData.driverName} onChange={(e) => setDispatchData({ ...dispatchData, driverName: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={4}><TextField label="Driver Phone" value={dispatchData.driverPhone} onChange={(e) => setDispatchData({ ...dispatchData, driverPhone: e.target.value })} fullWidth /></Grid>
              <Grid item xs={6} sm={3}><TextField label="Tare Weight (Kg)" type="number" value={dispatchData.tareWeight} onChange={(e) => handleDispatchWeightChange(dispatchData.grossWeight, e.target.value)} fullWidth /></Grid>
              <Grid item xs={6} sm={3}><TextField label="Gross Weight (Kg)" type="number" value={dispatchData.grossWeight} onChange={(e) => handleDispatchWeightChange(e.target.value, dispatchData.tareWeight)} fullWidth /></Grid>
              <Grid item xs={6} sm={3}><TextField label="Net Weight (Kg)" type="number" value={dispatchData.netWeight} onChange={(e) => setDispatchData({ ...dispatchData, netWeight: e.target.value })} fullWidth /></Grid>
              <Grid item xs={6} sm={3}><TextField label="Bags Loaded" type="number" value={dispatchData.bagCount} onChange={(e) => setDispatchData({ ...dispatchData, bagCount: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={6}><TextField label="Dispatch Warehouse / Godown" value={dispatchData.warehouseName} onChange={(e) => setDispatchData({ ...dispatchData, warehouseName: e.target.value })} fullWidth /></Grid>
              <Grid item xs={12} sm={6}><TextField label="Remarks" value={dispatchData.remarks} onChange={(e) => setDispatchData({ ...dispatchData, remarks: e.target.value })} fullWidth /></Grid>
            </Grid>
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDispatchOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleExecuteDispatch}>Generate Delivery Challan</Button>
        </DialogActions>
      </Dialog>

      {/* GENERATE GST INVOICE MODAL */}
      <Dialog open={invOpen} onClose={() => setInvOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Generate GST Tax Invoice: {invData.dcNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">
              Customer: <strong>{invData.customerName}</strong> (GSTIN: {invData.customerGstin})<br />
              Place of Supply: <strong>{invData.placeOfSupply}</strong>
            </Alert>
            <TextField label="Freight / Loading Charges (₹)" type="number" value={invData.freightCharges} onChange={(e) => setInvData({ ...invData, freightCharges: e.target.value })} fullWidth />
            <TextField label="Payment Due Date" type="date" InputLabelProps={{ shrink: true }} value={invData.dueDate} onChange={(e) => setInvData({ ...invData, dueDate: e.target.value })} fullWidth />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setInvOpen(false)}>Cancel</Button>
          <Button variant="contained" color="primary" onClick={handleExecuteInvoice}>Post GST Invoice</Button>
        </DialogActions>
      </Dialog>

      {/* SALES RETURN MODAL */}
      <Dialog open={retOpen} onClose={() => setRetOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{retData.isEdit ? `Edit Sales Return (${retData.invoiceNo})` : `Sales Return (Credit Note): ${retData.invoiceNo}`}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">Material: <strong>{retData.materialName}</strong> — Stock & Accounting GL auto-adjusted.</Alert>
            <TextField label="Quantity to Return" type="number" value={retData.quantity} onChange={(e) => setRetData({ ...retData, quantity: e.target.value })} fullWidth />
            <TextField label="Reason" value={retData.reason} onChange={(e) => setRetData({ ...retData, reason: e.target.value })} fullWidth multiline rows={2} />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setRetOpen(false)}>Cancel</Button>
          <Button variant="contained" color="secondary" onClick={handleExecuteReturn}>{retData.isEdit ? 'Update Return' : 'Create Sales Return'}</Button>
        </DialogActions>
      </Dialog>

      {/* DELETE SO MODAL */}
      <Dialog open={deleteConfirm.open} onClose={() => setDeleteConfirm({ open: false, id: null, code: '' })}>
        <DialogTitle sx={{ color: 'error.main' }}>Confirm Deletion</DialogTitle>
        <DialogContent>
          <Typography>Are you sure you want to delete Sales Order <strong>{deleteConfirm.code}</strong>?</Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteConfirm({ open: false, id: null, code: '' })}>Cancel</Button>
          <Button variant="contained" color="error" onClick={() => { const id = deleteConfirm.id; setDeleteConfirm({ open: false, id: null, code: '' }); runAction(() => erpApi.deleteSalesOrder(id), 'Sales Order Deleted'); }}>Delete</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};
