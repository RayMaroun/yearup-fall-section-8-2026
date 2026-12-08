# Northwind Traders: looking around the database

Workbook 7a, Section 1-2, Exercise 1. No SQL is needed for these questions: every answer
comes from looking at the tables in MySQL Workbench.

How to look at a table: in the Navigator, open **northwind**, then **Tables**, right-click a
table and choose **Select Rows - Limit 1000**. Click a column header in the result grid to
sort by that column; click it again to reverse the order. The number of rows returned is
shown in the Output window at the bottom.

## 1. What categories of products does Northwind Traders sell?

Table **Categories**, column CategoryName. There are eight:

Beverages, Condiments, Confections, Dairy Products, Grains/Cereals, Meat/Poultry, Produce, Seafood

## 2. What is the name of a product that sounds interesting to you?

Table **Products**, column ProductName. Any product is a correct answer, for example Chai
or Sasquatch Ale.

## 3. What are some of the countries in which we have customers?

Table **Customers**, column Country. Sort by Country to see them grouped. There are 21:

Argentina, Austria, Belgium, Brazil, Canada, Denmark, Finland, France, Germany, Ireland,
Italy, Mexico, Norway, Poland, Portugal, Spain, Sweden, Switzerland, UK, USA, Venezuela

Two customers have no country at all: the cell shows NULL.

## 4. What date was our first order placed? How did you determine that?

**1996-07-04**

Table **Orders**, column OrderDate. Click the OrderDate header to sort from oldest to
newest; the first row is the first order.

## 5. What date was our last order placed?

**1998-05-06**

Same table. Click the OrderDate header a second time to sort from newest to oldest.

## 6. How many customers do we currently have?

**93**

Open table **Customers** and read the Output window: "93 row(s) returned". Each row is
one customer.

## 7. Do we have any suppliers in South America? Europe? Africa?

Table **Suppliers**, column Country. Sort by Country.

- South America: **yes** (Brazil)
- Europe: **yes** (Denmark, Finland, France, Germany, Italy, Netherlands, Norway, Spain, Sweden, UK)
- Africa: **no**

## 8. What is our most expensive product?

**Cte de Blaye**, 263.50

Table **Products**, sort by UnitPrice from highest to lowest. (The name is written without
its accent in this database.)

## 9. What is our least expensive product?

**Geitost**, 2.50

Same table, sort by UnitPrice from lowest to highest.

## 10. Details about the last order of the customer "The Big Cheese"

### a. What tables would you use?

**Customers**, **Orders**, **Order Details** and **Products**.

### b. How would you link the data in the tables?

Each table holds the key of the next one:

- Customers to Orders through **CustomerID**. The Big Cheese is customer `THEBI`, so its
  orders are the rows of Orders with CustomerID `THEBI`.
- Orders to Order Details through **OrderID**.
- Order Details to Products through **ProductID**.

### c. What information might I want to know about their order?

For example the date, what was bought, how many, and the total. Following the keys by hand:

- Orders, CustomerID `THEBI`, newest OrderDate: order **10992**, placed on **1998-04-01**
- Order Details, OrderID 10992: one line, ProductID 72, UnitPrice 34.80, Quantity 2
- Products, ProductID 72: **Mozzarella di Giovanni**
- Total: 2 x 34.80 = **69.60**
