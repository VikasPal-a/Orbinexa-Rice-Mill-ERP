import React, { useEffect, useState, useMemo } from 'react';
import * as Yup from 'yup';
import {
  Box,
  Button,
  Card,
  CardContent,
  Typography,
  Alert,
  Chip,
  Tabs,
  Tab,
  Stack,
  Grid,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  MenuItem
} from '@mui/material';
import AccountBalanceWalletIcon from '@mui/icons-material/AccountBalanceWallet';
import CallReceivedIcon from '@mui/icons-material/CallReceived';
import CallMadeIcon from '@mui/icons-material/CallMade';
import ReceiptLongIcon from '@mui/icons-material/ReceiptLong';
import AssessmentIcon from '@mui/icons-material/Assessment';
import PaymentsIcon from '@mui/icons-material/Payments';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { ErpDataGrid } from '../components/ErpDataGrid';
import { useServerGrid } from '../hooks/useServerGrid';
import { erpApi } from '../api/erpApi';

const fmt = (val) => Number(val || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

export const AccountingPage = () => {
  const [tab, setTab] = useState('RECEIVABLES');
  const [parties, setParties] = useState([]);
  const [receivableSummary, setReceivableSummary] = useState([]);
  const [payableSummary, setPayableSummary] = useState([]);
  const [summary, setSummary] = useState(null);
  const [dashMetrics, setDashMetrics] = useState({});
  const [msg, setMsg] = useState({ type: '', text: '' });

  // Server-side indexed grids
  const recvGrid = useServerGrid(erpApi.getReceivablesPaged, { paymentStatus: '' }, 10);
  const payGrid = useServerGrid(erpApi.getPayablesPaged, { paymentStatus: '' }, 10);
  const voucherGrid = useServerGrid(erpApi.getVouchersPaged, { voucherType: '', status: '' }, 10);
  const glGrid = useServerGrid(erpApi.getJournalsPaged, { status: '' }, 10);

  const [settleOpen, setSettleOpen] = useState(false);
  const [settleData, setSettleData] = useState({
    kind: 'COLLECT',
    invoiceId: null,
    invoiceNo: '',
    partyName: '',
    totalAmount: 0,
    paidAmount: 0,
    remainingAmount: 0,
    amount: '',
    paymentMode: 'BANK',
    paymentDate: new Date().toISOString().split('T')[0],
    reference: ''
  });

  const loadAll = async () => {
    try {
      const [sups, cus, recvSum, paySum, sum, dash] = await Promise.all([
        erpApi.getParties('SUPPLIER').catch(() => []),
        erpApi.getParties('CUSTOMER').catch(() => []),
        erpApi.getReceivableSummary().catch(() => []),
        erpApi.getPayableSummary().catch(() => []),
        erpApi.getFinancialSummary().catch(() => null),
        erpApi.getDashboard().catch(() => ({}))
      ]);
      setParties([...(sups || []), ...(cus || [])]);
      setReceivableSummary(recvSum || []);
      setPayableSummary(paySum || []);
      setSummary(sum);
      setDashMetrics(dash || {});
      recvGrid.refresh();
      payGrid.refresh();
      voucherGrid.refresh();
      glGrid.refresh();
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to load financial data' });
    }
  };

  useEffect(() => { loadAll(); }, []);

  const openSettleDialog = (kind, inv) => {
    const total = Number(inv.totalAmount || 0);
    const paid = Number(inv.paidAmount || 0);
    const remaining = Math.max(0, total - paid);
    setSettleData({
      kind,
      invoiceId: inv.id,
      invoiceNo: inv.invoiceNo,
      partyName: kind === 'COLLECT' ? inv.customer?.name : inv.supplier?.name,
      totalAmount: total,
      paidAmount: paid,
      remainingAmount: remaining,
      amount: remaining > 0 ? remaining : '',
      paymentMode: 'BANK',
      paymentDate: new Date().toISOString().split('T')[0],
      reference: ''
    });
    setSettleOpen(true);
  };

  const handleExecuteSettlement = async () => {
    const { kind, invoiceId, invoiceNo, amount, remainingAmount, paymentMode, paymentDate, reference } = settleData;
    if (!amount || Number(amount) <= 0) {
      setMsg({ type: 'error', text: 'Please enter a valid positive amount' });
      return;
    }
    if (Number(amount) > remainingAmount) {
      setMsg({ type: 'error', text: `Amount exceeds pending balance of ₹${fmt(remainingAmount)}` });
      return;
    }
    setSettleOpen(false);
    try {
      const payload = {
        amount: Number(amount),
        paymentMode,
        paymentDate: paymentDate || null,
        reference
      };
      if (kind === 'COLLECT') {
        await erpApi.collectCustomerInvoice(invoiceId, payload);
        setMsg({ type: 'success', text: `Collected ₹${fmt(amount)} against Sales Invoice ${invoiceNo} (Voucher & GL Updated)` });
      } else {
        await erpApi.paySupplierInvoice(invoiceId, payload);
        setMsg({ type: 'success', text: `Paid ₹${fmt(amount)} against Purchase Invoice ${invoiceNo} (Voucher & GL Updated)` });
      }
      loadAll();
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || e.message || 'Settlement failed' });
    }
  };

  const getPaymentChipColor = (status) => {
    if (status === 'PAID') return 'success';
    if (status === 'PARTIALLY_PAID') return 'warning';
    return 'error';
  };

  const totalPendingCollect = Number(dashMetrics.pendingCollections ?? receivableSummary.reduce((s, r) => s + Number(r.pendingAmount || 0), 0));
  const totalCollected = receivableSummary.reduce((s, r) => s + Number(r.totalReceived || 0), 0);
  const totalPendingPay = Number(dashMetrics.pendingPayments ?? payableSummary.reduce((s, p) => s + Number(p.pendingAmount || 0), 0));
  const totalPaid = payableSummary.reduce((s, p) => s + Number(p.totalPaid || 0), 0);

  const receivableCols = useMemo(() => [
    { headerName: 'Invoice No', field: 'invoiceNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'invoiceDate', maxWidth: 105 },
    {
      headerName: 'Customer (GSTIN)',
      minWidth: 165,
      valueGetter: (p) => `${p.data.customer?.name || ''} (${p.data.customerGstin || p.data.customer?.gstNumber || 'N/A'})`
    },
    { headerName: 'EWB / Vehicle', minWidth: 130, valueGetter: (p) => p.data.ewayBillNo || p.data.vehicleNumber || '-' },
    { headerName: 'Taxable (₹)', maxWidth: 105, valueFormatter: (p) => `₹${fmt(p.data.taxableAmount)}` },
    { headerName: 'GST (₹)', maxWidth: 95, valueFormatter: (p) => `₹${fmt(p.data.totalGstAmount)}` },
    { headerName: 'Grand Total', field: 'totalAmount', maxWidth: 115, cellStyle: { fontWeight: 600 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Received (₹)', field: 'paidAmount', maxWidth: 115, cellStyle: { fontWeight: 700, color: '#2e7d32' }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    {
      headerName: 'Pending (₹)',
      maxWidth: 115,
      valueGetter: (p) => Math.max(0, Number(p.data.totalAmount || 0) - Number(p.data.paidAmount || 0)),
      cellStyle: (p) => ({ fontWeight: 700, color: p.value > 0 ? '#d32f2f' : '#666' }),
      valueFormatter: (p) => `₹${fmt(p.value)}`
    },
    {
      headerName: 'Status',
      field: 'paymentStatus',
      maxWidth: 110,
      cellRenderer: (p) => {
        const pending = Math.max(0, Number(p.data.totalAmount || 0) - Number(p.data.paidAmount || 0));
        return <Chip size="small" label={pending === 0 ? 'PAID' : (Number(p.data.paidAmount || 0) > 0 ? 'PARTIAL' : 'UNPAID')} color={getPaymentChipColor(p.value)} />;
      }
    },
    { headerName: 'Mode / Ref', minWidth: 130, valueGetter: (p) => p.data.paymentDate ? `${p.data.paymentMode} (${p.data.paymentDate})` : '-' },
    {
      headerName: 'Action',
      sortable: false,
      filter: false,
      maxWidth: 115,
      cellRenderer: (p) => {
        const pending = Math.max(0, Number(p.data.totalAmount || 0) - Number(p.data.paidAmount || 0));
        return pending > 0 ? (
          <Button size="small" variant="contained" color="success" startIcon={<PaymentsIcon sx={{ fontSize: 14 }} />} onClick={() => openSettleDialog('COLLECT', p.data)}>
            Collect
          </Button>
        ) : null;
      }
    }
  ], []);

  const recvSummaryCols = useMemo(() => [
    { headerName: 'Customer', field: 'customerName', minWidth: 170, cellStyle: { fontWeight: 600 } },
    { headerName: 'GSTIN', valueGetter: (p) => p.data.customerGstin || '-' },
    { headerName: 'Invoices', field: 'invoiceCount', maxWidth: 95 },
    { headerName: 'Total Billed (₹)', field: 'totalBilled', valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Received (₹)', field: 'totalReceived', cellStyle: { color: '#2e7d32', fontWeight: 600 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Pending (₹)', field: 'pendingAmount', cellStyle: { color: '#d32f2f', fontWeight: 700 }, valueFormatter: (p) => `₹${fmt(p.value)}` }
  ], []);

  const payableCols = useMemo(() => [
    { headerName: 'Invoice No', field: 'invoiceNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'invoiceDate', maxWidth: 105 },
    { headerName: 'Supplier', valueGetter: (p) => p.data.supplier?.name || '-', minWidth: 150, cellStyle: { fontWeight: 600 } },
    { headerName: 'GRN Ref', valueGetter: (p) => p.data.goodsReceipt?.grnNo || '-', minWidth: 140 },
    { headerName: 'Total (₹)', field: 'totalAmount', maxWidth: 115, cellStyle: { fontWeight: 600 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Paid (₹)', field: 'paidAmount', maxWidth: 115, cellStyle: { fontWeight: 600, color: '#2e7d32' }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    {
      headerName: 'Pending (₹)',
      maxWidth: 115,
      valueGetter: (p) => Math.max(0, Number(p.data.totalAmount || 0) - Number(p.data.paidAmount || 0)),
      cellStyle: (p) => ({ fontWeight: 700, color: p.value > 0 ? '#d32f2f' : '#666' }),
      valueFormatter: (p) => `₹${fmt(p.value)}`
    },
    {
      headerName: 'Status',
      field: 'paymentStatus',
      maxWidth: 110,
      cellRenderer: (p) => {
        const pending = Math.max(0, Number(p.data.totalAmount || 0) - Number(p.data.paidAmount || 0));
        return <Chip size="small" label={pending === 0 ? 'PAID' : (Number(p.data.paidAmount || 0) > 0 ? 'PARTIAL' : 'UNPAID')} color={getPaymentChipColor(p.value)} />;
      }
    },
    { headerName: 'Payment Info', minWidth: 135, valueGetter: (p) => p.data.paymentDate ? `${p.data.paymentMode} (${p.data.paymentDate})` : '-' },
    {
      headerName: 'Action',
      sortable: false,
      filter: false,
      maxWidth: 130,
      cellRenderer: (p) => {
        const pending = Math.max(0, Number(p.data.totalAmount || 0) - Number(p.data.paidAmount || 0));
        return pending > 0 ? (
          <Button size="small" variant="contained" color="primary" startIcon={<AccountBalanceWalletIcon sx={{ fontSize: 14 }} />} onClick={() => openSettleDialog('PAY', p.data)}>
            Pay
          </Button>
        ) : null;
      }
    }
  ], []);

  const paySummaryCols = useMemo(() => [
    { headerName: 'Supplier', field: 'supplierName', minWidth: 170, cellStyle: { fontWeight: 600 } },
    { headerName: 'Invoices', field: 'invoiceCount', maxWidth: 95 },
    { headerName: 'Total Billed (₹)', field: 'totalInvoiced', valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Paid (₹)', field: 'totalPaid', cellStyle: { color: '#2e7d32', fontWeight: 600 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Pending (₹)', field: 'pendingAmount', cellStyle: { color: '#d32f2f', fontWeight: 700 }, valueFormatter: (p) => `₹${fmt(p.value)}` }
  ], []);

  const voucherCols = useMemo(() => [
    { headerName: 'Voucher No', field: 'voucherNo', cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'voucherDate', maxWidth: 110 },
    { headerName: 'Type', field: 'voucherType', maxWidth: 110, cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'RECEIPT' ? 'success' : 'primary'} /> },
    { headerName: 'Party', valueGetter: (p) => p.data.party?.name || '-' },
    { headerName: 'Mode', field: 'paymentMode', maxWidth: 100 },
    { headerName: 'Amount (₹)', field: 'amount', cellStyle: { fontWeight: 600 }, valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Status', field: 'status', maxWidth: 110, cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'POSTED' ? 'success' : 'error'} /> },
    {
      headerName: 'Action',
      sortable: false,
      filter: false,
      maxWidth: 110,
      cellRenderer: (p) => p.data.status === 'POSTED' ? (
        <Button size="small" color="error" variant="outlined" onClick={async () => { await erpApi.cancelVoucher(p.data.id); loadAll(); }}>
          Cancel
        </Button>
      ) : null
    }
  ], []);

  const tbCols = useMemo(() => [
    { headerName: 'Account Code', field: 'code', maxWidth: 120, cellStyle: { fontWeight: 600 } },
    { headerName: 'Account Name', field: 'name' },
    { headerName: 'Type', field: 'type', maxWidth: 120, cellRenderer: (p) => <Chip size="small" label={p.value} /> },
    { headerName: 'Debit (₹)', field: 'debit', valueFormatter: (p) => `₹${fmt(p.value)}` },
    { headerName: 'Credit (₹)', field: 'credit', valueFormatter: (p) => `₹${fmt(p.value)}` }
  ], []);

  const glCols = useMemo(() => [
    { headerName: 'JV No', field: 'jvNo', maxWidth: 150, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'entryDate', maxWidth: 110 },
    { headerName: 'Source', valueGetter: (p) => `${p.data.sourceType} #${p.data.sourceId}`, maxWidth: 130 },
    { headerName: 'Status', field: 'status', maxWidth: 115, cellRenderer: (p) => <Chip size="small" label={p.value} color={p.value === 'POSTED' ? 'success' : 'default'} /> },
    {
      headerName: 'Journal Lines (Dr / Cr)',
      flex: 2,
      valueGetter: (p) => (p.data.lines || []).map((l) => `Acc ${l.accountCode}: Dr ₹${fmt(l.debit)} | Cr ₹${fmt(l.credit)}`).join('  •  ')
    }
  ], []);

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Typography variant="h5" fontWeight={600}>
        Finance & Accounts (Centralized Payments, Collections & GL)
      </Typography>

      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}

      <Grid container spacing={1.5}>
        <Grid item xs={12} sm={6} md={3}>
          <Box sx={{ p: 1.5, borderRadius: 1.5, bgcolor: '#e8f5e9', border: '1px solid #c8e6c9' }}>
            <Typography variant="caption" color="text.secondary">O2C Received from Customers</Typography>
            <Typography variant="h6" color="success.main" fontWeight={700}>₹{fmt(totalCollected)}</Typography>
          </Box>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Box sx={{ p: 1.5, borderRadius: 1.5, bgcolor: '#fff3e0', border: '1px solid #ffe0b2' }}>
            <Typography variant="caption" color="text.secondary">O2C Pending Customer Collection</Typography>
            <Typography variant="h6" color="warning.dark" fontWeight={700}>₹{fmt(totalPendingCollect)}</Typography>
          </Box>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Box sx={{ p: 1.5, borderRadius: 1.5, bgcolor: '#e3f2fd', border: '1px solid #bbdefb' }}>
            <Typography variant="caption" color="text.secondary">P2P Paid to Suppliers</Typography>
            <Typography variant="h6" color="primary.main" fontWeight={700}>₹{fmt(totalPaid)}</Typography>
          </Box>
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <Box sx={{ p: 1.5, borderRadius: 1.5, bgcolor: '#ffebee', border: '1px solid #ffcdd2' }}>
            <Typography variant="caption" color="text.secondary">P2P Pending Supplier Payment</Typography>
            <Typography variant="h6" color="error.main" fontWeight={700}>₹{fmt(totalPendingPay)}</Typography>
          </Box>
        </Grid>
      </Grid>

      <Tabs value={tab} onChange={(e, val) => setTab(val)} variant="scrollable" scrollButtons="auto" sx={{ borderBottom: 1, borderColor: 'divider' }}>
        <Tab icon={<CallReceivedIcon fontSize="small" />} iconPosition="start" label={`Customer Collections (${recvGrid.totalElements})`} value="RECEIVABLES" />
        <Tab icon={<CallMadeIcon fontSize="small" />} iconPosition="start" label={`Supplier Payments (${payGrid.totalElements})`} value="PAYABLES" />
        <Tab icon={<ReceiptLongIcon fontSize="small" />} iconPosition="start" label={`Vouchers (${voucherGrid.totalElements})`} value="VOUCHERS" />
        <Tab icon={<AssessmentIcon fontSize="small" />} iconPosition="start" label="Trial Balance & GL" value="GL" />
      </Tabs>

      {tab === 'RECEIVABLES' && (
        <Stack spacing={2}>
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="Sales Invoices & Payment Received Tracker (O2C)"
              rowData={recvGrid.rows}
              columnDefs={receivableCols}
              exportFileName="customer-collections"
              serverSide
              page={recvGrid.page}
              pageSize={recvGrid.size}
              totalElements={recvGrid.totalElements}
              totalPages={recvGrid.totalPages}
              onPageChange={recvGrid.setPage}
              onPageSizeChange={recvGrid.setSize}
              searchValue={recvGrid.search}
              onSearchChange={recvGrid.setSearch}
              filterControls={
                <TextField select size="small" label="Collection Status" value={recvGrid.filters.paymentStatus || ''} onChange={(e) => recvGrid.setFilter('paymentStatus', e.target.value)} sx={{ width: 155 }}>
                  <MenuItem value="">All</MenuItem>
                  <MenuItem value="UNPAID">UNPAID</MenuItem>
                  <MenuItem value="PARTIALLY_PAID">PARTIAL</MenuItem>
                  <MenuItem value="PAID">PAID</MenuItem>
                </TextField>
              }
            />
          </CardContent></Card>
          <Card variant="outlined"><CardContent>
            <ErpDataGrid title="Customer-Wise Collection Summary" rowData={receivableSummary} columnDefs={recvSummaryCols} exportFileName="customer-summary" />
          </CardContent></Card>
        </Stack>
      )}

      {tab === 'PAYABLES' && (
        <Stack spacing={2}>
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="Approved Purchase Invoices & Supplier Payment Settlement (P2P)"
              rowData={payGrid.rows}
              columnDefs={payableCols}
              exportFileName="supplier-payables"
              serverSide
              page={payGrid.page}
              pageSize={payGrid.size}
              totalElements={payGrid.totalElements}
              totalPages={payGrid.totalPages}
              onPageChange={payGrid.setPage}
              onPageSizeChange={payGrid.setSize}
              searchValue={payGrid.search}
              onSearchChange={payGrid.setSearch}
              filterControls={
                <TextField select size="small" label="Payment Status" value={payGrid.filters.paymentStatus || ''} onChange={(e) => payGrid.setFilter('paymentStatus', e.target.value)} sx={{ width: 155 }}>
                  <MenuItem value="">All</MenuItem>
                  <MenuItem value="UNPAID">UNPAID</MenuItem>
                  <MenuItem value="PARTIALLY_PAID">PARTIAL</MenuItem>
                  <MenuItem value="PAID">PAID</MenuItem>
                </TextField>
              }
            />
          </CardContent></Card>
          <Card variant="outlined"><CardContent>
            <ErpDataGrid title="Supplier-Wise Payment Summary" rowData={payableSummary} columnDefs={paySummaryCols} exportFileName="supplier-summary" />
          </CardContent></Card>
        </Stack>
      )}

      {tab === 'VOUCHERS' && (
        <Stack spacing={2}>
          <Card variant="outlined"><CardContent>
            <Typography variant="h6" gutterBottom>New Direct Voucher</Typography>
            <DynamicFormikForm
              inline
              fields={[
                { name: 'voucherType', label: 'Type', type: 'select', options: ['PAYMENT', 'RECEIPT'] },
                { name: 'partyId', label: 'Party', type: 'select', options: parties.map((p) => ({ value: p.id, label: `${p.name} (${p.partyType})` })) },
                { name: 'amount', label: 'Amount (₹)', type: 'number' },
                { name: 'paymentMode', label: 'Mode', type: 'select', options: ['BANK', 'CASH', 'CHEQUE', 'UPI'] }
              ]}
              initialValues={{ voucherType: 'PAYMENT', partyId: parties[0]?.id || '', amount: '', paymentMode: 'BANK' }}
              validationSchema={Yup.object({
                voucherType: Yup.string().required(),
                partyId: Yup.number().required(),
                amount: Yup.number().moreThan(0).required(),
                paymentMode: Yup.string().required()
              })}
              onSubmit={async (vals, { resetForm }) => {
                try {
                  await erpApi.createVoucher({ ...vals, partyId: Number(vals.partyId), amount: Number(vals.amount) });
                  setMsg({ type: 'success', text: 'Voucher posted to General Ledger' });
                  resetForm();
                  loadAll();
                } catch (e) { setMsg({ type: 'error', text: e.response?.data?.message || e.message }); }
              }}
              submitLabel="Post Voucher"
            />
          </CardContent></Card>
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="All Payment & Receipt Vouchers"
              rowData={voucherGrid.rows}
              columnDefs={voucherCols}
              exportFileName="vouchers"
              serverSide
              page={voucherGrid.page}
              pageSize={voucherGrid.size}
              totalElements={voucherGrid.totalElements}
              totalPages={voucherGrid.totalPages}
              onPageChange={voucherGrid.setPage}
              onPageSizeChange={voucherGrid.setSize}
              searchValue={voucherGrid.search}
              onSearchChange={voucherGrid.setSearch}
              filterControls={
                <Stack direction="row" spacing={1}>
                  <TextField select size="small" label="Type" value={voucherGrid.filters.voucherType || ''} onChange={(e) => voucherGrid.setFilter('voucherType', e.target.value)} sx={{ width: 120 }}>
                    <MenuItem value="">All</MenuItem>
                    <MenuItem value="PAYMENT">PAYMENT</MenuItem>
                    <MenuItem value="RECEIPT">RECEIPT</MenuItem>
                  </TextField>
                  <TextField select size="small" label="Status" value={voucherGrid.filters.status || ''} onChange={(e) => voucherGrid.setFilter('status', e.target.value)} sx={{ width: 120 }}>
                    <MenuItem value="">All</MenuItem>
                    <MenuItem value="POSTED">POSTED</MenuItem>
                    <MenuItem value="CANCELLED">CANCELLED</MenuItem>
                  </TextField>
                </Stack>
              }
            />
          </CardContent></Card>
        </Stack>
      )}

      {tab === 'GL' && (
        <Stack spacing={2}>
          {summary && (
            <Card variant="outlined"><CardContent>
              <Typography variant="h6" gutterBottom>Financial Overview</Typography>
              <Grid container spacing={1.5} mb={2}>
                <Grid item xs={6} sm={2.4}><Box sx={{ p: 1.25, bgcolor: '#f5f5f5', borderRadius: 1 }}><Typography variant="caption">Income</Typography><Typography fontWeight={700}>₹{fmt(summary.income)}</Typography></Box></Grid>
                <Grid item xs={6} sm={2.4}><Box sx={{ p: 1.25, bgcolor: '#f5f5f5', borderRadius: 1 }}><Typography variant="caption">Expense</Typography><Typography fontWeight={700}>₹{fmt(summary.expense)}</Typography></Box></Grid>
                <Grid item xs={6} sm={2.4}><Box sx={{ p: 1.25, bgcolor: '#e8f5e9', borderRadius: 1 }}><Typography variant="caption">Profit</Typography><Typography fontWeight={700} color="success.main">₹{fmt(summary.profit)}</Typography></Box></Grid>
                <Grid item xs={6} sm={2.4}><Box sx={{ p: 1.25, bgcolor: '#e3f2fd', borderRadius: 1 }}><Typography variant="caption">Assets</Typography><Typography fontWeight={700}>₹{fmt(summary.assets)}</Typography></Box></Grid>
                <Grid item xs={6} sm={2.4}><Box sx={{ p: 1.25, bgcolor: '#fff3e0', borderRadius: 1 }}><Typography variant="caption">Liabilities</Typography><Typography fontWeight={700}>₹{fmt(summary.liabilities)}</Typography></Box></Grid>
              </Grid>
              <ErpDataGrid title="Trial Balance" rowData={summary.trialBalance || []} columnDefs={tbCols} exportFileName="trial-balance" />
            </CardContent></Card>
          )}
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="General Ledger Journals"
              rowData={glGrid.rows}
              columnDefs={glCols}
              exportFileName="general-ledger"
              serverSide
              page={glGrid.page}
              pageSize={glGrid.size}
              totalElements={glGrid.totalElements}
              totalPages={glGrid.totalPages}
              onPageChange={glGrid.setPage}
              onPageSizeChange={glGrid.setSize}
              searchValue={glGrid.search}
              onSearchChange={glGrid.setSearch}
              filterControls={
                <TextField select size="small" label="Status" value={glGrid.filters.status || ''} onChange={(e) => glGrid.setFilter('status', e.target.value)} sx={{ width: 130 }}>
                  <MenuItem value="">All</MenuItem>
                  <MenuItem value="POSTED">POSTED</MenuItem>
                  <MenuItem value="REVERSED">REVERSED</MenuItem>
                  <MenuItem value="REVERSAL">REVERSAL</MenuItem>
                </TextField>
              }
            />
          </CardContent></Card>
        </Stack>
      )}

      <Dialog open={settleOpen} onClose={() => setSettleOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          {settleData.kind === 'COLLECT'
            ? `Collect Customer Payment: ${settleData.invoiceNo}`
            : `Pay Supplier Invoice: ${settleData.invoiceNo}`}
        </DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity={settleData.kind === 'COLLECT' ? 'success' : 'info'}>
              Party: <strong>{settleData.partyName}</strong><br />
              Invoice Total: <strong>₹{fmt(settleData.totalAmount)}</strong> | Settled: <strong>₹{fmt(settleData.paidAmount)}</strong><br />
              Pending Balance: <strong style={{ color: '#d32f2f' }}>₹{fmt(settleData.remainingAmount)}</strong>
            </Alert>
            <TextField label="Amount (₹)" type="number" value={settleData.amount} onChange={(e) => setSettleData({ ...settleData, amount: e.target.value })} fullWidth />
            <TextField select label="Payment Mode" value={settleData.paymentMode} onChange={(e) => setSettleData({ ...settleData, paymentMode: e.target.value })} fullWidth>
              <MenuItem value="BANK">Bank Transfer (NEFT / RTGS)</MenuItem>
              <MenuItem value="CASH">Cash</MenuItem>
              <MenuItem value="CHEQUE">Cheque</MenuItem>
              <MenuItem value="UPI">UPI / IMPS</MenuItem>
            </TextField>
            <TextField label="Transaction Date" type="date" value={settleData.paymentDate} onChange={(e) => setSettleData({ ...settleData, paymentDate: e.target.value })} fullWidth />
            <TextField label="UTR / Cheque / Reference No" placeholder="e.g. UTR-982348234" value={settleData.reference} onChange={(e) => setSettleData({ ...settleData, reference: e.target.value })} fullWidth />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSettleOpen(false)}>Cancel</Button>
          <Button variant="contained" color={settleData.kind === 'COLLECT' ? 'success' : 'primary'} onClick={handleExecuteSettlement}>
            {settleData.kind === 'COLLECT' ? 'Record Receipt' : 'Post Payment'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};
