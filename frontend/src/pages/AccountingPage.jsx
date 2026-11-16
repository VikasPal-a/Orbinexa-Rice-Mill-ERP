import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert, Chip } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

export const AccountingPage = () => {
  const [parties, setParties] = useState([]);
  const [vouchers, setVouchers] = useState([]);
  const [journals, setJournals] = useState([]);
  const [summary, setSummary] = useState(null);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadAll = async () => {
    try {
      const [sups, cus, vchs, jnls, sum] = await Promise.all([erpApi.getParties('SUPPLIER'), erpApi.getParties('CUSTOMER'), erpApi.getVouchers(), erpApi.getJournals(), erpApi.getFinancialSummary()]);
      setParties([...sups, ...cus]); setVouchers(vchs); setJournals(jnls); setSummary(sum);
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  };
  useEffect(() => { loadAll(); }, []);

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>New Voucher</Typography>
        <DynamicFormikForm inline
          fields={[{ name: 'voucherType', label: 'Type', type: 'select', options: ['PAYMENT', 'RECEIPT'] }, { name: 'partyId', label: 'Party', type: 'select', options: parties.map((p) => ({ value: p.id, label: `${p.name} (${p.partyType})` })) }, { name: 'amount', label: 'Amount (₹)', type: 'number' }, { name: 'paymentMode', label: 'Mode', type: 'select', options: ['CASH', 'BANK'] }]}
          initialValues={{ voucherType: 'PAYMENT', partyId: parties[0]?.id || '', amount: '', paymentMode: 'BANK' }}
          validationSchema={Yup.object({ voucherType: Yup.string().required(), partyId: Yup.number().required(), amount: Yup.number().moreThan(0).required(), paymentMode: Yup.string().required() })}
          onSubmit={async (vals, { resetForm }) => { try { await erpApi.createVoucher({ ...vals, partyId: Number(vals.partyId), amount: Number(vals.amount) }); setMsg({ type: 'success', text: 'Voucher posted' }); resetForm(); loadAll(); } catch (e) { setMsg({ type: 'error', text: e.message }); } }}
          submitLabel="Post Voucher"
        />
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Vouchers</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>No</TableCell><TableCell>Type</TableCell><TableCell>Party</TableCell><TableCell>Amount</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{vouchers.map((v) => (<TableRow key={v.id}><TableCell>{v.voucherNo}</TableCell><TableCell>{v.voucherType}</TableCell><TableCell>{v.party?.name}</TableCell><TableCell>₹{v.amount}</TableCell><TableCell><Chip size="small" label={v.status} /></TableCell><TableCell align="right">
            {v.status === 'POSTED' && <Button size="small" color="error" onClick={async () => { await erpApi.cancelVoucher(v.id); loadAll(); }}>Cancel</Button>}
          </TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      {summary && (
        <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Trial Balance</Typography>
          <Table size="small"><TableHead><TableRow><TableCell>Code</TableCell><TableCell>Account</TableCell><TableCell align="right">Debit</TableCell><TableCell align="right">Credit</TableCell></TableRow></TableHead>
            <TableBody>{summary.trialBalance.map((r) => (<TableRow key={r.code}><TableCell>{r.code}</TableCell><TableCell>{r.name}</TableCell><TableCell align="right">{r.debit}</TableCell><TableCell align="right">{r.credit}</TableCell></TableRow>))}</TableBody>
          </Table>
        </CardContent></Card>
      )}
    </Box>
  );
};
