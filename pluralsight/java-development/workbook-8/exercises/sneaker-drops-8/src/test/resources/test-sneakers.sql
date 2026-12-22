-- Rows for the repository test. Loaded into the H2 test database before each test.
INSERT INTO sneakers (brand, model, price, release_year, limited_edition) VALUES
('Nike',    'Air Max 90',     130.00, 2020, false),
('Nike',    'Dunk Low Panda', 110.00, 2021, false),
('Lacoste', 'Carnaby',        100.00, 2023, false),
('Fila',    'Disruptor',      150.00, 2024, false);
