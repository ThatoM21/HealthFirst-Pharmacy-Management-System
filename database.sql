-- Health First Pharmacy Inventory Management System (PIMS)

CREATE DATABASE IF NOT EXISTS healthFirst_pims;
USE healthFirst_pims;

-- Table: users
CREATE TABLE users (
                       user_id INT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       role ENUM('Admin', 'Cashier') NOT NULL,
                       full_name VARCHAR(100) NOT NULL
);

-- Table: suppliers
CREATE TABLE suppliers (
                           supplier_id INT AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(100) NOT NULL,
                           contact_person VARCHAR(100),
                           phone VARCHAR(20),
                           email VARCHAR(100),
                           address TEXT
);

-- Table: medicines
CREATE TABLE medicines (
                           medicine_id INT AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(150) NOT NULL,
                           company VARCHAR(100),
                           medicine_type VARCHAR(50),
                           price DECIMAL(10,2) NOT NULL,
                           quantity_in_stock INT NOT NULL DEFAULT 0,
                           reorder_level INT NOT NULL DEFAULT 0,
                           expiry_date DATE,
                           supplier_id INT,
                           FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
                               ON DELETE SET NULL
                               ON UPDATE CASCADE
);

-- Table: sales
CREATE TABLE sales (
                       sales_id INT AUTO_INCREMENT PRIMARY KEY,
                       sales_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       total_amount DECIMAL(10,2) NOT NULL,
                       user_id INT NOT NULL,
-- The foreign key references the users table (user_id) and the 'ON DELETE Function'
-- will prevent deleting a cashier who has already processed a transaction
                       FOREIGN KEY (user_id) REFERENCES users(user_id)
                           ON DELETE RESTRICT
                           ON UPDATE CASCADE
);

-- Table: sales_items
CREATE TABLE sales_items (
                             sales_item_id INT AUTO_INCREMENT PRIMARY KEY,
                             sales_id INT NOT NULL,
                             medicine_id INT NOT NULL,
                             quantity_sold INT NOT NULL,
                             price_at_sale DECIMAL(10, 2) NOT NULL,
                             FOREIGN KEY (sales_id) REFERENCES sales(sales_id)
                                 ON DELETE CASCADE
                                 ON UPDATE CASCADE,
                             FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
                                 ON DELETE RESTRICT
                                 ON UPDATE CASCADE
);

-- Insert Users
INSERT INTO users (username, password, role, full_name) VALUES
                                                            ('admin', 'admin7070', 'Admin', 'Thembisile Makhado'),
                                                            ('cashier', 'cashier9166', 'Cashier', 'Vusi Lumba');

-- Insert Suppliers
INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
                                                                        ('Pharma Dynamics', 'Lindiwe Nyakane', '012 222 9090', 'pharmacysupply@pharmadynamics.co.za', '12 Alwyn St, Pretoria, Gauteng'),
                                                                        ('Adcock Ingram', 'Katlego Dimpe', '011 456 7890', 'supplies@adcockingram.co.za', '23 Brummeria St, Johannesburg, Gauteng'),
                                                                        ('Aspen Pharmacare', 'Marline Coetzee', '015 678 3421', 'supply@aspenPharmacare.co.za', '11 Verwoed St, Pretoria, Gauteng'),
                                                                        ('Sanofi', 'Veronica Van Der Merwe', '071 387 9273', 'sanofiSupplies@sanofi.co.za', '16 Cherry Lane St, Midrand, Gauteng'),
                                                                        ('Reitzer Pharmaceuticals', 'Kutlwano Mallela', '012 289 8374', 'supply@reitzerpharmaceuticals.co.za', '14 Mandela Dr, Johannesburg, Gauteng'),
                                                                        ('Austell', 'Bohlale Ndlovu', '015 739 2917', 'supply@austell.co.za', '31 Rhodes St, Johannesburg, Guateng');

-- Insert Sample Medicines
INSERT INTO medicines (name, company, medicine_type, price, quantity_in_stock, reorder_level, expiry_date, supplier_id) VALUES
-- Original entries
('Paracetamol 500mg', 'Adcock Ingram', 'Tablet', 45.00, 100, 20, '2026-12-31', 2),
('Amoxicillin 250mg', 'Aspen Pharmacare', 'Capsule', 120.50, 50, 10, '2025-08-15', 3),
('Corenza C Effervescent Tablets 10s', 'Adcock Ingram', 'Effervescent Tablet', 102.00, 80, 15, '2027-06-30', 1),
('Corenza C Cold & Flu Syrup 200ml', 'Adcock Ingram', 'Syrup', 170.00, 60, 12, '2027-04-30', 1),
('Broncol Cough Linctus 200ml', 'Cipla Medpro', 'Syrup', 84.99, 75, 15, '2027-03-31', 3),
('Broncol Cough Linctus 100ml', 'Cipla Medpro', 'Syrup', 50.99, 90, 18, '2027-05-31', 3),
('Prospan Cough Syrup 200ml', 'Austell', 'Syrup', 120.00, 70, 14, '2027-08-31', 5),
('Prospan Effervescent Cough Tablets 10s', 'Austell', 'Effervescent Tablet', 95.00, 65, 13, '2027-07-31', 5),
('Coryx Effervescent Tablets 12s', 'Adcock Ingram', 'Effervescent Tablet', 85.99, 55, 11, '2027-02-28', 1),
('Coryx Cough & Cold Syrup 100ml', 'Adcock Ingram', 'Syrup', 59.99, 80, 16, '2027-09-30', 1),
('Brooklax Laxative Tablets 4s', 'Aspen Pharmacare', 'Tablet', 42.99, 120, 24, '2028-01-31', 2),
('Allergex 4mg Tablets 30s', 'Adcock Ingram', 'Tablet', 22.99, 150, 30, '2027-11-30', 1),
('Benylin Original Cough Syrup 200ml', 'Johnson & Johnson', 'Syrup', 95.00, 85, 17, '2027-10-31', 4),
('Citro-Soda Effervescent Granules 120g', 'Adcock Ingram', 'Effervescent Granules', 65.00, 110, 22, '2028-03-31', 1),
('Adco-Dol Tablets 20s', 'Adcock Ingram', 'Tablet', 32.99, 200, 40, '2027-12-31', 1),
('Solphyllex Syrup 100ml', 'Adcock Ingram', 'Syrup', 79.99, 70, 14, '2027-07-31', 1),
('Panado Tablets 24s', 'Adcock Ingram', 'Tablet', 35.00, 180, 36, '2028-02-28', 1),
('Grand-Pa Headache Powders 12s', 'Adcock Ingram', 'Powder', 48.99, 130, 26, '2028-04-30', 1),
('Vicks VapoRub 50g', 'Procter & Gamble', 'Ointment', 78.99, 95, 19, '2028-06-30', 5),
('Bactroban Topical Ointment 15g', 'GlaxoSmithKline', 'Ointment', 157.99, 40, 8, '2027-05-31', 5),
('Stopayne Tablets 20s', 'Rio Ethicals', 'Tablet', 55.00, 60, 12, '2027-09-30', 5);