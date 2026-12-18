-- Sample data used by requests.http
INSERT INTO categories (name) VALUES ('Laptops'), ('Accessories');

INSERT INTO suppliers (name, phone, city) VALUES
                                              ('Cairo Computers', '0222223333', 'Cairo'),
                                              ('Nile Tech',       '0225551111', 'Cairo');

INSERT INTO products (name, price, stock, category_id, supplier_id) VALUES
                                                                        ('Lenovo ThinkPad E14', 25000, 20, 1, 1),
                                                                        ('USB-C hub',             900, 40, 2, 2);