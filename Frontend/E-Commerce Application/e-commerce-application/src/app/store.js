import { configureStore } from "@reduxjs/toolkit"; 
import productReducer from '../components/productSlice';
import cartReducer from '../components/cartSlice';
import notificationReducer from '../components/notificationSlice';

const store = configureStore({
    reducer: {
        products: productReducer,
        cart: cartReducer,
        notifications: notificationReducer
    },
});

export default store;