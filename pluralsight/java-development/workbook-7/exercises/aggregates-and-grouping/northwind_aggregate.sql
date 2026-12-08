-- Aggregates and Grouping, Northwind
-- An aggregate function reads many rows and gives back one value.

USE northwind;

-- 1. Number of suppliers.
-- COUNT(*) counts the rows. AS gives the result column a readable name.
SELECT COUNT(*) AS SupplierCount
FROM Suppliers;

-- 2. Sum of all the employees' salaries.
SELECT SUM(Salary) AS TotalSalary
FROM Employees;

-- 3. Price of the cheapest item.
SELECT MIN(UnitPrice) AS CheapestPrice
FROM Products;

-- 4. Average price of the items.
SELECT AVG(UnitPrice) AS AveragePrice
FROM Products;

-- 5. Price of the most expensive item.
SELECT MAX(UnitPrice) AS MostExpensivePrice
FROM Products;

-- 6. Each supplier id and the number of items that supplier provides.
-- GROUP BY makes one group per SupplierID; COUNT(*) then counts inside each group.
SELECT SupplierID, COUNT(*) AS ItemCount
FROM Products
GROUP BY SupplierID;

-- 7. Each category id and the average price of the items in that category.
SELECT CategoryID, AVG(UnitPrice) AS AveragePrice
FROM Products
GROUP BY CategoryID;

-- 8. The same count as question 6, but only suppliers with at least 5 items.
-- WHERE cannot be used here: it filters rows before they are grouped.
-- HAVING filters the groups after they are counted.
SELECT SupplierID, COUNT(*) AS ItemCount
FROM Products
GROUP BY SupplierID
HAVING ItemCount >= 5;

-- 9. Product id, product name, and inventory value (unit price * units on hand),
-- highest value first; products with the same value are sorted by name.
-- The calculated column gets a name with AS, and that name is used in ORDER BY.
SELECT ProductID, ProductName, UnitPrice * UnitsInStock AS InventoryValue
FROM Products
ORDER BY InventoryValue DESC, ProductName ASC;
