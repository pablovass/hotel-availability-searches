-- =====================================================
-- SEED DATA - Hotel Availability Searches
-- Se carga automáticamente al iniciar la aplicación.
-- Permite verificar el endpoint GET /count sin necesidad
-- de hacer POST previos.
-- FORMATO DE FECHAS: ISO-8601 (YYYY-MM-DD) requerido por tipos DATE nativos.
-- =====================================================

-- Búsqueda 1: "1234aBc" del 2023-12-29 al 2023-12-31, edades [30, 29, 1, 3]
-- Repetida 3 veces → count = 3
INSERT INTO searches (search_id, hotel_id, check_in, check_out, ages)
VALUES ('a1b2c3d4-0001-0001-0001-000000000001', '1234aBc', '2023-12-29', '2023-12-31', '[30,29,1,3]');

INSERT INTO searches (search_id, hotel_id, check_in, check_out, ages)
VALUES ('a1b2c3d4-0001-0001-0001-000000000002', '1234aBc', '2023-12-29', '2023-12-31', '[30,29,1,3]');

INSERT INTO searches (search_id, hotel_id, check_in, check_out, ages)
VALUES ('a1b2c3d4-0001-0001-0001-000000000003', '1234aBc', '2023-12-29', '2023-12-31', '[30,29,1,3]');

-- Búsqueda 2: misma búsqueda pero con DISTINTO ORDEN de edades → count independiente = 1
-- Demuestra CA-03: el orden de ages SÍ importa
INSERT INTO searches (search_id, hotel_id, check_in, check_out, ages)
VALUES ('b2c3d4e5-0002-0002-0002-000000000001', '1234aBc', '2023-12-29', '2023-12-31', '[3,1,29,30]');

-- Búsqueda 3: hotel diferente, mismas fechas → count = 2
INSERT INTO searches (search_id, hotel_id, check_in, check_out, ages)
VALUES ('c3d4e5f6-0003-0003-0003-000000000001', 'HOTEL-99', '2024-01-15', '2024-01-20', '[25,30]');

INSERT INTO searches (search_id, hotel_id, check_in, check_out, ages)
VALUES ('c3d4e5f6-0003-0003-0003-000000000002', 'HOTEL-99', '2024-01-15', '2024-01-20', '[25,30]');
