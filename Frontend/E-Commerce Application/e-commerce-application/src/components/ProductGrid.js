import React, { useState } from 'react';
import { Box, Grid, Card, CardMedia, CardContent, Typography, TextField, FormControl, InputLabel, Select, MenuItem, Slider, Button } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { useCart } from './CartContext';
import { useEffect } from 'react';
import axios from 'axios';
import { addItemToCart, postCartItem } from './cartSlice';
import { fetchProducts } from '../components/productSlice';

const ProductGrid = ({ cartItems, userInfo }) => {
  const [searchQuery, setSearchQuery] = useState('');
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { setCartItems } = useCart();
  const [categoryFilter, setCategoryFilter] = useState('');
  const [priceRange, setPriceRange] = useState([0, 5000]);
  const [addedProducts, setAddedProducts] = useState({});
  const [localQuantities, setLocalQuantities] = useState({});
  const cartItemsFromRedux = useSelector(state => state.cart.items);
  const { items: products = [], status } = useSelector((state) => state.products || {});

  useEffect(() => {
    if (status === 'idle') {
      console.log("Dispatching fetchProducts...");
      dispatch(fetchProducts())
    }
    }, [status, dispatch]);
    if (status === 'loading') {
      return <p>Loading Products....</p>
    }
    if (status === 'failed') {
      return <p>Failed to load Products. Please try again!....</p>
    }
    
  const handleAddToCart = (product) => {
    dispatch(addItemToCart(product));

    const cartPayload = {
      id: 1,
      productId: product.productId,
      quantity: 1,
      unitPrice: product.price,
      totalPrice: product.price * 1,
    };

    dispatch(postCartItem(cartPayload));
  };
  console.log("Products:", products);

  const handleGoToCart = () => {
    navigate('/newgen-ecom/cart');
  };

  const displayedProducts = products.filter(product => {
    const priceString = String(product.price);
    const priceValue = parseFloat(priceString.replace(/[^\d\.]/g, '')) || 0;
    return (
      (!categoryFilter || product.category === categoryFilter) &&
      product.name.toLowerCase().includes(searchQuery.toLowerCase()) &&
      priceValue >= priceRange[0] && priceValue <= priceRange[1]
    );
  });

  const categories = [...new Set(products.map(p => p.category))];
  return (
    <Box sx={{ padding: 3, marginBottom: 2, maxWidth: '1280px', mx: 'auto' }}>
      <Box sx={{ display: 'flex', justifyContent: 'flex-end', mb: 2 }}>
        <TextField
          label="Search Products"
          variant="outlined"
          size="small"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
        />

        <FormControl size="small">
          <InputLabel>Category</InputLabel>
          <Select
            value={categoryFilter}
            label="Category"
            onChange={(e) => setCategoryFilter(e.target.value)}
            sx={{ minWidth: 120 }}
          >
            <MenuItem value="">All</MenuItem>
            {categories.map(cat => (
              <MenuItem key={cat} value={cat}>{cat}</MenuItem>
            ))}
          </Select>
        </FormControl>

        <Box sx={{ width: 200, ml: 2, mr: 2 }}>
          <Typography variant="body2" gutterBottom>
            Price Range: ₹{priceRange[0]} – ₹{priceRange[1]}
          </Typography>
          <Slider
            sx={{ width: 175 }}
            value={priceRange}
            onChange={(e, newVal) => setPriceRange(newVal)}
            valueLabelDisplay="auto"
            min={0}
            max={5000}
          />
        </Box>

        <Button variant="outlined" size="small" sx={{ width: 'px' }}
          onClick={() => {
            setSearchQuery('');
            setCategoryFilter('');
            setPriceRange([0, 5000]);
          }}>
          Reset Filters
        </Button>
      </Box>

      <Grid item xs={12} sm={6} md={4} lg={3} container alignItems="stretch" spacing={1}>
        {displayedProducts.map((product, index) => {
          const isInCart = cartItemsFromRedux.some(item => item.productId === product.productId);
          return (
            <Grid
              // sx={{ display: { xs: 'none', md: 'flex' } }}
              item key={index} xs={3}
            >
              <Card sx={{
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'space-between',
                flexGrow: 1,
                width: 295,
                minWidth: 200,
                height: 500,
                minHeight: 400,
                maxHeight: 600,
              }}>

                <CardMedia
                  component="img"
                  image={product.imageUrl}
                  alt={product.name}
                  sx={{ height: 200, objectFit: 'contain' }}
                />

                <CardContent>
                  <Typography variant="h6">{product.name}</Typography>
                  <Typography variant="subtitle1" color="text.secondary">
                    ₹{product.price}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Category: {product.category}
                  </Typography>
                  {/* <Typography variant="body2" color="text.secondary">
                  Usage: {product.usage}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Ingredients: {product.ingredients}
                </Typography> */}
                  <Typography variant="body2" color="text.secondary" mt={1} maxWidth={"30vw"} sx={{ wordBreak: 'break-word' }}>
                    Description: {product.description}
                  </Typography>
                </CardContent>

                <Box sx={{ p: 2, pt: 0 }}>
                  {isInCart ? (
                    <Button variant="contained" color="secondary" fullWidth onClick={() => { handleGoToCart() }}>
                      Go to Cart
                    </Button>
                  ) : (
                    <Button variant="contained" color="primary" fullWidth onClick={() => handleAddToCart(product)}>
                      Add to Cart
                    </Button>
                  )}
                </Box>

              </Card>
            </Grid>
          );
        }
        )}
      </Grid>
    </Box>

  );
};

export default ProductGrid;
