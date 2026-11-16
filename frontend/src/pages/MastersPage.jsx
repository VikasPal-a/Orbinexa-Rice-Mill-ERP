import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert, Chip } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

export const MastersPage = () => {
  const [tab, setTab] = useState('SUPPLIER');
  const [records, setRecords] = useState([]);
  const [editing, setEditing] = useState(null);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadData = async () => {
    try {
      setRecords(tab === 'MATERIAL' ? await erpApi.getMaterials() : await erpApi.getParties(tab));
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  };

  useEffect(() => { setEditing(null); loadData(); }, [tab]);
  const isParty = tab !== 'MATERIAL';

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Box display="flex" gap={1}>{['SUPPLIER', 'CUSTOMER', 'MATERIAL'].map((t) => (<Button key={t} variant={tab === t ? 'contained' : 'outlined'} onClick={() => setTab(t)}>{t}</Button>))}</Box>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}
      <Card variant="outlined"><CardContent>
        <Typography variant="h6" gutterBottom>{editing ? `Edit ${tab}` : `Create ${tab}`}</Typography>
        <DynamicFormikForm
          fields={isParty
            ? [{ name: 'code', label: 'Code *' }, { name: 'name', label: 'Name *' }, { name: 'phone', label: 'Phone' }, { name: 'city', label: 'City' }, { name: 'gstNumber', label: 'GST Number' }, { name: 'paymentTerms', label: 'Payment Terms', type: 'select', options: ['Immediate', '15 days', '30 days', '45 days'] }]
            : [{ name: 'code', label: 'Code *' }, { name: 'name', label: 'Name *' }, { name: 'category', label: 'Category', type: 'select', options: ['Raw material', 'Finished goods', 'By-product'] }, { name: 'unitName', label: 'Unit', type: 'select', options: ['Kg', 'Quintal', 'Ton'] }, { name: 'standardRate', label: 'Rate', type: 'number' }]}
          initialValues={editing || (isParty ? { code: '', name: '', phone: '', city: '', gstNumber: '', paymentTerms: '15 days' } : { code: '', name: '', category: 'Raw material', unitName: 'Kg', standardRate: 0 })}
          validationSchema={Yup.object({ code: Yup.string().required('Required'), name: Yup.string().required('Required') })}
          onSubmit={async (values, { resetForm }) => {
            try {
              if (isParty) await erpApi.saveParty({ ...values, partyType: tab });
              else await erpApi.saveMaterial(values);
              setMsg({ type: 'success', text: 'Saved' }); setEditing(null); resetForm(); loadData();
            } catch (e) { setMsg({ type: 'error', text: e.message }); }
          }}
          submitLabel={editing ? 'Update' : 'Save'}
          onCancel={editing ? () => setEditing(null) : null}
        />
      </CardContent></Card>
      <Card variant="outlined"><CardContent>
        <Table size="small"><TableHead><TableRow><TableCell>Code</TableCell><TableCell>Name</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{records.map((r) => (<TableRow key={r.id}><TableCell>{r.code}</TableCell><TableCell>{r.name}</TableCell><TableCell><Chip size="small" label={r.active ? 'Active' : 'Inactive'} /></TableCell><TableCell align="right"><Button size="small" onClick={() => setEditing(r)}>Edit</Button><Button size="small" onClick={async () => { isParty ? await erpApi.toggleParty(r.id) : await erpApi.toggleMaterial(r.id); loadData(); }}>{r.active ? 'Deactivate' : 'Activate'}</Button></TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
    </Box>
  );
};
