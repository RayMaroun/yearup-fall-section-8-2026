-- Nested Queries, Northwind
-- A nested query is a query inside another one. The inner query (in parentheses)
-- runs first; its answer is then used by the outer query.

USE northwind;

-- 1. Product name(s) of the most expensive products.
-- Inner query: the highest price. Outer query: the products that have that price.
SELECT ProductName
FROM  Products
WHERE UnitPrice = (
  SELECT MAX(UnitPrice)
  FROM Products
);

-- 2. Order id, shipping name and shipping address of all orders shipped via "Federal Shipping".
-- Inner query: the shipper id of Federal Shipping.
-- Outer query: the orders whose ShipVia column holds that id.
SELECT Orders.OrderID, Orders.ShipName, Orders.ShipAddress
FROM Orders
WHERE Orders.ShipVia = (
  SELECT ShipperID
  FROM Shippers
  WHERE CompanyName = 'Federal Shipping'
);

-- 3. Order ids of the orders that ordered "Sasquatch Ale".
-- Inner query: the product id of Sasquatch Ale.
-- The table name has a space in it, so it is wrapped in back ticks: `Order Details`.
SELECT OrderID
FROM `Order Details`
WHERE ProductID = (
  SELECT ProductID
  FROM Products
  WHERE ProductName = 'Sasquatch Ale'
);

-- 4. Name of the employee that sold order 10266.
-- Inner query: the employee id stored on that order.
SELECT FirstName, LastName
FROM Employees
WHERE EmployeeID = (
  SELECT EmployeeID
  FROM Orders
  WHERE OrderID = 10266
);

-- 5. Name of the customer that bought order 10266.
-- Inner query: the customer id stored on that order.
SELECT CompanyName
FROM Customers
WHERE CustomerID = (
  SELECT CustomerID
  FROM Orders
  WHERE OrderID = 10266
);
