import React, { useState } from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import './App.css';
import { CartProvider } from './components/CartContext';
import { LoginPage } from './components/Loginpage';
import HomePage from './components/homepage';
import PrimarySearchAppBar from './components/appbar';
import ProductGrid from './components/ProductGrid';
import CartPage from './components/CartPage';
import { AuthProvider } from './components/AuthContext';
// import { Provider } from 'react-redux';
// import { store } from './components/store';

function App() {
  // const { user, loginWithRedirect, isAuthenticated, logout } = useAuth0();
  const [cartItems, setCartItems] = useState([]);
  
  const [userInfo, setUserInfo] = useState(() => {
    const storedUser = localStorage.getItem('userInfo');
    return storedUser ? JSON.parse(storedUser) : null;
  });


  return (
    <AuthProvider>
        <CartProvider>
          <Router>
            <Routes>
            <Route
                path="/newgen-ecom"
                element={
                  <LoginPage
                    setUserInfo={setUserInfo}
                    cartItems={cartItems}
                    setCartItems={setCartItems}
                  />
                }
              />

              <Route path='/appbar' element={<PrimarySearchAppBar/>}/>
              {/* <Route path='/newgen-ecom/login' element={<LoginPage/>}/> */}
              <Route path="/newgen-ecom/home"
                    element={<HomePage userInfo={userInfo} cartItems={cartItems}  setCartItems={setCartItems}/>}
                    />
              <Route
                path="/newgen-ecom/products"
                element={<ProductGrid cartItems={cartItems} setCartItems={setCartItems} userInfo = {userInfo}/>}
              />
              <Route
                path="/newgen-ecom/cart"
                element={<CartPage cartItems={cartItems} />}
              />

            </Routes>
          </Router>
        </CartProvider>
    </AuthProvider>
 
  );
}

export default App;
