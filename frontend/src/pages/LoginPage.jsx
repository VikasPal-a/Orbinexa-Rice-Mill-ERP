import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import * as Yup from 'yup';
import { Box, Card, CardContent, Typography, Alert } from '@mui/material';
import { DynamicFormikForm } from '../components/DynamicFormikForm';
import { useAuth } from '../context/AuthContext';

export const LoginPage = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');

  return (
    <Box sx={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', p: 2 }}>
      <Card sx={{ maxWidth: 400, width: '100%', border: '1px solid #d8dfd5' }} elevation={0}>
        <CardContent sx={{ p: 4 }}>
          <Typography variant="h5" color="primary" fontWeight={700} gutterBottom>🌾 ORBINEXA Rice Mill ERP</Typography>
          <Typography variant="body2" color="text.secondary" mb={3}>Production-grade Procure-to-Pay & Order-to-Cash Platform</Typography>
          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
          <DynamicFormikForm
            fields={[{ name: 'username', label: 'Username', gridProps: { xs: 12 } }, { name: 'password', label: 'Password', type: 'password', gridProps: { xs: 12 } }]}
            initialValues={{ username: '', password: '' }}
            validationSchema={Yup.object({ username: Yup.string().required('Username is required'), password: Yup.string().required('Password is required') })}
            onSubmit={async (values) => { setError(''); try { await login(values); navigate('/'); } catch (e) { setError(e.message); } }}
            submitLabel="Sign In"
          />
          <Typography variant="caption" color="text.secondary" display="block" mt={3}>
            Demo Credentials: admin / admin123 · purchase / pass123 · sales / pass123 · accounts / pass123 · store / pass123
          </Typography>
        </CardContent>
      </Card>
    </Box>
  );
};
