import React from 'react';
import { useFormik } from 'formik';
import { Grid, TextField, MenuItem, Button, Box, FormControlLabel, Checkbox } from '@mui/material';

export const DynamicFormikForm = ({
  fields = [],
  initialValues,
  validationSchema,
  onSubmit,
  submitLabel = 'Save',
  onCancel,
  inline = false
}) => {
  const formik = useFormik({
    initialValues,
    validationSchema,
    enableReinitialize: true,
    onSubmit: async (values, helpers) => { await onSubmit(values, helpers); }
  });

  return (
    <form onSubmit={formik.handleSubmit} noValidate>
      <Grid container spacing={2} alignItems="center">
        {fields.map((field) => {
          const { name, label, type = 'text', options = [], gridProps = inline ? { xs: 12, sm: 'auto' } : { xs: 12, sm: 6, md: 3 }, placeholder = '' } = field;
          const touched = Boolean(formik.touched[name]);
          const error = formik.errors[name];

          if (type === 'checkbox') {
            return (
              <Grid item {...gridProps} key={name}>
                <FormControlLabel control={<Checkbox name={name} checked={Boolean(formik.values[name])} onChange={formik.handleChange} />} label={label} />
              </Grid>
            );
          }

          if (type === 'select') {
            return (
              <Grid item {...gridProps} key={name}>
                <TextField select fullWidth size="small" id={name} name={name} label={label} value={formik.values[name] ?? ''} onChange={formik.handleChange} onBlur={formik.handleBlur} error={touched && Boolean(error)} helperText={touched && error} sx={{ minWidth: inline ? 170 : 'auto' }}>
                  {options.map((opt) => {
                    const optVal = typeof opt === 'object' ? opt.value : opt;
                    const optLabel = typeof opt === 'object' ? opt.label : opt;
                    return <MenuItem key={optVal} value={optVal}>{optLabel}</MenuItem>;
                  })}
                </TextField>
              </Grid>
            );
          }

          return (
            <Grid item {...gridProps} key={name}>
              <TextField fullWidth size="small" id={name} name={name} label={label} type={type} placeholder={placeholder} InputLabelProps={type === 'date' ? { shrink: true } : undefined} value={formik.values[name] ?? ''} onChange={formik.handleChange} onBlur={formik.handleBlur} error={touched && Boolean(error)} helperText={touched && error} sx={{ minWidth: inline ? 140 : 'auto' }} />
            </Grid>
          );
        })}
        <Grid item xs={12} sm={inline ? 'auto' : 12}>
          <Box display="flex" gap={1}>
            <Button type="submit" variant="contained" color="primary" disabled={formik.isSubmitting}>{submitLabel}</Button>
            {onCancel && <Button variant="outlined" color="inherit" onClick={onCancel}>Cancel</Button>}
          </Box>
        </Grid>
      </Grid>
    </form>
  );
};
