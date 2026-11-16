import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert, Chip } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

export const AdminAuditPage = () => {
  const [users, setUsers] = useState([]);
  const [roles, setRoles] = useState([]);
  const [logs, setLogs] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadAll = async () => {
    try { const [u, r, a] = await Promise.all([erpApi.getUsers(), erpApi.getRoles(), erpApi.getAuditLogs()]); setUsers(u); setRoles(r); setLogs(a); }
    catch (e) { setMsg({ type: 'error', text: e.message }); }
  };
  useEffect(() => { loadAll(); }, []);

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      {msg.text && <Alert severity={msg.type}>{msg.text}</Alert>}
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Add User</Typography>
        <DynamicFormikForm inline
          fields={[{ name: 'username', label: 'Username' }, { name: 'password', label: 'Password', type: 'password' }, { name: 'roleName', label: 'Role', type: 'select', options: roles.map((r) => r.name) }]}
          initialValues={{ username: '', password: '', roleName: roles[0]?.name || 'Purchase Manager' }}
          validationSchema={Yup.object({ username: Yup.string().required(), password: Yup.string().min(6).required(), roleName: Yup.string().required() })}
          onSubmit={async (vals, { resetForm }) => { try { await erpApi.createUser(vals); resetForm(); loadAll(); } catch (e) { setMsg({ type: 'error', text: e.message }); } }}
          submitLabel="Create"
        />
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Users</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>User</TableCell><TableCell>Role</TableCell><TableCell>Status</TableCell><TableCell align="right">Actions</TableCell></TableRow></TableHead>
          <TableBody>{users.map((u) => (<TableRow key={u.id}><TableCell>{u.username}</TableCell><TableCell>{u.role?.name}</TableCell><TableCell><Chip size="small" label={u.active ? 'Active' : 'Disabled'} /></TableCell><TableCell align="right">{u.username !== 'admin' && <Button size="small" onClick={async () => { await erpApi.toggleUser(u.id); loadAll(); }}>{u.active ? 'Disable' : 'Enable'}</Button>}</TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Audit Trail</Typography>
        <Table size="small"><TableHead><TableRow><TableCell>Time</TableCell><TableCell>User</TableCell><TableCell>Action</TableCell></TableRow></TableHead>
          <TableBody>{logs.map((l) => (<TableRow key={l.id}><TableCell>{l.eventTime}</TableCell><TableCell>{l.username}</TableCell><TableCell>{l.actionDesc}</TableCell></TableRow>))}</TableBody>
        </Table>
      </CardContent></Card>
    </Box>
  );
};
