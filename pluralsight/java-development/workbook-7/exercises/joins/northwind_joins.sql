-- Joins, Northwind
-- A join puts rows from two tables side by side when a column in one matches
-- a column in the other. p, c, s, o and od are short names (aliases) for the tables.

USE northwind;

-- 1. Product id, product name, unit price and category name of all products,
-- ordered by category name and, inside a category, by product name.
-- Each product row carries a CategoryID; the join finds the category with the same id.
SELECT p.ProductID, p.ProductName, p.UnitPrice, c.CategoryName
FROM Products p
INNER JOIN Categories c ON p.CategoryID = c.CategoryID
ORDER BY c.CategoryName, p.ProductName;

-- 2. Product id, product name, unit price and supplier name of all products
-- that cost more than $75, ordered by product name.
-- The supplier's name is in the CompanyName column of Suppliers.
SELECT p.ProductID, p.ProductName, p.UnitPrice, s.CompanyName
FROM Products p
INNER JOIN Suppliers s ON p.SupplierID = s.SupplierID
WHERE p.UnitPrice > 75
ORDER BY p.ProductName;

-- 3. Product id, product name, unit price, category name and supplier name of
-- every product, ordered by product name.
-- Three tables: one more JOIN line for each extra table.
SELECT p.ProductID, p.ProductName, p.UnitPrice, c.CategoryName, s.CompanyName
FROM Products p
INNER JOIN Categories c ON p.CategoryID = c.CategoryID
INNER JOIN Suppliers s ON p.SupplierID = s.SupplierID
ORDER BY p.ProductName;

-- 4. Product name(s) and category of the most expensive products.
-- The nested query finds the highest price; the join adds the category name.
SELECT p.ProductName, c.CategoryName
FROM Products p
INNER JOIN Categories c ON p.CategoryID = c.CategoryID
WHERE p.UnitPrice = (
  SELECT MAX(UnitPrice)
  FROM Products
);

-- 5. Order id, ship name, ship address and shipping company name of every order
-- that shipped to Germany.
-- Orders.ShipVia holds the shipper's id, so that is the column to match on.
SELECT o.OrderID, o.ShipName, o.ShipAddress, s.CompanyName AS ShippingCompany
FROM Orders o
INNER JOIN Shippers s ON o.ShipVia = s.ShipperID
WHERE o.ShipCountry = 'Germany';

-- 6. Order id, order date, ship name and ship address of all orders that ordered "Sasquatch Ale".
-- An order and a product are linked through `Order Details`:
-- Orders -> `Order Details` (by OrderID) -> Products (by ProductID).
SELECT o.OrderID, o.OrderDate, o.ShipName, o.ShipAddress
FROM Orders o
INNER JOIN `Order Details` od ON o.OrderID = od.OrderID
INNER JOIN Products p ON od.ProductID = p.ProductID
WHERE p.ProductName = 'Sasquatch Ale';
