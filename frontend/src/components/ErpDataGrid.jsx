import React, { useMemo, useRef, useState, useEffect } from 'react';
import { ModuleRegistry, AllCommunityModule, themeQuartz } from 'ag-grid-community';
import { AgGridReact } from 'ag-grid-react';
import { Box, Button, IconButton, InputAdornment, MenuItem, Stack, TextField, Typography } from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import FileDownloadIcon from '@mui/icons-material/FileDownload';
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import FirstPageIcon from '@mui/icons-material/FirstPage';
import LastPageIcon from '@mui/icons-material/LastPage';

ModuleRegistry.registerModules([AllCommunityModule]);

// Enterprise theme styled with the exact sidebar header green (#2f6b3a) and compact ERP font sizing
const erpGridTheme = themeQuartz.withParams({
  headerBackgroundColor: '#2f6b3a',
  headerTextColor: '#ffffff',
  headerColumnBorder: { color: '#3e7d4a', width: 1 },
  headerFontSize: 12,
  headerFontWeight: 600,
  fontSize: 12,
  rowHeight: 38,
  headerHeight: 36,
  cellHorizontalPadding: 10,
  borderColor: '#d8dfd5',
  rowHoverColor: '#edf5ee',
  oddRowBackgroundColor: '#fafcfa',
  accentColor: '#2f6b3a',
  wrapperBorderRadius: 8
});

export const ErpDataGrid = ({
  rowData = [],
  columnDefs = [],
  title,
  exportFileName = 'orbinexa-erp-export',
  pageSize = 10,
  rowHeight = 38,
  searchable = true,
  exportable = true,
  rightToolbar = null,
  filterControls = null,
  // Optional Server-Side Pagination + Search Props
  serverSide = false,
  page = 0,
  totalElements = 0,
  totalPages = 1,
  onPageChange,
  onPageSizeChange,
  searchValue,
  onSearchChange
}) => {
  const gridRef = useRef(null);
  const [quickFilterText, setQuickFilterText] = useState('');
  const [localSearch, setLocalSearch] = useState(searchValue || '');

  useEffect(() => {
    if (searchValue !== undefined) setLocalSearch(searchValue);
  }, [searchValue]);

  // Debounced server-side search trigger
  useEffect(() => {
    if (!serverSide || !onSearchChange) return;
    const timer = setTimeout(() => {
      onSearchChange(localSearch);
    }, 300);
    return () => clearTimeout(timer);
  }, [localSearch, serverSide]);

  const defaultColDef = useMemo(() => ({
    sortable: true,
    filter: !serverSide,
    resizable: true,
    flex: 1,
    minWidth: 95,
    cellStyle: { display: 'flex', alignItems: 'center', fontSize: '12px' }
  }), [serverSide]);

  const handleExport = () => {
    gridRef.current?.api?.exportDataAsCsv({ fileName: `${exportFileName}.csv` });
  };

  const safeTotalPages = Math.max(1, totalPages || 1);
  const startRecord = totalElements === 0 ? 0 : page * pageSize + 1;
  const endRecord = Math.min((page + 1) * pageSize, totalElements);

  return (
    <Box>
      {(title || searchable || exportable || rightToolbar || filterControls) && (
        <Box
          display="flex"
          justifyContent="space-between"
          alignItems="center"
          mb={1.25}
          flexWrap="wrap"
          gap={1}
        >
          {title ? (
            <Typography variant="h6" fontWeight={600}>
              {title}
            </Typography>
          ) : (
            <Box />
          )}
          <Box display="flex" alignItems="center" gap={1} flexWrap="wrap">
            {filterControls}
            {rightToolbar}
            {searchable && (
              <TextField
                size="small"
                placeholder={serverSide ? 'Search DB (Code / Name / Ref)...' : 'Search table...'}
                value={serverSide ? localSearch : quickFilterText}
                onChange={(e) => (serverSide ? setLocalSearch(e.target.value) : setQuickFilterText(e.target.value))}
                sx={{ width: 225, '& .MuiInputBase-input': { fontSize: '0.75rem', py: '5px' } }}
                InputProps={{
                  startAdornment: (
                    <InputAdornment position="start">
                      <SearchIcon sx={{ fontSize: 16, color: 'text.secondary' }} />
                    </InputAdornment>
                  )
                }}
              />
            )}
            {exportable && (
              <Button
                size="small"
                variant="outlined"
                startIcon={<FileDownloadIcon sx={{ fontSize: 15 }} />}
                onClick={handleExport}
              >
                CSV
              </Button>
            )}
          </Box>
        </Box>
      )}
      <Box sx={{ width: '100%' }}>
        <AgGridReact
          ref={gridRef}
          theme={erpGridTheme}
          rowData={rowData}
          columnDefs={columnDefs}
          defaultColDef={defaultColDef}
          quickFilterText={serverSide ? undefined : quickFilterText}
          pagination={!serverSide}
          paginationPageSize={pageSize}
          paginationPageSizeSelector={[10, 25, 50, 100]}
          domLayout="autoHeight"
          rowHeight={rowHeight}
          animateRows={true}
          suppressCellFocus={true}
          overlayNoRowsTemplate='<span style="font-size:12px;color:#666;">No matching records found</span>'
        />
      </Box>

      {/* Server-Side Indexed Pagination Bar */}
      {serverSide && (
        <Box
          display="flex"
          justifyContent="space-between"
          alignItems="center"
          px={1.5}
          py={0.75}
          sx={{
            border: '1px solid #d8dfd5',
            borderTop: 'none',
            borderBottomLeftRadius: 8,
            borderBottomRightRadius: 8,
            bgcolor: '#fafcfa',
            fontSize: '0.75rem'
          }}
          flexWrap="wrap"
          gap={1}
        >
          <Typography variant="caption" color="text.secondary">
            Showing <strong>{startRecord}–{endRecord}</strong> of <strong>{totalElements.toLocaleString('en-IN')}</strong> indexed records
          </Typography>
          <Stack direction="row" spacing={1} alignItems="center">
            <Typography variant="caption" color="text.secondary">Rows:</Typography>
            <TextField
              select
              size="small"
              value={pageSize}
              onChange={(e) => onPageSizeChange && onPageSizeChange(Number(e.target.value))}
              sx={{ width: 72, '& .MuiInputBase-input': { fontSize: '0.75rem', py: '3px' } }}
            >
              {[10, 25, 50, 100].map((s) => (
                <MenuItem key={s} value={s} sx={{ fontSize: '0.75rem' }}>{s}</MenuItem>
              ))}
            </TextField>
            <Typography variant="caption" color="text.secondary" sx={{ mx: 0.5 }}>
              Page <strong>{page + 1}</strong> / {safeTotalPages}
            </Typography>
            <IconButton size="small" disabled={page <= 0} onClick={() => onPageChange && onPageChange(0)}>
              <FirstPageIcon fontSize="small" />
            </IconButton>
            <IconButton size="small" disabled={page <= 0} onClick={() => onPageChange && onPageChange(page - 1)}>
              <ChevronLeftIcon fontSize="small" />
            </IconButton>
            <IconButton size="small" disabled={page >= safeTotalPages - 1} onClick={() => onPageChange && onPageChange(page + 1)}>
              <ChevronRightIcon fontSize="small" />
            </IconButton>
            <IconButton size="small" disabled={page >= safeTotalPages - 1} onClick={() => onPageChange && onPageChange(safeTotalPages - 1)}>
              <LastPageIcon fontSize="small" />
            </IconButton>
          </Stack>
        </Box>
      )}
    </Box>
  );
};
