// import React, { createContext, useContext, useState } from 'react';

// const AuthContext = createContext({ userInfo: null, setUserInfo: () => {} });

// export const useAuth = () => useContext(AuthContext);

// export const AuthProvider = ({ children }) => {
//   const [userInfo, setUserInfo] = useState(
//     () => JSON.parse(localStorage.getItem('userInfo')) || null
//   );

//   return (
//     <AuthContext.Provider value={{ userInfo, setUserInfo }}>
//       {children}    
//     </AuthContext.Provider>
//   );
// };




import React, { createContext, useContext, useState } from 'react';

export const AuthContext = createContext({
  userInfo: { id: 1, name: 'Guest', email: '' },
  setUserInfo: () => {}
});

export const useAuth = () => useContext(AuthContext);

// export const useAuth = () => {
//   const ctx = useContext(AuthContext);
//   if (ctx === undefined) {
//     throw new Error("useAuth must be used within an AuthProvider");
//   }
//   return ctx;
// };

export const AuthProvider = ({ children }) => {
  const [userInfo, setUserInfo] = useState(() => {
    const stored = localStorage.getItem('userInfo');
    return stored ? JSON.parse(stored) : { id: 1, name: 'Guest', email: '' };
  });

  return (
    <AuthContext.Provider value={{ userInfo, setUserInfo }}>
      {children}
    </AuthContext.Provider>
  );
};
