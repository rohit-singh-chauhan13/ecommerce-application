import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import axios from "axios";

export const fetchProducts = createAsyncThunk('products/fetchProducts',async ()=> {
    console.log("Thunk: Fetching products...");
    const response = await axios.get('http://127.0.0.1:8080/products');
    console.log("Thunk: Response data", response.data);
    return response.data;
})

const productSlice= createSlice({
    name:'products',
    initialState: {
        items:[],
        status: 'idle',
    },
    extraReducers: (builder)=>{
        builder
        .addCase(fetchProducts.pending, (state)=>{
            console.log("Slice: Fetching products - pending");
            state.status = 'loading'
        })
        .addCase(fetchProducts.fulfilled, (state, action)=>{
            console.log("Slice: Fetching products - fulfilled", action.payload);
            state.status = 'succeeded';
            state.items = action.payload;
        })
        .addCase(fetchProducts.rejected, (state)=>{
            console.log("Slice: Fetching products - rejected");
            state.status = 'failed'
        });
    }
})

console.log("Product loading testing.....");

export default productSlice.reducer;