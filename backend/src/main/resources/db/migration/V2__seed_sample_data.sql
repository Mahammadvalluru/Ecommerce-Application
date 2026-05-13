-- =============================================
-- V2: Seed sample data for demo
-- =============================================

-- Seller user (password: Seller@123)
INSERT INTO users (email, password, first_name, last_name, phone, role, email_verified, provider)
VALUES ('seller@shopverse.com', '$2a$12$LJ3m4ys3MYAbFEByL3C4eOSbMJkLgVQqX.cvqNnOhSFYkMuGqfOYe', 'Ravi', 'Kumar', '+91 98765 43210', 'SELLER', TRUE, 'LOCAL');

-- Customer user (password: Customer@123)
INSERT INTO users (email, password, first_name, last_name, phone, role, email_verified, provider)
VALUES ('customer@shopverse.com', '$2a$12$LJ3m4ys3MYAbFEByL3C4eOSbMJkLgVQqX.cvqNnOhSFYkMuGqfOYe', 'Priya', 'Sharma', '+91 87654 32109', 'CUSTOMER', TRUE, 'LOCAL');

-- Categories
INSERT INTO categories (id, name, slug, description, sort_order) VALUES
(1, 'Electronics', 'electronics', 'Smartphones, laptops, audio gear and more', 1),
(2, 'Fashion', 'fashion', 'Clothing, footwear and accessories for everyone', 2),
(3, 'Home & Living', 'home-living', 'Furniture, decor and kitchen essentials', 3),
(4, 'Sports & Fitness', 'sports-fitness', 'Gym equipment, activewear and outdoor gear', 4),
(5, 'Books', 'books', 'Fiction, non-fiction, textbooks and more', 5),
(6, 'Beauty & Health', 'beauty-health', 'Skincare, grooming and wellness products', 6);

-- Sub-categories
INSERT INTO categories (id, name, slug, description, parent_id, sort_order) VALUES
(7, 'Smartphones', 'smartphones', 'Latest smartphones from top brands', 1, 1),
(8, 'Laptops', 'laptops', 'Laptops for work, gaming and creativity', 1, 2),
(9, 'Audio', 'audio', 'Headphones, speakers and earbuds', 1, 3),
(10, 'Men', 'mens-fashion', 'Men clothing and accessories', 2, 1),
(11, 'Women', 'womens-fashion', 'Women clothing and accessories', 2, 2);

-- Products (seller_id = 2, the seller user)
-- Electronics
INSERT INTO products (id, name, slug, description, short_description, price, discount_percent, stock_quantity, category_id, seller_id, is_active, average_rating, review_count, total_sold) VALUES
(1, 'iPhone 16 Pro Max 256GB', 'iphone-16-pro-max-256gb',
 'The most advanced iPhone ever. Featuring the A18 Pro chip, 48MP camera system with 5x Telephoto, titanium design, and Action button. Capture stunning photos with the new Camera Control button.',
 'A18 Pro chip, 48MP camera, titanium design', 149900.00, 5, 25, 7, 2, TRUE, 4.70, 124, 340),

(2, 'Samsung Galaxy S24 Ultra 512GB', 'samsung-galaxy-s24-ultra-512gb',
 'Meet the Galaxy S24 Ultra with Galaxy AI. Circle to Search, translate calls live, and create with S Pen. Titanium frame, 200MP camera, Snapdragon 8 Gen 3.',
 'Galaxy AI, 200MP camera, S Pen, titanium frame', 134999.00, 8, 18, 7, 2, TRUE, 4.50, 89, 220),

(3, 'MacBook Pro 14" M4 Pro', 'macbook-pro-14-m4-pro',
 'Supercharged by M4 Pro chip with 14-core CPU and 20-core GPU. Stunning Liquid Retina XDR display, 18 hours battery life, Thunderbolt 5 ports.',
 'M4 Pro chip, 18hr battery, Liquid Retina XDR', 199900.00, 0, 12, 8, 2, TRUE, 4.90, 67, 150),

(4, 'Sony WH-1000XM5 Headphones', 'sony-wh-1000xm5',
 'Industry-leading noise cancellation with Auto NC Optimizer. Crystal clear hands-free calling with 8 microphones. 30-hour battery life, quick charge, multipoint connection.',
 'Best-in-class ANC, 30hr battery, 8 mics', 29990.00, 15, 50, 9, 2, TRUE, 4.60, 210, 520),

(5, 'iPad Air M2 11-inch 128GB', 'ipad-air-m2-11-inch',
 'Powered by M2 chip for next-level performance. 11-inch Liquid Retina display, 12MP front camera with Center Stage, Wi-Fi 6E, and all-day battery life.',
 'M2 chip, 11" Liquid Retina, all-day battery', 59900.00, 10, 30, 1, 2, TRUE, 4.40, 55, 180),

-- Fashion
(6, 'Nike Air Max 270 React', 'nike-air-max-270-react',
 'Max Air meets React foam for an unbelievably soft ride. The lifestyle shoe combines two of Nike most popular technologies. Mesh upper for breathability.',
 'React foam, Max Air 270, breathable mesh', 14995.00, 20, 40, 10, 2, TRUE, 4.30, 78, 290),

(7, 'Levi''s 501 Original Fit Jeans', 'levis-501-original-fit-jeans',
 'The original blue jean since 1873. Sits at waist, regular fit through thigh, straight leg. Button fly. 100% cotton non-stretch denim.',
 'Classic straight leg, 100% cotton, button fly', 4999.00, 0, 60, 10, 2, TRUE, 4.20, 156, 480),

(8, 'Zara Oversized Blazer', 'zara-oversized-blazer-women',
 'Oversized blazer with a lapel collar and long sleeves. Front flap pockets. Single-button fastening. Available in Black, Beige, and Navy.',
 'Oversized fit, lapel collar, front flap pockets', 7990.00, 25, 35, 11, 2, TRUE, 4.10, 42, 130),

-- Home & Living
(9, 'IKEA KALLAX Shelf Unit', 'ikea-kallax-shelf-unit',
 'Versatile storage unit that can be placed on the floor or mounted on a wall. Smooth surface, easy to clean. Use it as a room divider or bookshelf.',
 'Versatile wall/floor mount, 4x2 compartments', 8999.00, 0, 20, 3, 2, TRUE, 4.50, 93, 310),

(10, 'Dyson V15 Detect Vacuum', 'dyson-v15-detect-vacuum',
 'Reveals invisible dust with a laser slim fluffy cleaner head. Piezo sensor counts and sizes particles. Up to 60 minutes run time. HEPA filtration.',
 'Laser dust detection, 60min runtime, HEPA', 52900.00, 12, 15, 3, 2, TRUE, 4.80, 34, 95),

-- Sports
(11, 'Peloton Yoga Mat Premium', 'peloton-yoga-mat-premium',
 'Non-slip reversible yoga mat with alignment lines. 5mm thick cushioning for joint protection. Moisture-wicking surface. Includes carry strap.',
 'Non-slip, 5mm thick, alignment lines, carry strap', 3499.00, 0, 80, 4, 2, TRUE, 4.00, 28, 190),

(12, 'Fitbit Charge 6 Fitness Tracker', 'fitbit-charge-6',
 'Advanced health and fitness tracker with built-in GPS, heart rate monitoring, sleep tracking, stress management, and 7-day battery life. Google integration.',
 'Built-in GPS, 7-day battery, Google integration', 14999.00, 10, 45, 4, 2, TRUE, 4.30, 112, 380),

-- Books
(13, 'Atomic Habits by James Clear', 'atomic-habits-james-clear',
 'An Easy & Proven Way to Build Good Habits & Break Bad Ones. Tiny Changes, Remarkable Results. #1 New York Times bestseller with over 15 million copies sold.',
 'Build good habits, break bad ones. NYT #1 bestseller', 499.00, 15, 200, 5, 2, TRUE, 4.80, 340, 1250),

(14, 'The Psychology of Money', 'psychology-of-money-morgan-housel',
 'Timeless lessons on wealth, greed, and happiness by Morgan Housel. 19 short stories exploring the strange ways people think about money.',
 '19 stories on wealth, greed, and happiness', 399.00, 0, 150, 5, 2, TRUE, 4.60, 220, 890),

-- Beauty
(15, 'The Ordinary Niacinamide 10% + Zinc 1%', 'the-ordinary-niacinamide-serum',
 'High-strength vitamin and mineral blemish formula. Reduces the look of blemishes and congestion. Non-comedogenic, vegan, cruelty-free.',
 'Blemish reducing serum, vegan, cruelty-free', 590.00, 0, 100, 6, 2, TRUE, 4.40, 185, 720),

(16, 'Dyson Airwrap Multi-Styler', 'dyson-airwrap-multi-styler',
 'Curl, wave, smooth, and dry with no extreme heat damage. The Coanda effect attracts and wraps hair. Multiple attachments for all hair types.',
 'No heat damage, curl/wave/smooth, all hair types', 45900.00, 0, 10, 6, 2, TRUE, 4.70, 56, 140);

-- Product images (using Unsplash-style placeholder URLs)
INSERT INTO product_images (product_id, url, is_primary, sort_order) VALUES
(1, 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=600&h=600&fit=crop', TRUE, 0),
(2, 'https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=600&h=600&fit=crop', TRUE, 0),
(3, 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600&h=600&fit=crop', TRUE, 0),
(4, 'https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=600&h=600&fit=crop', TRUE, 0),
(5, 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=600&h=600&fit=crop', TRUE, 0),
(6, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&h=600&fit=crop', TRUE, 0),
(7, 'https://images.unsplash.com/photo-1542272454315-4c01d7abdf4a?w=600&h=600&fit=crop', TRUE, 0),
(8, 'https://images.unsplash.com/photo-1591369822096-ffd140ec948f?w=600&h=600&fit=crop', TRUE, 0),
(9, 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600&h=600&fit=crop', TRUE, 0),
(10, 'https://images.unsplash.com/photo-1558618666-fcd25c85f82e?w=600&h=600&fit=crop', TRUE, 0),
(11, 'https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=600&h=600&fit=crop', TRUE, 0),
(12, 'https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=600&h=600&fit=crop', TRUE, 0),
(13, 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600&h=600&fit=crop', TRUE, 0),
(14, 'https://images.unsplash.com/photo-1592496431122-2349e0fbc666?w=600&h=600&fit=crop', TRUE, 0),
(15, 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&h=600&fit=crop', TRUE, 0),
(16, 'https://images.unsplash.com/photo-1522338242992-e1a54571a9f7?w=600&h=600&fit=crop', TRUE, 0);

-- Product variants for some products
INSERT INTO product_variants (product_id, sku, size, color, price_override, stock_quantity) VALUES
-- iPhone colors
(1, 'IPH16PM-NAT-TI', NULL, 'Natural Titanium', NULL, 10),
(1, 'IPH16PM-BLK-TI', NULL, 'Black Titanium', NULL, 8),
(1, 'IPH16PM-WHT-TI', NULL, 'White Titanium', NULL, 7),
-- Samsung colors
(2, 'SGS24U-GRAY', NULL, 'Titanium Gray', NULL, 6),
(2, 'SGS24U-VIOLET', NULL, 'Titanium Violet', NULL, 6),
(2, 'SGS24U-YELLOW', NULL, 'Titanium Yellow', NULL, 6),
-- Nike sizes
(6, 'NIKE-AM270-UK7', 'UK 7', 'Black/White', NULL, 8),
(6, 'NIKE-AM270-UK8', 'UK 8', 'Black/White', NULL, 10),
(6, 'NIKE-AM270-UK9', 'UK 9', 'Black/White', NULL, 10),
(6, 'NIKE-AM270-UK10', 'UK 10', 'Black/White', NULL, 7),
(6, 'NIKE-AM270-UK11', 'UK 11', 'Black/White', NULL, 5),
-- Levi's sizes
(7, 'LEVIS-501-30', '30', 'Indigo', NULL, 15),
(7, 'LEVIS-501-32', '32', 'Indigo', NULL, 20),
(7, 'LEVIS-501-34', '34', 'Indigo', NULL, 15),
(7, 'LEVIS-501-36', '36', 'Indigo', NULL, 10),
-- Blazer sizes
(8, 'ZARA-BLZ-S', 'S', 'Black', NULL, 10),
(8, 'ZARA-BLZ-M', 'M', 'Black', NULL, 12),
(8, 'ZARA-BLZ-L', 'L', 'Black', NULL, 8),
(8, 'ZARA-BLZ-XL', 'XL', 'Black', NULL, 5);

-- Sample coupons
INSERT INTO coupons (code, description, discount_type, discount_value, min_order_amount, max_discount_amount, usage_limit, expiry_date) VALUES
('WELCOME10', 'Get 10% off your first order', 'PERCENTAGE', 10.00, 500.00, 2000.00, 1000, '2026-12-31 23:59:59'),
('FLAT500', 'Flat ₹500 off on orders above ₹2999', 'FIXED', 500.00, 2999.00, NULL, 500, '2026-12-31 23:59:59'),
('SUMMER25', 'Summer sale - 25% off (max ₹5000)', 'PERCENTAGE', 25.00, 1999.00, 5000.00, 200, '2026-08-31 23:59:59');
