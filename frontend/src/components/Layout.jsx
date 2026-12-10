import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { AppBar, Box, Drawer, IconButton, List, ListItemButton, ListItemText, Toolbar, Typography, Button, Chip } from '@mui/material';
import MenuIcon from '@mui/icons-material/Menu';
import LogoutIcon from '@mui/icons-material/Logout';
import { useAuth } from '../context/AuthContext';

const drawerWidth = 210;

export const Layout = ({ children }) => {
  const [mobileOpen, setMobileOpen] = useState(false);
  const { user, logout, hasPermission, hasAnyPermission } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const navItems = [
    { label: 'Dashboard', path: '/', visible: true },
    { label: 'Masters', path: '/masters', visible: hasPermission('MAS') },
    { label: 'Procure-to-Pay', path: '/procurement', visible: hasAnyPermission(['PO', 'GRN', 'QC', 'PI']) },
    { label: 'Order-to-Cash', path: '/sales', visible: hasAnyPermission(['SO', 'DC', 'SI']) },
    { label: 'Inventory & Production', path: '/inventory', visible: true },
    { label: 'Finance & Accounts', path: '/accounting', visible: hasAnyPermission(['VCH', 'GL']) },
    { label: 'Reports', path: '/reports', visible: hasPermission('RPT') },
    { label: 'Admin & Audit', path: '/admin', visible: hasPermission('ADM') }
  ].filter((item) => item.visible);

  const drawer = (
    <Box sx={{ p: 1.25 }}>
      <Typography variant="subtitle1" color="primary" fontWeight={700} sx={{ px: 1.25, py: 0.75 }}>🌾 ORBINEXA ERP</Typography>
      <List dense>
        {navItems.map((item) => (
          <ListItemButton key={item.path} selected={location.pathname === item.path} onClick={() => { navigate(item.path); setMobileOpen(false); }} sx={{ borderRadius: 1.5, mb: 0.5, py: 0.65, '&.Mui-selected': { bgcolor: 'primary.main', color: '#fff', '&:hover': { bgcolor: 'primary.dark' } } }}>
            <ListItemText primary={item.label} primaryTypographyProps={{ fontSize: '0.8rem', fontWeight: 500 }} />
          </ListItemButton>
        ))}
      </List>
    </Box>
  );

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar position="fixed" color="inherit" elevation={0} sx={{ width: { md: `calc(100% - ${drawerWidth}px)` }, ml: { md: `${drawerWidth}px` }, borderBottom: '1px solid #d8dfd5', bgcolor: '#fff' }}>
        <Toolbar variant="dense" sx={{ minHeight: 50 }}>
          <IconButton edge="start" onClick={() => setMobileOpen(!mobileOpen)} sx={{ mr: 2, display: { md: 'none' } }}><MenuIcon /></IconButton>
          <Typography variant="subtitle2" fontWeight={600} sx={{ flexGrow: 1 }}>Rice Mill Enterprise Resource Planning</Typography>
          <Chip label={`${user?.username} (${user?.role})`} size="small" sx={{ mr: 1.5 }} />
          <Button size="small" variant="outlined" startIcon={<LogoutIcon />} onClick={logout}>Logout</Button>
        </Toolbar>
      </AppBar>
      <Box component="nav" sx={{ width: { md: drawerWidth }, flexShrink: { md: 0 } }}>
        <Drawer variant="temporary" open={mobileOpen} onClose={() => setMobileOpen(false)} ModalProps={{ keepMounted: true }} sx={{ display: { xs: 'block', md: 'none' }, '& .MuiDrawer-paper': { width: drawerWidth } }}>{drawer}</Drawer>
        <Drawer variant="permanent" sx={{ display: { xs: 'none', md: 'block' }, '& .MuiDrawer-paper': { width: drawerWidth, borderRight: '1px solid #d8dfd5' } }} open>{drawer}</Drawer>
      </Box>
      <Box component="main" sx={{ flexGrow: 1, p: 2, mt: 6.5, width: { md: `calc(100% - ${drawerWidth}px)` }, overflowX: 'hidden' }}>{children}</Box>
    </Box>
  );
};
