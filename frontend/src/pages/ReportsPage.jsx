import React, { useEffect, useState, useMemo } from 'react';
import * as Yup from 'yup';
import { Box, Card, CardContent, Typography, Alert } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { ErpDataGrid } from '../components/ErpDataGrid';
import { erpApi } from '../api/erpApi';

export const ReportsPage = () => {
  const [reports, setReports] = useState([]);
  const [output, setOutput] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => { erpApi.getReports().then(setReports).catch((e) => setError(e.message)); }, []);

  const columnDefs = useMemo(() => {
    if (!output?.headers) return [];
    return output.headers.map((h, i) => ({
      headerName: h,
      field: `col_${i}`
    }));
  }, [output]);

  const rowData = useMemo(() => {
    if (!output?.rows) return [];
    return output.rows.map((r) => {
      const obj = {};
      r.forEach((val, idx) => { obj[`col_${idx}`] = val; });
      return obj;
    });
  }, [output]);

  return (
    <Box display="flex" flexDirection="column" gap={2}>
      <Typography variant="h5" fontWeight={600}>Reports & Analytics</Typography>
      {error && <Alert severity="error">{error}</Alert>}
      <Card variant="outlined">
        <CardContent>
          <Typography variant="h6" gutterBottom>Run Report</Typography>
          <DynamicFormikForm
            inline
            fields={[
              { name: 'reportCode', label: 'Report', type: 'select', options: reports.map((r) => ({ value: r.code, label: r.name })) },
              { name: 'fromDate', label: 'From Date', type: 'date' },
              { name: 'toDate', label: 'To Date', type: 'date' }
            ]}
            initialValues={{ reportCode: reports[0]?.code || 'STK_SUM', fromDate: '', toDate: '' }}
            validationSchema={Yup.object({ reportCode: Yup.string().required() })}
            onSubmit={async (vals) => {
              try {
                setOutput(await erpApi.runReport({ reportCode: vals.reportCode, fromDate: vals.fromDate || null, toDate: vals.toDate || null }));
              } catch (e) { setError(e.message); }
            }}
            submitLabel="Run"
          />
        </CardContent>
      </Card>
      {output && (
        <Card variant="outlined">
          <CardContent>
            <ErpDataGrid
              title={output.title}
              rowData={rowData}
              columnDefs={columnDefs}
              exportFileName={output.title || 'report'}
            />
          </CardContent>
        </Card>
      )}
    </Box>
  );
};
