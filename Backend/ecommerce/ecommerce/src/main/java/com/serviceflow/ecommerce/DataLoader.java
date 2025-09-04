package com.serviceflow.ecommerce;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;

@Component
public class DataLoader implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DataLoader(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void run(String... args) throws Exception {
        // ✅ Only check if products exist before inserting
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM product", Integer.class);

        if (count != null && count == 0) {
            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Organic Face Cream", "Apply twice daily", 499, 50, "Skincare",
                "https://m.media-amazon.com/images/I/71ExtzuuMFL._AC_SL1500_.jpg"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Herbal Shampoo", "Use thrice a week", 299, 80, "Skincare",
                "https://web.newlife.my/store/Img/Product/AC178.png"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Wireless Earbuds", "Bluetooth 5.0, 20hr battery", 1999, 30, "Electronics",
                "https://i5.walmartimages.com/asr/bf2ba57b-8e7e-4e7e-af40-97f203c5a117.cee9e402cfb61c464bbfe5a91a4d9163.jpeg"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Smart Watch", "Fitness tracking, notifications", 2499, 40, "Electronics",
                "https://m.media-amazon.com/images/I/71s4mjiit3L._AC_SL1500_.jpg"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Football", "Outdoor play", 799, 60, "Sports",
                "https://tse1.mm.bing.net/th/id/OIP.luRif7f8ZvAfJgRAgA9RrQHaHa?rs=1&pid=ImgDetMain&o=7&rm=3"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Yoga Mat", "Indoor workouts", 599, 70, "Sports",
                "https://ik.imagekit.io/2xkwa8s1i/img/npl_modified_images/YOGA%20MAT/WYMTMANT6OG/WYMTMANT6OG_IN-6.jpg?tr=w-3840"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Cotton T-Shirt", "Casual wear", 399, 120, "Clothing",
                "https://cdnp.sanmar.com/medias/sys_master/images/images/h3e/hf2/8806091489310/4085-Red-5-2000LRedFlatFront-1200W.jpg"
            );

            jdbcTemplate.update(
                "INSERT INTO product (name, description, price, stock_quantity, category, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                "Denim Jeans", "Casual wear", 999, 90, "Clothing",
                "https://tse2.mm.bing.net/th/id/OIP.GvX3lSqd21g0Zq1axjWjVwHaMJ?rs=1&pid=ImgDetMain&o=7&rm=3"
            );

            System.out.println("✅ Sample products inserted successfully!");
        } else {
            System.out.println("ℹ️ Products already exist, skipping seeding.");
        }
    }
}
