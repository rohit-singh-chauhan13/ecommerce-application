import React, { useState, useEffect } from 'react';
import { Box, List, ListItem, ListItemText, Divider } from '@mui/material';

const CategorySidebar = ({ onCategorySelect }) => {
  const [categories, setCategories] = useState([]);

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await fetch('http://localhost:8080/categories');
        if (!response.ok) {
          throw new Error('Network response was not ok');
        }
        const data = await response.json();
        setCategories(data);
      } catch (error) {
        console.error('Failed to fetch categories:', error);
      }
    };

    fetchCategories();
  }, []);

  return (
    <Box sx={{ width: 250, bgcolor: '#f4f4f4', padding: 2 }}>
      <List>
        {categories.map((category) => (
          <React.Fragment key={category}>
            <ListItem button onClick={() => onCategorySelect(category)}>
              <ListItemText primary={category} />
            </ListItem>
            <Divider />
          </React.Fragment>
        ))}
      </List>
    </Box>
  );
};

export default CategorySidebar;
