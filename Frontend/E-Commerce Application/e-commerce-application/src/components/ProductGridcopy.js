import React, { useState } from 'react';
import {
  Box,
  Grid,
  Card,
  CardMedia,
  CardContent,
  Typography,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Slider,
  Button,
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useCart } from './CartContext';
import { useEffect } from 'react';
import axios from 'axios';

export const postCartItem = async (cartItem) => {
  try {
    const response = await axios.post("http://127.0.0.1:8080/cart", cartItem, {
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(cartItem),
    });

    return response.data;
  }
  //   if (!response.ok) {
  //     throw new Error("Failed to update cart");
  //   }

  //   const data = await response.json();
  //   console.log("Cart updated:", data);
  //   return data;
  // } 
  catch (error) {
    console.error("Error posting cart item:", error);
    throw error;
  }
};

const ProductGrid = ({cartItems, userInfo}) => {

  // const [product, setProducts] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const navigate = useNavigate();
  const {setCartItems} = useCart();
  const [categoryFilter, setCategoryFilter] = useState('');
  const [priceRange, setPriceRange] = useState([0, 5000]);
  const [addedProducts, setAddedProducts] = useState({});
  const [localQuantities, setLocalQuantities] = useState({});
  const [products, setProducts] = useState([]);

   useEffect(() => {
    const fetchProducts = async () => {
      try {
        const response = await fetch('http://127.0.0.1:8080/products');
        if (!response.ok) {
          throw new Error('Network response was not ok');
        }
        const data = await response.json();
        setProducts(data);
      } catch (error) {
        console.error('Failed to fetch products:', error);
      }
    };
  
    fetchProducts();
  }, []);
  
  
const handleAddToCart = async (product) => {
  let updatedItem;
  setCartItems(prevItems => {
    const existingItem = prevItems.find(item => item.productId === product.productId);
    if (existingItem) {
      updatedItem = { ...existingItem, quantity: existingItem.quantity + 1 };
      return prevItems.map(item =>
        item.productId === product.productId
          ? updatedItem
          //  { ...item, quantity: item.quantity + 1 }
          : item
      );
    } else {
      updatedItem = {
        id: 1, 
        userId: userInfo?.id || 1,
        productId: product.productId,
        quantity: 1,
        unitPrice: product.price,
        totalPrice: product.price * 1
      };
      return [...prevItems, { ...product, quantity: 1 }];
    }
  });
  
  const handleRemoveFromCart = async (product) => {
    setCartItems(prevItems => {
      const existingItem = prevItems.find(item => item.productId === product.productId);
      if (existingItem && existingItem.quantity > 1) {
        const updatedItem = { ...existingItem, quantity: existingItem.quantity - 1 };
        postCartItem(updatedItem); // update backend
        return prevItems.map(item =>
          item.productId === product.productId ? updatedItem : item
        );
      } else {
        // quantity = 0 → remove
        return prevItems.filter(item => item.productId !== product.productId);
      }
    });
  };


  await postCartItem(updatedItem);

  setAddedProducts((prev) => ({
          ...prev,
          [product.name]: true,
        }));  
  }
  

  const handleGoToCart = () => {
    navigate('/newgen-ecom/cart');
  };

  // const products = [
  //   {
  //     name: 'Organic Face Cream',
  //     category: 'Skincare',
  //     price: '₹499',
  //     usage: 'Apply twice daily',
  //     ingredients: 'Aloe Vera, Vitamin E',
  //     description: 'A nourishing cream suitable for all skin types.',
  //     image: 'https://m.media-amazon.com/images/I/71ExtzuuMFL._AC_SL1500_.jpg'
  //   },
  //   {
  //     name: 'Herbal Shampoo',
  //     category: 'Skincare',
  //     price: '₹299',
  //     usage: 'Use thrice a week',
  //     ingredients: 'Neem, Amla',
  //     description: 'Strengthens hair and reduces dandruff.',
  //     image: 'https://web.newlife.my/store/Img/Product/AC178.png'
  //   },

  //   {
  //     name: 'Wireless Earbuds',
  //     category: 'Electronics',
  //     price: '₹1999',
  //     usage: 'Bluetooth 5.0, 20hr battery',
  //     ingredients: 'Plastic, Lithium Battery',
  //     description: 'High-quality sound with noise cancellation.',
  //     image: 'https://i5.walmartimages.com/asr/bf2ba57b-8e7e-4e7e-af40-97f203c5a117.cee9e402cfb61c464bbfe5a91a4d9163.jpeg'
  //   },
  //   {
  //     name: 'Smart Watch',
  //     category: 'Electronics',
  //     price: '₹2499',
  //     usage: 'Fitness tracking, notifications',
  //     ingredients: 'Silicone, Metal',
  //     description: 'Track your health and stay connected.',
  //     image: 'https://m.media-amazon.com/images/I/71s4mjiit3L._AC_SL1500_.jpg'
  //   },

  //   {
  //     name: 'Football',
  //     category: 'Sports',
  //     price: '₹799',
  //     usage: 'Outdoor play',
  //     ingredients: 'Synthetic Leather',
  //     description: 'Stylish, Durable and suitable for all weather.',
  //     image: 'https://tse1.mm.bing.net/th/id/OIP.luRif7f8ZvAfJgRAgA9RrQHaHa?rs=1&pid=ImgDetMain&o=7&rm=3'
  //   },
  //   {
  //     name: 'Yoga Mat',
  //     category: 'Sports',
  //     price: '₹599',
  //     usage: 'Indoor workouts',
  //     ingredients: 'PVC',
  //     description: 'Non-slip surface for safe practice.',
  //     image: 'https://ik.imagekit.io/2xkwa8s1i/img/npl_modified_images/YOGA%20MAT/WYMTMANT6OG/WYMTMANT6OG_IN-6.jpg?tr=w-3840'
  //   },

  //   {
  //     name: 'Cotton T-Shirt',
  //     category: 'Clothing',
  //     price: '₹399',
  //     usage: 'Casual wear',
  //     ingredients: '100% Cotton',
  //     description: 'Soft and breathable fabric. Very good shirt',
  //     image: 'https://cdnp.sanmar.com/medias/sys_master/images/images/h3e/hf2/8806091489310/4085-Red-5-2000LRedFlatFront-1200W.jpg'
  //   },
  //   {
  //     name: 'Denim Jeans',
  //     category: 'Clothing',
  //     price: '₹999',
  //     usage: 'Casual wear',
  //     ingredients: 'Denim',
  //     description: 'Comfortable fit with stylish look.',
  //     image: 'https://tse2.mm.bing.net/th/id/OIP.GvX3lSqd21g0Zq1axjWjVwHaMJ?rs=1&pid=ImgDetMain&o=7&rm=3'
  //   }
  // ];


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

   console.log(products.image);
  return (
    <Box sx={{ padding: 3 , marginBottom: 2, maxWidth: '1280px', mx: 'auto' }}>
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

        <Box sx={{ width: 200, ml:2, mr:2}}>
          <Typography variant="body2" gutterBottom>
            Price Range: ₹{priceRange[0]} – ₹{priceRange[1]}
          </Typography>
          <Slider
            sx={{width:175}}
            value={priceRange}
            onChange={(e, newVal) => setPriceRange(newVal)}
            valueLabelDisplay="auto"
            min={0}
            max={5000}
          />
        </Box>

         <Button variant="outlined" size="small" sx={{width:'px'}}
          onClick={() => {
          setSearchQuery('');
          setCategoryFilter('');
          setPriceRange([0, 5000]);
        }}>
          Reset Filters
        </Button>
      </Box>

      <Grid container alignItems="stretch" spacing={1}>
        {displayedProducts.map((product, index) => (
          <Grid sx={{ display: { xs: 'none', md: 'flex' } }}
                item key={index} xs={3}
          >
            <Card sx={{
              display:'flex', 
              flexDirection:'column', 
              justifyContent:'space-between',
              flexGrow:1,
              width:295,
              minWidth: 200,
              // maxWidth: 400,
              height: 500,
              minHeight:400,
              maxHeight:600,
              }}>
               
              <CardMedia
                component="img"
                image={product.imageUrl}
                alt={product.name}
                sx={{  height: 200, objectFit:'contain' }}
              />
              
              <CardContent>
                <Typography variant="h6">{product.name}</Typography>
                <Typography variant="subtitle1" color="text.secondary">
                   ₹{product.price}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Category: {product.category}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Usage: {product.usage}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Ingredients: {product.ingredients}
                </Typography>
                <Typography variant="body2" color="text.secondary" mt={1} maxWidth={"30vw"}>
                  {product.description}
                </Typography>
                </CardContent>

                <Box sx={{ p: 2, pt: 0 }}>
                {addedProducts[product.name] ? (
                  <>
                  <Button variant="contained" color="secondary" fullWidth onClick={()=>{handleGoToCart()}}>
                    Go to Cart
                  </Button>
                   {/* <ButtonGroup variant="contained" sx={{ ml: 2 }}>
                      <Button onClick={() => handleDecrement(product)}>-</Button>
                      <Button disabled>{localQuantities[product.name]}</Button>
                      <Button onClick={() => handleIncrement(product)}>+</Button>
                    </ButtonGroup> */}  
                  </>
                ) : (
                  <Button variant="contained" color="primary" fullWidth onClick={()=>{handleAddToCart(product)}}>
                    Add to Cart
                  </Button>
                )}
                 </Box>

            </Card>
          </Grid>
        ))}
      </Grid>
    </Box>
    
  );
};

export default ProductGrid;
