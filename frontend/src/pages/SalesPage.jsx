import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert, Chip } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

export const SalesPage = () => {
  const [customers, setCustomers] = useState([]);
  const [materials, setMaterials] = useState([]);
  const [orders, setOrders] = useState([]);
  const [challans, setChallans] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadAll = async () => {
    try {
      const [cus, mats, sos, dcs, invs] = await Promise.all([erpApi.getParties('CUSTOMER'), erpApi.getMaterials(), erpApi.getSalesOrders(), erpApi.getChallans(), erpApi.getSalesInvoices()]);
      setCustomers(cus); setMaterials(mats); setOrders(sos); setChallans(dcs); setInvoices(invs);
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  };
  useEffect(() => { loadAll(); }, []);

  const runAction = async (fn, text) => { try { await fn(); setMsg({ type: 'success', text }); loadAll(); } catch (e) { setMsg({ type: 'error', text: e.message }); } };

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>New Sales Order</Typography>
        <DynamicFormikForm inline
          fields={[{ name: 'partyId', label: 'Customer', type: 'select', options: customers.map((c) => ({ value: c.id, label: c.name })) }, { name: 'materialId', label: 'Material', type: 'select', options: materials.map((m) => ({ value: m.id, label: m.name })) }, { name: 'quantity', label: 'Quantity', type: 'number' }, { name: 'rate', label: 'Rate (₹)', type: 'number' }]}
          initialValues={{ partyId: customers[0]?.id || '', materialId: materials[0]?.id || '', quantity: '', rate: '' }}
          validationSchema={Yup.object({ partyId: Yup.number().required(), materialId: Yup.number().required(), quantity: Yup.number().moreThan(0).required(), rate: Yup.number().moreThan(0).required() })}
          onSubmit={(vals, { resetForm }) => runAction(async () => { await erpApi.createSalesOrder({ partyId: Number(vals.partyId), lines: [{ materialId: Number(vals.materialId), quantity: Number(vals.quantity), rate: Number(vals.rate) }] }); resetForm(); }, 'Sales Order Created')}
          submitLabel="Create SO"
        />
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Sales Orders</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>SO No</TableCell><TableCell>Customer</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{orders.map((o) => (<TableRow key={o.id}><TableCell>{o.soNo}</TableCell><TableCell>{o.customer?.name}</TableCell><TableCell><Chip size="small" label={o.status} /></TableCell><TableCell align="right">
            {o.status === 'DRAFT' && <Button size="small" onClick={() => runAction(() => erpApi.approveSalesOrder(o.id), 'Approved')}>Approve</Button>}
            {o.status === 'APPROVED' && <Button size="small" onClick={() => runAction(() => erpApi.deliverSalesOrder(o.id), 'Delivered')}>Deliver</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Delivery Challans</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>DC No</TableCell><TableCell>SO No</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{challans.map((d) => (<TableRow key={d.id}><TableCell>{d.dcNo}</TableCell><TableCell>{d.salesOrder?.soNo}</TableCell><TableCell><Chip size="small" label={d.status} /></TableCell><TableCell align="right">
            {d.status === 'DELIVERED' && <Button size="small" onClick={() => runAction(() => erpApi.createSalesInvoice(d.id), 'Invoice Posted')}>Create Invoice</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Sales Invoices</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>Invoice</TableCell><TableCell>Customer</TableCell><TableCell>Amount</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{invoices.map((i) => (<TableRow key={i.id}><TableCell>{i.invoiceNo}</TableCell><TableCell>{i.customer?.name}</TableCell><TableCell>₹{i.totalAmount}</TableCell><TableCell><Chip size="small" label={i.status} /></TableCell><TableCell align="right">
            {i.status === 'POSTED' && <Button size="small" color="error" onClick={() => runAction(() => erpApi.cancelSalesInvoice(i.id), 'Reversed')}>Cancel (Reverse)</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
    </Box>
  );
};
