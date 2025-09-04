import AppBar from '@mui/material/AppBar';
import Box from '@mui/material/Box';
import Toolbar from '@mui/material/Toolbar';
import IconButton from '@mui/material/IconButton';
import Typography from '@mui/material/Typography';
import Badge from '@mui/material/Badge';
import MenuItem from '@mui/material/MenuItem';
import Menu from '@mui/material/Menu';
import AccountCircle from '@mui/icons-material/AccountCircle';
import NotificationsIcon from '@mui/icons-material/Notifications';
import MoreIcon from '@mui/icons-material/MoreVert';
import ShoppingCartIcon from '@mui/icons-material/ShoppingCart';
import { useNavigate } from 'react-router-dom';
// import { useCart } from './CartContext';
import { useAuth } from './AuthContext';
import { useSelector, useDispatch } from 'react-redux';
import { useState } from 'react';
import { addNotification, clearNotifications, markNotificationsRead, setInitialNotificationShown } from './notificationSlice';

function PrimarySearchAppBar({user, notifications}) {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const cartItems = useSelector(state => state.cart.items);
  const {userInfo, setUserInfo} = useAuth();
  const totalitems= cartItems.reduce((sum,item) => sum + item.quantity, 0);
  const [anchorEl, setAnchorEl] = useState(null);
  const unreadCount = useSelector(state => state.notifications.unreadCount);
  
  const hasShownInitialNotification = useSelector((state) => state.notifications.hasShownInitialNotification);
  
  const [notifAnchorEl, setNotifAnchorEl] = useState(null);
  const handleNotifClick = (event) => {
    setNotifAnchorEl(event.currentTarget);
    
    if (!hasShownInitialNotification) {
        dispatch(setInitialNotificationShown());
      }
  };
  const handleNotifClose = () => {
    setNotifAnchorEl(null);
    dispatch(markNotificationsRead());
    dispatch(clearNotifications());
  };

  const handleLogout = () => {
      localStorage.removeItem('userInfo');
      setUserInfo(null);
      handleMenuClose(); 
      navigate('/newgen-ecom');
  };

  const handleProfileMenuOpen = (event) => {
    setAnchorEl(event.currentTarget);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
  };

  const menuId = 'primary-search-account-menu';
  const renderMenu = (
    <Menu
      anchorEl={anchorEl}
      anchorOrigin={{
        vertical: 'top',
        horizontal: 'right',
      }}
      id={menuId}
      keepMounted
      transformOrigin={{
        vertical: 'top',
        horizontal: 'right',
      }}
      open={Boolean(anchorEl)}
      onClose={handleMenuClose}
    >
      <MenuItem onClick={handleMenuClose}>Profile</MenuItem>
      {/*<MenuItem onClick={handleMenuClose}>My account</MenuItem> */}
      <MenuItem onClick={handleLogout}>Logout</MenuItem>
    </Menu>
  );
  console.log("Notifications in AppBar:", notifications)

  return (
    <>
      <AppBar position="sticky">
        <Toolbar>
          <Typography variant='h5'>
            Newgen Marketplace
          </Typography>
          <Box sx={{ flexGrow: 1 }} />
          
          <Box sx={{ display: { xs: 'none', md: 'flex' } }}>

            <IconButton size="large" aria-label="shopping-cart" color='inherit' 
                        onClick={() => navigate('/newgen-ecom/cart')}
            >
                <Badge badgeContent={totalitems} color="error" showZero>
                 <ShoppingCartIcon />
                 </Badge>
            </IconButton>
            {/* <IconButton size="large" aria-label="show 4 new mails" color="inherit">
              <Badge badgeContent={4} color="error">
                <MailIcon />
              </Badge>
            </IconButton> */}
            <IconButton
              size="large"
              aria-label="show new notifications"
              color="inherit"
              onClick={handleNotifClick}
            >
              <Badge badgeContent={unreadCount} color="error">
                <NotificationsIcon />
              </Badge>
            </IconButton>
            
            <Menu
              anchorEl={notifAnchorEl}
              open={Boolean(notifAnchorEl)}
              onClose={handleNotifClose}
            >
              {notifications.length === 0 ? (
                <MenuItem disabled>No new notifications</MenuItem>
              ) : (
                notifications.map((notif, index) => (
                  <MenuItem key={index} onClick={handleNotifClose}>
                    {notif.message}
                  </MenuItem>
                ))
              )}
            </Menu>
            
            <MenuItem disabled>
            <Typography variant="body2">{userInfo?.name}</Typography>
            </MenuItem>
            <MenuItem disabled>
            <Typography variant="body2">{userInfo?.email}</Typography>
            </MenuItem>
            <IconButton
              size="large"
              edge="end"
              aria-label="account of current user"
              aria-controls={menuId}
              aria-haspopup="true"
              onClick={handleProfileMenuOpen}
              color="inherit"
            >
                {userInfo?.photoUrl ? (
                    <img
                    src={userInfo.photoUrl}
                    alt={userInfo.name}
                    style={{ width: 32, height: 32, borderRadius: '50%' }}
                    />
                ) : (
                    <AccountCircle />
                )}
                {/* <MenuItem onClick={handleMenuClose}>Profile</MenuItem>
                <MenuItem onClick={handleMenuClose}>My account</MenuItem> */}
            </IconButton>

          </Box>
          <Box sx={{ display: { xs: 'flex', md: 'none' } }}>
            <IconButton
              size="large"
              aria-label="show more"
              aria-haspopup="true"
              color="inherit"
            >
              <MoreIcon />
            </IconButton>
          </Box>
        </Toolbar>
      </AppBar>
      {renderMenu}
      </>
  );
}

export default PrimarySearchAppBar;
