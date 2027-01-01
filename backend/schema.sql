-- Legacy MySQL design only. Do not execute against a populated database.
-- =========================================================================
-- BANGLADESH BUS TRACKING & TICKET BOOKING SYSTEM: COMPLETE MYSQL SCHEMA
-- =========================================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 1. USERS TABLE
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` VARCHAR(36) PRIMARY KEY,
  `username` VARCHAR(50) UNIQUE,
  `email` VARCHAR(255) NOT NULL UNIQUE,
  `email_verified` TINYINT(1) DEFAULT 0,
  `phone_number` VARCHAR(20) UNIQUE,
  `phone_verified` TINYINT(1) DEFAULT 0,
  `password_hash` VARCHAR(255) DEFAULT NULL,
  `account_status` ENUM('pending_verification','active','locked','suspended','deleted') DEFAULT 'pending_verification',
  `failed_login_attempts` INT DEFAULT 0,
  `locked_until` TIMESTAMP NULL DEFAULT NULL,
  `last_login_at` TIMESTAMP NULL DEFAULT NULL,
  `role` ENUM('passenger', 'driver', 'admin') NOT NULL DEFAULT 'passenger',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_users_username` (`username`),
  INDEX `idx_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. OTP CODES TABLE
DROP TABLE IF EXISTS `otp_codes`;
CREATE TABLE `otp_codes` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` VARCHAR(36) NULL,
  `destination` VARCHAR(255) NOT NULL,
  `destination_type` ENUM('email','phone') NOT NULL,
  `otp_hash` VARCHAR(255) NOT NULL,
  `purpose` ENUM('email_verification','phone_verification','login','forgot_password') NOT NULL,
  `expires_at` DATETIME NOT NULL,
  `used_at` DATETIME NULL,
  `attempts` INT DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_destination` (`destination`),
  INDEX `idx_purpose` (`purpose`),
  INDEX `idx_expires_at` (`expires_at`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. USER SESSIONS TABLE
DROP TABLE IF EXISTS `user_sessions`;
CREATE TABLE `user_sessions` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` VARCHAR(36) NOT NULL,
  `refresh_token_hash` VARCHAR(255) NOT NULL,
  `device_name` VARCHAR(255),
  `ip_address` VARCHAR(100),
  `user_agent` TEXT,
  `is_active` TINYINT(1) DEFAULT 1,
  `expires_at` DATETIME NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `last_used_at` DATETIME NULL,
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. LOCATIONS TABLE
DROP TABLE IF EXISTS `locations`;
CREATE TABLE `locations` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `official_name` VARCHAR(255) NOT NULL,
  `bangla_name` VARCHAR(255),
  `english_name` VARCHAR(255),
  `common_name` VARCHAR(255),
  `division_id` BIGINT,
  `district_id` BIGINT,
  `upazila` VARCHAR(150),
  `thana` VARCHAR(150),
  `area` VARCHAR(150),
  `latitude` DECIMAL(10,8),
  `longitude` DECIMAL(11,8),
  `location_type` ENUM('division','district','upazila','thana','area','bus_stop','terminal','route','landmark','road','market','hospital','school','college','university','other') NOT NULL,
  `popularity_score` INT DEFAULT 0,
  `source` ENUM('admin','local','google') DEFAULT 'local',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_location_name` (`official_name`),
  INDEX `idx_location_type` (`location_type`),
  INDEX `idx_division_district` (`division_id`, `district_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. LOCATION ALIASES TABLE
DROP TABLE IF EXISTS `location_aliases`;
CREATE TABLE `location_aliases` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `location_id` BIGINT NOT NULL,
  `alias_name` VARCHAR(255) NOT NULL,
  `alias_type` ENUM('alternative','wrong_spelling','bangla','phonetic','common') DEFAULT 'alternative',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`) ON DELETE CASCADE,
  INDEX `idx_alias_name` (`alias_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. RECENT LOCATION SEARCHES TABLE
DROP TABLE IF EXISTS `recent_location_searches`;
CREATE TABLE `recent_location_searches` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` VARCHAR(36),
  `location_id` BIGINT,
  `search_text` VARCHAR(255),
  `selected_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. BUSES TABLE
DROP TABLE IF EXISTS `buses`;
CREATE TABLE `buses` (
  `id` VARCHAR(36) PRIMARY KEY,
  `registration_number` VARCHAR(50) NOT NULL UNIQUE, -- E.g., DHAKA METRO-BA-11-2234
  `operator_name` VARCHAR(100) NOT NULL,
  `bus_type` ENUM('AC', 'Non-AC') NOT NULL DEFAULT 'Non-AC',
  `total_seats` INT NOT NULL DEFAULT 40,
  `current_status` ENUM('idle', 'active', 'maintenance') NOT NULL DEFAULT 'idle',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_buses_status` (`current_status`),
  INDEX `idx_buses_reg` (`registration_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. ROUTES TABLE
DROP TABLE IF EXISTS `routes`;
CREATE TABLE `routes` (
  `id` VARCHAR(36) PRIMARY KEY,
  `route_number` VARCHAR(20) NOT NULL UNIQUE, -- E.g. A-102
  `start_point_name` VARCHAR(100) NOT NULL,
  `end_point_name` VARCHAR(100) NOT NULL,
  `distance_km` DECIMAL(5,2) NOT NULL,
  `estimated_duration_mins` INT NOT NULL,
  `base_fare` DECIMAL(10,2) NOT NULL,
  `is_active` TINYINT(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. STOPS TABLE
DROP TABLE IF EXISTS `stops`;
CREATE TABLE `stops` (
  `id` VARCHAR(36) PRIMARY KEY,
  `stop_name` VARCHAR(100) NOT NULL,
  `latitude` DECIMAL(10,8) NOT NULL,
  `longitude` DECIMAL(11,8) NOT NULL,
  `bangla_name` VARCHAR(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `description` VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. ROUTE_STOPS TABLE (JUNCTION FOR ORDERED STOPS IN ROUTE)
DROP TABLE IF EXISTS `route_stops`;
CREATE TABLE `route_stops` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `route_id` VARCHAR(36) NOT NULL,
  `stop_id` VARCHAR(36) NOT NULL,
  `stop_sequence` INT NOT NULL, -- Order of stop E.g. 1st, 2nd, 3rd
  `distance_from_prev_km` DECIMAL(5,2) DEFAULT 0.00,
  FOREIGN KEY (`route_id`) REFERENCES `routes` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`stop_id`) REFERENCES `stops` (`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_route_stop_seq` (`route_id`, `stop_sequence`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. TRIPS TABLE
DROP TABLE IF EXISTS `trips`;
CREATE TABLE `trips` (
  `id` VARCHAR(36) PRIMARY KEY,
  `route_id` VARCHAR(36) NOT NULL,
  `bus_id` VARCHAR(36) NOT NULL,
  `driver_id` VARCHAR(36) NOT NULL,
  `scheduled_start_time` DATETIME NOT NULL,
  `actual_start_time` DATETIME DEFAULT NULL,
  `actual_end_time` DATETIME DEFAULT NULL,
  `current_occupancy` INT DEFAULT 0,
  `status` ENUM('scheduled', 'running', 'completed', 'cancelled', 'delayed') DEFAULT 'scheduled',
  FOREIGN KEY (`route_id`) REFERENCES `routes` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`bus_id`) REFERENCES `buses` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`driver_id`) REFERENCES `driver_profiles` (`user_id`) ON DELETE CASCADE,
  INDEX `idx_trips_status` (`status`),
  INDEX `idx_trips_time` (`scheduled_start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. DRIVER LOCATIONS TABLE (LATEST LOCATION LOG FOR ACTIVE TRIPS)
DROP TABLE IF EXISTS `driver_locations`;
CREATE TABLE `driver_locations` (
  `trip_id` VARCHAR(36) PRIMARY KEY,
  `latitude` DECIMAL(10,8) NOT NULL,
  `longitude` DECIMAL(11,8) NOT NULL,
  `speed_kmh` DECIMAL(5,2) DEFAULT 0.00,
  `bearing` DECIMAL(5,2) DEFAULT 0.00,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`trip_id`) REFERENCES `trips` (`id`) ON DELETE CASCADE,
  INDEX `idx_loc_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. BOOKINGS TABLE
DROP TABLE IF EXISTS `bookings`;
CREATE TABLE `bookings` (
  `id` VARCHAR(36) PRIMARY KEY,
  `passenger_id` VARCHAR(36) NOT NULL,
  `trip_id` VARCHAR(36) NOT NULL,
  `board_stop_id` VARCHAR(36) NOT NULL,
  `exit_stop_id` VARCHAR(36) NOT NULL,
  `seat_count` INT NOT NULL DEFAULT 1,
  `selected_seats_csv` VARCHAR(50) DEFAULT NULL,
  `total_fare` DECIMAL(10,2) NOT NULL,
  `booking_status` ENUM('pending', 'confirmed', 'cancelled', 'completed') DEFAULT 'pending',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`passenger_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`trip_id`) REFERENCES `trips` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`board_stop_id`) REFERENCES `stops` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`exit_stop_id`) REFERENCES `stops` (`id`) ON DELETE CASCADE,
  INDEX `idx_bookings_passenger` (`passenger_id`),
  INDEX `idx_bookings_status` (`booking_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. PAYMENTS TABLE (TOKENIZED TRANSACTIONS WITHOUT STORING RAW SECRETS)
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments` (
  `id` VARCHAR(36) PRIMARY KEY,
  `booking_id` VARCHAR(36) NOT NULL,
  `gateway` ENUM('bkash', 'nagad') NOT NULL,
  `transaction_id` VARCHAR(100) NOT NULL UNIQUE,
  -- Hashed / encrypted reference keys for tracing without leakage
  `encrypted_wallet_no` TEXT NOT NULL, -- Hides the dynamic user wallet number
  `amount` DECIMAL(10,2) NOT NULL,
  `payment_status` ENUM('pending', 'completed', 'failed', 'refunded') DEFAULT 'pending',
  `gateway_response` JSON DEFAULT NULL, -- Full metadata response stored securely
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`id`) ON DELETE CASCADE,
  INDEX `idx_payments_trans` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. TICKETS TABLE
DROP TABLE IF EXISTS `tickets`;
CREATE TABLE `tickets` (
  `id` VARCHAR(36) PRIMARY KEY,
  `booking_id` VARCHAR(36) NOT NULL UNIQUE,
  `ticket_token` VARCHAR(255) NOT NULL UNIQUE, -- Unique JWT/UUID checked by driver app scan
  `is_validated` TINYINT(1) DEFAULT 0,
  `validated_at` DATETIME DEFAULT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`id`) ON DELETE CASCADE,
  INDEX `idx_tickets_token` (`ticket_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. QR SCANS TABLE
DROP TABLE IF EXISTS `qr_scans`;
CREATE TABLE `qr_scans` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `ticket_id` VARCHAR(36) NOT NULL,
  `scanned_by_driver_id` VARCHAR(36) NOT NULL,
  `scan_latitude` DECIMAL(10,8) NULL,
  `scan_longitude` DECIMAL(11,8) NULL,
  `scan_timestamp` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `validation_result` ENUM('accepted', 'duplicate', 'invalid_trip', 'expired') DEFAULT 'accepted',
  FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`scanned_by_driver_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. NOTIFICATIONS TABLE
DROP TABLE IF EXISTS `notifications`;
CREATE TABLE `notifications` (
  `id` VARCHAR(36) PRIMARY KEY,
  `user_id` VARCHAR(36) NOT NULL, -- Target user
  `title` VARCHAR(150) NOT NULL,
  `message` TEXT NOT NULL,
  `type` ENUM('alarm', 'delay', 'booking', 'safety', 'general', 'emergency') DEFAULT 'general',
  `is_read` TINYINT(1) DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  INDEX `idx_notif_user` (`user_id`),
  INDEX `idx_notif_unread` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 16. WEATHER ALERTS TABLE
DROP TABLE IF EXISTS `weather_alerts`;
CREATE TABLE `weather_alerts` (
  `id` VARCHAR(36) PRIMARY KEY,
  `alert_type` VARCHAR(50) NOT NULL, -- E.g., Heavy Rain, Storm Warning, Heatwave
  `severity` ENUM('info', 'moderate', 'severe', 'extreme') DEFAULT 'moderate',
  `description` TEXT NOT NULL,
  `temperature_c` DECIMAL(4,2) NOT NULL,
  `affected_area_bounds_json` JSON NULL, -- Boundary coordinates for alerts mapping
  `active_from` DATETIME NOT NULL,
  `active_to` DATETIME NOT NULL,
  `created_by_admin_id` VARCHAR(36) NOT NULL,
  FOREIGN KEY (`created_by_admin_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. TRAFFIC ALERTS TABLE
DROP TABLE IF EXISTS `traffic_alerts`;
CREATE TABLE `traffic_alerts` (
  `id` VARCHAR(36) PRIMARY KEY,
  `route_id` VARCHAR(36) NOT NULL,
  `delay_mins` INT DEFAULT 0,
  `severity` ENUM('low', 'medium', 'high', 'gridlock') DEFAULT 'medium',
  `cause_description` VARCHAR(255) NOT NULL, -- E.g. Flyover construction, Waterlogging
  `reported_by_driver_id` VARCHAR(36) NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`route_id`) REFERENCES `routes` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`reported_by_driver_id`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  INDEX `idx_traffic_route` (`route_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 18. EMERGENCY CONTACTS TABLE
DROP TABLE IF EXISTS `emergency_contacts`;
CREATE TABLE `emergency_contacts` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `service_name` VARCHAR(100) NOT NULL, -- E.g. Government Helpline, Highway Police
  `phone_number` VARCHAR(15) NOT NULL,
  `category` ENUM('national', 'police', 'medical', 'fire', 'operator_support') DEFAULT 'national'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 19. EMERGENCY REPORTS TABLE
DROP TABLE IF EXISTS `emergency_reports`;
CREATE TABLE `emergency_reports` (
  `id` VARCHAR(36) PRIMARY KEY,
  `user_id` VARCHAR(36) NOT NULL, -- Reporter
  `trip_id` VARCHAR(36) NULL,     -- Associated active trip (optional)
  `report_latitude` DECIMAL(10,8) NOT NULL,
  `report_longitude` DECIMAL(11,8) NOT NULL,
  `incident_type` ENUM('accident', 'health_issue', 'hijacking_safety', 'harassment', 'breakdown') NOT NULL,
  `narrative` TEXT NOT NULL,
  `reported_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `status` ENUM('received', 'dispatched', 'resolved') DEFAULT 'received',
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`trip_id`) REFERENCES `trips` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 20. AD SLOTS TABLE (MONETIZATION SYSTEM MANAGED BY ADMINS)
DROP TABLE IF EXISTS `ad_slots`;
CREATE TABLE `ad_slots` (
  `id` VARCHAR(36) PRIMARY KEY,
  `slot_key` VARCHAR(50) NOT NULL UNIQUE, -- E.g., home_banner, ticket_receipt_card
  `ad_unit_id` VARCHAR(100) NOT NULL,
  `is_active` TINYINT(1) DEFAULT 1,
  `clicks` INT DEFAULT 0,
  `impressions` INT DEFAULT 0,
  `updated_by_admin` VARCHAR(36) NULL,
  FOREIGN KEY (`updated_by_admin`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 21. OCCUPANCY EVENTS TABLE (REAL-TIME CAPACITY SCHEDULING CLOUD TRACKS)
DROP TABLE IF EXISTS `occupancy_events`;
CREATE TABLE `occupancy_events` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `trip_id` VARCHAR(36) NOT NULL,
  `stop_id` VARCHAR(36) NOT NULL,
  `passengers_entered` INT NOT NULL DEFAULT 0,
  `passengers_exited` INT NOT NULL DEFAULT 0,
  `calculated_net_occupancy` INT NOT NULL,
  `logged_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`trip_id`) REFERENCES `trips` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`stop_id`) REFERENCES `stops` (`id`) ON DELETE CASCADE,
  INDEX `idx_occupancy_analytics` (`trip_id`, `logged_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 22. SEASONAL UPDATES TABLE (ANONYMIZED PASSENGER PATTERN HISTORICAL TRENDS)
DROP TABLE IF EXISTS `seasonal_updates`;
CREATE TABLE `seasonal_updates` (
  `id` VARCHAR(36) PRIMARY KEY,
  `season_name` VARCHAR(100) NOT NULL, -- E.g., Eid-ul-Fitr rush 2026, Monsoon Floods
  `affected_start_date` DATE NOT NULL,
  `affected_end_date` DATE NOT NULL,
  `route_modifiers_json` JSON NOT NULL, -- Speed scale factor / peak multiplier
  `anonymized_occupancy_trend_avg` DECIMAL(5,2) DEFAULT NULL, -- High level occupancy percentage
  `announcement_message` TEXT NOT NULL,
  `created_by_admin_id` VARCHAR(36) NOT NULL,
  FOREIGN KEY (`created_by_admin_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 23. AUDIT LOGS TABLE
DROP TABLE IF EXISTS `audit_logs`;
CREATE TABLE `audit_logs` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `actor_id` VARCHAR(36) NULL, -- System or Admin User UUID
  `action` VARCHAR(100) NOT NULL, -- LOGIN, PAYMENT_COMPLETE, QR_SCAN_ACCEPT, ROUTE_CREATED
  `performed_on_table` VARCHAR(50) NOT NULL,
  `outcome` ENUM('success', 'failure', 'warning') DEFAULT 'success',
  `ip_address` VARCHAR(45) NULL,
  `user_agent` VARCHAR(255) NULL,
  `anonymized_payload` JSON NULL, -- Redacted of NID or direct mobile number
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  INDEX `idx_audit_actions` (`action`),
  INDEX `idx_audit_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 24. REFRESH TOKENS TABLE
DROP TABLE IF EXISTS `refresh_tokens`;
CREATE TABLE `refresh_tokens` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` VARCHAR(36) NOT NULL,
  `token` VARCHAR(255) NOT NULL UNIQUE,
  `expires_at` DATETIME NOT NULL,
  `is_revoked` TINYINT(1) DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  INDEX `idx_refresh_tokens_uid` (`user_id`),
  INDEX `idx_refresh_tokens_tok` (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 25. USER DEVICES TABLE (FCM TOKEN STORAGE FOR COMFORTABLE NOTIFICATIONS)
DROP TABLE IF EXISTS `user_devices`;
CREATE TABLE `user_devices` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` VARCHAR(36) NOT NULL,
  `fcm_push_token` VARCHAR(255) NOT NULL,
  `platform` ENUM('android', 'ios', 'web') DEFAULT 'android',
  `last_active` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  INDEX `idx_devices_uid` (`user_id`),
  INDEX `idx_devices_fcm` (`fcm_push_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
