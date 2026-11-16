import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { AppBar, Box, Drawer, IconButton, List, ListItemButton, ListItemText, Toolbar, Typography, Button, Chip } from '@mui/material';
import MenuIcon from '@mui/icons-material/Menu';
import LogoutIcon from '@mui/icons-material/Logout';
import { useAuth } from '../context/AuthContext';

const drawerWidth = 230;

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
    <Box sx={{ p: 1.5 }}>
      <Typography variant="h6" color="primary" fontWeight={700} sx={{ px: 1.5, py: 1 }}>🌾 ORBINEXA ERP</Typography>
      <List>
        {navItems.map((item) => (
          <ListItemButton key={item.path} selected={location.pathname === item.path} onClick={() => { navigate(item.path); setMobileOpen(false); }} sx={{ borderRadius: 2, mb: 0.5, '&.Mui-selected': { bgcolor: 'primary.main', color: '#fff', '&:hover': { bgcolor: 'primary.dark' } } }}>
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
    </Box>
  );

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar position="fixed" color="inherit" elevation={0} sx={{ width: { md: `calc(100% - ${drawerWidth}px)` }, ml: { md: `${drawerWidth}px` }, borderBottom: '1px solid #d8dfd5', bgcolor: '#fff' }}>
        <Toolbar>
          <IconButton edge="start" onClick={() => setMobileOpen(!mobileOpen)} sx={{ mr: 2, display: { md: 'none' } }}><MenuIcon /></IconButton>
          <Typography variant="subtitle1" fontWeight={600} sx={{ flexGrow: 1 }}>Rice Mill Enterprise Resource Planning</Typography>
          <Chip label={`${user?.username} (${user?.role})`} size="small" sx={{ mr: 2 }} />
          <Button size="small" variant="outlined" startIcon={<LogoutIcon />} onClick={logout}>Logout</Button>
        </Toolbar>
      </AppBar>
      <Box component="nav" sx={{ width: { md: drawerWidth }, flexShrink: { md: 0 } }}>
        <Drawer variant="temporary" open={mobileOpen} onClose={() => setMobileOpen(false)} ModalProps={{ keepMounted: true }} sx={{ display: { xs: 'block', md: 'none' }, '& .MuiDrawer-paper': { width: drawerWidth } }}>{drawer}</Drawer>
        <Drawer variant="permanent" sx={{ display: { xs: 'none', md: 'block' }, '& .MuiDrawer-paper': { width: drawerWidth, borderRight: '1px solid #d8dfd5' } }} open>{drawer}</Drawer>
      </Box>
      <Box component="main" sx={{ flexGrow: 1, p: 3, mt: 8, maxWidth: 1280 }}>{children}</Box>
    </Box>
  );
};
