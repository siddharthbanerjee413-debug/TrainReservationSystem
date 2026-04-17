-- Train Reservation System - MySQL schema + seed data
-- Run: use MySQL client / Workbench

CREATE DATABASE IF NOT EXISTS train_reservation_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE train_reservation_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS cancellations;
DROP TABLE IF EXISTS passengers;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS berths;
DROP TABLE IF EXISTS routes;
DROP TABLE IF EXISTS coaches;
DROP TABLE IF EXISTS stations;
DROP TABLE IF EXISTS trains;
DROP TABLE IF EXISTS fare_config;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- =========================
-- Core tables
-- =========================

CREATE TABLE users (
  user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  gender VARCHAR(10),
  dob DATE,
  is_disabled BOOLEAN DEFAULT FALSE,
  role ENUM('ADMIN','CUSTOMER') NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE trains (
  train_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  train_number VARCHAR(20) NOT NULL UNIQUE,
  train_name VARCHAR(120) NOT NULL,
  train_type ENUM('Express','Superfast','Passenger') NOT NULL,
  days_running VARCHAR(20),
  is_active BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE coaches (
  coach_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  train_id BIGINT NOT NULL,
  coach_name VARCHAR(50) NOT NULL,
  coach_type ENUM('SL','3AC','2AC','1AC') NOT NULL,
  total_seats INT NOT NULL,
  CONSTRAINT fk_coaches_train
    FOREIGN KEY (train_id) REFERENCES trains(train_id)
    ON DELETE CASCADE,
  UNIQUE (train_id, coach_name)
) ENGINE=InnoDB;

CREATE TABLE berths (
  berth_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  coach_id BIGINT NOT NULL,
  berth_number INT NOT NULL,
  berth_type ENUM('Lower','Middle','Upper','SideLower','SideUpper') NOT NULL,
  is_rac BOOLEAN DEFAULT FALSE,
  CONSTRAINT fk_berths_coach
    FOREIGN KEY (coach_id) REFERENCES coaches(coach_id)
    ON DELETE CASCADE,
  UNIQUE (coach_id, berth_number)
) ENGINE=InnoDB;

CREATE TABLE stations (
  station_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  station_name VARCHAR(100) NOT NULL,
  station_code VARCHAR(10) NOT NULL UNIQUE,
  city VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE routes (
  route_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  train_id BIGINT NOT NULL,
  station_id BIGINT NOT NULL,
  stop_number INT NOT NULL,
  arrival_time TIME,
  departure_time TIME,
  distance_from_source INT NOT NULL,
  CONSTRAINT fk_routes_train
    FOREIGN KEY (train_id) REFERENCES trains(train_id)
    ON DELETE CASCADE,
  CONSTRAINT fk_routes_station
    FOREIGN KEY (station_id) REFERENCES stations(station_id)
    ON DELETE CASCADE,
  UNIQUE (train_id, stop_number),
  UNIQUE (train_id, station_id, stop_number)
) ENGINE=InnoDB;

CREATE TABLE bookings (
  pnr CHAR(10) PRIMARY KEY,
  user_id BIGINT NOT NULL,
  train_id BIGINT NOT NULL,
  journey_date DATE NOT NULL,
  class_type ENUM('SL','3AC','2AC','1AC') NOT NULL,
  total_fare DECIMAL(10,2) NOT NULL,
  booking_status ENUM('CONFIRMED','RAC','WAITLIST','CANCELLED') NOT NULL,
  booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bookings_user
    FOREIGN KEY (user_id) REFERENCES users(user_id)
    ON DELETE CASCADE,
  CONSTRAINT fk_bookings_train
    FOREIGN KEY (train_id) REFERENCES trains(train_id)
    ON DELETE CASCADE,
  INDEX idx_bookings_journey_date (journey_date),
  INDEX idx_bookings_status (booking_status),
  INDEX idx_bookings_train_date (train_id, journey_date)
) ENGINE=InnoDB;

CREATE TABLE passengers (
  passenger_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pnr CHAR(10) NOT NULL,
  name VARCHAR(100) NOT NULL,
  age INT NOT NULL,
  gender VARCHAR(10),
  berth_preference ENUM('Lower','Middle','Upper','SideLower','SideUpper','NoPreference') NOT NULL,
  is_senior_citizen BOOLEAN DEFAULT FALSE,
  is_disabled BOOLEAN DEFAULT FALSE,
  allotted_berth_id BIGINT NULL,
  allotted_status ENUM('CONFIRMED','RAC','WAITLIST') NOT NULL,
  CONSTRAINT fk_passengers_booking
    FOREIGN KEY (pnr) REFERENCES bookings(pnr)
    ON DELETE CASCADE,
  CONSTRAINT fk_passengers_berth
    FOREIGN KEY (allotted_berth_id) REFERENCES berths(berth_id)
    ON DELETE SET NULL,
  INDEX idx_passengers_pnr (pnr),
  INDEX idx_passengers_status (allotted_status)
) ENGINE=InnoDB;

CREATE TABLE cancellations (
  cancel_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pnr CHAR(10) NOT NULL,
  cancelled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  refund_amount DECIMAL(10,2) NOT NULL,
  refund_status ENUM('PENDING','PROCESSED') DEFAULT 'PENDING',
  CONSTRAINT fk_cancellations_booking
    FOREIGN KEY (pnr) REFERENCES bookings(pnr)
    ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE fare_config (
  config_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  train_type ENUM('Express','Superfast','Passenger') NOT NULL,
  class_type ENUM('SL','3AC','2AC','1AC') NOT NULL,
  base_rate_per_km DECIMAL(10,2) NOT NULL,
  class_multiplier DECIMAL(10,2) NOT NULL,
  UNIQUE (train_type, class_type)
) ENGINE=InnoDB;

-- =========================
-- Berth generation (Indian Railway-style layouts)
-- =========================

DELIMITER $$
CREATE PROCEDURE GenerateBerthsForCoach(IN p_coach_id BIGINT)
BEGIN
  DECLARE v_coach_type ENUM('SL','3AC','2AC','1AC');
  DECLARE v_total_seats INT;
  DECLARE v_berth_no INT DEFAULT 1;
  DECLARE v_btype ENUM('Lower','Middle','Upper','SideLower','SideUpper');
  DECLARE v_is_rac BOOLEAN;

  SELECT coach_type, total_seats INTO v_coach_type, v_total_seats
  FROM coaches
  WHERE coach_id = p_coach_id;

  DELETE FROM berths WHERE coach_id = p_coach_id;

  WHILE v_berth_no <= v_total_seats DO
    IF v_coach_type = 'SL' THEN
      -- 8 bays, 9 berths per bay:
      -- pattern per bay: Lower, Middle, Upper, Lower, Middle, Upper, SideLower, SideUpper, SideLower
      CASE MOD(v_berth_no - 1, 9) + 1
        WHEN 1 THEN SET v_btype = 'Lower';
        WHEN 2 THEN SET v_btype = 'Middle';
        WHEN 3 THEN SET v_btype = 'Upper';
        WHEN 4 THEN SET v_btype = 'Lower';
        WHEN 5 THEN SET v_btype = 'Middle';
        WHEN 6 THEN SET v_btype = 'Upper';
        WHEN 7 THEN SET v_btype = 'SideLower';
        WHEN 8 THEN SET v_btype = 'SideUpper';
        WHEN 9 THEN SET v_btype = 'SideLower';
      END CASE;
    ELSEIF v_coach_type = '3AC' THEN
      -- 8 bays, 8 berths per bay:
      -- pattern per bay: Lower, Middle, Upper, Lower, Middle, Upper, SideLower, SideUpper
      CASE MOD(v_berth_no - 1, 8) + 1
        WHEN 1 THEN SET v_btype = 'Lower';
        WHEN 2 THEN SET v_btype = 'Middle';
        WHEN 3 THEN SET v_btype = 'Upper';
        WHEN 4 THEN SET v_btype = 'Lower';
        WHEN 5 THEN SET v_btype = 'Middle';
        WHEN 6 THEN SET v_btype = 'Upper';
        WHEN 7 THEN SET v_btype = 'SideLower';
        WHEN 8 THEN SET v_btype = 'SideUpper';
      END CASE;
    ELSEIF v_coach_type = '2AC' THEN
      -- 7 bays x 6 berths (Lower,Lower,Upper,Upper,SideLower,SideUpper) = 42
      -- + 4 side berths (SideLower,SideUpper,SideLower,SideUpper) = 46
      CASE
        WHEN v_berth_no <= 42 THEN
          CASE MOD(v_berth_no - 1, 6) + 1
            WHEN 1 THEN SET v_btype = 'Lower';
            WHEN 2 THEN SET v_btype = 'Lower';
            WHEN 3 THEN SET v_btype = 'Upper';
            WHEN 4 THEN SET v_btype = 'Upper';
            WHEN 5 THEN SET v_btype = 'SideLower';
            WHEN 6 THEN SET v_btype = 'SideUpper';
          END CASE;
        ELSE
          CASE v_berth_no - 42
            WHEN 1 THEN SET v_btype = 'SideLower';
            WHEN 2 THEN SET v_btype = 'SideUpper';
            WHEN 3 THEN SET v_btype = 'SideLower';
            WHEN 4 THEN SET v_btype = 'SideUpper';
          END CASE;
      END CASE;
    ELSEIF v_coach_type = '1AC' THEN
      -- 4 cabins x 4 berths (Lower,Lower,Upper,Upper) = 16
      -- 4 cabins x 2 berths (Lower,Upper) = 8
      IF v_berth_no <= 16 THEN
        CASE MOD(v_berth_no - 1, 4) + 1
          WHEN 1 THEN SET v_btype = 'Lower';
          WHEN 2 THEN SET v_btype = 'Lower';
          WHEN 3 THEN SET v_btype = 'Upper';
          WHEN 4 THEN SET v_btype = 'Upper';
        END CASE;
      ELSE
        CASE MOD(v_berth_no - 17, 2) + 1
          WHEN 1 THEN SET v_btype = 'Lower';
          WHEN 2 THEN SET v_btype = 'Upper';
        END CASE;
      END IF;
    END IF;

    SET v_is_rac = (v_btype = 'SideLower');

    INSERT INTO berths(coach_id, berth_number, berth_type, is_rac)
    VALUES (p_coach_id, v_berth_no, v_btype, v_is_rac);

    SET v_berth_no = v_berth_no + 1;
  END WHILE;
END$$
DELIMITER ;

-- =========================
-- Seed data
-- =========================

INSERT INTO stations (station_name, station_code, city) VALUES
  ('New Delhi','NDLS','Delhi'),
  ('Ghaziabad','GZB','Uttar Pradesh'),
  ('Lucknow','LKO','Uttar Pradesh'),
  ('Kanpur Central','CNB','Uttar Pradesh'),
  ('Jhansi','JHS','Uttar Pradesh'),
  ('Gwalior','GWL','Madhya Pradesh'),
  ('Bhopal','BPL','Madhya Pradesh'),
  ('Indore','INDB','Madhya Pradesh'),
  ('Kota','KOTA','Rajasthan'),
  ('Ahmedabad','ADI','Gujarat'),
  ('Vadodara','BRC','Gujarat'),
  ('Surat','ST','Gujarat'),
  ('Mumbai Central','BCT','Maharashtra'),
  ('Mumbai CSMT','CSMT','Maharashtra'),
  ('Pune','PUNE','Maharashtra'),
  ('Nagpur','NGP','Maharashtra'),
  ('Hyderabad','HYB','Telangana'),
  ('Chennai Central','MAS','Tamil Nadu'),
  ('Bengaluru','SBC','Karnataka'),
  ('Kolkata Howrah','HWH','West Bengal');

-- Trains
INSERT INTO trains (train_number, train_name, train_type, days_running, is_active) VALUES
  ('12401','Rajdhani Express','Superfast','Mon,Tue,Wed,Thu,Fri,Sat,Sun',1),
  ('12051','Shatabdi Express','Express','Mon,Wed,Fri,Sun',1),
  ('12266','Duronto Express','Express','Tue,Thu,Sat',1),
  ('12029','Jan Shatabdi','Passenger','Mon,Tue,Thu,Sat',1),
  ('12227','Garib Rath','Passenger','Wed,Fri,Sun',1);

-- Admin & Customer users
-- NOTE: password_hash seeded as plaintext for initial demo environments.
-- The application should store/verify BCrypt after registration/reset.
INSERT INTO users (name, email, phone, password_hash, gender, dob, is_disabled, role, created_at) VALUES
  ('Admin One','admin1@bennett.edu','9990001111','Admin@123','Male','1985-01-15',0,'ADMIN',NOW()),
  ('Admin Two','admin2@bennett.edu','9990002222','Admin2@123','Female','1986-02-20',0,'ADMIN',NOW()),

  ('Customer One','customer1@bennett.edu','8881112222','Customer@123','Male','1998-06-10',0,'CUSTOMER',NOW()),
  ('Customer Two','customer2@bennett.edu','8881113333','Customer@123','Female','1999-09-22',0,'CUSTOMER',NOW()),
  ('Customer Three','customer3@bennett.edu','8881114444','Customer@123','Male','2001-12-05',0,'CUSTOMER',NOW()),
  ('Customer Four','customer4@bennett.edu','8881115555','Customer@123','Female','1997-03-18',0,'CUSTOMER',NOW()),
  ('Customer Five','customer5@bennett.edu','8881116666','Customer@123','Male','2000-08-30',0,'CUSTOMER',NOW());

-- Fare config (base_rate_per_km per train_type, class multiplier per class_type)
INSERT INTO fare_config (train_type, class_type, base_rate_per_km, class_multiplier) VALUES
  ('Express','SL',1.80,1.00),
  ('Express','3AC',1.80,1.60),
  ('Express','2AC',1.80,1.30),
  ('Express','1AC',1.80,2.10),

  ('Superfast','SL',2.20,1.00),
  ('Superfast','3AC',2.20,1.60),
  ('Superfast','2AC',2.20,1.30),
  ('Superfast','1AC',2.20,2.10),

  ('Passenger','SL',1.20,1.00),
  ('Passenger','3AC',1.20,1.60),
  ('Passenger','2AC',1.20,1.30),
  ('Passenger','1AC',1.20,2.10);

-- Coaches: 1 coach of each class per train (sample)
-- SL:72 seats, 3AC:64 seats, 2AC:46 seats, 1AC:24 seats
INSERT INTO coaches (train_id, coach_name, coach_type, total_seats)
SELECT t.train_id, CONCAT('SL-', t.train_number), 'SL', 72 FROM trains t WHERE t.train_number='12401'
UNION ALL
SELECT t.train_id, CONCAT('SL-', t.train_number), 'SL', 72 FROM trains t WHERE t.train_number='12051'
UNION ALL
SELECT t.train_id, CONCAT('SL-', t.train_number), 'SL', 72 FROM trains t WHERE t.train_number='12266'
UNION ALL
SELECT t.train_id, CONCAT('SL-', t.train_number), 'SL', 72 FROM trains t WHERE t.train_number='12029'
UNION ALL
SELECT t.train_id, CONCAT('SL-', t.train_number), 'SL', 72 FROM trains t WHERE t.train_number='12227'

UNION ALL
SELECT t.train_id, CONCAT('3AC-', t.train_number), '3AC', 64 FROM trains t WHERE t.train_number IN ('12401','12051','12266','12029','12227')
UNION ALL
SELECT t.train_id, CONCAT('2AC-', t.train_number), '2AC', 46 FROM trains t WHERE t.train_number IN ('12401','12051','12266','12029','12227')
UNION ALL
SELECT t.train_id, CONCAT('1AC-', t.train_number), '1AC', 24 FROM trains t WHERE t.train_number IN ('12401','12051','12266','12029','12227');

-- Generate berths for all seeded coaches
-- (Procedure uses coach_type to insert Indian railway layout berths.)
SET @seed_done := 0;
SELECT @seed_done := 1;

-- Call procedure for each coach
-- Using a prepared statement avoids huge explicit calls; MySQL doesn't allow cursor in static schema.sql easily.
-- We'll do simple explicit calls for the small seeded coach count (5 trains x 4 class coaches = 20).

-- Rajdhani coaches
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12401' AND c.coach_type='SL' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12401' AND c.coach_type='3AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12401' AND c.coach_type='2AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12401' AND c.coach_type='1AC' LIMIT 1));

-- Shatabdi coaches
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12051' AND c.coach_type='SL' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12051' AND c.coach_type='3AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12051' AND c.coach_type='2AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12051' AND c.coach_type='1AC' LIMIT 1));

-- Duronto coaches
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12266' AND c.coach_type='SL' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12266' AND c.coach_type='3AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12266' AND c.coach_type='2AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12266' AND c.coach_type='1AC' LIMIT 1));

-- Jan Shatabdi coaches
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12029' AND c.coach_type='SL' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12029' AND c.coach_type='3AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12029' AND c.coach_type='2AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12029' AND c.coach_type='1AC' LIMIT 1));

-- Garib Rath coaches
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12227' AND c.coach_type='SL' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12227' AND c.coach_type='3AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12227' AND c.coach_type='2AC' LIMIT 1));
CALL GenerateBerthsForCoach((SELECT coach_id FROM coaches c JOIN trains t ON c.train_id=t.train_id WHERE t.train_number='12227' AND c.coach_type='1AC' LIMIT 1));

-- Routes (sample timeline)
-- Rajdhani: NDLS -> LKO -> CNB -> JHS -> BPL -> INDB (distances accumulate)
INSERT INTO routes (train_id, station_id, stop_number, arrival_time, departure_time, distance_from_source)
SELECT t.train_id, s.station_id, 1, NULL, '06:00:00', 0 FROM trains t JOIN stations s ON s.station_code='NDLS' WHERE t.train_number='12401'
UNION ALL
SELECT t.train_id, s.station_id, 2, '09:00:00', '09:05:00', 600 FROM trains t JOIN stations s ON s.station_code='LKO' WHERE t.train_number='12401'
UNION ALL
SELECT t.train_id, s.station_id, 3, '12:00:00', '12:10:00', 850 FROM trains t JOIN stations s ON s.station_code='CNB' WHERE t.train_number='12401'
UNION ALL
SELECT t.train_id, s.station_id, 4, '15:10:00', '15:20:00', 1200 FROM trains t JOIN stations s ON s.station_code='JHS' WHERE t.train_number='12401'
UNION ALL
SELECT t.train_id, s.station_id, 5, '18:30:00', '18:35:00', 1600 FROM trains t JOIN stations s ON s.station_code='BPL' WHERE t.train_number='12401'
UNION ALL
SELECT t.train_id, s.station_id, 6, '21:00:00', NULL, 1900 FROM trains t JOIN stations s ON s.station_code='INDB' WHERE t.train_number='12401';

-- Shatabdi: HWH -> KOL -> MAS -> SBC (using available seeded station codes)
INSERT INTO routes (train_id, station_id, stop_number, arrival_time, departure_time, distance_from_source)
SELECT t.train_id, s.station_id, 1, NULL, '07:30:00', 0 FROM trains t JOIN stations s ON s.station_code='HWH' WHERE t.train_number='12051'
UNION ALL
SELECT t.train_id, s.station_id, 2, '10:00:00', '10:05:00', 700 FROM trains t JOIN stations s ON s.station_code='MAS' WHERE t.train_number='12051'
UNION ALL
SELECT t.train_id, s.station_id, 3, '14:00:00', '14:10:00', 1300 FROM trains t JOIN stations s ON s.station_code='SBC' WHERE t.train_number='12051'
UNION ALL
SELECT t.train_id, s.station_id, 4, '16:30:00', NULL, 1450 FROM trains t JOIN stations s ON s.station_code='BRC' WHERE t.train_number='12051';

-- Duronto: NDLS -> GWL -> BPL -> PUNE
INSERT INTO routes (train_id, station_id, stop_number, arrival_time, departure_time, distance_from_source)
SELECT t.train_id, s.station_id, 1, NULL, '09:00:00', 0 FROM trains t JOIN stations s ON s.station_code='NDLS' WHERE t.train_number='12266'
UNION ALL
SELECT t.train_id, s.station_id, 2, '13:00:00', '13:05:00', 800 FROM trains t JOIN stations s ON s.station_code='GWL' WHERE t.train_number='12266'
UNION ALL
SELECT t.train_id, s.station_id, 3, '16:30:00', '16:40:00', 1400 FROM trains t JOIN stations s ON s.station_code='BPL' WHERE t.train_number='12266'
UNION ALL
SELECT t.train_id, s.station_id, 4, '21:00:00', NULL, 2100 FROM trains t JOIN stations s ON s.station_code='PUNE' WHERE t.train_number='12266';

-- Jan Shatabdi: CNB -> LKO -> INDB -> BCT
INSERT INTO routes (train_id, station_id, stop_number, arrival_time, departure_time, distance_from_source)
SELECT t.train_id, s.station_id, 1, NULL, '08:10:00', 0 FROM trains t JOIN stations s ON s.station_code='CNB' WHERE t.train_number='12029'
UNION ALL
SELECT t.train_id, s.station_id, 2, '10:05:00', '10:10:00', 320 FROM trains t JOIN stations s ON s.station_code='LKO' WHERE t.train_number='12029'
UNION ALL
SELECT t.train_id, s.station_id, 3, '13:40:00', '13:50:00', 980 FROM trains t JOIN stations s ON s.station_code='INDB' WHERE t.train_number='12029'
UNION ALL
SELECT t.train_id, s.station_id, 4, '18:30:00', NULL, 1650 FROM trains t JOIN stations s ON s.station_code='BCT' WHERE t.train_number='12029';

-- Garib Rath: JHS -> KOTA -> BPL -> NGP
INSERT INTO routes (train_id, station_id, stop_number, arrival_time, departure_time, distance_from_source)
SELECT t.train_id, s.station_id, 1, NULL, '06:40:00', 0 FROM trains t JOIN stations s ON s.station_code='JHS' WHERE t.train_number='12227'
UNION ALL
SELECT t.train_id, s.station_id, 2, '08:30:00', '08:35:00', 380 FROM trains t JOIN stations s ON s.station_code='KOTA' WHERE t.train_number='12227'
UNION ALL
SELECT t.train_id, s.station_id, 3, '12:10:00', '12:20:00', 980 FROM trains t JOIN stations s ON s.station_code='BPL' WHERE t.train_number='12227'
UNION ALL
SELECT t.train_id, s.station_id, 4, '18:00:00', NULL, 1350 FROM trains t JOIN stations s ON s.station_code='NGP' WHERE t.train_number='12227';

-- =========================
-- Sample bookings + passengers
-- =========================
-- We seed sample bookings for Rajdhani (train_number=12401) in SL class.
-- Distance (NDLS->INDB) is 1900, and fare_config Express/Superfast SL uses base_rate 2.20 (train_type=Superfast),
-- class_multiplier 1.00; so base = 1900*2.20=4180; GST 5% + Service 30 => approx 439? (code will recompute; seed values are illustrative).

-- Confirmed booking (1 passenger)
INSERT INTO bookings (pnr, user_id, train_id, journey_date, class_type, total_fare, booking_status, booked_at)
SELECT
  '1000000001',
  u.user_id,
  t.train_id,
  CURDATE(),
  'SL',
  4390.00,
  'CONFIRMED',
  NOW()
FROM users u, trains t
WHERE u.email='customer1@bennett.edu' AND t.train_number='12401';

INSERT INTO passengers (pnr, name, age, gender, berth_preference, is_senior_citizen, is_disabled, allotted_berth_id, allotted_status)
SELECT
  '1000000001',
  'Amit Kumar',
  29,
  'Male',
  'Lower',
  0,
  0,
  b.berth_id,
  'CONFIRMED'
FROM coaches c
JOIN trains t ON c.train_id=t.train_id
JOIN berths b ON b.coach_id=c.coach_id
WHERE t.train_number='12401' AND c.coach_type='SL' AND b.berth_number=1 AND b.berth_type='Lower';

-- RAC booking (2 passengers on same SideLower berth)
INSERT INTO bookings (pnr, user_id, train_id, journey_date, class_type, total_fare, booking_status, booked_at)
SELECT
  '1000000002',
  u.user_id,
  t.train_id,
  CURDATE(),
  'SL',
  8780.00,
  'RAC',
  NOW()
FROM users u, trains t
WHERE u.email='customer2@bennett.edu' AND t.train_number='12401';

-- First RAC passenger
INSERT INTO passengers (pnr, name, age, gender, berth_preference, is_senior_citizen, is_disabled, allotted_berth_id, allotted_status)
SELECT
  '1000000002',
  'Neha Sharma',
  45,
  'Female',
  'SideLower',
  0,
  0,
  b.berth_id,
  'RAC'
FROM coaches c
JOIN trains t ON c.train_id=t.train_id
JOIN berths b ON b.coach_id=c.coach_id
WHERE t.train_number='12401' AND c.coach_type='SL' AND b.berth_number=7 AND b.berth_type='SideLower';

-- Second RAC passenger (same berth)
INSERT INTO passengers (pnr, name, age, gender, berth_preference, is_senior_citizen, is_disabled, allotted_berth_id, allotted_status)
SELECT
  '1000000002',
  'Rohit Verma',
  38,
  'Male',
  'SideLower',
  0,
  0,
  b.berth_id,
  'RAC'
FROM coaches c
JOIN trains t ON c.train_id=t.train_id
JOIN berths b ON b.coach_id=c.coach_id
WHERE t.train_number='12401' AND c.coach_type='SL' AND b.berth_number=7 AND b.berth_type='SideLower';

-- Waitlist booking (1 passenger, no berth allocated)
INSERT INTO bookings (pnr, user_id, train_id, journey_date, class_type, total_fare, booking_status, booked_at)
SELECT
  '1000000003',
  u.user_id,
  t.train_id,
  CURDATE(),
  'SL',
  4390.00,
  'WAITLIST',
  NOW()
FROM users u, trains t
WHERE u.email='customer3@bennett.edu' AND t.train_number='12401';

INSERT INTO passengers (pnr, name, age, gender, berth_preference, is_senior_citizen, is_disabled, allotted_berth_id, allotted_status)
SELECT
  '1000000003',
  'Sanya Singh',
  22,
  'Female',
  'NoPreference',
  0,
  0,
  NULL,
  'WAITLIST'
FROM users u
WHERE u.email='customer3@bennett.edu'
LIMIT 1;

-- Additional bookings over last 7 days (for admin chart sample)
-- (Illustrative confirmed bookings)
INSERT INTO bookings (pnr, user_id, train_id, journey_date, class_type, total_fare, booking_status, booked_at)
SELECT
  CONCAT('100000000', (n + 3)),
  (SELECT user_id FROM users WHERE email='customer4@bennett.edu' LIMIT 1),
  (SELECT train_id FROM trains WHERE train_number='12401' LIMIT 1),
  DATE_SUB(CURDATE(), INTERVAL (n-1) DAY),
  'SL',
  4390.00,
  'CONFIRMED',
  NOW()
FROM (
  SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
) x;

-- Assign one lower berth per extra confirmed booking (berth_number=2..8)
INSERT INTO passengers (pnr, name, age, gender, berth_preference, is_senior_citizen, is_disabled, allotted_berth_id, allotted_status)
SELECT
  b.pnr,
  CONCAT('Passenger-', b.pnr),
  25,
  'Male',
  'Lower',
  0,
  0,
  (
    SELECT berth_id
    FROM berths
    WHERE coach_id = (
      SELECT coach_id
      FROM coaches c
      JOIN trains t ON c.train_id=t.train_id
      WHERE t.train_number='12401' AND c.coach_type='SL'
      LIMIT 1
    )
    AND berth_number = CASE
      WHEN b.pnr='1000000004' THEN 4
      WHEN b.pnr='1000000005' THEN 10
      WHEN b.pnr='1000000006' THEN 13
      WHEN b.pnr='1000000007' THEN 19
      WHEN b.pnr='1000000008' THEN 22
      WHEN b.pnr='1000000009' THEN 28
      WHEN b.pnr='1000000010' THEN 31
      ELSE 4
    END
    LIMIT 1
  ) AS allotted_berth_id,
  'CONFIRMED'
FROM bookings b
WHERE b.train_id = (SELECT train_id FROM trains WHERE train_number='12401' LIMIT 1)
  AND b.class_type='SL'
  AND b.booking_status='CONFIRMED'
  AND b.pnr BETWEEN '1000000004' AND '1000000010'
LIMIT 7;

-- Clean up
DROP PROCEDURE IF EXISTS GenerateBerthsForCoach;

