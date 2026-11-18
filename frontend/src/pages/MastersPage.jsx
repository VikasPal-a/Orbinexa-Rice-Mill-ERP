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
  Divider
} from '@mui/material';
import BusinessIcon from '@mui/icons-material/Business';
import PeopleIcon from '@mui/icons-material/People';
import GrainIcon from '@mui/icons-material/Grain';
import CategoryIcon from '@mui/icons-material/Category';
import StraightenIcon from '@mui/icons-material/Straighten';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

const TABS = [
  { key: 'SUPPLIER', label: 'Suppliers (Paddy/Farmers/Mandi)', icon: <BusinessIcon fontSize="small" /> },
  { key: 'CUSTOMER', label: 'Customers (Wholesalers/Distributors)', icon: <PeopleIcon fontSize="small" /> },
  { key: 'MATERIAL', label: 'Materials (Paddy/Rice/By-Products)', icon: <GrainIcon fontSize="small" /> },
  { key: 'CATEGORY', label: 'Categories (Rice Mill Groups)', icon: <CategoryIcon fontSize="small" /> },
  { key: 'UNIT', label: 'Units of Measure (UOM)', icon: <StraightenIcon fontSize="small" /> }
];

export const MastersPage = () => {
  const [tab, setTab] = useState('SUPPLIER');
  const [records, setRecords] = useState([]);
  const [categories, setCategories] = useState([]);
  const [units, setUnits] = useState([]);
  const [editing, setEditing] = useState(null);
  const [msg, setMsg] = useState({ type: '', text: '' });
  const [loading, setLoading] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      if (tab === 'SUPPLIER' || tab === 'CUSTOMER') {
        const data = await erpApi.getParties(tab);
        setRecords(data || []);
      } else if (tab === 'MATERIAL') {
        const [mats, cats, uoms] = await Promise.all([
          erpApi.getMaterials(),
          erpApi.getCategories().catch(() => []),
          erpApi.getUnits().catch(() => [])
        ]);
        setRecords(mats || []);
        setCategories(cats || []);
        setUnits(uoms || []);
      } else if (tab === 'CATEGORY') {
        const data = await erpApi.getCategories();
        setRecords(data || []);
      } else if (tab === 'UNIT') {
        const data = await erpApi.getUnits();
        setRecords(data || []);
      }
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to load master records' });
    } finally {
      setLoading(false);
    }
  }, [tab]);

  useEffect(() => {
    setEditing(null);
    loadData();
  }, [loadData]);

  // Pre-load categories and units for the material dropdowns
  useEffect(() => {
    erpApi.getCategories().then(setCategories).catch(() => {});
    erpApi.getUnits().then(setUnits).catch(() => {});
  }, []);

  const handleToggle = async (id) => {
    try {
      if (tab === 'SUPPLIER' || tab === 'CUSTOMER') {
        await erpApi.toggleParty(id);
      } else if (tab === 'MATERIAL') {
        await erpApi.toggleMaterial(id);
      } else if (tab === 'CATEGORY') {
        await erpApi.toggleCategory(id);
      } else if (tab === 'UNIT') {
        await erpApi.toggleUnit(id);
      }
      setMsg({ type: 'success', text: 'Status updated successfully' });
      loadData();
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to toggle status' });
    }
  };

  const getCategoryOptions = () => {
    if (categories.length > 0) {
      return categories.filter((c) => c.active !== false).map((c) => ({ value: c.name, label: c.name }));
    }
    return [
      { value: 'Raw Material (Paddy)', label: 'Raw Material (Paddy)' },
      { value: 'Finished Goods (Rice)', label: 'Finished Goods (Rice)' },
      { value: 'By-Products', label: 'By-Products' },
      { value: 'Packing Material', label: 'Packing Material' },
      { value: 'Consumables & Spares', label: 'Consumables & Spares' }
    ];
  };

  const getUnitOptions = () => {
    if (units.length > 0) {
      return units.filter((u) => u.active !== false).map((u) => ({ value: u.name, label: `${u.name} (${u.code})` }));
    }
    return [
      { value: 'Kg', label: 'Kg (KG)' },
      { value: 'Quintal', label: 'Quintal (QTL)' },
      { value: 'Ton', label: 'Ton (TON)' },
      { value: 'Bag', label: 'Bag (BAG)' },
      { value: 'Pieces', label: 'Pieces (PCS)' }
    ];
  };

  const renderForm = () => {
    if (tab === 'UNIT') {
      return (
        <DynamicFormikForm
          fields={[
            { name: 'code', label: 'Unit Code * (e.g., KG, QTL, BAG)', gridProps: { xs: 12, sm: 4 } },
            { name: 'name', label: 'Unit Name * (e.g., Kilogram, Quintal, 50Kg Bag)', gridProps: { xs: 12, sm: 6 } }
          ]}
          initialValues={editing || { code: '', name: '' }}
          validationSchema={Yup.object({
            code: Yup.string().trim().required('Unit Code is required'),
            name: Yup.string().trim().required('Unit Name is required')
          })}
          onSubmit={async (values, { resetForm }) => {
            try {
              await erpApi.saveUnit(values);
              setMsg({ type: 'success', text: `Unit ${values.code} saved successfully!` });
              setEditing(null);
              resetForm();
              loadData();
            } catch (e) {
              setMsg({ type: 'error', text: e.message });
            }
          }}
          submitLabel={editing ? 'Update Unit' : 'Save Unit'}
          onCancel={editing ? () => setEditing(null) : null}
        />
      );
    }

    if (tab === 'CATEGORY') {
      return (
        <DynamicFormikForm
          fields={[
            { name: 'code', label: 'Category Code * (e.g., RAW_MAT, BY_PROD)', gridProps: { xs: 12, sm: 3 } },
            { name: 'name', label: 'Category Name * (e.g., Raw Material - Paddy)', gridProps: { xs: 12, sm: 4 } },
            { name: 'description', label: 'Description (e.g., Paddy varieties for milling)', gridProps: { xs: 12, sm: 5 } }
          ]}
          initialValues={editing || { code: '', name: '', description: '' }}
          validationSchema={Yup.object({
            code: Yup.string().trim().required('Category Code is required'),
            name: Yup.string().trim().required('Category Name is required')
          })}
          onSubmit={async (values, { resetForm }) => {
            try {
              await erpApi.saveCategory(values);
              setMsg({ type: 'success', text: `Category ${values.name} saved successfully!` });
              setEditing(null);
              resetForm();
              loadData();
            } catch (e) {
              setMsg({ type: 'error', text: e.message });
            }
          }}
          submitLabel={editing ? 'Update Category' : 'Save Category'}
          onCancel={editing ? () => setEditing(null) : null}
        />
      );
    }

    if (tab === 'MATERIAL') {
      const catOpts = getCategoryOptions();
      const unitOpts = getUnitOptions();
      return (
        <DynamicFormikForm
          fields={[
            { name: 'code', label: 'Material Code * (e.g., MAT-01, PAD-BASMATI)', gridProps: { xs: 12, sm: 3 } },
            { name: 'name', label: 'Material Name * (e.g., Paddy Basmati 1121, Raw Rice IR64)', gridProps: { xs: 12, sm: 3 } },
            { name: 'category', label: 'Category', type: 'select', options: catOpts, gridProps: { xs: 12, sm: 3 } },
            { name: 'unitName', label: 'Unit of Measure', type: 'select', options: unitOpts, gridProps: { xs: 12, sm: 3 } },
            { name: 'hsnCode', label: 'HSN Code (e.g. 1006 for Rice/Paddy)', gridProps: { xs: 12, sm: 3 } },
            { name: 'standardRate', label: 'Standard Rate (₹)', type: 'number', gridProps: { xs: 12, sm: 3 } }
          ]}
          initialValues={
            editing || {
              code: '',
              name: '',
              category: catOpts[0]?.value || 'Raw Material (Paddy)',
              unitName: unitOpts[0]?.value || 'Kg',
              hsnCode: '1006',
              standardRate: 0
            }
          }
          validationSchema={Yup.object({
            code: Yup.string().trim().required('Material Code is required'),
            name: Yup.string().trim().required('Material Name is required')
          })}
          onSubmit={async (values, { resetForm }) => {
            try {
              await erpApi.saveMaterial(values);
              setMsg({ type: 'success', text: `Material ${values.name} saved successfully!` });
              setEditing(null);
              resetForm();
              loadData();
            } catch (e) {
              setMsg({ type: 'error', text: e.message });
            }
          }}
          submitLabel={editing ? 'Update Material' : 'Save Material'}
          onCancel={editing ? () => setEditing(null) : null}
        />
      );
    }

    // Party (Supplier or Customer)
    return (
      <DynamicFormikForm
        fields={[
          { name: 'code', label: 'Code * (e.g. SUP-01, CUS-01)', gridProps: { xs: 12, sm: 3 } },
          { name: 'name', label: `${tab === 'SUPPLIER' ? 'Supplier / Farmer / Mandi' : 'Customer / Wholesaler'} Name *`, gridProps: { xs: 12, sm: 3 } },
          { name: 'phone', label: 'Phone', gridProps: { xs: 12, sm: 3 } },
          { name: 'city', label: 'City', gridProps: { xs: 12, sm: 3 } },
          { name: 'state', label: 'State', gridProps: { xs: 12, sm: 3 } },
          { name: 'gstNumber', label: 'GST Number', gridProps: { xs: 12, sm: 3 } },
          { name: 'panNumber', label: 'PAN Number', gridProps: { xs: 12, sm: 3 } },
          {
            name: 'paymentTerms',
            label: 'Payment Terms',
            type: 'select',
            options: ['Immediate', '7 days', '15 days', '30 days', '45 days', 'Cash on Delivery'],
            gridProps: { xs: 12, sm: 3 }
          }
        ]}
        initialValues={
          editing || {
            code: '',
            name: '',
            phone: '',
            city: '',
            state: '',
            gstNumber: '',
            panNumber: '',
            paymentTerms: '15 days'
          }
        }
        validationSchema={Yup.object({
          code: Yup.string().trim().required('Party Code is required'),
          name: Yup.string().trim().required('Party Name is required')
        })}
        onSubmit={async (values, { resetForm }) => {
          try {
            await erpApi.saveParty({ ...values, partyType: tab });
            setMsg({ type: 'success', text: `${tab} ${values.name} saved successfully!` });
            setEditing(null);
            resetForm();
            loadData();
          } catch (e) {
            setMsg({ type: 'error', text: e.message });
          }
        }}
        submitLabel={editing ? `Update ${tab}` : `Save ${tab}`}
        onCancel={editing ? () => setEditing(null) : null}
      />
    );
  };

  const renderTable = () => {
    if (tab === 'UNIT') {
      return (
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell><strong>Unit Code</strong></TableCell>
              <TableCell><strong>Unit Name</strong></TableCell>
              <TableCell><strong>Status</strong></TableCell>
              <TableCell align="right"><strong>Actions</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {records.length === 0 ? (
              <TableRow><TableCell colSpan={4} align="center">No units defined yet.</TableCell></TableRow>
            ) : (
              records.map((r) => (
                <TableRow key={r.id}>
                  <TableCell><strong>{r.code}</strong></TableCell>
                  <TableCell>{r.name}</TableCell>
                  <TableCell>
                    <Chip size="small" color={r.active ? 'success' : 'default'} label={r.active ? 'Active' : 'Inactive'} />
                  </TableCell>
                  <TableCell align="right">
                    <Button size="small" onClick={() => setEditing(r)}>Edit</Button>
                    <Button size="small" color={r.active ? 'warning' : 'primary'} onClick={() => handleToggle(r.id)}>
                      {r.active ? 'Deactivate' : 'Activate'}
                    </Button>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      );
    }

    if (tab === 'CATEGORY') {
      return (
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell><strong>Category Code</strong></TableCell>
              <TableCell><strong>Category Name</strong></TableCell>
              <TableCell><strong>Description</strong></TableCell>
              <TableCell><strong>Status</strong></TableCell>
              <TableCell align="right"><strong>Actions</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {records.length === 0 ? (
              <TableRow><TableCell colSpan={5} align="center">No categories defined yet.</TableCell></TableRow>
            ) : (
              records.map((r) => (
                <TableRow key={r.id}>
                  <TableCell><strong>{r.code}</strong></TableCell>
                  <TableCell>{r.name}</TableCell>
                  <TableCell>{r.description || '—'}</TableCell>
                  <TableCell>
                    <Chip size="small" color={r.active ? 'success' : 'default'} label={r.active ? 'Active' : 'Inactive'} />
                  </TableCell>
                  <TableCell align="right">
                    <Button size="small" onClick={() => setEditing(r)}>Edit</Button>
                    <Button size="small" color={r.active ? 'warning' : 'primary'} onClick={() => handleToggle(r.id)}>
                      {r.active ? 'Deactivate' : 'Activate'}
                    </Button>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      );
    }

    if (tab === 'MATERIAL') {
      return (
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell><strong>Material Code</strong></TableCell>
              <TableCell><strong>Material Name</strong></TableCell>
              <TableCell><strong>Category</strong></TableCell>
              <TableCell><strong>Unit</strong></TableCell>
              <TableCell><strong>HSN Code</strong></TableCell>
              <TableCell align="right"><strong>Std Rate (₹)</strong></TableCell>
              <TableCell><strong>Status</strong></TableCell>
              <TableCell align="right"><strong>Actions</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {records.length === 0 ? (
              <TableRow><TableCell colSpan={8} align="center">No materials found.</TableCell></TableRow>
            ) : (
              records.map((r) => (
                <TableRow key={r.id}>
                  <TableCell><strong>{r.code}</strong></TableCell>
                  <TableCell>{r.name}</TableCell>
                  <TableCell><Chip size="small" variant="outlined" label={r.category || 'Uncategorized'} /></TableCell>
                  <TableCell>{r.unitName || 'Kg'}</TableCell>
                  <TableCell>{r.hsnCode || '—'}</TableCell>
                  <TableCell align="right">₹{Number(r.standardRate || 0).toFixed(2)}</TableCell>
                  <TableCell>
                    <Chip size="small" color={r.active ? 'success' : 'default'} label={r.active ? 'Active' : 'Inactive'} />
                  </TableCell>
                  <TableCell align="right">
                    <Button size="small" onClick={() => setEditing(r)}>Edit</Button>
                    <Button size="small" color={r.active ? 'warning' : 'primary'} onClick={() => handleToggle(r.id)}>
                      {r.active ? 'Deactivate' : 'Activate'}
                    </Button>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      );
    }

    // Party Table
    return (
      <Table size="small">
        <TableHead>
          <TableRow>
            <TableCell><strong>Code</strong></TableCell>
            <TableCell><strong>Name</strong></TableCell>
            <TableCell><strong>City / State</strong></TableCell>
            <TableCell><strong>Phone / GST</strong></TableCell>
            <TableCell><strong>Terms</strong></TableCell>
            <TableCell><strong>Status</strong></TableCell>
            <TableCell align="right"><strong>Actions</strong></TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {records.length === 0 ? (
            <TableRow><TableCell colSpan={7} align="center">No {tab.toLowerCase()} records found.</TableCell></TableRow>
          ) : (
            records.map((r) => (
              <TableRow key={r.id}>
                <TableCell><strong>{r.code}</strong></TableCell>
                <TableCell>{r.name}</TableCell>
                <TableCell>{r.city ? `${r.city}${r.state ? ', ' + r.state : ''}` : '—'}</TableCell>
                <TableCell>{r.phone || r.gstNumber || '—'}</TableCell>
                <TableCell>{r.paymentTerms || '15 days'}</TableCell>
                <TableCell>
                  <Chip size="small" color={r.active ? 'success' : 'default'} label={r.active ? 'Active' : 'Inactive'} />
                </TableCell>
                <TableCell align="right">
                  <Button size="small" onClick={() => setEditing(r)}>Edit</Button>
                  <Button size="small" color={r.active ? 'warning' : 'primary'} onClick={() => handleToggle(r.id)}>
                    {r.active ? 'Deactivate' : 'Activate'}
                  </Button>
                </TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    );
  };

  const activeTabMeta = TABS.find((t) => t.key === tab);

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      <Box>
        <Typography variant="h5" fontWeight={700} color="primary" gutterBottom>
          🌾 Rice Mill Master Data Management
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Configure Units of Measurement, Grain & By-Product Categories, Raw Paddy & Processed Rice Materials, and Farmer/Supplier & Wholesaler Parties.
        </Typography>
      </Box>

      {/* Tabs */}
      <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
        {TABS.map((t) => (
          <Button
            key={t.key}
            variant={tab === t.key ? 'contained' : 'outlined'}
            startIcon={t.icon}
            onClick={() => {
              setTab(t.key);
              setEditing(null);
            }}
            sx={{
              borderRadius: 2,
              textTransform: 'none',
              fontWeight: 600,
              bgcolor: tab === t.key ? 'primary.main' : '#fff'
            }}
          >
            {t.label}
          </Button>
        ))}
      </Stack>

      {msg.text && (
        <Alert severity={msg.type} onClose={() => setMsg({ type: '', text: '' })}>
          {msg.text}
        </Alert>
      )}

      {/* Form Card */}
      <Card variant="outlined" sx={{ borderRadius: 2, bgcolor: '#fff' }}>
        <CardContent>
          <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
            <Typography variant="h6" fontWeight={600} color="primary">
              {editing ? `Edit ${activeTabMeta?.label}` : `Create New ${activeTabMeta?.label}`}
            </Typography>
            {editing && (
              <Chip
                label={`Editing ID: ${editing.id}`}
                color="info"
                size="small"
                onDelete={() => setEditing(null)}
              />
            )}
          </Box>
          <Divider sx={{ mb: 2 }} />
          {renderForm()}
        </CardContent>
      </Card>

      {/* Records Table Card */}
      <Card variant="outlined" sx={{ borderRadius: 2, bgcolor: '#fff' }}>
        <CardContent>
          <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
            <Typography variant="h6" fontWeight={600}>
              Existing Records ({records.length})
            </Typography>
            <Button size="small" variant="text" onClick={loadData} disabled={loading}>
              Refresh
            </Button>
          </Box>
          <Divider sx={{ mb: 1 }} />
          {renderTable()}
        </CardContent>
      </Card>
    </Box>
  );
};
