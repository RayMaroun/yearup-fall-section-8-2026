-- Basic Queries, Northwind
-- One file, one comment per question. To run a single query in MySQL Workbench,
-- click inside it and press the second lightning bolt (the one with the cursor).

-- Every query below runs against the Northwind database.
USE northwind;

-- 1. Name of the table that holds the items Northwind sells:
-- Products

-- 2. Product id, product name, and unit price of every product.
-- Only the three columns asked for, so no SELECT *.
SELECT ProductID, ProductName, UnitPrice
FROM Products;

-- 3. The same list, sorted in ascending order by price.
-- ASC is the default; it is written here to make the order clear.
SELECT ProductID, ProductName, UnitPrice
FROM Products
ORDER BY UnitPrice ASC;

-- 4. Products with a unit price of $7.50 or less.
-- WHERE keeps only the rows that pass the test. <= includes 7.50 itself.
SELECT *
FROM Products
WHERE UnitPrice <= 7.50;

-- 5. Products with at least 100 units on hand, most expensive first.
-- "At least 100" means 100 counts too, so >=. DESC puts the highest price on top.
SELECT *
FROM Products
WHERE UnitsInStock >= 100
ORDER BY UnitPrice DESC;

-- 6. The same list; when two products have the same price, sort those by name.
-- The second column in ORDER BY is only used to break a tie on the first.
SELECT *
FROM Products
WHERE UnitsInStock >= 100
ORDER BY UnitPrice DESC, ProductName ASC;

-- 7. Products with no units on hand but 1 or more on backorder, by product name.
-- Both tests must be true, so they are joined with AND.
-- The backorder count is the UnitsOnOrder column.
SELECT *
FROM Products
WHERE UnitsInStock = 0 AND UnitsOnOrder > 0
ORDER BY ProductName;

-- 8. Name of the table that holds the types (categories) of the items Northwind sells:
-- Categories

-- 9. Every column and every row of the categories table.
-- Reading the result: the category id of Seafood is 8.
SELECT *
FROM Categories;

-- 10. The Products table stores a CategoryID on each row. That number points to
-- a row in Categories. Seafood is 8 (from question 9), so:
SELECT *
FROM Products
WHERE CategoryID = 8;

-- 11. First and last names of all Northwind employees.
SELECT FirstName, LastName
FROM Employees;

-- 12. Employees with "manager" in their title.
-- % stands for any text, so '%Manager%' means "Manager" anywhere in the title.
-- MySQL does not care about upper or lower case here.
SELECT *
FROM Employees
WHERE Title LIKE '%Manager%';

-- 13. The distinct job titles in employees.
-- DISTINCT shows each title once, however many employees share it.
SELECT DISTINCT Title
FROM Employees;

-- 14. Employees with a salary between $2000 and $2500.
-- BETWEEN includes both ends: 2000 and 2500 are in the result.
SELECT *
FROM Employees
WHERE Salary BETWEEN 2000 AND 2500;

-- 15. All the information about all of Northwind's suppliers.
SELECT *
FROM Suppliers;

-- 16. The Products table stores a SupplierID on each row. That number points to
-- a row in Suppliers. In the list from question 15, "Tokyo Traders" is supplier 4, so:
SELECT *
FROM Products
WHERE SupplierID = 4;
