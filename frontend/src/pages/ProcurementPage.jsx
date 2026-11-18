import React, { useEffect, useState, useCallback } from 'react';
import * as Yup from 'yup';
import {
  Box,
  Button,
  Card,
  CardContent,
  Typography,
  Table,
  TableHead,
  TableRow,
  TableCell,
  TableBody,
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
  Divider
} from '@mui/material';
import AssignmentIcon from '@mui/icons-material/Assignment';
import ShoppingCartIcon from '@mui/icons-material/ShoppingCart';
import InventoryIcon from '@mui/icons-material/Inventory';
import ReceiptIcon from '@mui/icons-material/Receipt';
import AssignmentReturnIcon from '@mui/icons-material/AssignmentReturn';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';
import SwapHorizIcon from '@mui/icons-material/SwapHoriz';
import AddIcon from '@mui/icons-material/Add';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';
import { useAuth } from '../context/AuthContext';

export const ProcurementPage = () => {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState('PO');

  // Master lookup data
  const [suppliers, setSuppliers] = useState([]);
  const [materials, setMaterials] = useState([]);

  // Procurement entities
  const [requisitions, setRequisitions] = useState([]);
  const [orders, setOrders] = useState([]);
  const [grns, setGrns] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [returns, setReturns] = useState([]);

  const [msg, setMsg] = useState({ type: '', text: '' });
  const [loading, setLoading] = useState(false);

  // Dialog States
  const [prEditOpen, setPrEditOpen] = useState(false);
  const [prEditData, setPrEditData] = useState({ id: null, reqNo: '', materialId: '', quantity: '', note: '' });

  const [prConvertOpen, setPrConvertOpen] = useState(false);
  const [prConvertData, setPrConvertData] = useState({ pr: null, supplierId: '', rate: '' });

  const [poEditOpen, setPoEditOpen] = useState(false);
  const [poEditData, setPoEditData] = useState({ id: null, poNo: '', partyId: '', materialId: '', quantity: '', rate: '' });

  const [grnEditOpen, setGrnEditOpen] = useState(false);
  const [grnEditData, setGrnEditData] = useState({ id: null, grnNo: '', lines: [] });

  const [deleteConfirm, setDeleteConfirm] = useState({ open: false, type: '', id: null, code: '', warning: '' });

  const loadAll = useCallback(async () => {
    setLoading(true);
    try {
      const [sups, mats, reqs, pos, gs, invs, rets] = await Promise.all([
        erpApi.getParties('SUPPLIER').catch(() => []),
        erpApi.getMaterials().catch(() => []),
        erpApi.getRequisitions().catch(() => []),
        erpApi.getPurchaseOrders().catch(() => []),
        erpApi.getGrns().catch(() => []),
        erpApi.getPurchaseInvoices().catch(() => []),
        erpApi.getPurchaseReturns().catch(() => [])
      ]);
      setSuppliers(sups || []);
      setMaterials(mats || []);
      setRequisitions(reqs || []);
      setOrders(pos || []);
      setGrns(gs || []);
      setInvoices(invs || []);
      setReturns(rets || []);
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to load procurement data' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const runAction = async (fn, successText) => {
    try {
      await fn();
      setMsg({ type: 'success', text: successText });
      loadAll();
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || e.message || 'Action failed' });
    }
  };

  // Helper status color
  const getStatusChipColor = (status) => {
    switch (status) {
      case 'DRAFT': return 'default';
      case 'APPROVED': case 'ACCEPTED': case 'POSTED': return 'success';
      case 'CONVERTED': return 'primary';
      case 'RECEIVED': return 'info';
      case 'CANCELLED': case 'REJECTED': return 'error';
      case 'QC_PENDING': return 'warning';
      default: return 'default';
    }
  };

  // Delete Handlers
  const handleOpenDelete = (type, id, code, warning) => {
    setDeleteConfirm({ open: true, type, id, code, warning });
  };

  const handleExecuteDelete = () => {
    const { type, id, code } = deleteConfirm;
    setDeleteConfirm({ open: false, type: '', id: null, code: '', warning: '' });
    if (type === 'PR') {
      runAction(() => erpApi.deleteRequisition(id), `Requisition ${code} deleted successfully`);
    } else if (type === 'PO') {
      runAction(() => erpApi.deletePurchaseOrder(id), `Purchase Order ${code} deleted successfully`);
    } else if (type === 'GRN') {
      runAction(() => erpApi.deleteGrn(id), `GRN ${code} deleted and linked PO reverted to APPROVED`);
    }
  };

  // PR Edit Handlers
  const openPrEdit = (pr) => {
    setPrEditData({
      id: pr.id,
      reqNo: pr.reqNo,
      materialId: pr.material?.id || '',
      quantity: pr.quantity || '',
      note: pr.note || ''
    });
    setPrEditOpen(true);
  };

  const handleSavePrEdit = () => {
    if (!prEditData.materialId || !prEditData.quantity || Number(prEditData.quantity) <= 0) {
      setMsg({ type: 'error', text: 'Please enter valid material and positive quantity' });
      return;
    }
    setPrEditOpen(false);
    runAction(() => erpApi.updateRequisition(prEditData.id, {
      materialId: Number(prEditData.materialId),
      quantity: Number(prEditData.quantity),
      note: prEditData.note
    }), `Requisition ${prEditData.reqNo} updated successfully`);
  };

  // PR Convert to PO Handlers
  const openPrConvert = (pr) => {
    setPrConvertData({
      pr,
      supplierId: suppliers[0]?.id || '',
      rate: ''
    });
    setPrConvertOpen(true);
  };

  const handleExecutePrConvert = () => {
    if (!prConvertData.supplierId || !prConvertData.rate || Number(prConvertData.rate) <= 0) {
      setMsg({ type: 'error', text: 'Please select a supplier and valid rate' });
      return;
    }
    setPrConvertOpen(false);
    runAction(async () => {
      await erpApi.convertRequisitionToPo(prConvertData.pr.id, {
        supplierId: Number(prConvertData.supplierId),
        rate: Number(prConvertData.rate)
      });
      setTab('PO');
    }, `Requisition ${prConvertData.pr?.reqNo} converted to Purchase Order`);
  };

  // PO Edit Handlers
  const openPoEdit = (po) => {
    const firstLine = po.lines?.[0] || {};
    setPoEditData({
      id: po.id,
      poNo: po.poNo,
      partyId: po.supplier?.id || '',
      materialId: firstLine.material?.id || '',
      quantity: firstLine.quantity || '',
      rate: firstLine.rate || ''
    });
    setPoEditOpen(true);
  };

  const handleSavePoEdit = () => {
    if (!poEditData.partyId || !poEditData.materialId || !poEditData.quantity || !poEditData.rate) {
      setMsg({ type: 'error', text: 'Please fill all required PO fields' });
      return;
    }
    setPoEditOpen(false);
    runAction(() => erpApi.updatePurchaseOrder(poEditData.id, {
      partyId: Number(poEditData.partyId),
      lines: [{
        materialId: Number(poEditData.materialId),
        quantity: Number(poEditData.quantity),
        rate: Number(poEditData.rate)
      }]
    }), `Purchase Order ${poEditData.poNo} updated successfully`);
  };

  // GRN Edit Handlers
  const openGrnEdit = (grn) => {
    setGrnEditData({
      id: grn.id,
      grnNo: grn.grnNo,
      lines: (grn.lines || []).map(l => ({
        id: l.id,
        materialId: l.material?.id,
        materialName: l.material?.name,
        quantity: l.quantity,
        rate: l.rate
      }))
    });
    setGrnEditOpen(true);
  };

  const handleGrnLineChange = (index, field, value) => {
    setGrnEditData(prev => {
      const updatedLines = [...prev.lines];
      updatedLines[index] = { ...updatedLines[index], [field]: value };
      return { ...prev, lines: updatedLines };
    });
  };

  const handleSaveGrnEdit = () => {
    for (const l of grnEditData.lines) {
      if (!l.quantity || Number(l.quantity) <= 0 || !l.rate || Number(l.rate) <= 0) {
        setMsg({ type: 'error', text: 'All GRN line quantities and rates must be positive' });
        return;
      }
    }
    setGrnEditOpen(false);
    runAction(() => erpApi.updateGrn(grnEditData.id, {
      lines: grnEditData.lines.map(l => ({
        materialId: Number(l.materialId),
        quantity: Number(l.quantity),
        rate: Number(l.rate)
      }))
    }), `GRN ${grnEditData.grnNo} updated successfully`);
  };

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      <Typography variant="h5" fontWeight={600}>
        Procure-to-Pay (P2P) Management
      </Typography>

      {msg.text && (
        <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>
          {msg.text}
        </Alert>
      )}

      {/* Navigation Tabs */}
      <Tabs
        value={tab}
        onChange={(e, val) => setTab(val)}
        variant="scrollable"
        scrollButtons="auto"
        sx={{ borderBottom: 1, borderColor: 'divider' }}
      >
        <Tab icon={<AssignmentIcon fontSize="small" />} iconPosition="start" label={`Requisitions (${requisitions.length})`} value="PR" />
        <Tab icon={<ShoppingCartIcon fontSize="small" />} iconPosition="start" label={`Purchase Orders (${orders.length})`} value="PO" />
        <Tab icon={<InventoryIcon fontSize="small" />} iconPosition="start" label={`Goods Receipts (${grns.length})`} value="GRN" />
        <Tab icon={<ReceiptIcon fontSize="small" />} iconPosition="start" label={`Invoices (${invoices.length})`} value="PI" />
        <Tab icon={<AssignmentReturnIcon fontSize="small" />} iconPosition="start" label={`Returns (${returns.length})`} value="RETURN" />
      </Tabs>

      {/* TAB 1: REQUISITIONS (PR) */}
      {tab === 'PR' && (
        <Stack spacing={3}>
          {hasPermission('PO') && (
            <Card variant="outlined">
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Create Purchase Requisition (PR)
                </Typography>
                <DynamicFormikForm
                  inline
                  fields={[
                    {
                      name: 'materialId',
                      label: 'Raw Material (Paddy/Bags/Chemical)',
                      type: 'select',
                      options: materials.map(m => ({ value: m.id, label: `${m.name} (${m.code})` }))
                    },
                    { name: 'quantity', label: 'Required Quantity', type: 'number' },
                    { name: 'note', label: 'Requirement Note / Purpose', type: 'text' }
                  ]}
                  initialValues={{
                    materialId: materials[0]?.id || '',
                    quantity: '',
                    note: ''
                  }}
                  validationSchema={Yup.object({
                    materialId: Yup.number().required('Material is required'),
                    quantity: Yup.number().moreThan(0, 'Must be positive').required('Quantity is required'),
                    note: Yup.string()
                  })}
                  onSubmit={(vals, { resetForm }) =>
                    runAction(async () => {
                      await erpApi.createRequisition({
                        materialId: Number(vals.materialId),
                        quantity: Number(vals.quantity),
                        note: vals.note
                      });
                      resetForm();
                    }, 'Purchase Requisition created successfully')
                  }
                  submitLabel="Create Requisition"
                />
              </CardContent>
            </Card>
          )}

          <Card variant="outlined">
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Purchase Requisitions Register
              </Typography>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Req No</TableCell>
                    <TableCell>Date</TableCell>
                    <TableCell>Material</TableCell>
                    <TableCell align="right">Qty</TableCell>
                    <TableCell>Note</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell align="right">Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {requisitions.length === 0 ? (
                    <TableRow>
                      <TableCell colSpan={7} align="center">No requisitions found</TableCell>
                    </TableRow>
                  ) : (
                    requisitions.map((r) => (
                      <TableRow key={r.id}>
                        <TableCell sx={{ fontWeight: 600 }}>{r.reqNo}</TableCell>
                        <TableCell>{r.reqDate}</TableCell>
                        <TableCell>{r.material?.name}</TableCell>
                        <TableCell align="right">{r.quantity} {r.material?.unit?.symbol || ''}</TableCell>
                        <TableCell>{r.note || '-'}</TableCell>
                        <TableCell>
                          <Chip size="small" label={r.status} color={getStatusChipColor(r.status)} />
                        </TableCell>
                        <TableCell align="right">
                          <Stack direction="row" spacing={1} justifyContent="flex-end">
                            {r.status === 'DRAFT' && hasPermission('PO') && (
                              <>
                                <Tooltip title="Edit Requisition">
                                  <IconButton size="small" color="primary" onClick={() => openPrEdit(r)}>
                                    <EditIcon fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                                <Button
                                  size="small"
                                  variant="outlined"
                                  color="success"
                                  onClick={() => runAction(() => erpApi.approveRequisition(r.id), `Requisition ${r.reqNo} Approved`)}
                                >
                                  Approve
                                </Button>
                                <Button
                                  size="small"
                                  variant="outlined"
                                  color="warning"
                                  onClick={() => runAction(() => erpApi.cancelRequisition(r.id), `Requisition ${r.reqNo} Cancelled`)}
                                >
                                  Cancel
                                </Button>
                                <Tooltip title="Delete Requisition">
                                  <IconButton
                                    size="small"
                                    color="error"
                                    onClick={() => handleOpenDelete('PR', r.id, r.reqNo, 'Are you sure you want to delete this DRAFT requisition?')}
                                  >
                                    <DeleteIcon fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                              </>
                            )}

                            {r.status === 'APPROVED' && hasPermission('PO') && (
                              <>
                                <Button
                                  size="small"
                                  variant="contained"
                                  color="primary"
                                  startIcon={<SwapHorizIcon />}
                                  onClick={() => openPrConvert(r)}
                                >
                                  Convert to PO
                                </Button>
                                <Button
                                  size="small"
                                  variant="outlined"
                                  color="warning"
                                  onClick={() => runAction(() => erpApi.cancelRequisition(r.id), `Requisition ${r.reqNo} Cancelled`)}
                                >
                                  Cancel
                                </Button>
                              </>
                            )}

                            {r.status === 'CANCELLED' && hasPermission('PO') && (
                              <Tooltip title="Delete Cancelled Requisition">
                                <IconButton
                                  size="small"
                                  color="error"
                                  onClick={() => handleOpenDelete('PR', r.id, r.reqNo, 'Are you sure you want to delete this cancelled requisition?')}
                                >
                                  <DeleteIcon fontSize="small" />
                                </IconButton>
                              </Tooltip>
                            )}
                          </Stack>
                        </TableCell>
                      </TableRow>
                    ))
                  )}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </Stack>
      )}

      {/* TAB 2: PURCHASE ORDERS (PO) */}
      {tab === 'PO' && (
        <Stack spacing={3}>
          {hasPermission('PO') && (
            <Card variant="outlined">
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  New Purchase Order (Direct)
                </Typography>
                <DynamicFormikForm
                  inline
                  fields={[
                    {
                      name: 'partyId',
                      label: 'Supplier / Mandi Trader',
                      type: 'select',
                      options: suppliers.map((s) => ({ value: s.id, label: s.name }))
                    },
                    {
                      name: 'materialId',
                      label: 'Material (Paddy/Bags)',
                      type: 'select',
                      options: materials.map((m) => ({ value: m.id, label: `${m.name} (${m.code})` }))
                    },
                    { name: 'quantity', label: 'Quantity', type: 'number' },
                    { name: 'rate', label: 'Rate (₹)', type: 'number' }
                  ]}
                  initialValues={{
                    partyId: suppliers[0]?.id || '',
                    materialId: materials[0]?.id || '',
                    quantity: '',
                    rate: ''
                  }}
                  validationSchema={Yup.object({
                    partyId: Yup.number().required('Supplier is required'),
                    materialId: Yup.number().required('Material is required'),
                    quantity: Yup.number().moreThan(0, 'Quantity must be positive').required(),
                    rate: Yup.number().moreThan(0, 'Rate must be positive').required()
                  })}
                  onSubmit={(vals, { resetForm }) =>
                    runAction(async () => {
                      await erpApi.createPurchaseOrder({
                        partyId: Number(vals.partyId),
                        lines: [
                          {
                            materialId: Number(vals.materialId),
                            quantity: Number(vals.quantity),
                            rate: Number(vals.rate)
                          }
                        ]
                      });
                      resetForm();
                    }, 'Purchase Order Created Successfully')
                  }
                  submitLabel="Create PO"
                />
              </CardContent>
            </Card>
          )}

          <Card variant="outlined">
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Purchase Orders Register
              </Typography>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>PO No</TableCell>
                    <TableCell>Date</TableCell>
                    <TableCell>Supplier</TableCell>
                    <TableCell>Items / Quantities / Rate</TableCell>
                    <TableCell align="right">Total Est. (₹)</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell align="right">Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {orders.length === 0 ? (
                    <TableRow>
                      <TableCell colSpan={7} align="center">No purchase orders found</TableCell>
                    </TableRow>
                  ) : (
                    orders.map((o) => {
                      const totalAmt = (o.lines || []).reduce(
                        (sum, l) => sum + (Number(l.quantity) * Number(l.rate)),
                        0
                      );
                      return (
                        <TableRow key={o.id}>
                          <TableCell sx={{ fontWeight: 600 }}>{o.poNo}</TableCell>
                          <TableCell>{o.orderDate}</TableCell>
                          <TableCell>{o.supplier?.name}</TableCell>
                          <TableCell>
                            {(o.lines || []).map((l, idx) => (
                              <Typography key={idx} variant="body2" sx={{ fontSize: '0.85rem' }}>
                                {l.material?.name}: {l.quantity} @ ₹{l.rate}
                              </Typography>
                            ))}
                          </TableCell>
                          <TableCell align="right" sx={{ fontWeight: 600 }}>
                            ₹{totalAmt.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                          </TableCell>
                          <TableCell>
                            <Chip size="small" label={o.status} color={getStatusChipColor(o.status)} />
                          </TableCell>
                          <TableCell align="right">
                            <Stack direction="row" spacing={1} justifyContent="flex-end">
                              {o.status === 'DRAFT' && hasPermission('PO') && (
                                <>
                                  <Tooltip title="Edit Purchase Order">
                                    <IconButton size="small" color="primary" onClick={() => openPoEdit(o)}>
                                      <EditIcon fontSize="small" />
                                    </IconButton>
                                  </Tooltip>
                                  <Button
                                    size="small"
                                    variant="outlined"
                                    color="success"
                                    onClick={() => runAction(() => erpApi.approvePurchaseOrder(o.id), `PO ${o.poNo} Approved`)}
                                  >
                                    Approve
                                  </Button>
                                  <Button
                                    size="small"
                                    variant="outlined"
                                    color="warning"
                                    onClick={() => runAction(() => erpApi.cancelPurchaseOrder(o.id), `PO ${o.poNo} Cancelled`)}
                                  >
                                    Cancel
                                  </Button>
                                  <Tooltip title="Delete Purchase Order">
                                    <IconButton
                                      size="small"
                                      color="error"
                                      onClick={() => handleOpenDelete('PO', o.id, o.poNo, 'Are you sure you want to delete this DRAFT Purchase Order?')}
                                    >
                                      <DeleteIcon fontSize="small" />
                                    </IconButton>
                                  </Tooltip>
                                </>
                              )}

                              {o.status === 'APPROVED' && (
                                <>
                                  {hasPermission('GRN') && (
                                    <Button
                                      size="small"
                                      variant="contained"
                                      color="primary"
                                      onClick={() => runAction(() => erpApi.receiveGoods(o.id), `Goods Receipt (GRN) Generated for ${o.poNo}`)}
                                    >
                                      Receive (GRN)
                                    </Button>
                                  )}
                                  {hasPermission('PO') && (
                                    <Button
                                      size="small"
                                      variant="outlined"
                                      color="warning"
                                      onClick={() => runAction(() => erpApi.cancelPurchaseOrder(o.id), `PO ${o.poNo} Cancelled`)}
                                    >
                                      Cancel
                                    </Button>
                                  )}
                                </>
                              )}

                              {o.status === 'CANCELLED' && hasPermission('PO') && (
                                <Tooltip title="Delete Cancelled Purchase Order">
                                  <IconButton
                                    size="small"
                                    color="error"
                                    onClick={() => handleOpenDelete('PO', o.id, o.poNo, 'Are you sure you want to delete this cancelled PO?')}
                                  >
                                    <DeleteIcon fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                              )}
                            </Stack>
                          </TableCell>
                        </TableRow>
                      );
                    })
                  )}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </Stack>
      )}

      {/* TAB 3: GOODS RECEIPTS (GRN) */}
      {tab === 'GRN' && (
        <Card variant="outlined">
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Goods Receipt Notes (Weighbridge & Quality Inspection)
            </Typography>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>GRN No</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell>PO Ref</TableCell>
                  <TableCell>Supplier</TableCell>
                  <TableCell>Received Items (Qty & Rate)</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {grns.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} align="center">No Goods Receipts found</TableCell>
                  </TableRow>
                ) : (
                  grns.map((g) => (
                    <TableRow key={g.id}>
                      <TableCell sx={{ fontWeight: 600 }}>{g.grnNo}</TableCell>
                      <TableCell>{g.receiptDate}</TableCell>
                      <TableCell>{g.purchaseOrder?.poNo}</TableCell>
                      <TableCell>{g.purchaseOrder?.supplier?.name}</TableCell>
                      <TableCell>
                        {(g.lines || []).map((l, idx) => (
                          <Typography key={idx} variant="body2" sx={{ fontSize: '0.85rem' }}>
                            {l.material?.name}: {l.quantity} @ ₹{l.rate}
                          </Typography>
                        ))}
                      </TableCell>
                      <TableCell>
                        <Chip size="small" label={g.status} color={getStatusChipColor(g.status)} />
                      </TableCell>
                      <TableCell align="right">
                        <Stack direction="row" spacing={1} justifyContent="flex-end">
                          {g.status === 'QC_PENDING' && (
                            <>
                              {hasPermission('GRN') && (
                                <Tooltip title="Edit GRN quantities / rates">
                                  <IconButton size="small" color="primary" onClick={() => openGrnEdit(g)}>
                                    <EditIcon fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                              )}
                              {hasPermission('QC') && (
                                <>
                                  <Button
                                    size="small"
                                    variant="outlined"
                                    color="success"
                                    startIcon={<CheckCircleIcon />}
                                    onClick={() => runAction(() => erpApi.performQc(g.id, true), `QC Accepted: Stock updated for ${g.grnNo}`)}
                                  >
                                    Accept QC
                                  </Button>
                                  <Button
                                    size="small"
                                    variant="outlined"
                                    color="error"
                                    startIcon={<CancelIcon />}
                                    onClick={() => runAction(() => erpApi.performQc(g.id, false), `QC Rejected for ${g.grnNo}`)}
                                  >
                                    Reject QC
                                  </Button>
                                </>
                              )}
                              {hasPermission('GRN') && (
                                <Tooltip title="Delete GRN (Reverts PO to APPROVED)">
                                  <IconButton
                                    size="small"
                                    color="error"
                                    onClick={() => handleOpenDelete('GRN', g.id, g.grnNo, 'Deleting this GRN will automatically revert the linked PO back to APPROVED status so it can be re-received. Proceed?')}
                                  >
                                    <DeleteIcon fontSize="small" />
                                  </IconButton>
                                </Tooltip>
                              )}
                            </>
                          )}

                          {g.status === 'ACCEPTED' && hasPermission('PI') && (
                            <Button
                              size="small"
                              variant="contained"
                              color="primary"
                              onClick={() => runAction(() => erpApi.createPurchaseInvoice(g.id), `Purchase Invoice created for ${g.grnNo}`)}
                            >
                              Create Invoice
                            </Button>
                          )}

                          {g.status === 'REJECTED' && hasPermission('GRN') && (
                            <Tooltip title="Delete Rejected GRN">
                              <IconButton
                                size="small"
                                color="error"
                                onClick={() => handleOpenDelete('GRN', g.id, g.grnNo, 'Deleting this rejected GRN will reset the PO back to APPROVED. Proceed?')}
                              >
                                <DeleteIcon fontSize="small" />
                              </IconButton>
                            </Tooltip>
                          )}
                        </Stack>
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      )}

      {/* TAB 4: PURCHASE INVOICES (PI) */}
      {tab === 'PI' && (
        <Card variant="outlined">
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Purchase Invoices (Financial Payables)
            </Typography>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Invoice No</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell>GRN Ref</TableCell>
                  <TableCell>Supplier</TableCell>
                  <TableCell align="right">Total Amount (₹)</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {invoices.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} align="center">No purchase invoices found</TableCell>
                  </TableRow>
                ) : (
                  invoices.map((i) => (
                    <TableRow key={i.id}>
                      <TableCell sx={{ fontWeight: 600 }}>{i.invoiceNo}</TableCell>
                      <TableCell>{i.invoiceDate}</TableCell>
                      <TableCell>{i.goodsReceipt?.grnNo}</TableCell>
                      <TableCell>{i.supplier?.name}</TableCell>
                      <TableCell align="right" sx={{ fontWeight: 600 }}>
                        ₹{Number(i.totalAmount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </TableCell>
                      <TableCell>
                        <Chip size="small" label={i.status} color={getStatusChipColor(i.status)} />
                      </TableCell>
                      <TableCell align="right">
                        {i.status === 'POSTED' && hasPermission('PI') && (
                          <Button
                            size="small"
                            variant="outlined"
                            color="error"
                            onClick={() => runAction(() => erpApi.cancelPurchaseInvoice(i.id), `Invoice ${i.invoiceNo} reversed in accounting`)}
                          >
                            Cancel (Reverse)
                          </Button>
                        )}
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      )}

      {/* TAB 5: PURCHASE RETURNS */}
      {tab === 'RETURN' && (
        <Card variant="outlined">
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Purchase Returns (Debit Notes)
            </Typography>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Return No</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell>Invoice Ref</TableCell>
                  <TableCell>Material</TableCell>
                  <TableCell align="right">Qty Returned</TableCell>
                  <TableCell align="right">Debit Amount (₹)</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {returns.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={6} align="center">No purchase returns recorded</TableCell>
                  </TableRow>
                ) : (
                  returns.map((ret) => (
                    <TableRow key={ret.id}>
                      <TableCell sx={{ fontWeight: 600 }}>{ret.returnNo}</TableCell>
                      <TableCell>{ret.returnDate}</TableCell>
                      <TableCell>{ret.purchaseInvoice?.invoiceNo}</TableCell>
                      <TableCell>{ret.material?.name}</TableCell>
                      <TableCell align="right">{ret.quantity}</TableCell>
                      <TableCell align="right" sx={{ fontWeight: 600 }}>
                        ₹{Number(ret.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      )}

      {/* --- DIALOG 1: EDIT REQUISITION --- */}
      <Dialog open={prEditOpen} onClose={() => setPrEditOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Edit Purchase Requisition: {prEditData.reqNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <TextField
              select
              label="Raw Material"
              value={prEditData.materialId}
              onChange={(e) => setPrEditData({ ...prEditData, materialId: e.target.value })}
              fullWidth
            >
              {materials.map((m) => (
                <MenuItem key={m.id} value={m.id}>
                  {m.name} ({m.code})
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label="Required Quantity"
              type="number"
              value={prEditData.quantity}
              onChange={(e) => setPrEditData({ ...prEditData, quantity: e.target.value })}
              fullWidth
            />
            <TextField
              label="Requirement Note / Purpose"
              multiline
              rows={2}
              value={prEditData.note}
              onChange={(e) => setPrEditData({ ...prEditData, note: e.target.value })}
              fullWidth
            />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setPrEditOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleSavePrEdit}>Save Changes</Button>
        </DialogActions>
      </Dialog>

      {/* --- DIALOG 2: CONVERT REQUISITION TO PO --- */}
      <Dialog open={prConvertOpen} onClose={() => setPrConvertOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Convert PR to Purchase Order</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">
              Converting Requisition <strong>{prConvertData.pr?.reqNo}</strong> ({prConvertData.pr?.material?.name} - {prConvertData.pr?.quantity} units)
            </Alert>
            <TextField
              select
              label="Select Supplier / Mandi Trader"
              value={prConvertData.supplierId}
              onChange={(e) => setPrConvertData({ ...prConvertData, supplierId: e.target.value })}
              fullWidth
            >
              {suppliers.map((s) => (
                <MenuItem key={s.id} value={s.id}>
                  {s.name}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label="Negotiated Rate (₹ per unit)"
              type="number"
              value={prConvertData.rate}
              onChange={(e) => setPrConvertData({ ...prConvertData, rate: e.target.value })}
              fullWidth
            />
            {prConvertData.rate && (
              <Typography variant="body2" color="text.secondary">
                Estimated Total: ₹{(Number(prConvertData.pr?.quantity || 0) * Number(prConvertData.rate)).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
              </Typography>
            )}
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setPrConvertOpen(false)}>Cancel</Button>
          <Button variant="contained" color="primary" onClick={handleExecutePrConvert}>
            Generate Purchase Order
          </Button>
        </DialogActions>
      </Dialog>

      {/* --- DIALOG 3: EDIT PURCHASE ORDER --- */}
      <Dialog open={poEditOpen} onClose={() => setPoEditOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Edit Purchase Order: {poEditData.poNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <TextField
              select
              label="Supplier / Mandi Trader"
              value={poEditData.partyId}
              onChange={(e) => setPoEditData({ ...poEditData, partyId: e.target.value })}
              fullWidth
            >
              {suppliers.map((s) => (
                <MenuItem key={s.id} value={s.id}>
                  {s.name}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              select
              label="Material"
              value={poEditData.materialId}
              onChange={(e) => setPoEditData({ ...poEditData, materialId: e.target.value })}
              fullWidth
            >
              {materials.map((m) => (
                <MenuItem key={m.id} value={m.id}>
                  {m.name} ({m.code})
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label="Order Quantity"
              type="number"
              value={poEditData.quantity}
              onChange={(e) => setPoEditData({ ...poEditData, quantity: e.target.value })}
              fullWidth
            />
            <TextField
              label="Purchase Rate (₹)"
              type="number"
              value={poEditData.rate}
              onChange={(e) => setPoEditData({ ...poEditData, rate: e.target.value })}
              fullWidth
            />
            {poEditData.quantity && poEditData.rate && (
              <Typography variant="body2" color="text.secondary">
                Updated Total Amount: ₹{(Number(poEditData.quantity) * Number(poEditData.rate)).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
              </Typography>
            )}
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setPoEditOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleSavePoEdit}>Save Changes</Button>
        </DialogActions>
      </Dialog>

      {/* --- DIALOG 4: EDIT GRN LINES --- */}
      <Dialog open={grnEditOpen} onClose={() => setGrnEditOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>Edit Goods Receipt Note: {grnEditData.grnNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">
              Adjust received quantity or billing rate according to weighbridge slip before QC approval.
            </Alert>
            {grnEditData.lines.map((line, idx) => (
              <Box key={idx} display="flex" gap={2} alignItems="center">
                <TextField
                  label="Material"
                  value={line.materialName || ''}
                  disabled
                  sx={{ flex: 2 }}
                />
                <TextField
                  label="Received Qty"
                  type="number"
                  value={line.quantity}
                  onChange={(e) => handleGrnLineChange(idx, 'quantity', e.target.value)}
                  sx={{ flex: 1 }}
                />
                <TextField
                  label="Rate (₹)"
                  type="number"
                  value={line.rate}
                  onChange={(e) => handleGrnLineChange(idx, 'rate', e.target.value)}
                  sx={{ flex: 1 }}
                />
              </Box>
            ))}
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setGrnEditOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleSaveGrnEdit}>Save GRN</Button>
        </DialogActions>
      </Dialog>

      {/* --- DIALOG 5: CONFIRM DELETE --- */}
      <Dialog open={deleteConfirm.open} onClose={() => setDeleteConfirm({ ...deleteConfirm, open: false })}>
        <DialogTitle sx={{ color: 'error.main' }}>Confirm Deletion</DialogTitle>
        <DialogContent>
          <Typography gutterBottom>
            Are you sure you want to delete <strong>{deleteConfirm.code}</strong>?
          </Typography>
          {deleteConfirm.warning && (
            <Alert severity="warning" sx={{ mt: 1 }}>
              {deleteConfirm.warning}
            </Alert>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteConfirm({ ...deleteConfirm, open: false })}>Cancel</Button>
          <Button variant="contained" color="error" onClick={handleExecuteDelete}>
            Delete Permanently
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};
