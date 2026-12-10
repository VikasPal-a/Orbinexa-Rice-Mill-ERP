import React, { useEffect, useState, useMemo, useCallback } from 'react';
import * as Yup from 'yup';
import { Box, Button, Card, CardContent, Typography, Alert, Chip } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { ErpDataGrid } from '../components/ErpDataGrid';
import { useServerGrid } from '../hooks/useServerGrid';
import { erpApi } from '../api/erpApi';

export const AdminAuditPage = () => {
  const [users, setUsers] = useState([]);
  const [roles, setRoles] = useState([]);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const loadStatic = useCallback(async () => {
    try {
      const [u, r] = await Promise.all([erpApi.getUsers(), erpApi.getRoles()]);
      setUsers(u || []);
      setRoles(r || []);
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  }, []);

  useEffect(() => { loadStatic(); }, [loadStatic]);

  const auditGrid = useServerGrid(erpApi.getAuditLogsPaged, {}, 15);

  const userCols = useMemo(() => [
    { headerName: 'Username', field: 'username', cellStyle: { fontWeight: 600 } },
    { headerName: 'Role', valueGetter: (p) => p.data.role?.name || '-' },
    {
      headerName: 'Status',
      field: 'active',
      maxWidth: 130,
      cellRenderer: (p) => <Chip size="small" label={p.value ? 'Active' : 'Disabled'} color={p.value ? 'success' : 'default'} />
    },
    {
      headerName: 'Actions',
      sortable: false,
      filter: false,
      maxWidth: 140,
      cellRenderer: (p) => p.data.username !== 'admin' ? (
        <Button size="small" variant="outlined" onClick={async () => { await erpApi.toggleUser(p.data.id); loadStatic(); }}>
          {p.data.active ? 'Disable' : 'Enable'}
        </Button>
      ) : null
    }
  ], [loadStatic]);

  const logCols = useMemo(() => [
    { headerName: 'Event Time', field: 'eventTime', maxWidth: 190, valueFormatter: (p) => p.value ? String(p.value).replace('T', ' ').slice(0, 19) : '-' },
    { headerName: 'User', field: 'username', maxWidth: 140, cellStyle: { fontWeight: 600 } },
    { headerName: 'Action Description', field: 'actionDesc', flex: 2 }
  ], []);

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Typography variant="h5" fontWeight={600}>Admin & Audit Trail</Typography>
      {msg.text && <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>{msg.text}</Alert>}
      <Card variant="outlined">
        <CardContent>
          <Typography variant="h6" gutterBottom>Add User</Typography>
          <DynamicFormikForm
            inline
            fields={[
              { name: 'username', label: 'Username' },
              { name: 'password', label: 'Password', type: 'password' },
              { name: 'roleName', label: 'Role', type: 'select', options: roles.map((r) => r.name) }
            ]}
            initialValues={{ username: '', password: '', roleName: roles[0]?.name || 'Purchase Manager' }}
            validationSchema={Yup.object({ username: Yup.string().required(), password: Yup.string().min(6).required(), roleName: Yup.string().required() })}
            onSubmit={async (vals, { resetForm }) => { try { await erpApi.createUser(vals); resetForm(); loadStatic(); auditGrid.refresh(); } catch (e) { setMsg({ type: 'error', text: e.message }); } }}
            submitLabel="Create"
          />
        </CardContent>
      </Card>
      <Card variant="outlined">
        <CardContent>
          <ErpDataGrid title="System Users" rowData={users} columnDefs={userCols} exportFileName="users" />
        </CardContent>
      </Card>
      <Card variant="outlined">
        <CardContent>
          <ErpDataGrid
            title="System Audit Trail (Indexed Pagination & Search)"
            rowData={auditGrid.rows}
            columnDefs={logCols}
            exportFileName="audit-logs"
            serverSide
            page={auditGrid.page}
            pageSize={auditGrid.size}
            totalElements={auditGrid.totalElements}
            totalPages={auditGrid.totalPages}
            onPageChange={auditGrid.setPage}
            onPageSizeChange={auditGrid.setSize}
            searchValue={auditGrid.search}
            onSearchChange={auditGrid.setSearch}
          />
        </CardContent>
      </Card>
    </Box>
  );
};
