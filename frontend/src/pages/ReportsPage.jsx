import React, { useEffect, useState } from 'react';
import * as Yup from 'yup';
import { Box, Card, CardContent, Typography, Table, TableHead, TableRow, TableCell, TableBody, Alert } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { erpApi } from '../api/erpApi';

export const ReportsPage = () => {
  const [reports, setReports] = useState([]);
  const [output, setOutput] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => { erpApi.getReports().then(setReports).catch((e) => setError(e.message)); }, []);

  return (
    <Box display="flex" flexDirection="column" gap={3}>
      {error && <Alert severity="error">{error}</Alert>}
      <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>Run Report</Typography>
        <DynamicFormikForm inline
          fields={[{ name: 'reportCode', label: 'Report', type: 'select', options: reports.map((r) => ({ value: r.code, label: r.name })) }, { name: 'fromDate', label: 'From Date', type: 'date' }, { name: 'toDate', label: 'To Date', type: 'date' }]}
          initialValues={{ reportCode: reports[0]?.code || 'STK_SUM', fromDate: '', toDate: '' }}
          validationSchema={Yup.object({ reportCode: Yup.string().required() })}
          onSubmit={async (vals) => { try { setOutput(await erpApi.runReport({ reportCode: vals.reportCode, fromDate: vals.fromDate || null, toDate: vals.toDate || null })); } catch (e) { setError(e.message); } }}
          submitLabel="Run"
        />
      </CardContent></Card>
      {output && (
        <Card variant="outlined"><CardContent><Typography variant="h6" gutterBottom>{output.title}</Typography>
          <Table size="small"><TableHead><TableRow>{output.headers.map((h, i) => <TableCell key={i}>{h}</TableCell>)}</TableRow></TableHead>
            <TableBody>{output.rows.map((r, idx) => (<TableRow key={idx}>{r.map((c, ci) => <TableCell key={ci}>{c}</TableCell>)}</TableRow>))}</TableBody>
          </Table>
        </CardContent></Card>
      )}
    </Box>
  );
};
