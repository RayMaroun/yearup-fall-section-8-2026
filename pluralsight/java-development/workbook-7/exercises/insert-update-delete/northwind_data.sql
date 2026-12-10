-- Insert, Update and Delete, Northwind
-- These statements change the data. Run them one at a time, in order.

USE northwind;

-- 1. Add a new supplier.
-- The column list and the VALUES list go in the same order.
-- Supplier ids stop at 29 in Northwind, so the new supplier gets 30.
INSERT INTO Suppliers (SupplierID, CompanyName, ContactName, ContactTitle, Address, City, PostalCode, Country, Phone)
VALUES (30, 'New Supplier', 'John Doe', 'CEO', '123 Main Street', 'New York', '12345', 'USA', '123-456-7890');

-- 2. Add a new product provided by that supplier.
-- SupplierID 30 links the product to the supplier added in step 1.
-- Product ids stop at 77, so the new product gets 78.
INSERT INTO Products (ProductID, ProductName, SupplierID, CategoryID, UnitPrice)
VALUES (78, 'New Product', 30, 1, 10.00);

-- 3. List all products and their suppliers.
-- The new product and its supplier are at the end of the list.
SELECT p.ProductName, s.CompanyName
FROM Products p
LEFT JOIN Suppliers s ON p.SupplierID = s.SupplierID;

-- 4. Raise the price of the new product by 15%.
-- Multiplying by 1.15 adds 15%. The WHERE is what limits the change to one row:
-- without it, every product would get the raise.
UPDATE Products
SET UnitPrice = UnitPrice * 1.15
WHERE ProductID = 78;

-- 5. List the products and prices of all products from that supplier.
-- The price now shows 11.50.
SELECT ProductName, UnitPrice
FROM Products
WHERE SupplierID = 30;

-- 6. Delete the new product.
-- The product goes first: a supplier that still has products cannot be deleted.
DELETE FROM Products
WHERE ProductID = 78;

-- 7. Delete the new supplier.
DELETE FROM Suppliers
WHERE SupplierID = 30;

-- 8. List all products. The new product is gone: 77 rows again.
SELECT *
FROM Products;

-- 9. List all suppliers. The new supplier is gone: 29 rows again.
SELECT *
FROM Suppliers;
