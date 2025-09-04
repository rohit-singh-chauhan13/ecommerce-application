import React from 'react';
import { Box, Typography, List, ListItem, ListItemText, IconButton, ListItemAvatar, Avatar, Divider, Paper, Button, Modal, Backdrop, CircularProgress } from '@mui/material';
import DeleteIcon from '@mui/icons-material/Delete';
import { useAuth } from './AuthContext';
import { postCartItem, checkoutOrder} from './cartSlice';
import { useDispatch, useSelector } from 'react-redux';
import { addItemToCart, removeItem, decrementItemQuantity, clearCart } from './cartSlice';
import { addNotification } from './notificationSlice';
import { useState } from 'react';
import { Oval } from 'react-loader-spinner';
// import { Dialog, DialogTitle, DialogContent, DialogActions, TextField} from '@mui/material';

const CartPage = () => {
  const cartItems = useSelector(state => state.cart.items);
  const { userInfo } = useAuth();
  const dispatch = useDispatch();
  const [loading, setLoading] = useState(false);
  const [statusMessage, setStatusMessage] = useState('');

  const totalPrice = cartItems.reduce((acc, item) => {
    const priceStr = typeof item.price === 'string'
      ? item.price
      : (item.price ?? '').toString();
    const numericPrice = parseFloat(priceStr.replace('₹', '')) || 0;
    return acc + item.quantity * numericPrice;
  }, 0);

  console.log('Checkout userId:', userInfo.id);
  console.log('Auth context userInfo:', userInfo);
  console.log(cartItems, "cartItems");

  const handleIncrement = (productId) => {
    const item = cartItems.find(i => i.productId === productId);
    if (item) {
      const updatedItem = { ...item, quantity: item.quantity + 1 };
      dispatch(addItemToCart(item));
      dispatch(postCartItem(updatedItem));

    }
  };

  const handleDecrement = (productId) => {
    const item = cartItems.find(i => i.productId === productId);
    if (item) {
      const updatedQuantity = item.quantity - 1;
      if (updatedQuantity > 0) {
        const updatedItem = { ...item, quantity: updatedQuantity };
        dispatch(decrementItemQuantity(item));
        dispatch(postCartItem(updatedItem));
      } else {

        dispatch(decrementItemQuantity(item));
        dispatch(postCartItem({ ...item, quantity: 0 }));
      }
    }
  };

  const handleDelete = (productId) => {
    dispatch(removeItem({ productId }));
  };

  const handleCheckout = async () => {
    if (!userInfo) {
      alert('Please log in before placing an order.');
      return;
    }
    if (cartItems.length === 0) {
      alert('Your cart is empty.');
      return;
    }
    const totalAmount = cartItems.reduce((acc, item) => {
      const price = typeof item.price === 'string'
        ? parseFloat(item.price.replace('₹', ''))
        : item.price;
      return acc + item.quantity * price;
    }, 0);

    const orderItems = cartItems.map(item => ({
      productId: item.productId || item.id,
      quantity: item.quantity,
      unitPrice: typeof item.price === 'string' ? parseFloat(item.price.replace('₹', '')) : item.price,
      totalPrice: item.quantity * (typeof item.price === 'string' ? parseFloat(item.price.replace('₹', '')) : item.price)
    }));

    const orderPayload = {
      items: orderItems,
      totalAmount,
      shippingAddress: userInfo.address || "N/A"
    };

    console.log("Final payload to send:", JSON.stringify(orderPayload, null, 2));


    try {
      
      setLoading(true);
      setStatusMessage('Processing your order...');

      const data = await dispatch(checkoutOrder(orderPayload)).unwrap();
      dispatch(clearCart());
      
      const notification = {
        message: 'Order placed successfully!',
        timestamp: Date.now()
      };

      localStorage.setItem('newgen_notification', JSON.stringify(notification));
      // message: 'Order placed successfully!',
      // timestamp: Date.now()
      
      dispatch(addNotification(
        notification
        // { message: 'Order placed successfully!', timestamp: Date.now()}
      ));
      console.log("Notification dispatched");

      setStatusMessage('Placing your order!!');
      // alert('Order placed successfully!');
      
      setTimeout(() => {window.location.href = '/newgen-ecom/home';}, 5000);
      
    } catch (error) {
      alert(`Order failed: ${error.message || error}`);
      setLoading(false);
      setStatusMessage('');
    }

  };
  return (
    <Box
      sx={{
        padding: 3,
        maxWidth: 800,
        margin: 'auto',
        bgcolor: '#f9f9f9',
        borderRadius: 2,
        boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
      }}
    >
      <Typography
        variant="h4"
        gutterBottom
        sx={{ fontWeight: 'bold', color: '#1976d2', textAlign: 'center', mb: 4 }}
      >
        Your Shopping Cart
      </Typography>

      {userInfo && (
        <Paper
          elevation={2}
          sx={{
            p: 2,
            mb: 3,
            bgcolor: '#e3f2fd',
            borderRadius: 2,
            boxShadow: 'inset 0 0 5px #90caf9',
          }}
        >
          <Typography variant="h6" sx={{ mb: 1, fontWeight: 'medium', color: '#0d47a1' }}>
            User Information
          </Typography>
          <Typography sx={{ fontSize: 16, mb: 0.5 }}>Name: {userInfo.name}</Typography>
          <Typography sx={{ fontSize: 16 }}>Email: {userInfo.email}</Typography>
        </Paper>
      )}
      {/* <Button
          variant="outlined"
          color="error"
          onClick={() => dispatch(clearCart())}
      >
          Clear Cart
      </Button> */}
      <List
        sx={{
          bgcolor: 'background.paper',
          borderRadius: 2,
          boxShadow: '0 1px 6px rgba(0,0,0,0.1)',
          mb: 3,
        }}
      >
        {cartItems.map((item, index) => {
          const price = typeof item.price === 'string' ? item.price : item.price?.toString() ?? '';
          const priceValue = parseFloat(price.replace('₹', '')) || 0;
          const subtotalValue = item.quantity * priceValue;
          return (
            <React.Fragment key={index}>
              <ListItem
                sx={{
                  '&:hover': {
                    bgcolor: '#e3f2fd',
                    transition: 'background-color 0.3s ease',
                  },
                  display:'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center'
                }}
              >
            <Box sx={{ display: 'flex', alignItems: 'center' }}>
                <ListItemAvatar>
                  <Avatar
                    src={item.imageUrl}
                    alt={item.name}
                    sx={{ width: 56, height: 56, borderRadius: 2, mr: 2, boxShadow: '0 1px 4px rgba(0,0,0,0.2)' }}
                  />
                </ListItemAvatar>
                <ListItemText
                  primary={
                    <Typography variant="subtitle1" sx={{ fontWeight: 'medium' }}>
                      {item.name}
                      <Typography component="span" sx={{ color: 'text.secondary' }}>
                        (x{item.quantity})
                      </Typography>
                    </Typography>
                  }
                  secondary={
                    <Typography variant="body2" sx={{ color: 'text.secondary' }}>
                      Price: ₹{price} | Subtotal: ₹{subtotalValue.toFixed(2)}
                    </Typography>
                  }
                />
            </Box>
              
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, ml: 'auto' }}>
                <Button size="small" variant="outlined" onClick={() => handleDecrement(item.productId)}>-</Button>
                <Typography>{item.quantity}</Typography>
                <Button size="small" variant="outlined" onClick={() => handleIncrement(item.productId)}>+</Button>
                
                <IconButton color="error" onClick={() => handleDelete(item.productId)}>
                    <DeleteIcon />
                </IconButton>
              </Box>
              </ListItem>
              {index < cartItems.length - 1 && <Divider component="li" />}
            </React.Fragment>
          );
        })
        }
      </List>
      <Box
        sx={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          p: 2,
          bgcolor: '#1976d2',
          borderRadius: 2,
          color: 'white',
          fontWeight: 'bold',
          fontSize: 18,
          boxShadow: '0 2px 8px rgba(25, 118, 210, 0.6)',
        }}
      >
        <Typography>Total:</Typography>
        <Typography>₹{totalPrice.toFixed(2)}</Typography>
      </Box>

    <Box> 
        
        <Box sx={{ textAlign: 'right', mt: 3 }}>
        <Button
          variant="contained"
          color="primary"
          size="large"
          sx={{ fontWeight: 'bold', letterSpacing: 1 }}
          onClick={handleCheckout}
        >
          Proceed to Checkout
        </Button>
      </Box>

      
    <Modal
        open={loading}
        closeAfterTransition
        slots={{ backdrop: Backdrop }}
        slotProps={{
          backdrop: {
            timeout: 500,
            sx: { backgroundColor: 'rgba(0, 0, 0, 0.5)' }
          }
        }}
    >

      
        <Box sx={{
          position: 'absolute',
          top: '50%',
          left: '50%',
          transform: 'translate(-50%, -50%)',
          textAlign: 'center',
          bgcolor: 'background.paper',
          p: 4,
          borderRadius: 2,
          boxShadow: 24,
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
        }}
        >
        
          <Oval
            height={60}
            width={60}
            color="#1976d2"
            secondaryColor="#ccc"
            strokeWidth={4}
            strokeWidthSecondary={2}
            visible={true}
          />
          <Typography variant="h6" sx={{ mt: 2 }}>
            {statusMessage}
          </Typography>

        </Box>
    </Modal>  

      
    </Box>
      
    </Box>
  );
};

export default CartPage;
