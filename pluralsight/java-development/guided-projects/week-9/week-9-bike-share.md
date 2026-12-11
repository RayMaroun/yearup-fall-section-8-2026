# Week 9 Guided Project: Cedar Street Bike Share

This is a self-study project. You build one small database, step by step, and then ask it questions. It uses everything from week 9: tables, primary keys and foreign keys, `CREATE DATABASE` and `CREATE TABLE`, `INSERT`, `SELECT` with `ORDER BY` and `WHERE`, `BETWEEN`, `LIKE`, `IS NULL`, `DISTINCT`, the aggregate functions `COUNT`, `SUM`, `AVG`, `MIN` and `MAX`, `GROUP BY` with `AS` and `HAVING`, nested queries with `=`, `IN` and `NOT IN`, the joins `INNER JOIN`, `LEFT JOIN` and `RIGHT JOIN` with table aliases, and finally `UPDATE` and `DELETE`.

Cedar Street Bike Share is a small city bike-share. It has six stations around town, each with a number of docks where bikes are parked. Some bikes are classic bikes, some are electric. People sign up as riders on a monthly plan, a yearly plan or a day pass, take a bike from one station and leave it at another. A trip costs 15 cents a minute on a classic bike and 20 cents a minute on an electric bike. While a trip is still running, nobody knows yet where it ends, how long it takes or what it costs, so those columns stay empty. A bike that is out on a trip, or in the repair shop, is not parked at any station.

Type every statement yourself, run it, and compare what MySQL shows with the expected result in the step. If it does not match, compare your statement with the step word by word before you move on. Most problems are a missing comma, a missing quote around a text value, or a missing semicolon at the end.

The database has four tables:

| Table | Columns | One row is |
|---|---|---|
| `stations` | `station_id`, `name`, `neighborhood`, `docks` | one place where bikes are parked |
| `bikes` | `bike_id`, `model`, `kind`, `station_id` | one bike, and the station where it is parked now |
| `riders` | `rider_id`, `first_name`, `last_name`, `city`, `joined_on`, `plan` | one person who rents bikes |
| `trips` | `trip_id`, `rider_id`, `bike_id`, `start_station_id`, `end_station_id`, `started_on`, `minutes`, `cost` | one ride: who, on which bike, from where to where |

A word on commit messages. Every commit message has the shape `type: what changed`, where the type is one of `feat` (new work), `fix`, `docs`, `refactor` (same result, cleaner), `chore` (setup) or `test`. The steps that upload your file give you the message. Copy it exactly.

## Step 1 - Set up the folder, the file and the repository

### Type this

Create the folder for this project: Desktop > pluralsight > java-development > guided-projects > `bike-share`. Create any folder on the way that does not exist yet. Then create a public repository on github.com with these settings:

```text
Repository name:   bike-share
Visibility:        Public
Add a README file: ticked
```

Open MySQL Workbench and click your local connection (Local instance) to connect. Open a new query tab with File > New Query Tab. Save it right away with File > Save Script As, in the `bike-share` folder, with the name `bike-share.sql`.

### What is happening

- All your SQL for this project goes in one file, `bike-share.sql`. At the end, the file holds the whole database and every question you asked it, from top to bottom.
- Every statement you type gets a comment line above it, like `-- Step 7: add the stations`. A line that starts with `--` is a comment: MySQL skips it.
- In this course, SQL work goes to GitHub through the browser, not with Git commands. The README makes sure the repository is not empty, so the Add file menu is there when you need it.
- One project, one repository. Nothing else goes in `bike-share`.

### Run it

Nothing runs yet. Check that Workbench shows `bike-share.sql` as the name of the query tab, and that the repository page on GitHub shows `README.md`.

Save your file.

## Step 2 - Create the database

### Type this

Type these lines at the very top of the file. Everything you type in the later steps goes below `USE bike_share;`.

```sql
-- Step 2: start from a clean, empty database
DROP DATABASE IF EXISTS bike_share;
-- Step 2: create the database
CREATE DATABASE bike_share;
-- Step 2: work inside it
USE bike_share;
```

### What is happening

- `DROP DATABASE IF EXISTS bike_share;` deletes the whole `bike_share` database, with every table and every row in it, if it is there. It is here so you can run the whole file again from the top and always get the same result. This is the only place in the project where you use `DROP`.
- `CREATE DATABASE bike_share;` makes a new, empty database. A database is a container for tables.
- `USE bike_share;` tells MySQL that every statement after it works inside `bike_share`. Without it, `CREATE TABLE` would not know where to put the table.
- Names in SQL are lowercase with underscores: `bike_share`, not `Bike Share`. A space in a name causes errors.
- Every statement ends with a semicolon. That is how MySQL knows where one statement stops and the next one starts.

### Run it

Run the statements one at a time. Put the cursor anywhere in the first statement and press Ctrl+Enter (Cmd+Enter on a Mac). Then do the same for the second and the third. Each time, the Output panel at the bottom adds a line with a green check and a message.

The first time, `DROP DATABASE IF EXISTS` has nothing to delete, so it shows a warning with a yellow sign. That is fine.

```text
0 row(s) affected, 1 warning(s): 1008 Can't drop database 'bike_share'; database doesn't exist
```

```text
1 row(s) affected
```

```text
0 row(s) affected
```

Click the refresh arrows in the Schemas panel on the left: `bike_share` appears in the list.

Whenever you come back to this file later, after Workbench was closed, run the `USE bike_share;` line first. It does not change any data. It only tells MySQL which database you are working in.

Save your file.

## Step 3 - The stations table

### Type this

Under the `USE` line, type the first table.

```sql
-- Step 3: the stations table
CREATE TABLE stations (
    station_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    neighborhood VARCHAR(30) NOT NULL,
    docks INT NOT NULL
);
```

### What is happening

- Every line inside the parentheses is one column: a name, then a type. The lines are separated by commas, and the last one has no comma.
- `station_id INT AUTO_INCREMENT PRIMARY KEY` is the primary key: the one column that tells two rows apart. `AUTO_INCREMENT` means MySQL fills it in for you: 1 for the first row, 2 for the next, and so on.
- `VARCHAR(50)` holds text of up to 50 characters. `INT` holds whole numbers, like the number of docks.
- `NOT NULL` means the column can never be left empty. A station without a name makes no sense, so the name is required.
- A common mistake is a comma after the last column, right before the closing parenthesis. MySQL answers with a syntax error.

### Run it

Put the cursor anywhere in the statement and press Ctrl+Enter (Cmd+Enter on a Mac). The Output panel shows:

```text
0 row(s) affected
```

Refresh the Schemas panel and open `bike_share` > Tables: `stations` is there.

Save your file.

## Step 4 - The bikes table and its foreign key

### Type this

```sql
-- Step 4: the bikes table
CREATE TABLE bikes (
    bike_id INT AUTO_INCREMENT PRIMARY KEY,
    model VARCHAR(30) NOT NULL,
    kind VARCHAR(10) NOT NULL,
    station_id INT,
    FOREIGN KEY (station_id) REFERENCES stations(station_id)
);
```

### What is happening

- `station_id` in `bikes` is a foreign key: it holds the `station_id` of the station where the bike is parked. The last line tells MySQL so.
- `REFERENCES stations(station_id)` means MySQL checks every value you put there. A bike cannot be parked at station 99 if there is no station 99.
- `station_id` has no `NOT NULL`, on purpose. A bike that is out on a trip or in repair is not parked anywhere, and its `station_id` is empty. Empty in SQL is called `NULL`.
- This is a one-to-many relationship: one station has many bikes, and each bike is at one station at most.
- The order of the tables matters. `stations` must exist before `bikes`, because `bikes` points to it.

### Run it

```text
0 row(s) affected
```

Save your file.

## Step 5 - The riders table

### Type this

```sql
-- Step 5: the riders table
CREATE TABLE riders (
    rider_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(30) NOT NULL,
    last_name VARCHAR(30) NOT NULL,
    city VARCHAR(30) NOT NULL,
    joined_on DATE NOT NULL,
    plan VARCHAR(10) NOT NULL
);
```

### What is happening

- `DATE` holds a day, without a time. You write it as text in the shape `'YYYY-MM-DD'`, for example `'2025-03-14'`.
- The first and last name are two columns, not one. That way you can sort by last name or search by first name.
- `plan` holds `'monthly'`, `'yearly'` or `'day pass'`. `VARCHAR(10)` is long enough for the longest one, `day pass`, which has 8 characters.
- `riders` has no foreign key. A rider exists on their own, whether they ever ride or not.

### Run it

```text
0 row(s) affected
```

Save your file.

## Step 6 - The trips table

### Type this

```sql
-- Step 6: the trips table
CREATE TABLE trips (
    trip_id INT AUTO_INCREMENT PRIMARY KEY,
    rider_id INT NOT NULL,
    bike_id INT NOT NULL,
    start_station_id INT NOT NULL,
    end_station_id INT,
    started_on DATE NOT NULL,
    minutes INT,
    cost DECIMAL(6,2),
    FOREIGN KEY (rider_id) REFERENCES riders(rider_id),
    FOREIGN KEY (bike_id) REFERENCES bikes(bike_id),
    FOREIGN KEY (start_station_id) REFERENCES stations(station_id),
    FOREIGN KEY (end_station_id) REFERENCES stations(station_id)
);
```

### What is happening

- `trips` has four foreign keys. One trip belongs to one rider, uses one bike, starts at one station and ends at one station.
- `trips` is also what links riders and bikes. One rider rides many bikes over time, and one bike carries many riders: a many-to-many relationship. The `trips` table sits in the middle and turns it into two one-to-many relationships.
- `end_station_id`, `minutes` and `cost` have no `NOT NULL`. While a trip is still running, those three are not known yet, so they stay `NULL`.
- `DECIMAL(6,2)` holds money: up to 6 digits, 2 of them after the decimal point, like `1234.56`. It stores the exact amount, with no rounding surprises.
- This table must come last: it points to the three others, so they must exist first.

### Run it

```text
0 row(s) affected
```

Save your file.

## Step 7 - Add the stations

### Type this

```sql
-- Step 7: add the stations
INSERT INTO stations (name, neighborhood, docks)
VALUES ('Cedar Street Plaza', 'Downtown', 12),
       ('Riverside Park', 'Riverside', 10),
       ('Library Square', 'Downtown', 8),
       ('Maple Avenue', 'Northside', 6),
       ('Harbor Pier', 'Riverside', 10),
       ('Old Mill Park', 'Northside', 8);
```

### What is happening

- `INSERT INTO stations (name, neighborhood, docks)` lists the columns you fill in. Each row in `VALUES` gives the values in that same order.
- `station_id` is not in the list. `AUTO_INCREMENT` fills it in: Cedar Street Plaza gets 1, Riverside Park 2, and so on down to Old Mill Park, which gets 6. The next steps use these numbers.
- Text goes between single quotes: `'Downtown'`. Numbers do not: `12`.
- One `INSERT` can add many rows. Separate the rows with commas, and end the whole statement with one semicolon.
- Run this statement only once. Running it a second time adds six more stations, numbered 7 to 12. If that happens, run the whole file again from the top (the lightning bolt button, or Ctrl+Shift+Enter): the `DROP DATABASE` line in Step 2 gives you a clean start.

### Run it

```text
6 row(s) affected Records: 6  Duplicates: 0  Warnings: 0
```

Save your file.

## Step 8 - Add the bikes

### Type this

```sql
-- Step 8: add the bikes
INSERT INTO bikes (model, kind, station_id)
VALUES ('Roadster 3', 'classic', 1),
       ('Roadster 3', 'classic', 1),
       ('Volt E2', 'electric', NULL),
       ('Roadster 3', 'classic', 2),
       ('Volt E2', 'electric', 3),
       ('Cruiser 7', 'classic', NULL),
       ('Volt E2', 'electric', 5),
       ('Cruiser 7', 'classic', NULL),
       ('Volt E5', 'electric', 4),
       ('Volt E5', 'electric', 2);
```

This block is longer than the other steps because it is data. Type the first two rows yourself to get the shape, then you may copy and paste the rest.

### What is happening

- The bikes get the numbers 1 to 10, in the order of the rows.
- The last value of each row is the station where the bike is parked. `NULL` (no quotes) means it is not parked anywhere: bikes 3 and 8 are out on a trip right now, and bike 6 is in the repair shop.
- Old Mill Park (station 6) gets no bike at all. You will find that out with a query later.
- If you type a station number that does not exist, like `9`, the foreign key from Step 4 stops the whole insert with an error. Nothing is added.
- `'NULL'` with quotes would be the text N-U-L-L, not an empty value. Write `NULL` without quotes.

### Run it

```text
10 row(s) affected Records: 10  Duplicates: 0  Warnings: 0
```

Save your file.

## Step 9 - Add the riders

### Type this

```sql
-- Step 9: add the riders
INSERT INTO riders (first_name, last_name, city, joined_on, plan)
VALUES ('Maria', 'Lopez', 'Oakfield', '2025-03-14', 'yearly'),
       ('Kevin', 'Walsh', 'Cedarville', '2025-06-02', 'monthly'),
       ('Priya', 'Nair', 'Oakfield', '2025-09-20', 'monthly'),
       ('Grace', 'Hamilton', 'Cedarville', '2026-01-11', 'day pass'),
       ('Omar', 'Haddad', 'Brookside', '2026-02-03', 'monthly'),
       ('Lucy', 'Chen', 'Oakfield', '2026-03-27', 'yearly'),
       ('Victor', 'Santos', 'Brookside', '2026-04-15', 'day pass'),
       ('Helen', 'Brooks', 'Cedarville', '2026-05-08', 'monthly');
```

This block is data too. Type the first two rows, then you may paste the rest.

### What is happening

- The riders get the numbers 1 to 8: Maria is rider 1, Helen is rider 8.
- Dates go between single quotes, like text, in the shape `'YYYY-MM-DD'`. MySQL turns them into real dates, so it can sort them and compare them.
- If you write a date the other way around, like `'03-14-2025'`, MySQL rejects it with an "Incorrect date value" error.
- The number of values in each row must match the number of columns in the list, here five. One missing value gives the error "Column count doesn't match value count".

### Run it

```text
8 row(s) affected Records: 8  Duplicates: 0  Warnings: 0
```

Save your file.

## Step 10 - Add the trips

### Type this

```sql
-- Step 10: add the trips
INSERT INTO trips (rider_id, bike_id, start_station_id, end_station_id, started_on, minutes, cost)
VALUES (1, 1, 1, 3, '2026-09-01', 12, 1.80),
       (2, 5, 3, 1, '2026-09-01', 25, 5.00),
       (1, 4, 2, 5, '2026-09-02', 18, 2.70),
       (3, 7, 5, 2, '2026-09-03', 30, 6.00),
       (5, 2, 1, 4, '2026-09-03', 22, 3.30),
       (1, 9, 4, 1, '2026-09-04', 15, 3.00),
       (6, 1, 3, 2, '2026-09-05', 9, 1.35),
       (2, 6, 2, 2, '2026-09-05', 40, 6.00),
       (4, 5, 1, 3, '2026-09-06', 14, 2.80),
       (3, 2, 4, 1, '2026-09-07', 11, 1.65),
       (7, 4, 5, 2, '2026-09-08', 35, 5.25),
       (1, 7, 2, 5, '2026-09-08', 20, 4.00),
       (5, 9, 1, 4, '2026-09-09', 27, 5.40),
       (2, 1, 2, 1, '2026-09-10', 16, 2.40),
       (6, 5, 3, 3, '2026-09-10', 8, 1.60),
       (3, 3, 1, NULL, '2026-09-11', NULL, NULL),
       (7, 8, 5, NULL, '2026-09-11', NULL, NULL);
```

This is the last data block. Type the first two rows, then you may paste the rest.

### What is happening

- Each row is one trip: rider, bike, start station, end station, the day, the minutes and the cost. The trips get the numbers 1 to 17.
- Read the first row: rider 1 (Maria) took bike 1 from station 1 (Cedar Street Plaza) to station 3 (Library Square) on September 1, rode 12 minutes and paid 1.80.
- The last two trips are still running: no end station, no minutes, no cost yet. That is why bikes 3 and 8 had `NULL` as their station in Step 8.
- Money is written without quotes and without a dollar sign: `1.80`, not `'$1.80'`.
- Every number in the first four columns must exist in its table. A trip for rider 9 fails, because there is no rider 9.

### Run it

```text
17 row(s) affected Records: 17  Duplicates: 0  Warnings: 0
```

The database is built. Upload your file to GitHub: open the `bike-share` repository page, click Add file > Upload files, drag `bike-share.sql` onto the page, type the commit message "feat: add the bike_share tables and data" and click Commit changes.

## Step 11 - Look at a whole table

### Type this

```sql
-- Step 11: every column of every station
SELECT *
FROM stations;
```

### What is happening

- `SELECT` says which columns you want, and `FROM` says from which table.
- `*` means every column, in the order of the table. It is handy for a first look at a table you do not know yet.
- A `SELECT` changes nothing. You can run it as often as you like.
- The rows show the numbers `AUTO_INCREMENT` gave each station. Keep this list in mind: later steps use station numbers.

### Run it

From now on, every `SELECT` shows its rows in the Result Grid above the Output panel. Your result should be exactly this:

```text
+------------+--------------------+--------------+-------+
| station_id | name               | neighborhood | docks |
+------------+--------------------+--------------+-------+
|          1 | Cedar Street Plaza | Downtown     |    12 |
|          2 | Riverside Park     | Riverside    |    10 |
|          3 | Library Square     | Downtown     |     8 |
|          4 | Maple Avenue       | Northside    |     6 |
|          5 | Harbor Pier        | Riverside    |    10 |
|          6 | Old Mill Park      | Northside    |     8 |
+------------+--------------------+--------------+-------+
```

Save your file.

## Step 12 - Choose columns and sort

### Type this

```sql
-- Step 12: stations from the most docks to the fewest
SELECT name, docks
FROM stations
ORDER BY docks DESC, name ASC;
```

### What is happening

- Instead of `*`, you list the columns you want, separated by commas, in the order you want to see them.
- `ORDER BY docks DESC` sorts from the largest number of docks to the smallest. `ASC` sorts from small to large, or from A to Z, and it is what you get when you write nothing.
- Two stations have 10 docks and two have 8. For those ties, the second sort column decides: `name ASC` puts them in alphabetical order.
- Without `ORDER BY`, MySQL may return rows in any order. Whenever the order matters, write `ORDER BY`.

### Run it

```text
+--------------------+-------+
| name               | docks |
+--------------------+-------+
| Cedar Street Plaza |    12 |
| Harbor Pier        |    10 |
| Riverside Park     |    10 |
| Library Square     |     8 |
| Old Mill Park      |     8 |
| Maple Avenue       |     6 |
+--------------------+-------+
```

Save your file.

## Step 13 - Riders from Oakfield

### Type this

```sql
-- Step 13: riders from Oakfield
SELECT first_name, last_name, plan
FROM riders
WHERE city = 'Oakfield'
ORDER BY last_name;
```

### What is happening

- `WHERE` keeps only the rows where the condition is true. Here: the rows whose `city` is `Oakfield`.
- In SQL, one `=` compares. There is no `==`.
- You can filter on a column that you do not show: `city` is in the `WHERE` but not in the `SELECT`.
- The clauses always come in this order: `SELECT`, `FROM`, `WHERE`, `ORDER BY`. Putting `WHERE` after `ORDER BY` is a syntax error.

### Run it

```text
+------------+-----------+---------+
| first_name | last_name | plan    |
+------------+-----------+---------+
| Lucy       | Chen      | yearly  |
| Maria      | Lopez     | yearly  |
| Priya      | Nair      | monthly |
+------------+-----------+---------+
```

Save your file.

## Step 14 - Combine conditions with AND

### Type this

```sql
-- Step 14: trips that left Riverside Park and ended somewhere else
SELECT trip_id, rider_id, start_station_id, end_station_id
FROM trips
WHERE start_station_id = 2
  AND end_station_id <> 2
ORDER BY trip_id;
```

### What is happening

- `AND` keeps a row only when both conditions are true. `OR` keeps a row when at least one of them is true.
- `<>` means "is not equal to". The other comparison signs are `<`, `>`, `<=` and `>=`.
- Four trips started at Riverside Park (station 2). Trip 8 ended there too, so `end_station_id <> 2` drops it.
- The comparison signs never match a `NULL`. A running trip has no end station, so `end_station_id <> 2` is not true for it either. Step 17 shows how to find those rows.

### Run it

```text
+---------+----------+------------------+----------------+
| trip_id | rider_id | start_station_id | end_station_id |
+---------+----------+------------------+----------------+
|       3 |        1 |                2 |              5 |
|      12 |        1 |                2 |              5 |
|      14 |        2 |                2 |              1 |
+---------+----------+------------------+----------------+
```

Save your file.

## Step 15 - A range of dates with BETWEEN

### Type this

```sql
-- Step 15: trips from September 3 to September 5
SELECT trip_id, rider_id, started_on
FROM trips
WHERE started_on BETWEEN '2026-09-03' AND '2026-09-05'
ORDER BY started_on, trip_id;
```

### What is happening

- `BETWEEN '2026-09-03' AND '2026-09-05'` keeps the days from the 3rd to the 5th. Both ends are included.
- It means the same as `started_on >= '2026-09-03' AND started_on <= '2026-09-05'`, only shorter.
- `BETWEEN` works for numbers and dates. The smaller value comes first: `BETWEEN '2026-09-05' AND '2026-09-03'` returns nothing.
- Two trips started on the 3rd and two on the 5th. The second sort column, `trip_id`, fixes the order inside each day.

### Run it

```text
+---------+----------+------------+
| trip_id | rider_id | started_on |
+---------+----------+------------+
|       4 |        3 | 2026-09-03 |
|       5 |        5 | 2026-09-03 |
|       6 |        1 | 2026-09-04 |
|       7 |        6 | 2026-09-05 |
|       8 |        2 | 2026-09-05 |
+---------+----------+------------+
```

Save your file.

## Step 16 - Search text with LIKE

### Type this

```sql
-- Step 16: riders whose last name has an a as the second letter
SELECT first_name, last_name
FROM riders
WHERE last_name LIKE '_a%'
ORDER BY last_name;
```

### What is happening

- `LIKE` compares text with a pattern instead of an exact value.
- `_` stands for exactly one character, any character. `%` stands for any number of characters, zero included.
- So `'_a%'` means: one character, then an `a`, then anything. Haddad, Hamilton, Nair, Santos and Walsh all match.
- `'a%'` would mean "starts with a", and no last name here does. The `_` in front is what moves the `a` to the second place.
- Without `%` or `_`, `LIKE` works like `=`. `WHERE last_name LIKE 'Nair'` finds only the exact name.

### Run it

```text
+------------+-----------+
| first_name | last_name |
+------------+-----------+
| Omar       | Haddad    |
| Grace      | Hamilton  |
| Priya      | Nair      |
| Victor     | Santos    |
| Kevin      | Walsh     |
+------------+-----------+
```

Save your file.

## Step 17 - Trips that are still running

### Type this

```sql
-- Step 17: trips with no end station yet
SELECT trip_id, rider_id, bike_id, end_station_id, minutes, cost
FROM trips
WHERE end_station_id IS NULL
ORDER BY trip_id;
```

### What is happening

- `NULL` means "no value". To find it, you write `IS NULL`.
- `WHERE end_station_id = NULL` looks right but returns no rows at all. Nothing is ever equal to `NULL`, not even `NULL`.
- The opposite is `IS NOT NULL`: `WHERE end_station_id IS NOT NULL` keeps the 15 trips that are finished.
- The Result Grid shows `NULL` in the empty cells. That is MySQL telling you the cell has no value, not the text "NULL".

### Run it

```text
+---------+----------+---------+----------------+---------+------+
| trip_id | rider_id | bike_id | end_station_id | minutes | cost |
+---------+----------+---------+----------------+---------+------+
|      16 |        3 |       3 |           NULL |    NULL | NULL |
|      17 |        7 |       8 |           NULL |    NULL | NULL |
+---------+----------+---------+----------------+---------+------+
```

Save your file.

## Step 18 - Each city once with DISTINCT

### Type this

```sql
-- Step 18: the cities the riders come from
SELECT DISTINCT city
FROM riders
ORDER BY city;
```

### What is happening

- Eight riders come from only three cities. Without `DISTINCT` you would see eight rows, with the same city several times.
- `DISTINCT` goes right after `SELECT` and removes the repeated rows from the result.
- With more than one column, `SELECT DISTINCT city, plan` removes rows where both the city and the plan repeat. It works on the whole row, not on the first column only.
- `DISTINCT` changes the result only. The `riders` table still has eight rows.

### Run it

```text
+------------+
| city       |
+------------+
| Brookside  |
| Cedarville |
| Oakfield   |
+------------+
```

Save your file.

## Step 19 - Count, add up and average

### Type this

```sql
-- Step 19: the trips in numbers
SELECT COUNT(*), COUNT(cost), SUM(cost), AVG(minutes), MIN(minutes), MAX(minutes)
FROM trips;
```

### What is happening

- An aggregate function turns many rows into one value. The whole table becomes one row of results.
- `COUNT(*)` counts rows: 17 trips. `COUNT(cost)` counts only the rows where `cost` is not `NULL`: 15, because two trips are still running.
- `SUM`, `AVG`, `MIN` and `MAX` also skip `NULL`. The average is the total minutes of the 15 finished trips divided by 15, not by 17.
- `AVG` shows more decimals than the column has. MySQL returns the exact result of the division, with four decimals here.
- The column headings are the expressions themselves, like `COUNT(*)`. Step 20 shows how to give them better names.

### Run it

```text
+----------+-------------+-----------+--------------+--------------+--------------+
| COUNT(*) | COUNT(cost) | SUM(cost) | AVG(minutes) | MIN(minutes) | MAX(minutes) |
+----------+-------------+-----------+--------------+--------------+--------------+
|       17 |          15 |     52.25 |      20.1333 |            8 |           40 |
+----------+-------------+-----------+--------------+--------------+--------------+
```

Save your file.

## Step 20 - Group the trips by start station

### Type this

```sql
-- Step 20: trips and different riders per start station
SELECT start_station_id,
       COUNT(*) AS trips,
       COUNT(DISTINCT rider_id) AS riders
FROM trips
GROUP BY start_station_id
ORDER BY start_station_id;
```

### What is happening

- `GROUP BY start_station_id` puts all trips with the same start station into one group. Each group becomes one row, and the aggregate functions work inside each group.
- `AS trips` gives the column a name for the result. `trips` is easier to read than `COUNT(*)`.
- `COUNT(DISTINCT rider_id)` counts the different riders in the group. Station 2 has four trips but only two riders: Maria and Kevin each started there twice.
- Every column in the `SELECT` must either be in the `GROUP BY` or be inside an aggregate function. Adding `bike_id` here gives an error: a group has several bikes, and MySQL cannot pick one.
- Station 6 is missing from the result: no trip ever started there, so there is no group for it.

### Run it

```text
+------------------+-------+--------+
| start_station_id | trips | riders |
+------------------+-------+--------+
|                1 |     5 |      4 |
|                2 |     4 |      2 |
|                3 |     3 |      2 |
|                4 |     2 |      2 |
|                5 |     3 |      2 |
+------------------+-------+--------+
```

Save your file.

## Step 21 - Keep some groups with HAVING

### Type this

```sql
-- Step 21: riders with at least three trips
SELECT rider_id, COUNT(*) AS trips
FROM trips
GROUP BY rider_id
HAVING COUNT(*) >= 3
ORDER BY trips DESC, rider_id;
```

### What is happening

- `HAVING` filters groups, after they are counted. `WHERE` filters rows, before they are grouped.
- You cannot write `WHERE COUNT(*) >= 3`: when `WHERE` runs, nothing is counted yet. MySQL answers "Invalid use of group function".
- Rider 1 has four trips and riders 2 and 3 have three each. Riders 4 to 7 have fewer and are dropped.
- `ORDER BY` can use the name you gave with `AS`. `rider_id` breaks the tie between the two riders with three trips.

### Run it

```text
+----------+-------+
| rider_id | trips |
+----------+-------+
|        1 |     4 |
|        2 |     3 |
|        3 |     3 |
+----------+-------+
```

Save your file.

## Step 22 - The longest trip, with a nested query

### Type this

```sql
-- Step 22: the longest trip
SELECT trip_id, rider_id, bike_id, minutes
FROM trips
WHERE minutes = (SELECT MAX(minutes) FROM trips);
```

### What is happening

- The query in parentheses is a nested query, also called a subquery. MySQL runs it first. It returns one value: 40.
- The outer query then runs as if you had written `WHERE minutes = 40`. You did not need to know the 40 in advance.
- `=` works here because the subquery returns exactly one value. If it returned several values, MySQL would answer "Subquery returns more than 1 row".
- `WHERE minutes = MAX(minutes)` without a subquery does not work: an aggregate function cannot go straight into `WHERE`.

### Run it

```text
+---------+----------+---------+---------+
| trip_id | rider_id | bike_id | minutes |
+---------+----------+---------+---------+
|       8 |        2 |       6 |      40 |
+---------+----------+---------+---------+
```

Save your file.

## Step 23 - Riders on a trip right now, with IN

### Type this

```sql
-- Step 23: riders who have a trip still running
SELECT first_name, last_name
FROM riders
WHERE rider_id IN (SELECT rider_id
                   FROM trips
                   WHERE end_station_id IS NULL)
ORDER BY last_name;
```

### What is happening

- The subquery returns a list of rider numbers: the riders of the two running trips, 3 and 7.
- `IN` keeps a row when its value is in that list. It is like writing `WHERE rider_id = 3 OR rider_id = 7`.
- Use `IN` whenever the subquery can return more than one value. `=` would fail here, because there are two values.
- The subquery reads `trips`, the outer query reads `riders`. The column `rider_id` connects them.

### Run it

```text
+------------+-----------+
| first_name | last_name |
+------------+-----------+
| Priya      | Nair      |
| Victor     | Santos    |
+------------+-----------+
```

Save your file.

## Step 24 - Riders who never rode, with NOT IN

### Type this

```sql
-- Step 24: riders with no trip at all
SELECT rider_id, first_name, last_name
FROM riders
WHERE rider_id NOT IN (SELECT rider_id FROM trips);
```

### What is happening

- The subquery returns the `rider_id` of every trip. A rider who appears there has ridden at least once.
- `NOT IN` keeps the riders whose number is not in that list: they signed up but never took a bike.
- The list has repeats, rider 1 four times for example. That does not matter for `IN` or `NOT IN`.
- Be careful with `NOT IN` on a column that can be `NULL`. If the list contains a `NULL`, `NOT IN` returns no rows at all. `trips.rider_id` is `NOT NULL`, so it is safe here.

### Run it

```text
+----------+------------+-----------+
| rider_id | first_name | last_name |
+----------+------------+-----------+
|        8 | Helen      | Brooks    |
+----------+------------+-----------+
```

The questions on one table are done. Upload your file again: Add file > Upload files, drag `bike-share.sql`, commit message "feat: add the single-table and nested queries", Commit changes. GitHub replaces the old version of the file.

## Step 25 - Riders' names next to their trips with INNER JOIN

### Type this

```sql
-- Step 25: trips of 5.00 or more, with the rider's name
SELECT t.trip_id, r.first_name, r.last_name, t.minutes, t.cost
FROM trips t
INNER JOIN riders r ON t.rider_id = r.rider_id
WHERE t.cost >= 5.00
ORDER BY t.trip_id;
```

### What is happening

- A join puts the columns of two tables side by side. `ON t.rider_id = r.rider_id` says which rows belong together: a trip and the rider it points to.
- `trips t` gives the table a short alias, `t`. From then on, `t.cost` means the `cost` column of `trips`. Use an alias for every table in a join.
- Write the alias in front of every column. When both tables have a column with the same name, like `rider_id`, MySQL needs to know which one you mean.
- `INNER JOIN` keeps only the rows that have a match on both sides. A rider with no trips does not appear.
- Forgetting the `ON` part, or joining on the wrong columns, gives far too many rows or wrong names. Always join a foreign key to the primary key it points to.

### Run it

```text
+---------+------------+-----------+---------+------+
| trip_id | first_name | last_name | minutes | cost |
+---------+------------+-----------+---------+------+
|       2 | Kevin      | Walsh     |      25 | 5.00 |
|       4 | Priya      | Nair      |      30 | 6.00 |
|       8 | Kevin      | Walsh     |      40 | 6.00 |
|      11 | Victor     | Santos    |      35 | 5.25 |
|      13 | Omar       | Haddad    |      27 | 5.40 |
+---------+------------+-----------+---------+------+
```

Save your file.

## Step 26 - Three tables in one query

### Type this

```sql
-- Step 26: trips that started in Riverside, with rider and station names
SELECT t.trip_id, r.first_name, r.last_name, s.name AS start_station
FROM trips t
INNER JOIN riders r ON t.rider_id = r.rider_id
INNER JOIN stations s ON t.start_station_id = s.station_id
WHERE s.neighborhood = 'Riverside'
ORDER BY t.trip_id;
```

### What is happening

- Each `INNER JOIN` adds one more table, with its own `ON`. Three tables need two joins.
- Both joins start from `trips`, because `trips` holds the foreign keys to the two other tables.
- `s.name AS start_station` renames the column in the result. `name` alone would not say whose name it is.
- The `WHERE` can filter on any joined table. Here it uses `s.neighborhood`, a column that is not even shown.
- Riverside has two stations, Riverside Park and Harbor Pier, so trips from both appear.

### Run it

```text
+---------+------------+-----------+----------------+
| trip_id | first_name | last_name | start_station  |
+---------+------------+-----------+----------------+
|       3 | Maria      | Lopez     | Riverside Park |
|       4 | Priya      | Nair      | Harbor Pier    |
|       8 | Kevin      | Walsh     | Riverside Park |
|      11 | Victor     | Santos    | Harbor Pier    |
|      12 | Maria      | Lopez     | Riverside Park |
|      14 | Kevin      | Walsh     | Riverside Park |
|      17 | Victor     | Santos    | Harbor Pier    |
+---------+------------+-----------+----------------+
```

Save your file.

## Step 27 - Keep the rows with no match: LEFT JOIN and RIGHT JOIN

### Type this

Type both statements, then run them one after the other.

```sql
-- Step 27: every station and the bikes parked there
SELECT s.name, b.bike_id, b.model
FROM stations s
LEFT JOIN bikes b ON s.station_id = b.station_id
ORDER BY s.name, b.bike_id;

-- Step 27: every bike and the station where it is parked
SELECT b.bike_id, b.model, s.name
FROM stations s
RIGHT JOIN bikes b ON s.station_id = b.station_id
ORDER BY b.bike_id;
```

### What is happening

- `LEFT JOIN` keeps every row of the left table, the one before the word `JOIN`, even when it has no match. The columns from the other table are then `NULL`.
- In the first result, Old Mill Park appears with `NULL` for the bike: no bike is parked there. An `INNER JOIN` would have left it out.
- `RIGHT JOIN` keeps every row of the right table, the one after the word `JOIN`. In the second result, all 10 bikes appear, and bikes 3, 6 and 8 show `NULL` for the station.
- A `RIGHT JOIN` is a `LEFT JOIN` with the tables swapped. `FROM bikes b LEFT JOIN stations s` gives the same rows as the second query.

### Run it

```text
+--------------------+---------+------------+
| name               | bike_id | model      |
+--------------------+---------+------------+
| Cedar Street Plaza |       1 | Roadster 3 |
| Cedar Street Plaza |       2 | Roadster 3 |
| Harbor Pier        |       7 | Volt E2    |
| Library Square     |       5 | Volt E2    |
| Maple Avenue       |       9 | Volt E5    |
| Old Mill Park      |    NULL | NULL       |
| Riverside Park     |       4 | Roadster 3 |
| Riverside Park     |      10 | Volt E5    |
+--------------------+---------+------------+
```

```text
+---------+------------+--------------------+
| bike_id | model      | name               |
+---------+------------+--------------------+
|       1 | Roadster 3 | Cedar Street Plaza |
|       2 | Roadster 3 | Cedar Street Plaza |
|       3 | Volt E2    | NULL               |
|       4 | Roadster 3 | Riverside Park     |
|       5 | Volt E2    | Library Square     |
|       6 | Cruiser 7  | NULL               |
|       7 | Volt E2    | Harbor Pier        |
|       8 | Cruiser 7  | NULL               |
|       9 | Volt E5    | Maple Avenue       |
|      10 | Volt E5    | Riverside Park     |
+---------+------------+--------------------+
```

Save your file.

## Step 28 - Every rider with their number of trips

### Type this

```sql
-- Step 28: number of trips per rider, riders with no trip included
SELECT r.rider_id, r.first_name, r.last_name, COUNT(t.trip_id) AS trips
FROM riders r
LEFT JOIN trips t ON r.rider_id = t.rider_id
GROUP BY r.rider_id, r.first_name, r.last_name
ORDER BY r.rider_id;
```

### What is happening

- `LEFT JOIN` keeps Helen, who has no trips. Her row has `NULL` in every column that comes from `trips`.
- `COUNT(t.trip_id)` counts the trip numbers that are not `NULL`, so Helen gets 0.
- `COUNT(*)` would count rows, and Helen has one row, so she would get 1. That is the classic mistake with `LEFT JOIN` and counting.
- The `GROUP BY` lists the three rider columns from the `SELECT`. Every column you show must be grouped or inside an aggregate.
- The `trips` alias `t` and the result column `trips` are two different things: the first names a table, the second names a column of the result.

### Run it

```text
+----------+------------+-----------+-------+
| rider_id | first_name | last_name | trips |
+----------+------------+-----------+-------+
|        1 | Maria      | Lopez     |     4 |
|        2 | Kevin      | Walsh     |     3 |
|        3 | Priya      | Nair      |     3 |
|        4 | Grace      | Hamilton  |     1 |
|        5 | Omar       | Haddad    |     2 |
|        6 | Lucy       | Chen      |     2 |
|        7 | Victor     | Santos    |     2 |
|        8 | Helen      | Brooks    |     0 |
+----------+------------+-----------+-------+
```

Save your file.

## Step 29 - Totals per plan with a join and GROUP BY

### Type this

```sql
-- Step 29: trips and money per plan
SELECT r.plan, COUNT(*) AS trips, SUM(t.cost) AS total_cost
FROM riders r
INNER JOIN trips t ON r.rider_id = t.rider_id
GROUP BY r.plan
ORDER BY total_cost DESC;
```

### What is happening

- The plan is in `riders`, the cost is in `trips`. The join puts them in one row, and then `GROUP BY` groups those rows by plan.
- `COUNT(*)` is right here: with an `INNER JOIN`, every row is a real trip.
- `SUM(t.cost)` skips the two running trips, whose cost is `NULL`. They are still counted in `trips`.
- `ORDER BY total_cost DESC` puts the plan that brought in the most money first. To answer "which plan brought in the most?", read the first row.

### Run it

```text
+----------+-------+------------+
| plan     | trips | total_cost |
+----------+-------+------------+
| monthly  |     8 |      29.75 |
| yearly   |     6 |      14.45 |
| day pass |     3 |       8.05 |
+----------+-------+------------+
```

The joins are done. Upload your file again: Add file > Upload files, drag `bike-share.sql`, commit message "feat: add the join queries", Commit changes.

## Step 30 - A trip ends: UPDATE

### Type this

Trip 16 has ended: Priya left bike 3 at Old Mill Park (station 6) after 18 minutes, and it cost 3.60. Two tables change: the trip, and the place of the bike.

```sql
-- Step 30: trip 16 ends at Old Mill Park
UPDATE trips
SET end_station_id = 6, minutes = 18, cost = 3.60
WHERE trip_id = 16;

-- Step 30: bike 3 is now parked at Old Mill Park
UPDATE bikes
SET station_id = 6
WHERE bike_id = 3;
```

### What is happening

- `UPDATE trips` says which table changes, `SET` gives the new values, separated by commas, and `WHERE` says which rows change.
- `WHERE trip_id = 16` uses the primary key, so exactly one row changes. Always check the `WHERE` before you run an `UPDATE`: without it, every trip in the table would get these values.
- MySQL Workbench protects you from that mistake with safe update mode. An `UPDATE` or `DELETE` whose `WHERE` does not use the primary key, like `WHERE cost IS NULL`, is refused with "Error Code: 1175. You are using safe update mode and you tried to update a table without a WHERE that uses a KEY column." The fix is to use the primary key in the `WHERE`, as here. You may also have seen `SET SQL_SAFE_UPDATES = 0;` before such a statement and `SET SQL_SAFE_UPDATES = 1;` after it, to switch the protection off and back on. You do not need it in this project.
- `SET end_station_id = 6, minutes = 18, cost = 3.60` replaces three `NULL` values at once. The other columns of the row stay as they were.

### Run it

Run the two statements one after the other. The Output panel shows:

```text
1 row(s) affected Rows matched: 1  Changed: 1  Warnings: 0
```

```text
1 row(s) affected Rows matched: 1  Changed: 1  Warnings: 0
```

"Rows matched: 1" means the `WHERE` found one row. "Changed: 1" means its values were different before. If you run the same `UPDATE` again, you get "0 row(s) affected" with "Rows matched: 1  Changed: 0": the row is found, but it already has these values.

Save your file.

## Step 31 - A new trip starts: INSERT

### Type this

Grace takes bike 10 from Riverside Park (station 2). The trip starts, and the bike leaves its dock. Then you check the last three trips.

```sql
-- Step 31: Grace starts a trip on bike 10
INSERT INTO trips (rider_id, bike_id, start_station_id, started_on)
VALUES (4, 10, 2, '2026-09-12');

-- Step 31: bike 10 is no longer parked
UPDATE bikes
SET station_id = NULL
WHERE bike_id = 10;

-- Step 31: check the last three trips
SELECT trip_id, rider_id, bike_id, start_station_id, end_station_id, minutes, cost
FROM trips
WHERE trip_id >= 16
ORDER BY trip_id;
```

### What is happening

- The `INSERT` lists only four columns. `trip_id` comes from `AUTO_INCREMENT`: the new trip gets number 18.
- The columns you leave out and that have no `NOT NULL`, here `end_station_id`, `minutes` and `cost`, get `NULL`. That is exactly how a running trip looks.
- `SET station_id = NULL` empties a column. Here `=` is right: in `SET`, it assigns a value. `IS NULL` is only for comparing in a `WHERE`.
- The `SELECT` shows both changes: trip 16 now has an end station, minutes and a cost, and trip 18 is the new running trip.

### Run it

Run the three statements one after the other. The first two show a message in the Output panel, the third shows a Result Grid.

```text
1 row(s) affected
```

```text
1 row(s) affected Rows matched: 1  Changed: 1  Warnings: 0
```

```text
+---------+----------+---------+------------------+----------------+---------+------+
| trip_id | rider_id | bike_id | start_station_id | end_station_id | minutes | cost |
+---------+----------+---------+------------------+----------------+---------+------+
|      16 |        3 |       3 |                1 |              6 |      18 | 3.60 |
|      17 |        7 |       8 |                5 |           NULL |    NULL | NULL |
|      18 |        4 |      10 |                2 |           NULL |    NULL | NULL |
+---------+----------+---------+------------------+----------------+---------+------+
```

Save your file.

## Step 32 - A delete the foreign key refuses

### Type this

The city asks to close Maple Avenue (station 4). Try to delete it.

```sql
-- Step 32: try to delete the Maple Avenue station
DELETE FROM stations
WHERE station_id = 4;
```

### What is happening

- `DELETE FROM stations WHERE station_id = 4` would remove one row from `stations`.
- But bike 9 is parked at station 4, and its `station_id` points to it. If the station disappeared, bike 9 would point to a station that does not exist.
- The foreign key from Step 4 prevents that: MySQL refuses the delete, and nothing changes. Trips that started or ended at station 4 would block it the same way.
- The error message names the table that still points to the row, `bikes`, and the foreign key involved, `bikes_ibfk_1`, a name MySQL gave it on its own.
- To really close the station, the rows that point to it would have to change first. That is not part of this project.

### Run it

The Output panel shows a red sign and this message:

```text
Error Code: 1451. Cannot delete or update a parent row: a foreign key constraint fails (`bike_share`.`bikes`, CONSTRAINT `bikes_ibfk_1` FOREIGN KEY (`station_id`) REFERENCES `stations` (`station_id`))
```

The statement failed on purpose, but it would stop the file every time you run it from the top. Turn it into comments: put `-- ` in front of its two lines, so it looks like this.

```sql
-- Step 32: try to delete the Maple Avenue station (refused by the foreign key)
-- DELETE FROM stations
-- WHERE station_id = 4;
```

Save your file.

## Step 33 - A rider leaves: DELETE

### Type this

Helen (rider 8) closes her account. She never took a trip, so nothing points to her row.

```sql
-- Step 33: Helen closes her account
DELETE FROM riders
WHERE rider_id = 8;
```

### What is happening

- `DELETE FROM riders` says which table, and `WHERE rider_id = 8` says which row. The primary key makes sure exactly one row goes.
- `DELETE FROM riders;` without a `WHERE` tries to delete every rider. Workbench's safe update mode stops it with Error Code 1175, but do not count on that: always write the `WHERE` first.
- This works where Step 32 failed: no trip has `rider_id` 8, as you found out in Step 24.
- A deleted row is gone. There is no undo button. Run `SELECT` with the same `WHERE` first if you want to see what you are about to delete.

### Run it

```text
1 row(s) affected
```

The project is done. Upload your file one last time: Add file > Upload files, drag `bike-share.sql`, commit message "feat: add the update, insert and delete statements", Commit changes.

## What you built

- A database with four tables, primary keys and foreign keys: Steps 2 to 6.
- Rows added with `INSERT`, many at once: Steps 7 to 10.
- `SELECT`, the columns you choose and `ORDER BY` with a tie-breaker: Steps 11 and 12.
- `WHERE` with `=`, `<>` and `AND`: Steps 13 and 14.
- `BETWEEN` and `LIKE` with `_` and `%`: Steps 15 and 16.
- `IS NULL` for the trips that are still running: Step 17.
- `DISTINCT`: Step 18.
- `COUNT`, `SUM`, `AVG`, `MIN` and `MAX`, and how they skip `NULL`: Step 19.
- `GROUP BY`, `AS` and `COUNT(DISTINCT ...)`: Step 20.
- `HAVING` to keep some groups: Step 21.
- Nested queries with `=`, `IN` and `NOT IN`: Steps 22 to 24.
- `INNER JOIN` with table aliases, on two and three tables: Steps 25 and 26.
- `LEFT JOIN` and `RIGHT JOIN` to keep the rows with no match: Step 27.
- `LEFT JOIN` with `COUNT(t.trip_id)`, so a rider with no trips gets 0: Step 28.
- A join with `GROUP BY`: Step 29.
- `UPDATE`, `INSERT` and `DELETE`, and a foreign key that refuses a delete: Steps 30 to 33.

## Challenges

Optional. Add each answer at the bottom of `bike-share.sql`, with a comment line above it like the steps.

1. Which bikes are not parked at any station right now? Show the bike number, the model and the kind. (`WHERE` with `IS NULL`)
2. Which bike was never used for a trip? Show its number and model. (a nested query with `NOT IN`)
3. Which trips lasted 30 minutes or more, or cost 5.00 or more? Show the trip number, the minutes and the cost, sorted by trip number. (`WHERE` with `OR` and comparison signs)
4. For each kind of bike, classic and electric, how many finished trips were there and how much money did they bring in? (a join of `trips` and `bikes`, `GROUP BY`, `COUNT`, `SUM`)
5. Which station names had at least three trips start there? Show the name and the number of trips. (a join, `GROUP BY` and `HAVING`)
6. Which riders joined in 2026 and have a monthly plan? Show their names, sorted by the day they joined. (`WHERE` with `BETWEEN` or comparison signs on dates, `AND`, `ORDER BY`)

## Final file

This is the complete `bike-share.sql` at the end of Step 33. If your file does not run from the top without an error, compare it with this one.

```sql
-- Step 2: start from a clean, empty database
DROP DATABASE IF EXISTS bike_share;
-- Step 2: create the database
CREATE DATABASE bike_share;
-- Step 2: work inside it
USE bike_share;

-- Step 3: the stations table
CREATE TABLE stations (
    station_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    neighborhood VARCHAR(30) NOT NULL,
    docks INT NOT NULL
);

-- Step 4: the bikes table
CREATE TABLE bikes (
    bike_id INT AUTO_INCREMENT PRIMARY KEY,
    model VARCHAR(30) NOT NULL,
    kind VARCHAR(10) NOT NULL,
    station_id INT,
    FOREIGN KEY (station_id) REFERENCES stations(station_id)
);

-- Step 5: the riders table
CREATE TABLE riders (
    rider_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(30) NOT NULL,
    last_name VARCHAR(30) NOT NULL,
    city VARCHAR(30) NOT NULL,
    joined_on DATE NOT NULL,
    plan VARCHAR(10) NOT NULL
);

-- Step 6: the trips table
CREATE TABLE trips (
    trip_id INT AUTO_INCREMENT PRIMARY KEY,
    rider_id INT NOT NULL,
    bike_id INT NOT NULL,
    start_station_id INT NOT NULL,
    end_station_id INT,
    started_on DATE NOT NULL,
    minutes INT,
    cost DECIMAL(6,2),
    FOREIGN KEY (rider_id) REFERENCES riders(rider_id),
    FOREIGN KEY (bike_id) REFERENCES bikes(bike_id),
    FOREIGN KEY (start_station_id) REFERENCES stations(station_id),
    FOREIGN KEY (end_station_id) REFERENCES stations(station_id)
);

-- Step 7: add the stations
INSERT INTO stations (name, neighborhood, docks)
VALUES ('Cedar Street Plaza', 'Downtown', 12),
       ('Riverside Park', 'Riverside', 10),
       ('Library Square', 'Downtown', 8),
       ('Maple Avenue', 'Northside', 6),
       ('Harbor Pier', 'Riverside', 10),
       ('Old Mill Park', 'Northside', 8);

-- Step 8: add the bikes
INSERT INTO bikes (model, kind, station_id)
VALUES ('Roadster 3', 'classic', 1),
       ('Roadster 3', 'classic', 1),
       ('Volt E2', 'electric', NULL),
       ('Roadster 3', 'classic', 2),
       ('Volt E2', 'electric', 3),
       ('Cruiser 7', 'classic', NULL),
       ('Volt E2', 'electric', 5),
       ('Cruiser 7', 'classic', NULL),
       ('Volt E5', 'electric', 4),
       ('Volt E5', 'electric', 2);

-- Step 9: add the riders
INSERT INTO riders (first_name, last_name, city, joined_on, plan)
VALUES ('Maria', 'Lopez', 'Oakfield', '2025-03-14', 'yearly'),
       ('Kevin', 'Walsh', 'Cedarville', '2025-06-02', 'monthly'),
       ('Priya', 'Nair', 'Oakfield', '2025-09-20', 'monthly'),
       ('Grace', 'Hamilton', 'Cedarville', '2026-01-11', 'day pass'),
       ('Omar', 'Haddad', 'Brookside', '2026-02-03', 'monthly'),
       ('Lucy', 'Chen', 'Oakfield', '2026-03-27', 'yearly'),
       ('Victor', 'Santos', 'Brookside', '2026-04-15', 'day pass'),
       ('Helen', 'Brooks', 'Cedarville', '2026-05-08', 'monthly');

-- Step 10: add the trips
INSERT INTO trips (rider_id, bike_id, start_station_id, end_station_id, started_on, minutes, cost)
VALUES (1, 1, 1, 3, '2026-09-01', 12, 1.80),
       (2, 5, 3, 1, '2026-09-01', 25, 5.00),
       (1, 4, 2, 5, '2026-09-02', 18, 2.70),
       (3, 7, 5, 2, '2026-09-03', 30, 6.00),
       (5, 2, 1, 4, '2026-09-03', 22, 3.30),
       (1, 9, 4, 1, '2026-09-04', 15, 3.00),
       (6, 1, 3, 2, '2026-09-05', 9, 1.35),
       (2, 6, 2, 2, '2026-09-05', 40, 6.00),
       (4, 5, 1, 3, '2026-09-06', 14, 2.80),
       (3, 2, 4, 1, '2026-09-07', 11, 1.65),
       (7, 4, 5, 2, '2026-09-08', 35, 5.25),
       (1, 7, 2, 5, '2026-09-08', 20, 4.00),
       (5, 9, 1, 4, '2026-09-09', 27, 5.40),
       (2, 1, 2, 1, '2026-09-10', 16, 2.40),
       (6, 5, 3, 3, '2026-09-10', 8, 1.60),
       (3, 3, 1, NULL, '2026-09-11', NULL, NULL),
       (7, 8, 5, NULL, '2026-09-11', NULL, NULL);

-- Step 11: every column of every station
SELECT *
FROM stations;

-- Step 12: stations from the most docks to the fewest
SELECT name, docks
FROM stations
ORDER BY docks DESC, name ASC;

-- Step 13: riders from Oakfield
SELECT first_name, last_name, plan
FROM riders
WHERE city = 'Oakfield'
ORDER BY last_name;

-- Step 14: trips that left Riverside Park and ended somewhere else
SELECT trip_id, rider_id, start_station_id, end_station_id
FROM trips
WHERE start_station_id = 2
  AND end_station_id <> 2
ORDER BY trip_id;

-- Step 15: trips from September 3 to September 5
SELECT trip_id, rider_id, started_on
FROM trips
WHERE started_on BETWEEN '2026-09-03' AND '2026-09-05'
ORDER BY started_on, trip_id;

-- Step 16: riders whose last name has an a as the second letter
SELECT first_name, last_name
FROM riders
WHERE last_name LIKE '_a%'
ORDER BY last_name;

-- Step 17: trips with no end station yet
SELECT trip_id, rider_id, bike_id, end_station_id, minutes, cost
FROM trips
WHERE end_station_id IS NULL
ORDER BY trip_id;

-- Step 18: the cities the riders come from
SELECT DISTINCT city
FROM riders
ORDER BY city;

-- Step 19: the trips in numbers
SELECT COUNT(*), COUNT(cost), SUM(cost), AVG(minutes), MIN(minutes), MAX(minutes)
FROM trips;

-- Step 20: trips and different riders per start station
SELECT start_station_id,
       COUNT(*) AS trips,
       COUNT(DISTINCT rider_id) AS riders
FROM trips
GROUP BY start_station_id
ORDER BY start_station_id;

-- Step 21: riders with at least three trips
SELECT rider_id, COUNT(*) AS trips
FROM trips
GROUP BY rider_id
HAVING COUNT(*) >= 3
ORDER BY trips DESC, rider_id;

-- Step 22: the longest trip
SELECT trip_id, rider_id, bike_id, minutes
FROM trips
WHERE minutes = (SELECT MAX(minutes) FROM trips);

-- Step 23: riders who have a trip still running
SELECT first_name, last_name
FROM riders
WHERE rider_id IN (SELECT rider_id
                   FROM trips
                   WHERE end_station_id IS NULL)
ORDER BY last_name;

-- Step 24: riders with no trip at all
SELECT rider_id, first_name, last_name
FROM riders
WHERE rider_id NOT IN (SELECT rider_id FROM trips);

-- Step 25: trips of 5.00 or more, with the rider's name
SELECT t.trip_id, r.first_name, r.last_name, t.minutes, t.cost
FROM trips t
INNER JOIN riders r ON t.rider_id = r.rider_id
WHERE t.cost >= 5.00
ORDER BY t.trip_id;

-- Step 26: trips that started in Riverside, with rider and station names
SELECT t.trip_id, r.first_name, r.last_name, s.name AS start_station
FROM trips t
INNER JOIN riders r ON t.rider_id = r.rider_id
INNER JOIN stations s ON t.start_station_id = s.station_id
WHERE s.neighborhood = 'Riverside'
ORDER BY t.trip_id;

-- Step 27: every station and the bikes parked there
SELECT s.name, b.bike_id, b.model
FROM stations s
LEFT JOIN bikes b ON s.station_id = b.station_id
ORDER BY s.name, b.bike_id;

-- Step 27: every bike and the station where it is parked
SELECT b.bike_id, b.model, s.name
FROM stations s
RIGHT JOIN bikes b ON s.station_id = b.station_id
ORDER BY b.bike_id;

-- Step 28: number of trips per rider, riders with no trip included
SELECT r.rider_id, r.first_name, r.last_name, COUNT(t.trip_id) AS trips
FROM riders r
LEFT JOIN trips t ON r.rider_id = t.rider_id
GROUP BY r.rider_id, r.first_name, r.last_name
ORDER BY r.rider_id;

-- Step 29: trips and money per plan
SELECT r.plan, COUNT(*) AS trips, SUM(t.cost) AS total_cost
FROM riders r
INNER JOIN trips t ON r.rider_id = t.rider_id
GROUP BY r.plan
ORDER BY total_cost DESC;

-- Step 30: trip 16 ends at Old Mill Park
UPDATE trips
SET end_station_id = 6, minutes = 18, cost = 3.60
WHERE trip_id = 16;

-- Step 30: bike 3 is now parked at Old Mill Park
UPDATE bikes
SET station_id = 6
WHERE bike_id = 3;

-- Step 31: Grace starts a trip on bike 10
INSERT INTO trips (rider_id, bike_id, start_station_id, started_on)
VALUES (4, 10, 2, '2026-09-12');

-- Step 31: bike 10 is no longer parked
UPDATE bikes
SET station_id = NULL
WHERE bike_id = 10;

-- Step 31: check the last three trips
SELECT trip_id, rider_id, bike_id, start_station_id, end_station_id, minutes, cost
FROM trips
WHERE trip_id >= 16
ORDER BY trip_id;

-- Step 32: try to delete the Maple Avenue station (refused by the foreign key)
-- DELETE FROM stations
-- WHERE station_id = 4;

-- Step 33: Helen closes her account
DELETE FROM riders
WHERE rider_id = 8;
```
