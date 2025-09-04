import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  notifications: [],
  unreadCount: 0,
  hasShownInitialNotification: false
};

const notificationSlice = createSlice({
  name: 'notifications',
  initialState,
  reducers: {
    addNotification: (state, action) => {
      state.notifications.push(action.payload);
      state.unreadCount+=1;
    },
    clearNotifications: (state) => {
      state.notifications = [];
    },
    markNotificationsRead: (state) => {
        state.unreadCount = 0;
    },
    
    setInitialNotificationShown: (state) => {
      state.hasShownInitialNotification = true;
    }

  },
});

export const { addNotification, clearNotifications, markNotificationsRead, setInitialNotificationShown } = notificationSlice.actions;
export default notificationSlice.reducer;