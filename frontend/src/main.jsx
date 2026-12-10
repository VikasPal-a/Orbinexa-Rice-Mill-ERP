import React from 'react';
import ReactDOM from 'react-dom/client';
import { ThemeProvider, createTheme, CssBaseline } from '@mui/material';
import App from './App';

const SIDEBAR_HEADER_GREEN = '#2f6b3a';

const theme = createTheme({
  palette: {
    primary: { main: SIDEBAR_HEADER_GREEN, dark: '#23522c' },
    secondary: { main: '#5d6b60' },
    background: { default: '#f3f6f2' }
  },
  shape: { borderRadius: 8 },
  typography: {
    fontFamily: 'system-ui, -apple-system, "Segoe UI", Roboto, sans-serif',
    fontSize: 12.5,
    h5: { fontSize: '1.125rem', fontWeight: 600 },
    h6: { fontSize: '0.95rem', fontWeight: 600 },
    subtitle1: { fontSize: '0.875rem' },
    subtitle2: { fontSize: '0.8rem' },
    body1: { fontSize: '0.8125rem' },
    body2: { fontSize: '0.75rem' },
    caption: { fontSize: '0.6875rem' },
    button: { fontSize: '0.75rem', fontWeight: 600, textTransform: 'none' }
  },
  components: {
    MuiButton: {
      defaultProps: { size: 'small' },
      styleOverrides: { root: { fontSize: '0.75rem', padding: '4px 10px' } }
    },
    MuiTextField: {
      defaultProps: { size: 'small' }
    },
    MuiChip: {
      defaultProps: { size: 'small' },
      styleOverrides: { label: { fontSize: '0.7rem', fontWeight: 600 } }
    },
    MuiTab: {
      styleOverrides: { root: { fontSize: '0.78rem', minHeight: 40, padding: '6px 12px', textTransform: 'none' } }
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          backgroundColor: SIDEBAR_HEADER_GREEN,
          color: '#ffffff',
          fontSize: '0.75rem',
          fontWeight: 600,
          padding: '7px 10px'
        },
        body: {
          fontSize: '0.75rem',
          padding: '6px 10px'
        }
      }
    }
  }
});

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode><ThemeProvider theme={theme}><CssBaseline /><App /></ThemeProvider></React.StrictMode>
);
