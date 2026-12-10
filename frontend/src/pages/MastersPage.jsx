import React, { useEffect, useState, useCallback } from 'react';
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
  Divider,
  TextField,
  MenuItem
} from '@mui/material';
import BusinessIcon from '@mui/icons-material/Business';
import PeopleIcon from '@mui/icons-material/People';
import GrainIcon from '@mui/icons-material/Grain';
import CategoryIcon from '@mui/icons-material/Category';
import StraightenIcon from '@mui/icons-material/Straighten';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { ErpDataGrid } from '../components/ErpDataGrid';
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

  // Server-side pagination + search + filter state for Masters
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [search, setSearch] = useState('');
  const [activeFilter, setActiveFilter] = useState('');
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const params = {
        page,
        size,
        search: search.trim() || undefined,
        active: activeFilter === '' ? undefined : activeFilter === 'true'
      };
      let pagedRes;
      if (tab === 'SUPPLIER' || tab === 'CUSTOMER') {
        pagedRes = await erpApi.getPartiesPaged(tab, params);
      } else if (tab === 'MATERIAL') {
        const [pagedMats, cats, uoms] = await Promise.all([
          erpApi.getMaterialsPaged(params),
          erpApi.getCategories().catch(() => []),
          erpApi.getUnits().catch(() => [])
        ]);
        pagedRes = pagedMats;
        setCategories(cats || []);
        setUnits(uoms || []);
      } else if (tab === 'CATEGORY') {
        pagedRes = await erpApi.getCategoriesPaged(params);
      } else if (tab === 'UNIT') {
        pagedRes = await erpApi.getUnitsPaged(params);
      }
      setRecords(pagedRes?.content || []);
      setTotalElements(pagedRes?.totalElements ?? 0);
      setTotalPages(pagedRes?.totalPages ?? 1);
    } catch (e) {
      setMsg({ type: 'error', text: e.message || 'Failed to load master records' });
    } finally {
      setLoading(false);
    }
  }, [tab, page, size, search, activeFilter]);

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
    const serverProps = {
      serverSide: true,
      page,
      pageSize: size,
      totalElements,
      totalPages,
      onPageChange: setPage,
      onPageSizeChange: (newSize) => { setSize(newSize); setPage(0); },
      searchValue: search,
      onSearchChange: (val) => { setSearch((prev) => { if (prev !== val) setPage(0); return val; }); },
      filterControls: (
        <TextField select size="small" label="Status" value={activeFilter} onChange={(e) => { setActiveFilter(e.target.value); setPage(0); }} sx={{ width: 120 }}>
          <MenuItem value="">All</MenuItem>
          <MenuItem value="true">Active</MenuItem>
          <MenuItem value="false">Inactive</MenuItem>
        </TextField>
      )
    };
    if (tab === 'UNIT') {
      return (
        <ErpDataGrid
          {...serverProps}
          rowData={records}
          exportFileName="units"
          columnDefs={[
            { headerName: 'Unit Code', field: 'code', cellStyle: { fontWeight: 600 } },
            { headerName: 'Unit Name', field: 'name' },
            {
              headerName: 'Status',
              field: 'active',
              maxWidth: 120,
              cellRenderer: (p) => <Chip size="small" color={p.value ? 'success' : 'default'} label={p.value ? 'Active' : 'Inactive'} />
            },
            {
              headerName: 'Actions',
              sortable: false,
              filter: false,
              minWidth: 170,
              cellRenderer: (p) => (
                <Stack direction="row" spacing={1}>
                  <Button size="small" onClick={() => setEditing(p.data)}>Edit</Button>
                  <Button size="small" color={p.data.active ? 'warning' : 'primary'} onClick={() => handleToggle(p.data.id)}>
                    {p.data.active ? 'Deactivate' : 'Activate'}
                  </Button>
                </Stack>
              )
            }
          ]}
        />
      );
    }

    if (tab === 'CATEGORY') {
      return (
        <ErpDataGrid
          {...serverProps}
          rowData={records}
          exportFileName="categories"
          columnDefs={[
            { headerName: 'Code', field: 'code', cellStyle: { fontWeight: 600 } },
            { headerName: 'Category Name', field: 'name' },
            { headerName: 'Description', valueGetter: (p) => p.data.description || '—', flex: 1.5 },
            {
              headerName: 'Status',
              field: 'active',
              maxWidth: 120,
              cellRenderer: (p) => <Chip size="small" color={p.value ? 'success' : 'default'} label={p.value ? 'Active' : 'Inactive'} />
            },
            {
              headerName: 'Actions',
              sortable: false,
              filter: false,
              minWidth: 170,
              cellRenderer: (p) => (
                <Stack direction="row" spacing={1}>
                  <Button size="small" onClick={() => setEditing(p.data)}>Edit</Button>
                  <Button size="small" color={p.data.active ? 'warning' : 'primary'} onClick={() => handleToggle(p.data.id)}>
                    {p.data.active ? 'Deactivate' : 'Activate'}
                  </Button>
                </Stack>
              )
            }
          ]}
        />
      );
    }

    if (tab === 'MATERIAL') {
      return (
        <ErpDataGrid
          {...serverProps}
          rowData={records}
          exportFileName="materials"
          columnDefs={[
            { headerName: 'Code', field: 'code', cellStyle: { fontWeight: 600 } },
            { headerName: 'Material Name', field: 'name' },
            {
              headerName: 'Category',
              field: 'category',
              cellRenderer: (p) => <Chip size="small" variant="outlined" label={p.value || 'Uncategorized'} />
            },
            { headerName: 'Unit', valueGetter: (p) => p.data.unitName || 'Kg', maxWidth: 90 },
            { headerName: 'HSN', valueGetter: (p) => p.data.hsnCode || '—', maxWidth: 100 },
            { headerName: 'Std Rate (₹)', valueFormatter: (p) => `₹${Number(p.data.standardRate || 0).toFixed(2)}`, maxWidth: 115 },
            {
              headerName: 'Status',
              field: 'active',
              maxWidth: 110,
              cellRenderer: (p) => <Chip size="small" color={p.value ? 'success' : 'default'} label={p.value ? 'Active' : 'Inactive'} />
            },
            {
              headerName: 'Actions',
              sortable: false,
              filter: false,
              minWidth: 170,
              cellRenderer: (p) => (
                <Stack direction="row" spacing={1}>
                  <Button size="small" onClick={() => setEditing(p.data)}>Edit</Button>
                  <Button size="small" color={p.data.active ? 'warning' : 'primary'} onClick={() => handleToggle(p.data.id)}>
                    {p.data.active ? 'Deactivate' : 'Activate'}
                  </Button>
                </Stack>
              )
            }
          ]}
        />
      );
    }

    return (
      <ErpDataGrid
        {...serverProps}
        rowData={records}
        exportFileName="parties"
        columnDefs={[
          { headerName: 'Code', field: 'code', cellStyle: { fontWeight: 600 }, maxWidth: 110 },
          { headerName: 'Name', field: 'name', minWidth: 150 },
          { headerName: 'City / State', valueGetter: (p) => p.data.city ? `${p.data.city}${p.data.state ? ', ' + p.data.state : ''}` : '—' },
          { headerName: 'Phone / GSTIN', valueGetter: (p) => p.data.gstNumber || p.data.phone || '—' },
          { headerName: 'Terms', valueGetter: (p) => p.data.paymentTerms || '15 days', maxWidth: 110 },
          {
            headerName: 'Status',
            field: 'active',
            maxWidth: 110,
            cellRenderer: (p) => <Chip size="small" color={p.value ? 'success' : 'default'} label={p.value ? 'Active' : 'Inactive'} />
          },
          {
            headerName: 'Actions',
            sortable: false,
            filter: false,
            minWidth: 170,
            cellRenderer: (p) => (
              <Stack direction="row" spacing={1}>
                <Button size="small" onClick={() => setEditing(p.data)}>Edit</Button>
                <Button size="small" color={p.data.active ? 'warning' : 'primary'} onClick={() => handleToggle(p.data.id)}>
                  {p.data.active ? 'Deactivate' : 'Activate'}
                </Button>
              </Stack>
            )
          }
        ]}
      />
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
              setPage(0);
              setSearch('');
              setActiveFilter('');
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
