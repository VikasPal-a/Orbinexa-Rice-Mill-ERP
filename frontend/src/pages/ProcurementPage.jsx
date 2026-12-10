import React, { useEffect, useState, useCallback, useMemo } from 'react';
import * as Yup from 'yup';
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
  Divider,
  ButtonGroup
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
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { ErpDataGrid } from '../components/ErpDataGrid';
import { useServerGrid } from '../hooks/useServerGrid';
import { erpApi } from '../api/erpApi';
import { useAuth } from '../context/AuthContext';

export const ProcurementPage = () => {
  const { user, hasPermission } = useAuth();
  const isAdmin = user?.role === 'Admin' || hasPermission('ADM');

  const [tab, setTab] = useState('PO');

  const [suppliers, setSuppliers] = useState([]);
  const [materials, setMaterials] = useState([]);

  const [invoiceView, setInvoiceView] = useState('ACTIVE');
  const [msg, setMsg] = useState({ type: '', text: '' });

  // Server-side indexed grids for all 5 P2P modules
  const prGrid = useServerGrid(erpApi.getRequisitionsPaged, { status: '' }, 10);
  const poGrid = useServerGrid(erpApi.getPurchaseOrdersPaged, { status: '' }, 10);
  const grnGrid = useServerGrid(erpApi.getGrnsPaged, { status: '' }, 10);
  const invGrid = useServerGrid(erpApi.getPurchaseInvoicesPaged, { status: '', cancelledOnly: false }, 10);
  const prtGrid = useServerGrid(erpApi.getPurchaseReturnsPaged, {}, 10);

  // Dialog States
  const [prEditOpen, setPrEditOpen] = useState(false);
  const [prEditData, setPrEditData] = useState({ id: null, reqNo: '', materialId: '', quantity: '', note: '' });

  const [prConvertOpen, setPrConvertOpen] = useState(false);
  const [prConvertData, setPrConvertData] = useState({ pr: null, supplierId: '', rate: '' });

  const [poEditOpen, setPoEditOpen] = useState(false);
  const [poEditData, setPoEditData] = useState({ id: null, poNo: '', partyId: '', materialId: '', quantity: '', rate: '' });

  const [weighbridgeOpen, setWeighbridgeOpen] = useState(false);
  const [weighbridgeData, setWeighbridgeData] = useState({
    poId: null, poNo: '', supplierName: '', materialName: '', orderedQty: '', rate: '',
    truckNumber: '', grossWeight: '', tareWeight: '', netWeight: '', bagCount: '', remarks: ''
  });

  const [grnEditOpen, setGrnEditOpen] = useState(false);
  const [grnEditData, setGrnEditData] = useState({
    id: null, grnNo: '', truckNumber: '', grossWeight: '', tareWeight: '', netWeight: '', bagCount: '', remarks: '', lines: []
  });

  const [returnDialogOpen, setReturnDialogOpen] = useState(false);
  const [returnData, setReturnData] = useState({
    isEdit: false, id: null, invoiceId: '', materialName: '', quantity: '', maxQuantity: 0, rate: 0, reason: ''
  });

  const [deleteConfirm, setDeleteConfirm] = useState({ open: false, type: '', id: null, code: '', warning: '' });

  const loadAll = useCallback(async () => {
    try {
      const [sups, mats] = await Promise.all([
        erpApi.getParties('SUPPLIER').catch(() => []),
        erpApi.getMaterials().catch(() => [])
      ]);
      setSuppliers(sups || []);
      setMaterials(mats || []);
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to load procurement masters' });
    }
  }, []);

  const refreshGrids = useCallback(() => {
    prGrid.refresh();
    poGrid.refresh();
    grnGrid.refresh();
    invGrid.refresh();
    prtGrid.refresh();
  }, [prGrid, poGrid, grnGrid, invGrid, prtGrid]);

  useEffect(() => { loadAll(); }, [loadAll]);

  const runAction = async (fn, successText) => {
    try {
      await fn();
      setMsg({ type: 'success', text: successText });
      refreshGrids();
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || e.message || 'Action failed' });
    }
  };

  const getStatusChipColor = (status) => {
    switch (status) {
      case 'DRAFT': return 'default';
      case 'APPROVED': case 'ACCEPTED': case 'POSTED': return 'success';
      case 'PENDING_APPROVAL': case 'QC_PENDING': return 'warning';
      case 'CONVERTED': return 'primary';
      case 'RECEIVED': return 'info';
      case 'CANCELLED': case 'REJECTED': return 'error';
      default: return 'default';
    }
  };

  const handleOpenDelete = (type, id, code, warning) => {
    setDeleteConfirm({ open: true, type, id, code, warning });
  };

  const handleExecuteDelete = () => {
    const { type, id, code } = deleteConfirm;
    setDeleteConfirm({ open: false, type: '', id: null, code: '', warning: '' });
    if (type === 'PR') runAction(() => erpApi.deleteRequisition(id), `Requisition ${code} deleted`);
    else if (type === 'PO') runAction(() => erpApi.deletePurchaseOrder(id), `Purchase Order ${code} deleted`);
    else if (type === 'GRN') runAction(() => erpApi.deleteGrn(id), `GRN ${code} deleted and PO reverted to APPROVED`);
  };

  const openPrEdit = (pr) => {
    setPrEditData({ id: pr.id, reqNo: pr.reqNo, materialId: pr.material?.id || '', quantity: pr.quantity || '', note: pr.note || '' });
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
    }), `Requisition ${prEditData.reqNo} updated`);
  };

  const openPrConvert = (pr) => {
    setPrConvertData({ pr, supplierId: suppliers[0]?.id || '', rate: '' });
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

  const openPoEdit = (po) => {
    const firstLine = po.lines?.[0] || {};
    setPoEditData({
      id: po.id, poNo: po.poNo, partyId: po.supplier?.id || '',
      materialId: firstLine.material?.id || '', quantity: firstLine.quantity || '', rate: firstLine.rate || ''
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
      lines: [{ materialId: Number(poEditData.materialId), quantity: Number(poEditData.quantity), rate: Number(poEditData.rate) }]
    }), `Purchase Order ${poEditData.poNo} updated`);
  };

  const openReceiveWeighbridge = (po) => {
    const firstLine = po.lines?.[0] || {};
    setWeighbridgeData({
      poId: po.id, poNo: po.poNo, supplierName: po.supplier?.name || '',
      materialName: firstLine.material?.name || '', orderedQty: firstLine.quantity || 0, rate: firstLine.rate || 0,
      truckNumber: '', grossWeight: '', tareWeight: '', netWeight: '', bagCount: '', remarks: ''
    });
    setWeighbridgeOpen(true);
  };

  const handleGrossOrTareChange = (gross, tare) => {
    let net = '';
    const g = Number(gross), t = Number(tare);
    if (!isNaN(g) && !isNaN(t) && gross !== '' && tare !== '') {
      net = g - t > 0 ? (g - t).toFixed(3) : '0.000';
    }
    setWeighbridgeData((prev) => ({ ...prev, grossWeight: gross, tareWeight: tare, netWeight: net }));
  };

  const handleExecuteReceiveWeighbridge = () => {
    const { poId, poNo, truckNumber, grossWeight, tareWeight, netWeight, bagCount, remarks } = weighbridgeData;
    if (grossWeight && tareWeight && Number(grossWeight) < Number(tareWeight)) {
      setMsg({ type: 'error', text: 'Gross weight cannot be less than Tare weight' });
      return;
    }
    setWeighbridgeOpen(false);
    runAction(async () => {
      await erpApi.receiveGoods(poId, {
        truckNumber,
        grossWeight: grossWeight ? Number(grossWeight) : null,
        tareWeight: tareWeight ? Number(tareWeight) : null,
        netWeight: netWeight ? Number(netWeight) : null,
        bagCount: bagCount ? Number(bagCount) : null,
        remarks
      });
      setTab('GRN');
    }, `GRN generated for ${poNo}`);
  };

  const openGrnEdit = (grn) => {
    setGrnEditData({
      id: grn.id, grnNo: grn.grnNo, truckNumber: grn.truckNumber || '',
      grossWeight: grn.grossWeight || '', tareWeight: grn.tareWeight || '', netWeight: grn.netWeight || '',
      bagCount: grn.bagCount || '', remarks: grn.remarks || '',
      lines: (grn.lines || []).map((l) => ({
        id: l.id, materialId: l.material?.id, materialName: l.material?.name, quantity: l.quantity, rate: l.rate
      }))
    });
    setGrnEditOpen(true);
  };

  const handleGrnLineChange = (index, field, value) => {
    setGrnEditData((prev) => {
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
      truckNumber: grnEditData.truckNumber,
      grossWeight: grnEditData.grossWeight ? Number(grnEditData.grossWeight) : null,
      tareWeight: grnEditData.tareWeight ? Number(grnEditData.tareWeight) : null,
      netWeight: grnEditData.netWeight ? Number(grnEditData.netWeight) : null,
      bagCount: grnEditData.bagCount ? Number(grnEditData.bagCount) : null,
      remarks: grnEditData.remarks,
      lines: grnEditData.lines.map((l) => ({ materialId: Number(l.materialId), quantity: Number(l.quantity), rate: Number(l.rate) }))
    }), `GRN ${grnEditData.grnNo} updated`);
  };

  const openCreateReturn = (inv) => {
    const firstLine = inv.goodsReceipt?.lines?.[0] || {};
    setReturnData({
      isEdit: false, id: null, invoiceId: inv.id, materialName: firstLine.material?.name || 'Raw Material',
      quantity: '', maxQuantity: firstLine.quantity || 0, rate: firstLine.rate || 0, reason: ''
    });
    setReturnDialogOpen(true);
  };

  const openEditReturn = (ret) => {
    setReturnData({
      isEdit: true, id: ret.id, invoiceId: ret.purchaseInvoice?.id, materialName: ret.material?.name || '',
      quantity: ret.quantity, maxQuantity: 999999, rate: ret.amount / (ret.quantity || 1), reason: ret.reason || ''
    });
    setReturnDialogOpen(true);
  };

  const handleSaveReturn = () => {
    const { isEdit, id, invoiceId, quantity, reason } = returnData;
    if (!quantity || Number(quantity) <= 0) {
      setMsg({ type: 'error', text: 'Return quantity must be greater than zero' });
      return;
    }
    setReturnDialogOpen(false);
    if (isEdit) {
      runAction(() => erpApi.updatePurchaseReturn(id, { invoiceId, quantity: Number(quantity), reason }), 'Purchase Return updated');
    } else {
      runAction(async () => {
        await erpApi.createPurchaseReturn({ invoiceId: Number(invoiceId), quantity: Number(quantity), reason });
        setTab('RETURN');
      }, 'Purchase Return (Debit Note) created');
    }
  };

  // Unused client-side arrays replaced by invGrid server-side filtering

  // AG Grid Columns
  const prCols = useMemo(() => [
    { headerName: 'Req No', field: 'reqNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'reqDate', maxWidth: 105 },
    { headerName: 'Material', valueGetter: (p) => p.data.material?.name || '-' },
    { headerName: 'Qty', valueGetter: (p) => `${p.data.quantity} ${p.data.material?.unitName || ''}`, maxWidth: 110 },
    { headerName: 'Note', valueGetter: (p) => p.data.note || '-' },
    { headerName: 'Status', field: 'status', maxWidth: 110, cellRenderer: (p) => <Chip size="small" label={p.value} color={getStatusChipColor(p.value)} /> },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 230,
      cellRenderer: (p) => (
        <Stack direction="row" spacing={0.5} alignItems="center">
          {p.data.status === 'DRAFT' && hasPermission('PO') && (
            <>
              <Tooltip title="Edit"><IconButton size="small" color="primary" onClick={() => openPrEdit(p.data)}><EditIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
              <Button size="small" variant="outlined" color="success" onClick={() => runAction(() => erpApi.approveRequisition(p.data.id), `PR ${p.data.reqNo} Approved`)}>Approve</Button>
              <Button size="small" variant="outlined" color="warning" onClick={() => runAction(() => erpApi.cancelRequisition(p.data.id), `PR ${p.data.reqNo} Cancelled`)}>Cancel</Button>
              <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => handleOpenDelete('PR', p.data.id, p.data.reqNo, 'Delete DRAFT requisition?')}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
            </>
          )}
          {p.data.status === 'APPROVED' && hasPermission('PO') && (
            <>
              <Button size="small" variant="contained" startIcon={<SwapHorizIcon sx={{ fontSize: 14 }} />} onClick={() => openPrConvert(p.data)}>Convert PO</Button>
              <Button size="small" variant="outlined" color="warning" onClick={() => runAction(() => erpApi.cancelRequisition(p.data.id), `PR ${p.data.reqNo} Cancelled`)}>Cancel</Button>
            </>
          )}
          {p.data.status === 'CANCELLED' && hasPermission('PO') && (
            <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => handleOpenDelete('PR', p.data.id, p.data.reqNo, 'Delete cancelled requisition?')}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
          )}
        </Stack>
      )
    }
  ], []);

  const poCols = useMemo(() => [
    { headerName: 'PO No', field: 'poNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'orderDate', maxWidth: 105 },
    { headerName: 'Supplier', valueGetter: (p) => p.data.supplier?.name || '-', minWidth: 140 },
    {
      headerName: 'Items / Qty / Rate',
      flex: 1.5,
      minWidth: 185,
      valueGetter: (p) => (p.data.lines || []).map((l) => `${l.material?.name}: ${l.quantity} @ ₹${l.rate}`).join(', ')
    },
    {
      headerName: 'Total Est. (₹)',
      maxWidth: 120,
      cellStyle: { fontWeight: 600 },
      valueGetter: (p) => (p.data.lines || []).reduce((s, l) => s + Number(l.quantity) * Number(l.rate), 0),
      valueFormatter: (p) => `₹${Number(p.value || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}`
    },
    { headerName: 'Status', field: 'status', maxWidth: 110, cellRenderer: (p) => <Chip size="small" label={p.value} color={getStatusChipColor(p.value)} /> },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 250,
      cellRenderer: (p) => (
        <Stack direction="row" spacing={0.5} alignItems="center">
          {p.data.status === 'DRAFT' && (
            <>
              {hasPermission('PO') && <Tooltip title="Edit"><IconButton size="small" color="primary" onClick={() => openPoEdit(p.data)}><EditIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>}
              {(isAdmin || hasPermission('PO')) && <Button size="small" variant="outlined" color="success" onClick={() => runAction(() => erpApi.approvePurchaseOrder(p.data.id), `PO ${p.data.poNo} Approved`)}>{isAdmin ? 'Approve (Admin)' : 'Approve'}</Button>}
              {hasPermission('PO') && <Button size="small" variant="outlined" color="warning" onClick={() => runAction(() => erpApi.cancelPurchaseOrder(p.data.id), `PO ${p.data.poNo} Cancelled`)}>Cancel</Button>}
              {hasPermission('PO') && <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => handleOpenDelete('PO', p.data.id, p.data.poNo, 'Delete DRAFT PO?')}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>}
            </>
          )}
          {p.data.status === 'APPROVED' && (
            <>
              {(hasPermission('GRN') || hasPermission('PO')) && <Button size="small" variant="contained" startIcon={<LocalShippingIcon sx={{ fontSize: 14 }} />} onClick={() => openReceiveWeighbridge(p.data)}>Receive (GRN)</Button>}
              {hasPermission('PO') && <Button size="small" variant="outlined" color="warning" onClick={() => runAction(() => erpApi.cancelPurchaseOrder(p.data.id), `PO ${p.data.poNo} Cancelled`)}>Cancel</Button>}
            </>
          )}
          {p.data.status === 'CANCELLED' && hasPermission('PO') && (
            <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => handleOpenDelete('PO', p.data.id, p.data.poNo, 'Delete cancelled PO?')}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
          )}
        </Stack>
      )
    }
  ], [isAdmin]);

  const grnCols = useMemo(() => [
    { headerName: 'GRN No', field: 'grnNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'receiptDate', maxWidth: 105 },
    { headerName: 'PO Ref', valueGetter: (p) => p.data.purchaseOrder?.poNo || '-', minWidth: 130 },
    { headerName: 'Truck / Bags', minWidth: 130, valueGetter: (p) => `${p.data.truckNumber || 'N/A'} (${p.data.bagCount || '-'} Bags)` },
    { headerName: 'Gross / Tare / Net', minWidth: 150, valueGetter: (p) => p.data.netWeight ? `Net: ${p.data.netWeight} Kg (G:${p.data.grossWeight || '-'} T:${p.data.tareWeight || '-'})` : 'Standard Wt' },
    { headerName: 'Supplier', valueGetter: (p) => p.data.purchaseOrder?.supplier?.name || '-', minWidth: 130 },
    { headerName: 'Items', minWidth: 150, valueGetter: (p) => (p.data.lines || []).map((l) => `${l.material?.name}: ${l.quantity} @ ₹${l.rate}`).join(', ') },
    { headerName: 'Status', field: 'status', maxWidth: 115, cellRenderer: (p) => <Chip size="small" label={p.value} color={getStatusChipColor(p.value)} /> },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 260,
      cellRenderer: (p) => (
        <Stack direction="row" spacing={0.5} alignItems="center">
          {p.data.status === 'QC_PENDING' && (
            <>
              {(hasPermission('GRN') || hasPermission('PO')) && <Tooltip title="Edit"><IconButton size="small" color="primary" onClick={() => openGrnEdit(p.data)}><EditIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>}
              {hasPermission('QC') && (
                <>
                  <Button size="small" variant="outlined" color="success" onClick={() => runAction(() => erpApi.performQc(p.data.id, true), `QC Accepted: ${p.data.grnNo}`)}>Accept QC</Button>
                  <Button size="small" variant="outlined" color="error" onClick={() => runAction(() => erpApi.performQc(p.data.id, false), `QC Rejected: ${p.data.grnNo}`)}>Reject</Button>
                </>
              )}
              {(hasPermission('GRN') || hasPermission('PO')) && <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => handleOpenDelete('GRN', p.data.id, p.data.grnNo, 'Deleting GRN reverts PO to APPROVED. Proceed?')}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>}
            </>
          )}
          {p.data.status === 'ACCEPTED' && (hasPermission('PI') || hasPermission('PO')) && (
            <Button size="small" variant="contained" onClick={() => runAction(() => erpApi.createPurchaseInvoice(p.data.id), `Invoice created for ${p.data.grnNo}`)}>Create Invoice</Button>
          )}
          {p.data.status === 'REJECTED' && (hasPermission('GRN') || hasPermission('PO')) && (
            <Tooltip title="Delete"><IconButton size="small" color="error" onClick={() => handleOpenDelete('GRN', p.data.id, p.data.grnNo, 'Delete rejected GRN and reset PO?')}><DeleteIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
          )}
        </Stack>
      )
    }
  ], []);

  const activeInvCols = useMemo(() => [
    { headerName: 'Invoice No', field: 'invoiceNo', minWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'invoiceDate', maxWidth: 105 },
    { headerName: 'Supplier', valueGetter: (p) => p.data.supplier?.name || '-', minWidth: 140 },
    { headerName: 'GRN Ref', valueGetter: (p) => p.data.goodsReceipt?.grnNo || '-', minWidth: 135 },
    { headerName: 'Total (₹)', field: 'totalAmount', maxWidth: 120, cellStyle: { fontWeight: 600 }, valueFormatter: (p) => `₹${Number(p.value || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}` },
    { headerName: 'Approval', field: 'status', maxWidth: 135, cellRenderer: (p) => <Chip size="small" label={p.value} color={getStatusChipColor(p.value)} /> },
    {
      headerName: 'Settlement',
      maxWidth: 145,
      cellRenderer: (p) => {
        const isApproved = p.data.status === 'APPROVED' || p.data.status === 'POSTED';
        return <Chip size="small" label={isApproved ? 'Settled in Finance' : 'Awaiting Admin'} color={isApproved ? 'info' : 'default'} variant="outlined" />;
      }
    },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      minWidth: 230,
      cellRenderer: (p) => {
        const isApproved = p.data.status === 'APPROVED' || p.data.status === 'POSTED';
        const paid = Number(p.data.paidAmount || 0);
        return (
          <Stack direction="row" spacing={0.5} alignItems="center">
            {p.data.status === 'PENDING_APPROVAL' && (
              <>
                {isAdmin && <Button size="small" variant="contained" color="success" startIcon={<CheckCircleIcon sx={{ fontSize: 14 }} />} onClick={() => runAction(() => erpApi.approvePurchaseInvoice(p.data.id), `Invoice ${p.data.invoiceNo} Approved & Posted to Finance`)}>Approve</Button>}
                {(hasPermission('PI') || isAdmin) && <Button size="small" variant="outlined" color="warning" onClick={() => runAction(() => erpApi.cancelPurchaseInvoice(p.data.id), `Cancelled ${p.data.invoiceNo}`)}>Cancel</Button>}
              </>
            )}
            {isApproved && (
              <>
                {(hasPermission('PI') || isAdmin) && <Button size="small" variant="outlined" color="secondary" onClick={() => openCreateReturn(p.data)}>Return</Button>}
                {paid === 0 && (hasPermission('PI') || isAdmin) && <Button size="small" variant="outlined" color="error" onClick={() => runAction(() => erpApi.cancelPurchaseInvoice(p.data.id), `Reversed ${p.data.invoiceNo}`)}>Cancel</Button>}
              </>
            )}
          </Stack>
        );
      }
    }
  ], [isAdmin]);

  const cancelledInvCols = useMemo(() => [
    { headerName: 'Invoice No', field: 'invoiceNo', minWidth: 145, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'invoiceDate', maxWidth: 110 },
    { headerName: 'Supplier', valueGetter: (p) => p.data.supplier?.name || '-' },
    { headerName: 'GRN Ref', valueGetter: (p) => p.data.goodsReceipt?.grnNo || '-' },
    { headerName: 'Amount (₹)', field: 'totalAmount', cellStyle: { fontWeight: 600 }, valueFormatter: (p) => `₹${Number(p.value || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}` },
    { headerName: 'Status', maxWidth: 150, cellRenderer: () => <Chip size="small" label="CANCELLED / REVERSED" color="error" /> }
  ], []);

  const prtCols = useMemo(() => [
    { headerName: 'Return No', field: 'returnNo', minWidth: 145, cellStyle: { fontWeight: 600 } },
    { headerName: 'Date', field: 'returnDate', maxWidth: 105 },
    { headerName: 'Invoice Ref', valueGetter: (p) => p.data.purchaseInvoice?.invoiceNo || '-', minWidth: 140 },
    { headerName: 'Supplier', valueGetter: (p) => p.data.purchaseInvoice?.supplier?.name || '-', minWidth: 140 },
    { headerName: 'Material', valueGetter: (p) => p.data.material?.name || '-' },
    { headerName: 'Qty', field: 'quantity', maxWidth: 95 },
    { headerName: 'Debit Amt (₹)', field: 'amount', cellStyle: { fontWeight: 600, color: '#d32f2f' }, valueFormatter: (p) => `₹${Number(p.value || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}` },
    { headerName: 'Reason', valueGetter: (p) => p.data.reason || 'Goods Return' },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      maxWidth: 95,
      cellRenderer: (p) => (hasPermission('PI') || isAdmin) ? (
        <Tooltip title="Edit"><IconButton size="small" color="primary" onClick={() => openEditReturn(p.data)}><EditIcon sx={{ fontSize: 16 }} /></IconButton></Tooltip>
      ) : null
    }
  ], [isAdmin]);

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Typography variant="h5" fontWeight={600}>Procure-to-Pay (P2P) Management</Typography>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}

      <Tabs value={tab} onChange={(e, val) => setTab(val)} variant="scrollable" scrollButtons="auto" sx={{ borderBottom: 1, borderColor: 'divider' }}>
        <Tab icon={<AssignmentIcon fontSize="small" />} iconPosition="start" label={`Requisitions (${prGrid.totalElements})`} value="PR" />
        <Tab icon={<ShoppingCartIcon fontSize="small" />} iconPosition="start" label={`Purchase Orders (${poGrid.totalElements})`} value="PO" />
        <Tab icon={<InventoryIcon fontSize="small" />} iconPosition="start" label={`Goods Receipts (${grnGrid.totalElements})`} value="GRN" />
        <Tab icon={<ReceiptIcon fontSize="small" />} iconPosition="start" label={`Invoices (${invGrid.totalElements})`} value="PI" />
        <Tab icon={<AssignmentReturnIcon fontSize="small" />} iconPosition="start" label={`Returns (${prtGrid.totalElements})`} value="RETURN" />
      </Tabs>

      {tab === 'PR' && (
        <Stack spacing={2}>
          {hasPermission('PO') && (
            <Card variant="outlined"><CardContent>
              <Typography variant="h6" gutterBottom>Create Purchase Requisition (PR)</Typography>
              <DynamicFormikForm
                inline
                fields={[
                  { name: 'materialId', label: 'Raw Material', type: 'select', options: materials.map((m) => ({ value: m.id, label: `${m.name} (${m.code})` })) },
                  { name: 'quantity', label: 'Required Quantity', type: 'number' },
                  { name: 'note', label: 'Requirement Note', type: 'text' }
                ]}
                initialValues={{ materialId: materials[0]?.id || '', quantity: '', note: '' }}
                validationSchema={Yup.object({ materialId: Yup.number().required(), quantity: Yup.number().moreThan(0).required(), note: Yup.string() })}
                onSubmit={(vals, { resetForm }) => runAction(async () => {
                  await erpApi.createRequisition({ materialId: Number(vals.materialId), quantity: Number(vals.quantity), note: vals.note });
                  resetForm();
                }, 'Purchase Requisition created')}
                submitLabel="Create PR"
              />
            </CardContent></Card>
          )}
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="Purchase Requisitions Register"
              rowData={prGrid.rows}
              columnDefs={prCols}
              exportFileName="purchase-requisitions"
              serverSide
              page={prGrid.page}
              pageSize={prGrid.size}
              totalElements={prGrid.totalElements}
              totalPages={prGrid.totalPages}
              onPageChange={prGrid.setPage}
              onPageSizeChange={prGrid.setSize}
              searchValue={prGrid.search}
              onSearchChange={prGrid.setSearch}
              filterControls={
                <TextField select size="small" label="Status" value={prGrid.filters.status || ''} onChange={(e) => prGrid.setFilter('status', e.target.value)} sx={{ width: 135 }}>
                  <MenuItem value="">All Status</MenuItem>
                  <MenuItem value="DRAFT">DRAFT</MenuItem>
                  <MenuItem value="APPROVED">APPROVED</MenuItem>
                  <MenuItem value="CONVERTED">CONVERTED</MenuItem>
                  <MenuItem value="CANCELLED">CANCELLED</MenuItem>
                </TextField>
              }
            />
          </CardContent></Card>
        </Stack>
      )}

      {tab === 'PO' && (
        <Stack spacing={2}>
          {hasPermission('PO') && (
            <Card variant="outlined"><CardContent>
              <Typography variant="h6" gutterBottom>New Purchase Order (Direct)</Typography>
              <DynamicFormikForm
                inline
                fields={[
                  { name: 'partyId', label: 'Supplier / Mandi Trader', type: 'select', options: suppliers.map((s) => ({ value: s.id, label: s.name })) },
                  { name: 'materialId', label: 'Material', type: 'select', options: materials.map((m) => ({ value: m.id, label: `${m.name} (${m.code})` })) },
                  { name: 'quantity', label: 'Quantity', type: 'number' },
                  { name: 'rate', label: 'Rate (₹)', type: 'number' }
                ]}
                initialValues={{ partyId: suppliers[0]?.id || '', materialId: materials[0]?.id || '', quantity: '', rate: '' }}
                validationSchema={Yup.object({ partyId: Yup.number().required(), materialId: Yup.number().required(), quantity: Yup.number().moreThan(0).required(), rate: Yup.number().moreThan(0).required() })}
                onSubmit={(vals, { resetForm }) => runAction(async () => {
                  await erpApi.createPurchaseOrder({ partyId: Number(vals.partyId), lines: [{ materialId: Number(vals.materialId), quantity: Number(vals.quantity), rate: Number(vals.rate) }] });
                  resetForm();
                }, 'Purchase Order Created')}
                submitLabel="Create PO"
              />
            </CardContent></Card>
          )}
          <Card variant="outlined"><CardContent>
            <ErpDataGrid
              title="Purchase Orders Register"
              rowData={poGrid.rows}
              columnDefs={poCols}
              exportFileName="purchase-orders"
              serverSide
              page={poGrid.page}
              pageSize={poGrid.size}
              totalElements={poGrid.totalElements}
              totalPages={poGrid.totalPages}
              onPageChange={poGrid.setPage}
              onPageSizeChange={poGrid.setSize}
              searchValue={poGrid.search}
              onSearchChange={poGrid.setSearch}
              filterControls={
                <TextField select size="small" label="PO Status" value={poGrid.filters.status || ''} onChange={(e) => poGrid.setFilter('status', e.target.value)} sx={{ width: 135 }}>
                  <MenuItem value="">All Status</MenuItem>
                  <MenuItem value="DRAFT">DRAFT</MenuItem>
                  <MenuItem value="APPROVED">APPROVED</MenuItem>
                  <MenuItem value="RECEIVED">RECEIVED</MenuItem>
                  <MenuItem value="CANCELLED">CANCELLED</MenuItem>
                </TextField>
              }
            />
          </CardContent></Card>
        </Stack>
      )}

      {tab === 'GRN' && (
        <Card variant="outlined"><CardContent>
          <ErpDataGrid
            title="Goods Receipt Notes (Weighbridge & Quality Inspection)"
            rowData={grnGrid.rows}
            columnDefs={grnCols}
            exportFileName="goods-receipts"
            serverSide
            page={grnGrid.page}
            pageSize={grnGrid.size}
            totalElements={grnGrid.totalElements}
            totalPages={grnGrid.totalPages}
            onPageChange={grnGrid.setPage}
            onPageSizeChange={grnGrid.setSize}
            searchValue={grnGrid.search}
            onSearchChange={grnGrid.setSearch}
            filterControls={
              <TextField select size="small" label="QC Status" value={grnGrid.filters.status || ''} onChange={(e) => grnGrid.setFilter('status', e.target.value)} sx={{ width: 140 }}>
                <MenuItem value="">All Status</MenuItem>
                <MenuItem value="QC_PENDING">QC_PENDING</MenuItem>
                <MenuItem value="ACCEPTED">ACCEPTED</MenuItem>
                <MenuItem value="REJECTED">REJECTED</MenuItem>
                <MenuItem value="INVOICED">INVOICED</MenuItem>
              </TextField>
            }
          />
        </CardContent></Card>
      )}

      {tab === 'PI' && (
        <Card variant="outlined"><CardContent>
          <ErpDataGrid
            title={invoiceView === 'ACTIVE' ? 'Purchase Invoices Register' : 'Cancelled Purchase Invoices (GL Reversed)'}
            rowData={invGrid.rows}
            columnDefs={invoiceView === 'ACTIVE' ? activeInvCols : cancelledInvCols}
            exportFileName={invoiceView === 'ACTIVE' ? 'purchase-invoices' : 'cancelled-purchase-invoices'}
            serverSide
            page={invGrid.page}
            pageSize={invGrid.size}
            totalElements={invGrid.totalElements}
            totalPages={invGrid.totalPages}
            onPageChange={invGrid.setPage}
            onPageSizeChange={invGrid.setSize}
            searchValue={invGrid.search}
            onSearchChange={invGrid.setSearch}
            filterControls={
              invoiceView === 'ACTIVE' && (
                <TextField select size="small" label="Approval" value={invGrid.filters.status || ''} onChange={(e) => invGrid.setFilter('status', e.target.value)} sx={{ width: 155 }}>
                  <MenuItem value="">All Active</MenuItem>
                  <MenuItem value="PENDING_APPROVAL">PENDING_APPROVAL</MenuItem>
                  <MenuItem value="APPROVED">APPROVED</MenuItem>
                  <MenuItem value="POSTED">POSTED</MenuItem>
                </TextField>
              )
            }
            rightToolbar={
              <ButtonGroup size="small" variant="outlined">
                <Button
                  variant={invoiceView === 'ACTIVE' ? 'contained' : 'outlined'}
                  onClick={() => { setInvoiceView('ACTIVE'); invGrid.setFilter('cancelledOnly', false); invGrid.setFilter('status', ''); }}
                >
                  Active
                </Button>
                <Button
                  color="error"
                  variant={invoiceView === 'CANCELLED' ? 'contained' : 'outlined'}
                  onClick={() => { setInvoiceView('CANCELLED'); invGrid.setFilter('cancelledOnly', true); invGrid.setFilter('status', ''); }}
                >
                  Cancelled
                </Button>
              </ButtonGroup>
            }
          />
        </CardContent></Card>
      )}

      {tab === 'RETURN' && (
        <Card variant="outlined"><CardContent>
          <ErpDataGrid
            title="Purchase Returns (Debit Notes)"
            rowData={prtGrid.rows}
            columnDefs={prtCols}
            exportFileName="purchase-returns"
            serverSide
            page={prtGrid.page}
            pageSize={prtGrid.size}
            totalElements={prtGrid.totalElements}
            totalPages={prtGrid.totalPages}
            onPageChange={prtGrid.setPage}
            onPageSizeChange={prtGrid.setSize}
            searchValue={prtGrid.search}
            onSearchChange={prtGrid.setSearch}
          />
        </CardContent></Card>
      )}

      {/* DIALOGS */}
      <Dialog open={weighbridgeOpen} onClose={() => setWeighbridgeOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Weighbridge Gross & Tare Receipt ({weighbridgeData.poNo})</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">Supplier: <strong>{weighbridgeData.supplierName}</strong> | Ordered: <strong>{weighbridgeData.materialName} ({weighbridgeData.orderedQty} Kg @ ₹{weighbridgeData.rate})</strong></Alert>
            <TextField label="Truck / Vehicle Number" value={weighbridgeData.truckNumber} onChange={(e) => setWeighbridgeData({ ...weighbridgeData, truckNumber: e.target.value })} fullWidth />
            <Box display="flex" gap={2}>
              <TextField label="Gross Weight (Kg)" type="number" value={weighbridgeData.grossWeight} onChange={(e) => handleGrossOrTareChange(e.target.value, weighbridgeData.tareWeight)} sx={{ flex: 1 }} />
              <TextField label="Tare Weight (Kg)" type="number" value={weighbridgeData.tareWeight} onChange={(e) => handleGrossOrTareChange(weighbridgeData.grossWeight, e.target.value)} sx={{ flex: 1 }} />
            </Box>
            <Box display="flex" gap={2}>
              <TextField label="Net Weight (Kg)" type="number" value={weighbridgeData.netWeight} onChange={(e) => setWeighbridgeData({ ...weighbridgeData, netWeight: e.target.value })} sx={{ flex: 1 }} helperText="Net = Gross - Tare" />
              <TextField label="Bags Count" type="number" value={weighbridgeData.bagCount} onChange={(e) => setWeighbridgeData({ ...weighbridgeData, bagCount: e.target.value })} sx={{ flex: 1 }} />
            </Box>
            <TextField label="Remarks / Silo Pit" value={weighbridgeData.remarks} onChange={(e) => setWeighbridgeData({ ...weighbridgeData, remarks: e.target.value })} fullWidth />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setWeighbridgeOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleExecuteReceiveWeighbridge}>Generate GRN</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={returnDialogOpen} onClose={() => setReturnDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{returnData.isEdit ? 'Edit Purchase Return' : 'Create Purchase Return'}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Alert severity="info">Material: <strong>{returnData.materialName}</strong> @ ₹{returnData.rate}/Kg</Alert>
            <TextField label="Quantity to Return" type="number" value={returnData.quantity} onChange={(e) => setReturnData({ ...returnData, quantity: e.target.value })} fullWidth />
            <TextField label="Reason" value={returnData.reason} onChange={(e) => setReturnData({ ...returnData, reason: e.target.value })} fullWidth multiline rows={2} />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setReturnDialogOpen(false)}>Cancel</Button>
          <Button variant="contained" color="secondary" onClick={handleSaveReturn}>{returnData.isEdit ? 'Update Return' : 'Create Return'}</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={prEditOpen} onClose={() => setPrEditOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Edit Requisition: {prEditData.reqNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <TextField select label="Raw Material" value={prEditData.materialId} onChange={(e) => setPrEditData({ ...prEditData, materialId: e.target.value })} fullWidth>
              {materials.map((m) => (<MenuItem key={m.id} value={m.id}>{m.name} ({m.code})</MenuItem>))}
            </TextField>
            <TextField label="Quantity" type="number" value={prEditData.quantity} onChange={(e) => setPrEditData({ ...prEditData, quantity: e.target.value })} fullWidth />
            <TextField label="Note" multiline rows={2} value={prEditData.note} onChange={(e) => setPrEditData({ ...prEditData, note: e.target.value })} fullWidth />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={() => setPrEditOpen(false)}>Cancel</Button><Button variant="contained" onClick={handleSavePrEdit}>Save</Button></DialogActions>
      </Dialog>

      <Dialog open={prConvertOpen} onClose={() => setPrConvertOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Convert PR to PO</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <TextField select label="Supplier" value={prConvertData.supplierId} onChange={(e) => setPrConvertData({ ...prConvertData, supplierId: e.target.value })} fullWidth>
              {suppliers.map((s) => (<MenuItem key={s.id} value={s.id}>{s.name}</MenuItem>))}
            </TextField>
            <TextField label="Rate (₹)" type="number" value={prConvertData.rate} onChange={(e) => setPrConvertData({ ...prConvertData, rate: e.target.value })} fullWidth />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={() => setPrConvertOpen(false)}>Cancel</Button><Button variant="contained" onClick={handleExecutePrConvert}>Generate PO</Button></DialogActions>
      </Dialog>

      <Dialog open={poEditOpen} onClose={() => setPoEditOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Edit PO: {poEditData.poNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <TextField select label="Supplier" value={poEditData.partyId} onChange={(e) => setPoEditData({ ...poEditData, partyId: e.target.value })} fullWidth>
              {suppliers.map((s) => (<MenuItem key={s.id} value={s.id}>{s.name}</MenuItem>))}
            </TextField>
            <TextField select label="Material" value={poEditData.materialId} onChange={(e) => setPoEditData({ ...poEditData, materialId: e.target.value })} fullWidth>
              {materials.map((m) => (<MenuItem key={m.id} value={m.id}>{m.name} ({m.code})</MenuItem>))}
            </TextField>
            <TextField label="Quantity" type="number" value={poEditData.quantity} onChange={(e) => setPoEditData({ ...poEditData, quantity: e.target.value })} fullWidth />
            <TextField label="Rate (₹)" type="number" value={poEditData.rate} onChange={(e) => setPoEditData({ ...poEditData, rate: e.target.value })} fullWidth />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={() => setPoEditOpen(false)}>Cancel</Button><Button variant="contained" onClick={handleSavePoEdit}>Save</Button></DialogActions>
      </Dialog>

      <Dialog open={grnEditOpen} onClose={() => setGrnEditOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>Edit GRN: {grnEditData.grnNo}</DialogTitle>
        <DialogContent>
          <Box display="flex" flexDirection="column" gap={2} pt={1}>
            <Box display="flex" gap={2}>
              <TextField label="Truck No" value={grnEditData.truckNumber} onChange={(e) => setGrnEditData({ ...grnEditData, truckNumber: e.target.value })} sx={{ flex: 1 }} />
              <TextField label="Bags" type="number" value={grnEditData.bagCount} onChange={(e) => setGrnEditData({ ...grnEditData, bagCount: e.target.value })} sx={{ flex: 1 }} />
            </Box>
            <Box display="flex" gap={2}>
              <TextField label="Gross Wt" type="number" value={grnEditData.grossWeight} onChange={(e) => setGrnEditData({ ...grnEditData, grossWeight: e.target.value })} sx={{ flex: 1 }} />
              <TextField label="Tare Wt" type="number" value={grnEditData.tareWeight} onChange={(e) => setGrnEditData({ ...grnEditData, tareWeight: e.target.value })} sx={{ flex: 1 }} />
              <TextField label="Net Wt" type="number" value={grnEditData.netWeight} onChange={(e) => setGrnEditData({ ...grnEditData, netWeight: e.target.value })} sx={{ flex: 1 }} />
            </Box>
            <Divider />
            {grnEditData.lines.map((line, idx) => (
              <Box key={idx} display="flex" gap={2}>
                <TextField label="Material" value={line.materialName || ''} disabled sx={{ flex: 2 }} />
                <TextField label="Qty" type="number" value={line.quantity} onChange={(e) => handleGrnLineChange(idx, 'quantity', e.target.value)} sx={{ flex: 1 }} />
                <TextField label="Rate (₹)" type="number" value={line.rate} onChange={(e) => handleGrnLineChange(idx, 'rate', e.target.value)} sx={{ flex: 1 }} />
              </Box>
            ))}
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={() => setGrnEditOpen(false)}>Cancel</Button><Button variant="contained" onClick={handleSaveGrnEdit}>Save</Button></DialogActions>
      </Dialog>

      <Dialog open={deleteConfirm.open} onClose={() => setDeleteConfirm({ ...deleteConfirm, open: false })}>
        <DialogTitle sx={{ color: 'error.main' }}>Confirm Deletion</DialogTitle>
        <DialogContent>
          <Typography>Are you sure you want to delete <strong>{deleteConfirm.code}</strong>?</Typography>
          {deleteConfirm.warning && <Alert severity="warning" sx={{ mt: 1 }}>{deleteConfirm.warning}</Alert>}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteConfirm({ ...deleteConfirm, open: false })}>Cancel</Button>
          <Button variant="contained" color="error" onClick={handleExecuteDelete}>Delete</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};
