-- Seed Hotels
INSERT INTO hotels (id, name, address, city)
VALUES 
  (uuid_generate_v4(), 'Grand Residency', 'MG Road, Mumbai', 'Mumbai'),
  (uuid_generate_v4(), 'Seaside Retreat', 'Marine Drive, Mumbai', 'Mumbai'),
  (uuid_generate_v4(), 'Hilltop View', 'Lavasa Road, Pune', 'Pune');

-- Grab hotel IDs
WITH h AS (
  SELECT id, name FROM hotels
)
SELECT * FROM h;

-- Seed Rooms (simple, clean)
INSERT INTO rooms (id, hotel_id, room_number, room_type, price_per_night, capacity)
VALUES
  (uuid_generate_v4(), (SELECT id FROM hotels WHERE name = 'Grand Residency' LIMIT 1), '101', 'DELUXE', 2000, 2),
  (uuid_generate_v4(), (SELECT id FROM hotels WHERE name = 'Grand Residency' LIMIT 1), '102', 'STANDARD', 1500, 2),
  (uuid_generate_v4(), (SELECT id FROM hotels WHERE name = 'Seaside Retreat' LIMIT 1), '201', 'SEA_VIEW', 3000, 3),
  (uuid_generate_v4(), (SELECT id FROM hotels WHERE name = 'Seaside Retreat' LIMIT 1), '202', 'STANDARD', 1800, 2),
  (uuid_generate_v4(), (SELECT id FROM hotels WHERE name = 'Hilltop View' LIMIT 1), '301', 'PREMIUM', 2500, 2),
  (uuid_generate_v4(), (SELECT id FROM hotels WHERE name = 'Hilltop View' LIMIT 1), '302', 'STANDARD', 1400, 2);
