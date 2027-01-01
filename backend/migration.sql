-- Legacy MySQL seed only. The Node service uses migrations/001.sql.
-- =========================================================================
-- BANGLADESH BUS TRACKING & TICKET BOOKING SYSTEM: SQL MIGRATION
-- CREATES SECURE USER ADDRESS SYSTEM AND GEOGRAPHIC DIVISION/DISTRICT TABLES
-- =========================================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 1. Create Divisions Table
CREATE TABLE IF NOT EXISTS `divisions` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL UNIQUE,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Create Districts Table
CREATE TABLE IF NOT EXISTS `districts` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `division_id` BIGINT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`division_id`) REFERENCES `divisions` (`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_division_district` (`division_id`, `name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Create User Addresses Table
CREATE TABLE IF NOT EXISTS `user_addresses` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` VARCHAR(36) NOT NULL, -- Type mismatch fixed: users.id is VARCHAR(36) UUID, not BIGINT
  `full_name` VARCHAR(150) NOT NULL,
  `phone_number` VARCHAR(20) NOT NULL,
  `division_id` BIGINT NOT NULL,
  `district_id` BIGINT NOT NULL,
  `area` VARCHAR(150) NOT NULL,
  `road_or_village` VARCHAR(255) NOT NULL,
  `house_or_holding` VARCHAR(150),
  `landmark` VARCHAR(255),
  `postal_code` VARCHAR(20),
  `address_type` ENUM('home', 'office', 'bus_stop', 'other') DEFAULT 'home',
  `is_default` BOOLEAN DEFAULT FALSE,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  FOREIGN KEY (`division_id`) REFERENCES `divisions` (`id`),
  FOREIGN KEY (`district_id`) REFERENCES `districts` (`id`),

  INDEX `idx_user_addresses_user_id` (`user_id`),
  INDEX `idx_user_addresses_division_id` (`division_id`),
  INDEX `idx_user_addresses_district_id` (`district_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Seed Seed-Data for Bangladesh Divisions & Districts
INSERT INTO `divisions` (`id`, `name`) VALUES
(1, 'Dhaka'),
(2, 'Chattogram'),
(3, 'Rajshahi'),
(4, 'Khulna'),
(5, 'Barishal'),
(6, 'Sylhet'),
(7, 'Rangpur'),
(8, 'Mymensingh')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

INSERT INTO `districts` (`division_id`, `name`) VALUES
-- Dhaka Division
(1, 'Dhaka'), (1, 'Faridpur'), (1, 'Gazipur'), (1, 'Gopalganj'), (1, 'Kishoreganj'), (1, 'Madaripur'), (1, 'Manikganj'), (1, 'Munshiganj'), (1, 'Narayanganj'), (1, 'Narsingdi'), (1, 'Rajbari'), (1, 'Shariatpur'), (1, 'Tangail'),
-- Chattogram Division
(2, 'Cox\'s Bazar'), (2, 'Bandarban'), (2, 'Brahmanbaria'), (2, 'Chandpur'), (2, 'Chattogram'), (2, 'Cumilla'), (2, 'Feni'), (2, 'Khagrachhari'), (2, 'Lakshmipur'), (2, 'Noakhali'), (2, 'Rangamati'),
-- Rajshahi Division
(3, 'Bogura'), (3, 'Joypurhat'), (3, 'Naogaon'), (3, 'Natore'), (3, 'Chapai Nawabganj'), (3, 'Pabna'), (3, 'Rajshahi'), (3, 'Sirajganj'),
-- Khulna Division
(4, 'Bagerhat'), (4, 'Chuadanga'), (4, 'Jashore'), (4, 'Jhenaidah'), (4, 'Khulna'), (4, 'Kushtia'), (4, 'Magura'), (4, 'Meherpur'), (4, 'Narail'), (4, 'Satkhira'),
-- Barishal Division
(5, 'Barguna'), (5, 'Barishal'), (5, 'Bhola'), (5, 'Jhalokati'), (5, 'Patuakhali'), (5, 'Pirojpur'),
-- Sylhet Division
(6, 'Habiganj'), (6, 'Moulvibazar'), (6, 'Sunamganj'), (6, 'Sylhet'),
-- Rangpur Division
(7, 'Dinajpur'), (7, 'Gaibandha'), (7, 'Kurigram'), (7, 'Lalmonirhat'), (7, 'Nilphamari'), (7, 'Panchagarh'), (7, 'Rangpur'), (7, 'Thakurgaon'),
-- Mymensingh Division
(8, 'Jamalpur'), (8, 'Mymensingh'), (8, 'Netrokona'), (8, 'Sherpur')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

SET FOREIGN_KEY_CHECKS = 1;
