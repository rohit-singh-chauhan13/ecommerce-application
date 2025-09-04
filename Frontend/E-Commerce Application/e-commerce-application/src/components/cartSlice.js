import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import axios from 'axios';

export const postCartItem = createAsyncThunk(
  'cart/postCartItem',
  async (cartItem, thunkAPI) => {
    try {
      const response = await axios.post("http://127.0.0.1:8080/cart", cartItem, {
        headers: {
          "Content-Type": "application/json",
        },
      });
      return response.data;
    }
    catch (error) {
      console.error("Error posting cart item:", error);
      return thunkAPI.rejectWithValue(error.response.data);
    }
  }
);

const initialState = {
  items: [],
  tempItems: [],
  totalQuantity: 0,
  totalAmount: 0,
};

export const checkoutOrder = createAsyncThunk(
  'cart/checkoutOrder',
  async (orderPayload, thunkAPI) => {
    try {
      const response = await axios.post(
        'http://127.0.0.1:8080/orders/checkout',
        orderPayload,
        {
          headers: {
            'Content-Type': 'application/json',
            userId: 9
          }
        }
      );
      return response.data;
    } catch (error) {
      console.error("Checkout error:", error);
      return thunkAPI.rejectWithValue(error.response?.data || error.message);
    }
  }
);

const cartSlice = createSlice({
  name: 'cart',
  initialState,
  reducers: {
    addItemToCart(state, action) {
      const existingItem = state.items.find(item =>
        item.productId === action.payload.productId)
      if (existingItem) {
        existingItem.quantity += 1
      }
      else {
        state.items.push({ ...action.payload, quantity: 1 })
      }
      state.tempItems = [...state.items];
      state.totalAmount = state.items.reduce((sum, item) => sum + item.price * item.quantity, 0)
    },
    removeItem(state, action) {
      const productId = action.payload.productId;
      const item = state.items.find(i => i.productId === productId);
      if (!item) return;

      state.totalQuantity -= item.quantity;
      state.items = state.items.filter(i => i.productId !== productId);
      state.totalAmount = state.items.reduce((sum, item) => sum + item.price * item.quantity, 0);
    },
    decrementItemQuantity(state, action) {
      const item = state.items.find(i => i.productId === action.payload.productId);
      if (item && item.quantity > 1) {
        item.quantity -= 1;
      } else {
        state.items = state.items.filter(i => i.productId !== action.payload.productId);
      }
      state.totalAmount = state.items.reduce((sum, item) => sum + item.price * item.quantity, 0);
    },

    clearCart(state) {
      state.items = [];
      state.totalAmount = 0;
    }
  },
});

export const { addItemToCart, removeItem, decrementItemQuantity, clearCart } = cartSlice.actions;

export default cartSlice.reducer;

