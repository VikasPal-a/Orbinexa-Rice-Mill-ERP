import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert, Chip } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';
import { useAuth } from '../context/AuthContext';

export const ProcurementPage = () => {
  const { hasPermission } = useAuth();
  const [suppliers, setSuppliers] = useState([]);
  const [materials, setMaterials] = useState([]);
  const [orders, setOrders] = useState([]);
  const [grns, setGrns] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadAll = async () => {
    try {
      const [sups, mats, pos, gs, invs] = await Promise.all([erpApi.getParties('SUPPLIER'), erpApi.getMaterials(), erpApi.getPurchaseOrders(), erpApi.getGrns(), erpApi.getPurchaseInvoices()]);
      setSuppliers(sups); setMaterials(mats); setOrders(pos); setGrns(gs); setInvoices(invs);
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  };
  useEffect(() => { loadAll(); }, []);

  const runAction = async (fn, text) => { try { await fn(); setMsg({ type: 'success', text }); loadAll(); } catch (e) { setMsg({ type: 'error', text: e.message }); } };

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}
      {hasPermission('PO') && (
        <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>New Purchase Order</Typography>
          <DynamicFormikForm inline
            fields={[{ name: 'partyId', label: 'Supplier', type: 'select', options: suppliers.map((s) => ({ value: s.id, label: s.name })) }, { name: 'materialId', label: 'Material', type: 'select', options: materials.map((m) => ({ value: m.id, label: m.name })) }, { name: 'quantity', label: 'Quantity', type: 'number' }, { name: 'rate', label: 'Rate (₹)', type: 'number' }]}
            initialValues={{ partyId: suppliers[0]?.id || '', materialId: materials[0]?.id || '', quantity: '', rate: '' }}
            validationSchema={Yup.object({ partyId: Yup.number().required(), materialId: Yup.number().required(), quantity: Yup.number().moreThan(0).required(), rate: Yup.number().moreThan(0).required() })}
            onSubmit={(vals, { resetForm }) => runAction(async () => { await erpApi.createPurchaseOrder({ partyId: Number(vals.partyId), lines: [{ materialId: Number(vals.materialId), quantity: Number(vals.quantity), rate: Number(vals.rate) }] }); resetForm(); }, 'Purchase Order Created')}
            submitLabel="Create PO"
          />
        </CardContent></Card>
      )}
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Purchase Orders</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>PO No</TableCell><TableCell>Supplier</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{orders.map((o) => (<TableRow key={o.id}><TableCell>{o.poNo}</TableCell><TableCell>{o.supplier?.name}</TableCell><TableCell><Chip size="small" label={o.status} /></TableCell><TableCell align="right">
            {o.status === 'DRAFT' && <Button size="small" onClick={() => runAction(() => erpApi.approvePurchaseOrder(o.id), 'Approved')}>Approve</Button>}
            {o.status === 'APPROVED' && <Button size="small" onClick={() => runAction(() => erpApi.receiveGoods(o.id), 'Goods Received')}>Receive</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Goods Receipts (GRN)</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>GRN No</TableCell><TableCell>PO No</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{grns.map((g) => (<TableRow key={g.id}><TableCell>{g.grnNo}</TableCell><TableCell>{g.purchaseOrder?.poNo}</TableCell><TableCell><Chip size="small" label={g.status} /></TableCell><TableCell align="right">
            {g.status === 'QC_PENDING' && (<><Button size="small" color="success" onClick={() => runAction(() => erpApi.performQc(g.id, true), 'QC Accepted')}>Accept</Button><Button size="small" color="error" onClick={() => runAction(() => erpApi.performQc(g.id, false), 'QC Rejected')}>Reject</Button></>)}
            {g.status === 'ACCEPTED' && <Button size="small" onClick={() => runAction(() => erpApi.createPurchaseInvoice(g.id), 'Invoice Posted')}>Create Invoice</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Purchase Invoices</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>Invoice</TableCell><TableCell>Supplier</TableCell><TableCell>Amount</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{invoices.map((i) => (<TableRow key={i.id}><TableCell>{i.invoiceNo}</TableCell><TableCell>{i.supplier?.name}</TableCell><TableCell>₹{i.totalAmount}</TableCell><TableCell><Chip size="small" label={i.status} /></TableCell><TableCell align="right">
            {i.status === 'POSTED' && <Button size="small" color="error" onClick={() => runAction(() => erpApi.cancelPurchaseInvoice(i.id), 'Reversed')}>Cancel (Reverse)</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
    </Box>
  );
};
