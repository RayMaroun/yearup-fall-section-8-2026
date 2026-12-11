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
