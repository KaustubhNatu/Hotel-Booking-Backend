-- V1__create_schema.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  email TEXT UNIQUE NOT NULL,
  password_hash TEXT NOT NULL,
  name TEXT NOT NULL,
  role TEXT NOT NULL CHECK (role IN ('CUSTOMER','MANAGER')),
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE hotels (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  name TEXT NOT NULL,
  address TEXT,
  city TEXT
);

CREATE TABLE rooms (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  hotel_id UUID NOT NULL REFERENCES hotels(id),
  room_number TEXT,
  room_type TEXT,
  price_per_night NUMERIC NOT NULL,
  capacity INT NOT NULL
);

CREATE TABLE payments (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES users(id) NOT NULL,
  amount NUMERIC NOT NULL,
  provider_txn_id TEXT,
  status TEXT NOT NULL CHECK (status IN ('INIT','SUCCESS','FAILED','REFUNDED')),
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE bookings (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES users(id) NOT NULL,
  room_id UUID REFERENCES rooms(id) NOT NULL,
  hotel_id UUID REFERENCES hotels(id) NOT NULL,
  check_in DATE NOT NULL,
  check_out DATE NOT NULL,
  total_price NUMERIC NOT NULL,
  status TEXT NOT NULL CHECK (status IN ('PENDING_PAYMENT','CONFIRMED','CANCELLED','REFUNDED')),
  payment_id UUID REFERENCES payments(id) NOT NULL,
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE INDEX idx_bookings_room_status_dates ON bookings(room_id, status, check_in, check_out);
CREATE INDEX idx_payments_user ON payments(user_id);
