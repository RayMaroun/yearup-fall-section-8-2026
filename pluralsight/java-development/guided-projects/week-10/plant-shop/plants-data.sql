-- Sample plants for the Plant Shop API
USE plantshop;

INSERT INTO plants (name, category, price, stock, pet_safe)
VALUES ('Boston Fern', 'Fern', 18.50, 12, TRUE),
       ('Snake Plant', 'Tropical', 24.00, 8, FALSE),
       ('Echeveria', 'Succulent', 7.25, 30, TRUE),
       ('Monstera', 'Tropical', 39.99, 5, FALSE),
       ('Maidenhair Fern', 'Fern', 15.00, 0, TRUE),
       ('Jade Plant', 'Succulent', 12.75, 20, FALSE),
       ('Calathea', 'Tropical', 29.50, 6, TRUE);
