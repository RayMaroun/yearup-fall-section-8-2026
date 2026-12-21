-- =====================================================================
--  Workshop: Answer Key  ("PageTurner" bookstore)
--  A worked solution for every question, with a short note on each.
--  Run schema.sql first, then: USE bookstore;
--  There's often more than one correct way to write a query: if yours
--  returns the right rows, it's right, even if it looks different here.
-- =====================================================================

USE bookstore;

-- ===== TIER 1: single-table querying ================================

-- Q1  ORDER BY ... DESC sorts highest first.
SELECT title, price
FROM books
ORDER BY price DESC;

-- Q2  WHERE with a numeric comparison.
SELECT title, publication_year
FROM books
WHERE publication_year > 2000;

-- Q3  WHERE on a text column.
SELECT *
FROM customers
WHERE country = 'USA';

-- Q4  DISTINCT removes duplicate rows.
SELECT DISTINCT country
FROM customers;

-- Q5  ORDER BY ASC + LIMIT to get the bottom/top N.
SELECT title, price
FROM books
ORDER BY price ASC
LIMIT 5;

-- Q6  LIKE with % wildcards means "contains".
SELECT *
FROM books
WHERE title LIKE '%Foundation%';

-- Q7  Filter on a number.
SELECT *
FROM books
WHERE stock_quantity = 0;
-- (answer: Persuasion)


-- ===== TIER 2: aggregates & grouping ================================

-- Q8  COUNT(*) counts rows.  (answer: 20)
SELECT COUNT(*) AS total_books
FROM books;

-- Q9  AVG + ROUND for a clean money value.
SELECT ROUND(AVG(price), 2) AS average_price
FROM books;

-- Q10 MAX and MIN in one query.
SELECT MAX(price) AS highest_price,
       MIN(price) AS lowest_price
FROM books;

-- Q11 GROUP BY turns a "per X" question into one row per group.
SELECT genre_id, COUNT(*) AS book_count
FROM books
GROUP BY genre_id;

-- Q11 (stretch: genre name instead of id; uses a join, see Tier 3)
SELECT g.name AS genre, COUNT(*) AS book_count
FROM books b
INNER JOIN genres g ON b.genre_id = g.genre_id
GROUP BY g.genre_id;

-- Q12 SUM inside a GROUP BY.
SELECT genre_id, SUM(stock_quantity) AS total_stock
FROM books
GROUP BY genre_id;

-- Q13 HAVING filters GROUPS (WHERE can't see COUNT()).
SELECT genre_id, COUNT(*) AS book_count
FROM books
GROUP BY genre_id
HAVING COUNT(*) > 3;

-- Q14 Grouping by a text column (status).
SELECT status, COUNT(*) AS order_count
FROM orders
GROUP BY status;


-- ===== TIER 3: joins ================================================

-- Q15 INNER JOIN on a foreign key; CONCAT builds the full name.
SELECT b.title,
       CONCAT(a.first_name, ' ', a.last_name) AS author
FROM books b
INNER JOIN authors a ON b.author_id = a.author_id;

-- Q16 Same join pattern, different table.
SELECT b.title, g.name AS genre
FROM books b
INNER JOIN genres g ON b.genre_id = g.genre_id;

-- Q17 Join orders back to the customer who placed them.
SELECT o.order_id,
       o.order_date,
       CONCAT(c.first_name, ' ', c.last_name) AS customer
FROM orders o
INNER JOIN customers c ON o.customer_id = c.customer_id;

-- Q18 order_items is the bridge between orders and books.
SELECT b.title, oi.quantity, oi.unit_price
FROM order_items oi
INNER JOIN books b ON oi.book_id = b.book_id;

-- Q19 LEFT JOIN keeps authors with zero books;
--     COUNT(b.book_id), not COUNT(*), so an author with no books counts as 0.
SELECT CONCAT(a.first_name, ' ', a.last_name) AS author,
       COUNT(b.book_id) AS book_count
FROM authors a
LEFT JOIN books b ON a.author_id = b.author_id
GROUP BY a.author_id;
-- (Emily Bronte shows 0)

-- Q20 LEFT JOIN again, customers -> orders.
SELECT CONCAT(c.first_name, ' ', c.last_name) AS customer,
       COUNT(o.order_id) AS order_count
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
GROUP BY c.customer_id;
-- (Karen Thomas and Leo Martin show 0)

-- Q21 INNER JOIN drops books with no reviews automatically.
SELECT b.title, ROUND(AVG(r.rating), 1) AS avg_rating
FROM books b
INNER JOIN reviews r ON b.book_id = r.book_id
GROUP BY b.book_id;


-- ===== TIER 4: subqueries ===========================================

-- Q22 A subquery computes the average once; we compare each row to it.
SELECT title, price
FROM books
WHERE price > (SELECT AVG(price) FROM books);

-- Q23 NOT IN against a subquery = "in this list but not that one".
SELECT title
FROM books
WHERE book_id NOT IN (SELECT book_id FROM order_items);
-- (Animal Farm, Emma, The Stand, Persuasion, Second Foundation, Killing Commendatore)
-- Another valid way, NOT EXISTS:
-- SELECT title FROM books b
-- WHERE NOT EXISTS (SELECT 1 FROM order_items oi WHERE oi.book_id = b.book_id);

-- Q24 Same NOT IN idea, customers vs orders.
SELECT first_name, last_name
FROM customers
WHERE customer_id NOT IN (SELECT customer_id FROM orders);
-- (Karen Thomas, Leo Martin)

-- Q25 COUNT per group + ORDER BY + LIMIT 1 for "the most".
SELECT b.title, COUNT(*) AS review_count
FROM reviews r
INNER JOIN books b ON r.book_id = b.book_id
GROUP BY b.book_id
ORDER BY review_count DESC
LIMIT 1;
-- (Sapiens, 4 reviews)


-- ===== TIER 5: stretch challenges ===================================

-- Q26 SUM(quantity) per book; join only to show the title.
SELECT b.title, SUM(oi.quantity) AS total_copies
FROM order_items oi
INNER JOIN books b ON oi.book_id = b.book_id
GROUP BY b.book_id
ORDER BY total_copies DESC
LIMIT 1;
-- (Sapiens, 6 copies)

-- Q27 A 3-table join + a calculated column (quantity * unit_price).
SELECT g.name AS genre,
       SUM(oi.quantity * oi.unit_price) AS revenue
FROM order_items oi
INNER JOIN books b  ON oi.book_id = b.book_id
INNER JOIN genres g ON b.genre_id = g.genre_id
GROUP BY g.genre_id
ORDER BY revenue DESC;

-- Q28 customers -> orders -> order_items, then SUM per customer.
--     This INNER JOIN version leaves out customers who never ordered.
SELECT CONCAT(c.first_name, ' ', c.last_name) AS customer,
       SUM(oi.quantity * oi.unit_price) AS total_spent
FROM customers c
INNER JOIN orders o       ON c.customer_id = o.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id
ORDER BY total_spent DESC;
-- To include never-ordered customers as 0, use LEFT JOINs
-- and COALESCE(SUM(oi.quantity * oi.unit_price), 0).

-- Q29 authors -> books -> reviews; AVG across all of an author's reviews.
SELECT CONCAT(a.first_name, ' ', a.last_name) AS author,
       ROUND(AVG(r.rating), 2) AS avg_rating
FROM authors a
INNER JOIN books b   ON a.author_id = b.author_id
INNER JOIN reviews r ON b.book_id = r.book_id
GROUP BY a.author_id
ORDER BY avg_rating DESC
LIMIT 1;
-- (Joanne Rowling, ~4.67)

-- Q30 A correlated subquery: the inner query re-runs for each row, using
--     that row's genre: "the highest price WITHIN this book's genre".
SELECT g.name AS genre, b.title, b.price
FROM books b
INNER JOIN genres g ON b.genre_id = g.genre_id
WHERE b.price = (
        SELECT MAX(b2.price)
        FROM books b2
        WHERE b2.genre_id = b.genre_id
      )
ORDER BY g.name;
-- (one row per genre: the seed data has no price ties within a genre)
