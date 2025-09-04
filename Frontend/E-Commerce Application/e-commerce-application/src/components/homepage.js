import Typography from '@mui/material/Typography';
import Container from '@mui/material/Container';
import PrimarySearchAppBar from './appbar';
import ProductGrid from './ProductGrid';
import { useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useEffect } from 'react';
import { addNotification } from './notificationSlice';
import { Snackbar, Alert } from '@mui/material';

function HomePage({userInfo, cartItems, setCartItems}){
  const dispatch = useDispatch();
  const notifications = useSelector((state) => state.notifications.notifications);
  const [openSnackbar, setOpenSnackbar] = useState(false);
  const [notificationMessage, setNotificationMessage] = useState('');

  useEffect(() => {
      const storedNotification = localStorage.getItem('newgen_notification');
      if (storedNotification) {
        const parsed = JSON.parse(storedNotification);
        dispatch(addNotification(parsed));
      if (parsed.message) {
        setNotificationMessage(parsed.message);
        setOpenSnackbar(true);
      }
        localStorage.removeItem('newgen_notification');
      }
}, [dispatch]);

    
  const handleCloseSnackbar = () => {
    setOpenSnackbar(false);
  };


  return (
    <>
        <PrimarySearchAppBar user={userInfo} notifications={notifications} />
            <Container maxWidth="sm" style={{ marginTop: '50px', textAlign: 'center' }}>
            <Typography variant="h4">
                {userInfo?.name ? `Welcome, ${userInfo.name}!` : 'Welcome!'}
            </Typography>
            </Container>
            <ProductGrid 
              userInfo={userInfo}
              cartItems={cartItems}
              setCartItems={setCartItems}
            />

      <Snackbar
        open={openSnackbar}
        autoHideDuration={6000}
        onClose={handleCloseSnackbar}
        anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
      >
        <Alert onClose={handleCloseSnackbar} severity="success" sx={{ width: '100%' }}>
          {notificationMessage}
        </Alert>
      </Snackbar>

    </>
   
  );
}

export default HomePage;
