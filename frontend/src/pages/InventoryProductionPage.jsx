import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert, Chip, Grid } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

export const InventoryProductionPage = () => {
  const [stock, setStock] = useState([]);
  const [orders, setOrders] = useState([]);
  const [ledger, setLedger] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadAll = async () => {
    try {
      const [s, p, l] = await Promise.all([erpApi.getStock(), erpApi.getProductionOrders(), erpApi.getStockLedger()]);
      setStock(s); setOrders(p); setLedger(l);
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  };
  useEffect(() => { loadAll(); }, []);

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Stock Balances</Typography>
        <Grid container spacing={2}>{stock.map((s) => (<Grid item xs={6} sm={3} key={s.materialId}><Box sx={{ p: 2, bgcolor: '#f3f6f2', borderRadius: 2 }}><Typography variant="body2">{s.name}</Typography><Typography variant="h6" color="primary" fontWeight={700}>{s.balance} Kg</Typography></Box></Grid>))}</Grid>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>New Production Order</Typography>
        <DynamicFormikForm inline
          fields={[{ name: 'paddyQty', label: 'Paddy (Kg)', type: 'number' }, { name: 'riceQty', label: 'Rice (Kg)', type: 'number' }, { name: 'branQty', label: 'Bran (Kg)', type: 'number' }, { name: 'huskQty', label: 'Husk (Kg)', type: 'number' }]}
          initialValues={{ paddyQty: '', riceQty: 0, branQty: 0, huskQty: 0 }}
          validationSchema={Yup.object({ paddyQty: Yup.number().moreThan(0).required(), riceQty: Yup.number().min(0).required(), branQty: Yup.number().min(0).required(), huskQty: Yup.number().min(0).required() })}
          onSubmit={async (vals, { resetForm }) => { try { await erpApi.createProductionOrder({ paddyQty: Number(vals.paddyQty), riceQty: Number(vals.riceQty), branQty: Number(vals.branQty), huskQty: Number(vals.huskQty) }); setMsg({ type: 'success', text: 'Production saved' }); resetForm(); loadAll(); } catch (e) { setMsg({ type: 'error', text: e.message }); } }}
          submitLabel="Produce"
        />
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Production Orders</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>No</TableCell><TableCell>Paddy</TableCell><TableCell>Rice</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{orders.map((o) => (<TableRow key={o.id}><TableCell>{o.prodNo}</TableCell><TableCell>{o.paddyQty}</TableCell><TableCell>{o.riceQty}</TableCell><TableCell><Chip size="small" label={o.status} /></TableCell><TableCell align="right">
            {o.status === 'DONE' && <Button size="small" color="error" onClick={async () => { await erpApi.cancelProductionOrder(o.id); loadAll(); }}>Cancel</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Recent Stock Ledger</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>Material</TableCell><TableCell>Qty Delta</TableCell><TableCell>Reference</TableCell></TableRow></TableHead>
          <TableBody>{ledger.map((l) => (<TableRow key={l.id}><TableCell>{l.material?.name}</TableCell><TableCell>{l.quantityDelta}</TableCell><TableCell>{l.referenceNo}</TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
    </Box>
  );
};
