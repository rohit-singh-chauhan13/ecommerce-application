import React from 'react';
import { useGoogleLogin } from '@react-oauth/google';
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Stack,
} from '@mui/material';
import { useLocation, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { useCart } from './CartContext';

function LoginPage({setUserInfo}) {
  const navigate = useNavigate();
  const location = useLocation();

  const { setCartItems } = useCart();

  const login = useGoogleLogin({
    onSuccess: async (tokenResponse) => {
      try {
        const res = await axios.get(
          'https://www.googleapis.com/oauth2/v3/userinfo',
          {
            headers: {
              Authorization: `Bearer ${tokenResponse.access_token}`,
            },
          }
        );

        const userInfo = {
          name: res.data.name,
          email: res.data.email,
          photoUrl: res.data.picture,
        };

        setUserInfo(userInfo);
        
        localStorage.setItem('userInfo', JSON.stringify(userInfo));

        if (location.state?.productToAdd) {
          const product = location.state.productToAdd;
          setCartItems((prevItems) => {
            const existingItem = prevItems.find((item) => item.name === product.name);
            if (existingItem) {
              return prevItems.map((item) =>
                item.name === product.name
                  ? { ...item, quantity: item.quantity + 1 }
                  : item
              );
            } else {
              return [...prevItems, { ...product, quantity: 1 }];
            }
          });

        } else {
          setUserInfo(userInfo);

          setTimeout(() => {
            navigate('/newgen-ecom/home');
          }, 0);
        }
      } catch (err) {
        console.error('Failed to fetch user info:', err);
      }
    },

    onError: (error) => {
      console.error('Login Failed:', error);
    },
  });

  return (
    <Box
      sx={{
        height: '100vh',
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        backgroundColor: '#ffffffff',
      }}
    >
      <Card sx={{ width: 400, height: '20rem', boxShadow: '0px 4px 20px rgba(0, 0, 0, 0.4)' }}>
        <CardContent>
          <Typography variant="h5" align="center" gutterBottom>
            Login
          </Typography>
          <Stack spacing={2}>
            <TextField label="Username" variant="outlined" fullWidth />
            <TextField
              label="Password"
              type="password"
              variant="outlined"
              fullWidth
            />
            <Button variant="contained" color="primary" fullWidth>
              Submit
            </Button>
            <Button variant="outlined" color="primary" fullWidth onClick={() => login()}>
              Login with Google
            </Button>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
}

export {LoginPage};
