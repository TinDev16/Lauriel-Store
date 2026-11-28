-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: lauriel
-- ------------------------------------------------------
-- Server version	9.7.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '3b6d01a6-4b56-11f1-bebb-d03957e471cc:1-2436';

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `category_id` bigint NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) NOT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `uq_category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Áo','ACTIVE','2026-09-25 08:16:15'),(2,'Quần','ACTIVE','2026-09-25 08:16:15'),(3,'Giày dép','ACTIVE','2026-09-25 08:16:15'),(4,'Mũ','ACTIVE','2026-09-25 08:16:15'),(5,'Phụ kiện','ACTIVE','2026-09-25 08:16:15'),(6,'Áo khoác','INACTIVE','2026-09-25 08:16:15'),(7,'Váy','INACTIVE','2026-09-25 08:16:15'),(8,'Khác','INACTIVE','2026-09-25 08:16:15');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `colors`
--

DROP TABLE IF EXISTS `colors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `colors` (
  `color_id` bigint NOT NULL AUTO_INCREMENT,
  `color_name` varchar(50) NOT NULL,
  PRIMARY KEY (`color_id`),
  UNIQUE KEY `color_name` (`color_name`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `colors`
--

LOCK TABLES `colors` WRITE;
/*!40000 ALTER TABLE `colors` DISABLE KEYS */;
INSERT INTO `colors` VALUES (4,'Đen'),(1,'Đỏ'),(8,'Hồng'),(6,'Tím'),(5,'Trắng'),(3,'Vàng'),(2,'Xanh'),(7,'Xanh navy');
/*!40000 ALTER TABLE `colors` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customer_activity`
--

DROP TABLE IF EXISTS `customer_activity`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_activity` (
  `user_id` bigint NOT NULL,
  `last_seen_at` datetime NOT NULL,
  PRIMARY KEY (`user_id`),
  KEY `idx_customer_activity_last_seen` (`last_seen_at`),
  CONSTRAINT `fk_customer_activity_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer_activity`
--

LOCK TABLES `customer_activity` WRITE;
/*!40000 ALTER TABLE `customer_activity` DISABLE KEYS */;
INSERT INTO `customer_activity` VALUES (3,'2026-10-02 13:48:06'),(7,'2026-10-17 12:17:40'),(2,'2026-10-30 13:55:47'),(1,'2026-11-28 17:45:48');
/*!40000 ALTER TABLE `customer_activity` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customer_addresses`
--

DROP TABLE IF EXISTS `customer_addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_addresses` (
  `address_id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL,
  `address_text` text NOT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`address_id`),
  KEY `idx_customer_addresses_customer` (`customer_id`,`is_default`,`address_id`),
  CONSTRAINT `fk_customer_addresses_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_customer_addresses_text` CHECK ((char_length(trim(`address_text`)) > 0))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer_addresses`
--

LOCK TABLES `customer_addresses` WRITE;
/*!40000 ALTER TABLE `customer_addresses` DISABLE KEYS */;
INSERT INTO `customer_addresses` VALUES (1,1,'Tòa D1, Vinhomes Q9 TPHCM',1,'2026-10-17 11:50:15'),(2,2,'Long An, VietNam',1,'2026-10-17 11:50:15'),(4,1,'Số 159 Võ Nguyên Giáp (Xa lộ Hà Nội), P. Thảo Điền, TP. Thủ Đức, TP. HCM.',0,'2026-10-17 12:25:02');
/*!40000 ALTER TABLE `customer_addresses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customer_cart_items`
--

DROP TABLE IF EXISTS `customer_cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_cart_items` (
  `user_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`user_id`,`variant_id`),
  KEY `idx_customer_cart_variant` (`variant_id`),
  CONSTRAINT `fk_customer_cart_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_customer_cart_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_customer_cart_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer_cart_items`
--

LOCK TABLES `customer_cart_items` WRITE;
/*!40000 ALTER TABLE `customer_cart_items` DISABLE KEYS */;
INSERT INTO `customer_cart_items` VALUES (2,6,1,'2026-10-30 13:55:47'),(2,8,1,'2026-10-30 13:55:47'),(3,3,1,'2026-10-02 13:48:06'),(3,6,1,'2026-10-02 13:48:06'),(7,3,4,'2026-10-17 12:17:40');
/*!40000 ALTER TABLE `customer_cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `customer_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `customer_name` varchar(150) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `address` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`customer_id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `fk_customers_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,1,'Le Tin','0935991480','Tòa D1, Vinhomes Q9 TPHCM','2026-09-19 13:46:19'),(2,3,'Thi','0325986656','Long An, VietNam','2026-10-02 13:46:43'),(3,7,'Tự Tin Lê','0935991480',NULL,'2026-10-16 22:40:44');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory_transactions`
--

DROP TABLE IF EXISTS `inventory_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_transactions` (
  `transaction_id` bigint NOT NULL AUTO_INCREMENT,
  `variant_id` bigint NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `transaction_type` enum('IMPORT','SALE','RETURN','ADJUSTMENT') NOT NULL,
  `quantity` int NOT NULL,
  `reference_type` varchar(50) DEFAULT NULL,
  `reference_id` bigint DEFAULT NULL,
  `note` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`transaction_id`),
  KEY `fk_inventory_variant` (`variant_id`),
  KEY `fk_inventory_user` (`user_id`),
  CONSTRAINT `fk_inventory_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_inventory_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `chk_inventory_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory_transactions`
--

LOCK TABLES `inventory_transactions` WRITE;
/*!40000 ALTER TABLE `inventory_transactions` DISABLE KEYS */;
INSERT INTO `inventory_transactions` VALUES (7,1,2,'IMPORT',100,'PURCHASE_RECEIPT',7,NULL,'2026-09-25 08:33:14'),(8,3,2,'IMPORT',2000,'PURCHASE_RECEIPT',8,NULL,'2026-09-25 08:33:44'),(9,3,1,'SALE',3,'ORDER',2,NULL,'2026-09-25 08:34:24'),(10,5,2,'IMPORT',10000,'PURCHASE_RECEIPT',10,NULL,'2026-09-25 14:58:23'),(11,6,2,'IMPORT',10000,'PURCHASE_RECEIPT',13,NULL,'2026-09-28 14:29:52'),(12,7,2,'IMPORT',10000,'PURCHASE_RECEIPT',13,NULL,'2026-09-28 14:29:52'),(13,8,2,'IMPORT',10000,'PURCHASE_RECEIPT',13,NULL,'2026-09-28 14:29:52'),(14,7,1,'SALE',3,'ORDER',3,NULL,'2026-09-28 14:30:59'),(15,8,1,'SALE',2,'ORDER',4,NULL,'2026-09-30 20:55:34'),(16,1,1,'SALE',2,'ORDER',5,NULL,'2026-09-30 21:00:08'),(17,8,1,'SALE',3,'ORDER',6,NULL,'2026-09-30 21:36:04'),(18,5,1,'SALE',2,'ORDER',7,NULL,'2026-10-16 14:07:30'),(19,6,7,'SALE',1,'ORDER',8,NULL,'2026-10-16 22:41:27'),(20,6,1,'SALE',2,'ORDER',9,NULL,'2026-10-17 12:25:57'),(21,3,1,'SALE',1,'ORDER',10,NULL,'2026-11-12 13:34:46'),(22,7,1,'SALE',1,'ORDER',10,NULL,'2026-11-12 13:34:46'),(23,21,2,'IMPORT',10000,'PURCHASE_RECEIPT',15,NULL,'2026-11-13 15:24:04'),(24,22,2,'IMPORT',10000,'PURCHASE_RECEIPT',15,NULL,'2026-11-13 15:24:04'),(25,23,2,'IMPORT',10000,'PURCHASE_RECEIPT',15,NULL,'2026-11-13 15:24:04'),(26,28,2,'IMPORT',10000,'PURCHASE_RECEIPT',21,NULL,'2026-11-14 16:04:12'),(27,29,2,'IMPORT',10000,'PURCHASE_RECEIPT',21,NULL,'2026-11-14 16:04:12'),(28,33,2,'IMPORT',10000,'PURCHASE_RECEIPT',21,NULL,'2026-11-14 16:04:12'),(29,2,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(30,11,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(31,16,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(32,21,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(33,29,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(34,48,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(35,57,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(36,64,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(37,79,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(38,83,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(39,84,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(40,88,2,'IMPORT',10000,'PURCHASE_RECEIPT',22,NULL,'2026-11-23 17:07:08'),(41,37,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(42,67,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(43,69,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(44,71,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(45,72,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(46,91,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(47,92,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(48,93,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(49,94,2,'IMPORT',10000,'PURCHASE_RECEIPT',23,NULL,'2026-11-23 17:09:48'),(50,95,2,'IMPORT',10000,'PURCHASE_RECEIPT',24,NULL,'2026-11-23 17:10:41'),(51,96,2,'IMPORT',10000,'PURCHASE_RECEIPT',24,NULL,'2026-11-23 17:10:41'),(52,3,1,'SALE',4,'ORDER',11,NULL,'2026-11-27 16:24:29'),(53,96,1,'SALE',1,'ORDER',11,NULL,'2026-11-27 16:24:29');
/*!40000 ALTER TABLE `inventory_transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_details`
--

DROP TABLE IF EXISTS `order_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_details` (
  `order_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `discount_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `subtotal` decimal(14,2) NOT NULL,
  PRIMARY KEY (`order_id`,`variant_id`),
  KEY `fk_order_details_variant` (`variant_id`),
  CONSTRAINT `fk_order_details_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_order_details_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `chk_order_details_discount` CHECK ((`discount_amount` >= 0)),
  CONSTRAINT `chk_order_details_price` CHECK ((`unit_price` >= 0)),
  CONSTRAINT `chk_order_details_quantity` CHECK ((`quantity` > 0)),
  CONSTRAINT `chk_order_details_subtotal` CHECK ((`subtotal` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_details`
--

LOCK TABLES `order_details` WRITE;
/*!40000 ALTER TABLE `order_details` DISABLE KEYS */;
INSERT INTO `order_details` VALUES (1,1,2,100000.00,0.00,200000.00),(2,3,3,200000.00,0.00,600000.00),(3,7,3,900000.00,0.00,2700000.00),(4,8,2,900000.00,0.00,1800000.00),(5,1,2,100000.00,0.00,200000.00),(6,8,3,900000.00,0.00,2700000.00),(7,5,2,900000.00,0.00,1800000.00),(8,6,1,810000.00,90000.00,810000.00),(9,6,2,810000.00,90000.00,1620000.00),(10,3,1,900000.00,0.00,900000.00),(10,7,1,810000.00,90000.00,810000.00),(11,3,4,810000.00,90000.00,3240000.00),(11,96,1,100000.00,0.00,100000.00);
/*!40000 ALTER TABLE `order_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_promotions`
--

DROP TABLE IF EXISTS `order_promotions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_promotions` (
  `order_promotion_id` bigint NOT NULL AUTO_INCREMENT,
  `promotion_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `min_order_amount` decimal(14,2) NOT NULL,
  `discount_percent` decimal(5,2) NOT NULL,
  `max_discount_amount` decimal(14,2) DEFAULT NULL,
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `status` enum('ACTIVE','INACTIVE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `campaign_id` bigint DEFAULT NULL,
  PRIMARY KEY (`order_promotion_id`),
  KEY `idx_order_promotions_eligibility` (`status`,`start_date`,`end_date`,`min_order_amount`),
  KEY `fk_order_promotions_campaign` (`campaign_id`),
  CONSTRAINT `fk_order_promotions_campaign` FOREIGN KEY (`campaign_id`) REFERENCES `promotion_campaigns` (`campaign_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_order_promotions_cap` CHECK (((`max_discount_amount` is null) or (`max_discount_amount` > 0))),
  CONSTRAINT `chk_order_promotions_dates` CHECK ((`start_date` < `end_date`)),
  CONSTRAINT `chk_order_promotions_min` CHECK ((`min_order_amount` >= 0)),
  CONSTRAINT `chk_order_promotions_percent` CHECK (((`discount_percent` > 0) and (`discount_percent` <= 100)))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_promotions`
--

LOCK TABLES `order_promotions` WRITE;
/*!40000 ALTER TABLE `order_promotions` DISABLE KEYS */;
INSERT INTO `order_promotions` VALUES (1,'Voucher 10% cho đơn từ 1tr đồng','Giảm giá 10% cho đơn hàng từ 1.000.000đ tối đa 50k',1000000.00,10.00,50000.00,'2026-10-03 11:43:00','2027-11-11 11:44:00','INACTIVE',NULL),(2,'Premium','',1000000.00,10.00,50000.00,'2026-11-28 17:43:00','2027-11-25 17:43:00','ACTIVE',1);
/*!40000 ALTER TABLE `order_promotions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL,
  `voucher_id` bigint DEFAULT NULL,
  `order_promotion_id` bigint DEFAULT NULL,
  `total_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `discount_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `order_promotion_name` varchar(200) DEFAULT NULL,
  `order_promotion_percent` decimal(5,2) DEFAULT NULL,
  `order_promotion_discount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `shipping_fee` decimal(14,2) NOT NULL DEFAULT '20000.00',
  `final_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `status` enum('PENDING','CONFIRMED','PROCESSING','SHIPPING','DELIVERED','CANCELLED','RETURNED') NOT NULL DEFAULT 'PENDING',
  `shipping_address` text NOT NULL,
  `sales_channel` enum('WEB','MOBILE','UNKNOWN') NOT NULL DEFAULT 'UNKNOWN',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  KEY `fk_orders_customer` (`customer_id`),
  KEY `fk_orders_voucher` (`voucher_id`),
  KEY `idx_orders_order_promotion` (`order_promotion_id`),
  KEY `idx_orders_sales_channel_created_at` (`sales_channel`,`created_at`),
  CONSTRAINT `fk_orders_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`),
  CONSTRAINT `fk_orders_order_promotion` FOREIGN KEY (`order_promotion_id`) REFERENCES `order_promotions` (`order_promotion_id`),
  CONSTRAINT `fk_orders_voucher` FOREIGN KEY (`voucher_id`) REFERENCES `vouchers` (`voucher_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_orders_discount` CHECK ((`discount_amount` >= 0)),
  CONSTRAINT `chk_orders_final` CHECK ((`final_amount` >= 0)),
  CONSTRAINT `chk_orders_order_promotion_discount` CHECK ((`order_promotion_discount` >= 0)),
  CONSTRAINT `chk_orders_shipping_fee` CHECK ((`shipping_fee` >= 0)),
  CONSTRAINT `chk_orders_total` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,1,NULL,NULL,200000.00,0.00,NULL,NULL,0.00,20000.00,200000.00,'CANCELLED','q2','MOBILE','2026-09-24 11:41:30','2026-11-12 14:01:29'),(2,1,1,NULL,600000.00,90000.00,NULL,NULL,0.00,20000.00,530000.00,'DELIVERED','q2','MOBILE','2026-09-25 08:34:24','2026-11-12 14:01:29'),(3,1,1,NULL,2700000.00,405000.00,NULL,NULL,0.00,20000.00,2315000.00,'DELIVERED','Tòa D1, Vinhomes Q9 TPHCM','MOBILE','2026-09-28 14:30:59','2026-11-12 14:01:29'),(4,1,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,20000.00,1820000.00,'DELIVERED','Tòa D1, Vinhomes Q9 TPHCM','MOBILE','2026-09-30 20:55:34','2026-11-12 14:01:29'),(5,1,NULL,NULL,200000.00,0.00,NULL,NULL,0.00,20000.00,220000.00,'DELIVERED','Tòa D1, Vinhomes Q9 TPHCM','MOBILE','2026-09-30 21:00:07','2026-11-12 14:01:29'),(6,1,1,NULL,2700000.00,405000.00,NULL,NULL,0.00,20000.00,2315000.00,'DELIVERED','Tòa D1, Vinhomes Q9 TPHCM','MOBILE','2026-09-30 21:36:04','2026-11-12 14:01:29'),(7,1,1,1,1800000.00,262500.00,'Voucher 10% cho đơn từ 1tr đồng',10.00,50000.00,20000.00,1507500.00,'DELIVERED','Tòa D1, Vinhomes Q9 TPHCM','MOBILE','2026-10-16 14:07:30','2026-11-12 14:01:29'),(8,3,1,NULL,810000.00,121500.00,NULL,NULL,0.00,20000.00,708500.00,'DELIVERED','q4','MOBILE','2026-10-16 22:41:27','2026-11-12 14:01:29'),(9,1,1,1,1620000.00,235500.00,'Voucher 10% cho đơn từ 1tr đồng',10.00,50000.00,20000.00,1354500.00,'DELIVERED','Số 159 Võ Nguyên Giáp (Xa lộ Hà Nội), P. Thảo Điền, TP. Thủ Đức, TP. HCM.','WEB','2026-10-17 12:25:57','2026-11-12 11:05:27'),(10,1,NULL,1,1710000.00,0.00,'Voucher 10% cho đơn từ 1tr đồng',10.00,50000.00,0.00,1660000.00,'PENDING','Tòa D1, Vinhomes Q9 TPHCM','WEB','2026-11-12 13:34:46','2026-11-12 13:34:46'),(11,1,NULL,1,3340000.00,0.00,'Voucher 10% cho đơn từ 1tr đồng',10.00,50000.00,0.00,3290000.00,'PENDING','Tòa D1, Vinhomes Q9 TPHCM','WEB','2026-11-27 16:24:29','2026-11-27 16:24:29');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `payment_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `payment_method` enum('COD','BANKING','MOMO','VNPAY') NOT NULL,
  `amount` decimal(14,2) NOT NULL,
  `status` enum('PENDING','PAID','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
  `transaction_code` varchar(150) DEFAULT NULL,
  `paid_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_id`),
  KEY `fk_payments_order` (`order_id`),
  CONSTRAINT `fk_payments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_payments_amount` CHECK ((`amount` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_images`
--

DROP TABLE IF EXISTS `product_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_images` (
  `product_image_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `color_id` bigint DEFAULT NULL,
  `image_url` text NOT NULL,
  `is_primary` tinyint(1) NOT NULL DEFAULT '0',
  `display_order` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_image_id`),
  KEY `idx_product_images_product_order` (`product_id`,`display_order`,`product_image_id`),
  KEY `idx_product_images_color` (`color_id`),
  CONSTRAINT `fk_product_images_color` FOREIGN KEY (`color_id`) REFERENCES `colors` (`color_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_product_images_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_product_images_order` CHECK ((`display_order` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_images`
--

LOCK TABLES `product_images` WRITE;
/*!40000 ALTER TABLE `product_images` DISABLE KEYS */;
INSERT INTO `product_images` VALUES (2,2,NULL,'/uploads/products/2/218c37b8-07c6-4331-b6aa-2c95b0baf743.webp',1,0,'2026-09-25 08:21:42'),(3,2,NULL,'/uploads/products/2/e72b2b77-f983-4c78-ab28-689c4e3c9f01.jpg',0,1,'2026-09-25 08:22:00'),(4,1,NULL,'/uploads/products/1/1490a805-41e0-45a0-93d2-a761e9c1c581.webp',1,0,'2026-09-25 14:02:31'),(5,1,NULL,'/uploads/products/1/aff66bf8-36a3-4e7b-bf2e-64b608d323c3.webp',0,1,'2026-09-25 14:03:11'),(6,1,NULL,'/uploads/products/1/e7d0910e-297b-49c6-8462-89699e54ad1d.webp',0,2,'2026-09-25 14:03:19'),(7,3,NULL,'/uploads/products/3/9de2b66f-8a52-46c0-b15f-1f64f9941ee4.webp',1,0,'2026-09-26 11:05:42'),(8,3,NULL,'/uploads/products/3/a7386932-88f9-4f84-a832-8049bd15feaa.webp',0,1,'2026-09-26 11:05:42'),(9,3,NULL,'/uploads/products/3/90871733-3763-4d74-86b8-c8f494653bf3.webp',0,2,'2026-09-26 11:05:42'),(10,3,NULL,'/uploads/products/3/4e6b73d0-e2ec-4c60-a01a-ad0aad560d85.webp',0,3,'2026-09-26 11:05:42'),(14,6,NULL,'/uploads/products/6/9191416e-7180-4440-aa01-8996b277ed37.jpg',1,3,'2026-11-13 15:19:23'),(15,6,NULL,'/uploads/products/6/287278d2-bf84-4be1-8348-02358e511f69.jpg',0,4,'2026-11-13 15:19:23'),(16,6,NULL,'/uploads/products/6/2f3e861a-32d9-4ced-b550-34b2db523879.webp',0,5,'2026-11-13 15:19:52'),(17,6,NULL,'/uploads/products/6/4c0745f2-835a-4773-ada8-9b74aa99095b.webp',0,6,'2026-11-13 15:19:52'),(18,6,NULL,'/uploads/products/6/d853f95e-4c57-4742-9181-6eeac5dfeb1a.webp',0,7,'2026-11-13 15:19:52'),(19,7,NULL,'/uploads/products/7/7ce6437c-ee9e-42d3-8c24-86056640b0eb.webp',1,0,'2026-11-14 14:24:12'),(20,7,NULL,'/uploads/products/7/d6c61f59-69bf-45ef-8058-57fa9509c759.webp',0,1,'2026-11-14 14:24:12'),(21,7,NULL,'/uploads/products/7/c19633f4-4d38-4f2e-bfa2-bce506b62e99.webp',0,2,'2026-11-14 14:24:12'),(22,7,NULL,'/uploads/products/7/54921f6f-ecc9-496d-ba1a-c98019047d28.webp',0,3,'2026-11-14 14:24:12'),(23,8,NULL,'/uploads/products/8/9efbc237-9236-42d7-88c1-b4f53810e7fa.jpg',0,0,'2026-11-14 14:25:47'),(24,8,NULL,'/uploads/products/8/66f07e0f-898e-4438-8c42-feebadf74444.jpg',0,1,'2026-11-14 14:25:47'),(25,8,NULL,'/uploads/products/8/f7b31447-78e7-4c6a-af8d-5ce710d8a9d4.webp',0,2,'2026-11-14 14:25:47'),(26,8,NULL,'/uploads/products/8/dc55b93f-85fe-4bd5-9009-d8cb8d5d8482.webp',1,3,'2026-11-14 14:25:47'),(27,9,NULL,'/uploads/products/9/85e127e1-ae7a-4b5d-b5b6-fbc84e2e9059.webp',1,0,'2026-11-14 14:26:45'),(28,9,NULL,'/uploads/products/9/bd0084b2-2b59-43e7-bbc7-7cac20b8365e.webp',0,1,'2026-11-14 14:26:45'),(29,9,NULL,'/uploads/products/9/d586874d-3f26-422b-9714-5c3fc42f1ece.webp',0,2,'2026-11-14 14:26:45'),(30,9,NULL,'/uploads/products/9/25783c55-bea0-4361-b5d7-cb57ad495efe.webp',0,3,'2026-11-14 14:26:45'),(31,10,NULL,'/uploads/products/10/ac243bde-06cc-4fc2-bf46-3752c3db6995.webp',1,0,'2026-11-14 14:28:41'),(32,10,NULL,'/uploads/products/10/39b5076e-1936-4ddb-bb84-ffa6ca0e9351.webp',0,1,'2026-11-14 14:28:41'),(33,10,NULL,'/uploads/products/10/43b4420b-4278-4319-839e-63ca33138f17.jpg',0,2,'2026-11-14 14:28:41'),(34,10,NULL,'/uploads/products/10/6914233c-7ccc-451e-aa3c-8207660c2db7.webp',0,3,'2026-11-14 14:28:41'),(35,11,4,'/uploads/products/11/85727978-025e-4c28-bf13-314551512f31.jpg',1,0,'2026-11-14 14:34:42'),(36,11,4,'/uploads/products/11/159868ae-528e-4956-bb2d-977a3ad31a8d.jpg',0,1,'2026-11-14 14:34:42'),(37,11,1,'/uploads/products/11/6af30132-4acd-4371-91f0-7d8ac7487bfb.png',0,2,'2026-11-14 14:35:58'),(38,11,3,'/uploads/products/11/20049368-3c74-46b6-8704-951c49cca5d3.png',0,3,'2026-11-14 14:35:58'),(39,12,2,'/uploads/products/12/f8df551e-dc5d-470b-b4d2-47fe61ed1de5.jpg',1,0,'2026-11-14 14:41:24'),(40,12,1,'/uploads/products/12/7cd03f8d-2ed9-4ffd-ac47-07242d8e03de.jpg',0,1,'2026-11-14 14:41:24'),(41,12,4,'/uploads/products/12/6a628fde-5742-4284-8889-cfa738fd63ab.webp',0,2,'2026-11-14 14:41:24'),(42,12,7,'/uploads/products/12/55359732-f11f-48d8-9f8f-70d03bef5015.webp',0,3,'2026-11-14 14:41:24'),(43,12,5,'/uploads/products/12/e096bb84-bd25-43f5-bbed-836208e58764.webp',0,4,'2026-11-14 14:41:24'),(44,13,4,'/uploads/products/13/50e4e248-81b4-4d85-880a-8d1760273fe2.jpg',0,0,'2026-11-14 14:51:08'),(45,13,4,'/uploads/products/13/e429c10f-fd61-4317-aab6-741134a300d7.jpg',0,1,'2026-11-14 14:51:08'),(46,13,1,'/uploads/products/13/8ab9fdf2-abf2-48af-9610-5afe3cdcd9cb.webp',1,2,'2026-11-14 14:51:08'),(47,14,NULL,'/uploads/products/14/d93e7d6d-0956-4a36-8840-ecd0c3807563.webp',0,0,'2026-11-14 14:55:30'),(48,14,NULL,'/uploads/products/14/00b7f10e-b54a-44c3-aed9-3ff513c75357.webp',0,1,'2026-11-14 14:55:30'),(49,14,NULL,'/uploads/products/14/9bcb547f-5dcc-40ac-9345-2f00c86b8c65.webp',0,2,'2026-11-14 14:55:30'),(50,14,NULL,'/uploads/products/14/8d9382bb-6146-42f5-a192-a5f062357b46.webp',1,3,'2026-11-14 14:55:30'),(51,15,NULL,'/uploads/products/15/ad281b41-fa9b-4c0f-ae12-336702b2e6d4.jpg',1,0,'2026-11-14 15:49:49'),(52,15,NULL,'/uploads/products/15/714313ed-a455-4588-9546-21b17a5a82f1.jpg',0,1,'2026-11-14 15:49:49'),(53,15,NULL,'/uploads/products/15/1ae1fc23-f125-426b-a437-01eba3695d31.jpg',0,2,'2026-11-14 15:49:49'),(54,15,NULL,'/uploads/products/15/7b1c0a7e-3527-463a-abef-127b3ff6e572.jpg',0,3,'2026-11-14 15:49:49'),(55,16,NULL,'/uploads/products/16/16545a8e-6291-420a-a7a8-43a916c3a8ec.webp',1,0,'2026-11-14 15:51:24'),(56,16,NULL,'/uploads/products/16/19663523-d7e0-4263-ba45-c9688b7bb374.webp',0,1,'2026-11-14 15:51:24'),(57,16,NULL,'/uploads/products/16/fb47650f-11d0-4158-8121-52f09614aaf5.webp',0,2,'2026-11-14 15:51:24'),(58,17,NULL,'/uploads/products/17/8a5734d0-bcb1-4860-be43-6c71eb70c441.jpg',1,0,'2026-11-23 16:58:31'),(59,17,NULL,'/uploads/products/17/2bb71e78-ac74-4c74-850a-996d3c14e7dd.webp',0,1,'2026-11-23 16:58:31'),(60,17,NULL,'/uploads/products/17/da1c24e4-32b2-43cd-b335-5194733092c4.webp',0,2,'2026-11-23 16:58:31'),(61,18,NULL,'/uploads/products/18/1407006c-3eab-4d64-a2b7-46ffd8c6f5a1.png',1,0,'2026-11-23 17:00:30'),(62,18,NULL,'/uploads/products/18/b1266db2-1a76-4154-91e7-52c4390144c2.png',0,1,'2026-11-23 17:00:30'),(63,18,NULL,'/uploads/products/18/7e251bbd-cfa3-4c48-841e-d8bf7ee06fe4.png',0,2,'2026-11-23 17:00:31'),(64,19,NULL,'/uploads/products/19/c882babb-40b8-4e68-b447-a741678d01ad.webp',1,0,'2026-11-23 17:02:20'),(65,19,NULL,'/uploads/products/19/ca2d4466-87db-45ee-8396-0e311ab6f596.webp',0,1,'2026-11-23 17:02:20'),(66,19,NULL,'/uploads/products/19/43ce42a3-630c-4d01-89d0-0f64cfef46de.webp',0,2,'2026-11-23 17:02:20');
/*!40000 ALTER TABLE `product_images` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_variants`
--

DROP TABLE IF EXISTS `product_variants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_variants` (
  `variant_id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `size_id` bigint NOT NULL,
  `color_id` bigint NOT NULL,
  `sku` varchar(100) NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`variant_id`),
  UNIQUE KEY `sku` (`sku`),
  UNIQUE KEY `uq_product_size_color` (`product_id`,`size_id`,`color_id`),
  KEY `fk_variants_size` (`size_id`),
  KEY `fk_variants_color` (`color_id`),
  CONSTRAINT `fk_variants_color` FOREIGN KEY (`color_id`) REFERENCES `colors` (`color_id`),
  CONSTRAINT `fk_variants_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_variants_size` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`size_id`),
  CONSTRAINT `chk_variants_price` CHECK ((`price` >= 0)),
  CONSTRAINT `chk_variants_quantity` CHECK ((`quantity` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=98 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_variants`
--

LOCK TABLES `product_variants` WRITE;
/*!40000 ALTER TABLE `product_variants` DISABLE KEYS */;
INSERT INTO `product_variants` VALUES (1,1,3,5,'2',100000.00,318,'ACTIVE'),(2,1,4,5,'3',100000.00,10000,'ACTIVE'),(3,2,3,4,'1',900000.00,1992,'ACTIVE'),(4,2,1,2,'SP-2-S1-C2',900000.00,0,'ACTIVE'),(5,2,2,5,'SP-2-S2-C5',900000.00,9998,'ACTIVE'),(6,3,4,2,'SP-3-S4-C2',900000.00,9997,'ACTIVE'),(7,3,3,2,'SP-3-S3-C2',900000.00,9996,'ACTIVE'),(8,3,2,2,'SP-3-S2-C2',900000.00,9995,'ACTIVE'),(9,3,5,2,'SP-3-S5-C2',900000.00,0,'ACTIVE'),(10,3,4,5,'SP-3-S4-C5',900000.00,0,'ACTIVE'),(11,3,3,5,'SP-3-S3-C5',900000.00,10000,'ACTIVE'),(12,3,2,5,'SP-3-S2-C5',900000.00,0,'ACTIVE'),(13,3,5,5,'SP-3-S5-C5',900000.00,0,'ACTIVE'),(14,3,1,5,'SP-3-S1-C5',900000.00,0,'ACTIVE'),(15,3,1,2,'SP-3-S1-C2',900000.00,0,'ACTIVE'),(16,4,4,4,'SP01-L-Đen',350000.00,10000,'ACTIVE'),(17,4,3,4,'SP01-M-Đen',350000.00,0,'ACTIVE'),(18,4,2,1,'SP01-S-Đỏ',350000.00,0,'ACTIVE'),(19,5,4,1,'SP02-L-Đỏ',450000.00,0,'ACTIVE'),(20,5,3,1,'SP02-M-Đỏ',450000.00,0,'ACTIVE'),(21,6,4,5,'SP-6-S4-C5',800000.00,20000,'ACTIVE'),(22,6,3,5,'SP-6-S3-C5',800000.00,10000,'ACTIVE'),(23,6,2,5,'SP-6-S2-C5',800000.00,10000,'ACTIVE'),(24,6,5,5,'SP-6-S5-C5',800000.00,0,'ACTIVE'),(25,6,1,5,'SP-6-S1-C5',800000.00,0,'ACTIVE'),(26,6,6,5,'SP-6-S6-C5',800000.00,0,'ACTIVE'),(27,7,2,4,'SP-7-S2-C4',750000.00,0,'ACTIVE'),(28,7,3,4,'SP-7-S3-C4',750000.00,10000,'ACTIVE'),(29,7,4,4,'SP-7-S4-C4',750000.00,20000,'ACTIVE'),(30,7,5,4,'SP-7-S5-C4',750000.00,0,'ACTIVE'),(31,7,2,5,'SP-7-S2-C5',750000.00,0,'ACTIVE'),(32,7,3,5,'SP-7-S3-C5',750000.00,0,'ACTIVE'),(33,7,4,5,'SP-7-S4-C5',750000.00,10000,'ACTIVE'),(34,7,5,5,'SP-7-S5-C5',750000.00,0,'ACTIVE'),(35,8,2,4,'SP-8-S2-C4',1200000.00,0,'ACTIVE'),(36,8,3,4,'SP-8-S3-C4',1200000.00,0,'ACTIVE'),(37,8,4,4,'SP-8-S4-C4',1200000.00,10000,'ACTIVE'),(38,8,5,4,'SP-8-S5-C4',1200000.00,0,'ACTIVE'),(39,8,2,5,'SP-8-S2-C5',1200000.00,0,'ACTIVE'),(40,8,3,5,'SP-8-S3-C5',1200000.00,0,'ACTIVE'),(41,8,4,5,'SP-8-S4-C5',1200000.00,0,'ACTIVE'),(42,8,5,5,'SP-8-S5-C5',1200000.00,0,'ACTIVE'),(43,9,2,2,'SP-9-S2-C2',1500000.00,0,'ACTIVE'),(44,9,3,2,'SP-9-S3-C2',1500000.00,0,'ACTIVE'),(45,9,4,2,'SP-9-S4-C2',1500000.00,0,'ACTIVE'),(46,9,5,2,'SP-9-S5-C2',1500000.00,0,'ACTIVE'),(47,9,2,4,'SP-9-S2-C4',1500000.00,0,'ACTIVE'),(48,9,3,4,'SP-9-S3-C4',1500000.00,10000,'ACTIVE'),(49,9,4,4,'SP-9-S4-C4',1500000.00,0,'ACTIVE'),(50,9,5,4,'SP-9-S5-C4',1500000.00,0,'ACTIVE'),(51,10,2,1,'SP-10-S2-C1',900000.00,0,'ACTIVE'),(52,10,3,1,'SP-10-S3-C1',900000.00,0,'ACTIVE'),(53,10,4,1,'SP-10-S4-C1',900000.00,0,'ACTIVE'),(54,10,5,1,'SP-10-S5-C1',900000.00,0,'ACTIVE'),(55,10,2,4,'SP-10-S2-C4',900000.00,0,'ACTIVE'),(56,10,3,4,'SP-10-S3-C4',900000.00,0,'ACTIVE'),(57,10,4,4,'SP-10-S4-C4',900000.00,10000,'ACTIVE'),(58,10,5,4,'SP-10-S5-C4',900000.00,0,'ACTIVE'),(59,11,7,5,'SP-11-S7-C5',4000000.00,0,'ACTIVE'),(60,11,8,5,'SP-11-S8-C5',4000000.00,0,'ACTIVE'),(61,11,9,5,'SP-11-S9-C5',4000000.00,0,'ACTIVE'),(62,11,10,5,'SP-11-S10-C5',4000000.00,0,'ACTIVE'),(63,11,7,4,'SP-11-S7-C4',4000000.00,0,'ACTIVE'),(64,11,8,4,'SP-11-S8-C4',4000000.00,10000,'ACTIVE'),(65,11,9,4,'SP-11-S9-C4',4000000.00,0,'ACTIVE'),(66,11,10,4,'SP-11-S10-C4',4000000.00,0,'ACTIVE'),(67,12,7,5,'SP-12-S7-C5',3000000.00,10000,'ACTIVE'),(68,12,8,5,'SP-12-S8-C5',3000000.00,0,'ACTIVE'),(69,12,9,5,'SP-12-S9-C5',3000000.00,10000,'ACTIVE'),(70,12,10,5,'SP-12-S10-C5',3000000.00,0,'ACTIVE'),(71,12,7,3,'SP-12-S7-C3',3000000.00,10000,'ACTIVE'),(72,12,8,3,'SP-12-S8-C3',3000000.00,10000,'ACTIVE'),(73,12,9,3,'SP-12-S9-C3',3000000.00,0,'ACTIVE'),(74,12,10,3,'SP-12-S10-C3',3000000.00,0,'ACTIVE'),(75,13,7,5,'SP-13-S7-C5',2000000.00,0,'ACTIVE'),(76,13,8,5,'SP-13-S8-C5',2000000.00,0,'ACTIVE'),(77,13,9,5,'SP-13-S9-C5',2000000.00,0,'ACTIVE'),(78,13,10,5,'SP-13-S10-C5',2000000.00,0,'ACTIVE'),(79,13,7,1,'SP-13-S7-C1',2000000.00,10000,'ACTIVE'),(80,13,8,1,'SP-13-S8-C1',2000000.00,0,'ACTIVE'),(81,13,9,1,'SP-13-S9-C1',2000000.00,0,'ACTIVE'),(82,13,10,1,'SP-13-S10-C1',2000000.00,0,'ACTIVE'),(83,14,7,4,'SP-14-S7-C4',1600000.00,10000,'ACTIVE'),(84,14,8,4,'SP-14-S8-C4',1600000.00,10000,'ACTIVE'),(85,14,9,4,'SP-14-S9-C4',1600000.00,0,'ACTIVE'),(86,14,10,4,'SP-14-S10-C4',1600000.00,0,'ACTIVE'),(87,14,7,5,'SP-14-S7-C5',1600000.00,0,'ACTIVE'),(88,14,8,5,'SP-14-S8-C5',1600000.00,10000,'ACTIVE'),(89,14,9,5,'SP-14-S9-C5',1600000.00,0,'ACTIVE'),(90,14,10,5,'SP-14-S10-C5',1600000.00,0,'ACTIVE'),(91,17,4,4,'SP-17-S4-C4',2000000.00,10000,'ACTIVE'),(92,19,4,8,'SP-19-S4-C8',2000000.00,10000,'ACTIVE'),(93,16,4,2,'SP-16-S4-C2',700000.00,10000,'ACTIVE'),(94,15,4,5,'SP-15-S4-C5',1000000.00,10000,'ACTIVE'),(95,18,4,5,'SP-18-S4-C5',100000.00,10000,'ACTIVE'),(96,18,3,5,'SP-18-S3-C5',100000.00,9999,'ACTIVE'),(97,18,2,5,'SP-18-S2-C5',100000.00,0,'ACTIVE');
/*!40000 ALTER TABLE `product_variants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `product_id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint DEFAULT NULL,
  `product_name` varchar(200) NOT NULL,
  `description` text,
  `price` decimal(12,2) NOT NULL,
  `img_url` text,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_id`),
  CONSTRAINT `chk_products_price` CHECK ((`price` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,2,'OVERHEAT STICKER KNIT SHORT','Material:\r\nAngora Blend\r\n\r\nStyle:\r\nShort\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you',800000.00,'/uploads/products/1/1490a805-41e0-45a0-93d2-a761e9c1c581.webp','ACTIVE','2026-09-19 22:08:06','2026-09-25 14:18:03'),(2,2,'Quần đùi nam','Material:\r\nDenim\r\n\r\nStyle:\r\nShort\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you\r\n\r\n ',900000.00,'/uploads/products/2/218c37b8-07c6-4331-b6aa-2c95b0baf743.webp','ACTIVE','2026-09-25 08:21:42','2026-09-25 14:18:14'),(3,1,'CHECKER STATE JERSEY','Material:\r\nPolyester\r\n\r\nStyle:\r\nJersey\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you',900000.00,'/uploads/products/3/9de2b66f-8a52-46c0-b15f-1f64f9941ee4.webp','ACTIVE','2026-09-26 11:05:42','2026-09-26 11:05:42'),(4,1,'Áo sơ mi Oxford Lauriel','Chất liệu cotton cao cấp, thoáng mát',350000.00,NULL,'INACTIVE','2026-11-13 13:20:45','2026-11-13 13:20:56'),(5,2,'Quần tây âu Slimfit','Form dáng chuẩn, co giãn nhẹ',450000.00,NULL,'INACTIVE','2026-11-13 13:20:45','2026-11-13 13:20:54'),(6,1,'98 STRIPES KNIT POLO','Material:\r\nWool\r\n\r\nStyle:\r\nRegular\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you',800000.00,'/uploads/products/6/9191416e-7180-4440-aa01-8996b277ed37.jpg','ACTIVE','2026-11-13 15:19:22','2026-11-13 15:19:38'),(7,1,'MONOGRAM STRIPES POLO','Material:\r\n\r\n87% Cotton\r\n10% Polyester\r\n3% Spandex\r\nStyle:\r\nRegular\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you',750000.00,'/uploads/products/7/7ce6437c-ee9e-42d3-8c24-86056640b0eb.webp','ACTIVE','2026-11-14 14:24:12','2026-11-14 14:24:12'),(8,2,'IN THE MATRIX PANT','Material:\r\nRibbed fleece\r\n\r\nStyle:\r\nWide-Leg\r\n\r\nCare Instructions:\r\nWash with non-bleach detergent\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\n\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\n\r\nAbsolutely do not iron on the print!\r\n\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you.',1200000.00,'/uploads/products/8/dc55b93f-85fe-4bd5-9009-d8cb8d5d8482.webp','ACTIVE','2026-11-14 14:25:47','2026-11-14 14:51:50'),(9,2,'DIRTY WASH BALLOON JEANS','Material:\r\nDenim\r\n\r\nStyle:\r\nJeans\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you',1500000.00,'/uploads/products/9/85e127e1-ae7a-4b5d-b5b6-fbc84e2e9059.webp','ACTIVE','2026-11-14 14:26:45','2026-11-14 14:26:45'),(10,1,'CRIMSON STRIPES KNIT POLO','Material:\r\nWool\r\n\r\nStyle:\r\nRegular\r\n\r\nMikenco’s Tips for Keeping Clothes Looking New:\r\n\r\nHand wash if possible (this is great for your clothes; however, if you’re short on time, you can machine wash on a gentle cycle at a temperature no higher than 35°C).\r\nAlways turn clothes inside out when washing to prevent friction with other items that can damage prints and effects.\r\nAbsolutely do not iron on the print!\r\nMikenco offers exchanges within one week (for unwashed items with original tags) and a one-month warranty for any manufacturing defects. Thank you',900000.00,'/uploads/products/10/ac243bde-06cc-4fc2-bf46-3752c3db6995.webp','ACTIVE','2026-11-14 14:28:41','2026-11-14 14:28:41'),(11,3,'Giày Adizero EVO SL','Giày lấy cảm hứng từ tốc độ, thiết kế cho văn hóa năng động.',4000000.00,'/uploads/products/11/85727978-025e-4c28-bf13-314551512f31.jpg','ACTIVE','2026-11-14 14:34:42','2026-11-14 14:34:42'),(12,3,'MEXICO 66 SLIP-ON','Giày MEXICO 66™ SLIP-ON giữ nguyên thiết kế biểu tượng của MEXICO 66™, đồng thời giới thiệu thân giày bằng da lộn và thiết kế xỏ chân tiện lợi. Kết cấu được chải mềm mại tạo ra những bóng mờ tinh tế, mang lại chiều sâu và vẻ tinh tế cho kiểu dáng cổ điển. Thiết kế xỏ chân tối giản kết hợp một dải thun ở mu bàn chân, được thiết kế để vừa vặn và dễ mang.\r\n\r\n・Đệm lót giày dự phòng có lông giả đi kèm\r\n\r\nHƯỚNG DẪN CHĂM SÓC\r\n\r\n- Chúng tôi gợi ý bạn nên làm sạch giày Onitsuka Tiger của mình bằng dung dịch vệ sinh giày và vải/bàn chải mềm, hoặc làm sạch bề mặt bằng nước lạnh và chất tẩy rửa nhẹ.\r\n- Tránh bảo quản giày Onitsuka Tiger của bạn trong môi trường quá nóng hoặc dưới ánh nắng trực tiếp.\r\n- Không sử dụng máy giặt hoặc máy sấy để làm sạch giày Onitsuka Tiger của bạn.\r\n\r\nVẬT LIỆU TỰ NHIÊN VÀ DA LỘN TỔNG HỢP\r\n\r\nVật liệu tự nhiên và da lộn tổng hợp được sử dụng trong đôi giày Onitsuka Tiger này, do đó màu sắc có thể phai, lem hoặc chuyển màu, đặc biệt khi ẩm ướt.',3000000.00,'/uploads/products/12/f8df551e-dc5d-470b-b4d2-47fe61ed1de5.jpg','ACTIVE','2026-11-14 14:41:24','2026-11-14 14:41:24'),(13,3,'Giày Sneaker Daily Active Trắng Đỏ Nam Nữ','Nền trắng gọn mắt, sắc đỏ tạo điểm nhấn\r\nDaily Active Trắng Đỏ là mẫu sneaker dành cho nam và nữ, sử dụng tông trắng làm chủ đạo kết hợp chi tiết đỏ để tạo nét trẻ trung hơn cho tổng thể. Đây là cách phối phù hợp với người thích một đôi giày dễ kết hợp nhưng không quá đơn điệu.\r\n\r\nMột cách phối sáng và dễ nhận diện\r\nSự kết hợp giữa nền trắng và chi tiết đỏ giúp Daily Active tạo điểm nhấn rõ nhưng vẫn giữ tổng thể gọn. Màu sắc này phù hợp với nhiều cách mặc trẻ, từ đơn giản hằng ngày đến những bộ trang phục năng động hơn.\r\n\r\nTrắng làm tông chủ đạo\r\nGam trắng tạo cảm giác sáng và giúp đôi giày dễ kết hợp với nhiều màu trang phục quen thuộc.\r\nĐỏ tạo điểm nhấn\r\nChi tiết đỏ giúp thiết kế có nét riêng hơn mà không làm tổng thể trở nên quá nhiều màu.',2000000.00,'/uploads/products/13/8ab9fdf2-abf2-48af-9610-5afe3cdcd9cb.webp','ACTIVE','2026-11-14 14:51:08','2026-11-14 14:51:16'),(14,3,'Dép Adidas Slide Lightblaze','Chất liệu:\r\nChất liệu tổng hợp\r\nSize giày/dép:\r\n43\r\nGiới tính:\r\nUnisex\r\nMàu sắc:\r\nĐen',1600000.00,'/uploads/products/14/8d9382bb-6146-42f5-a192-a5f062357b46.webp','ACTIVE','2026-11-14 14:55:30','2026-11-14 14:55:36'),(15,4,'Mũ Ventura Retro Trucker TaylorMade','Ventura Retro Trucker Hat là sự tri ân đầy tự hào dành cho di sản của TaylorMade, khi tái hiện biểu tượng logo cổ điển từ những ngày hãng cho ra đời chiếc gậy metalwood đầu tiên năm 1979 – dấu mốc thay đổi lịch sử hiệu suất golf.\r\n\r\nTính năng nổi bật:\r\n\r\nCấu trúc chắc chắn: Thiết kế có khung cố định, giữ phom chuẩn trong suốt quá trình sử dụng.\r\n\r\nĐóng/mở linh hoạt: Trang bị khóa Snapback dễ dàng điều chỉnh kích cỡ tùy ý.\r\n\r\nMặt lưới thoáng khí: Phần sau mũ là lưới mesh, mang lại sự mát mẻ và thoải mái tối ưu khi vận động ngoài trời.\r\n\r\nLogo cổ điển: Miếng vá logo TaylorMade mặt trước tạo điểm nhấn hoài cổ đầy cuốn hút.\r\n\r\nChất liệu cao cấp:\r\n\r\n60% Cotton\r\n\r\n40% Polyester\r\n\r\nVentura Retro Trucker Hat – Kết nối quá khứ huy hoàng với hiện tại rực rỡ, dành cho những golfer yêu phong cách cá tính và giá trị lịch sử golf.',1000000.00,'/uploads/products/15/ad281b41-fa9b-4c0f-ae12-336702b2e6d4.jpg','ACTIVE','2026-11-14 15:49:49','2026-11-14 15:49:49'),(16,4,'Nón Lưỡi Trai - NE Patch Trucker 9FORTY A-FRAME TRUCKER New Era','NEW ERA – BIỂU TƯỢNG STREETSTYLE TOÀN CẦU\r\n\r\nNew Era là thương hiệu thời trang và phụ kiện nổi tiếng của Mỹ, gắn liền với văn hóa thể thao và phong cách đường phố. Được thành lập vào năm 1920, New Era không chỉ là biểu tượng của những chiếc mũ snapback 59FIFTY huyền thoại mà còn mang đến các thiết kế thời trang năng động, cá tính, phù hợp với tinh thần tự do và sáng tạo của giới trẻ trên toàn thế giới.',700000.00,'/uploads/products/16/16545a8e-6291-420a-a7a8-43a916c3a8ec.webp','ACTIVE','2026-11-14 15:51:24','2026-11-14 15:51:24'),(17,5,'Túi đeo vai phom chữ nhật Janie Crystal','Mang vẻ đẹp lộng lẫy và sang trọng, túi đeo vai Janie màu đen được chế tác từ chất liệu da lộn, nổi bật với những viên pha lê đa kích thước đính tinh xảo trên bề mặt tạo hiệu ứng lấp lánh đầy cuốn hút. Thiết kế phom chữ nhật gọn gàng kết hợp quai đeo đơn có thể điều chỉnh và khóa kéo phía trên mang đến sự tiện lợi mà vẫn giữ trọn nét thanh lịch. Với sắc đen cổ điển cùng những điểm nhấn bắt sáng ấn tượng, chiếc túi sẽ trở thành phụ kiện nổi bật để hoàn thiện những bản phối dự tiệc và các dịp đặc biệt.',2000000.00,'/uploads/products/17/8a5734d0-bcb1-4860-be43-6c71eb70c441.jpg','ACTIVE','2026-11-23 16:58:31','2026-11-23 16:58:31'),(18,5,'Vỏ Nhẫn Kim Cương Tự Nhiên','',100000.00,'/uploads/products/18/1407006c-3eab-4d64-a2b7-46ffd8c6f5a1.png','ACTIVE','2026-11-23 17:00:30','2026-11-23 17:00:31'),(19,5,'Túi xách hình bán nguyệt Janie','Tỏa sáng với vẻ đẹp sang trọng và nữ tính, túi xách Janie ánh vàng hồng gây ấn tượng với bề mặt kim loại chần bông lấp lánh tạo nên hiệu ứng ánh sáng cuốn hút trong từng chuyển động. Thiết kế khóa kéo hai chiều mang đến sự tiện lợi, trong khi quai xách tạo hình chiếc nơ đặc trưng góp phần hoàn thiện diện mạo duyên dáng. Khi kết hợp cùng những chiếc đầm tối giản hoặc trang phục buổi tối có thiết kế tinh tế, chiếc túi trở thành điểm nhấn nổi bật mang đến vẻ đẹp lộng lẫy.',2000000.00,'/uploads/products/19/c882babb-40b8-4e68-b447-a741678d01ad.webp','ACTIVE','2026-11-23 17:02:19','2026-11-23 17:02:20');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promotion_campaigns`
--

DROP TABLE IF EXISTS `promotion_campaigns`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotion_campaigns` (
  `campaign_id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL,
  `name` varchar(200) NOT NULL,
  `created_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `status` varchar(20) NOT NULL,
  PRIMARY KEY (`campaign_id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotion_campaigns`
--

LOCK TABLES `promotion_campaigns` WRITE;
/*!40000 ALTER TABLE `promotion_campaigns` DISABLE KEYS */;
INSERT INTO `promotion_campaigns` VALUES (1,'1','SALE THÁNG 12','2026-11-28 17:20:00','2026-12-31 17:20:00','ACTIVE'),(2,'CTKM-261128-001','SALE THÁNG 11','2026-11-28 17:36:00','2026-12-31 17:36:00','ACTIVE');
/*!40000 ALTER TABLE `promotion_campaigns` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promotion_products`
--

DROP TABLE IF EXISTS `promotion_products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotion_products` (
  `promotion_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  PRIMARY KEY (`promotion_id`,`product_id`),
  KEY `fk_promotion_products_product` (`product_id`),
  CONSTRAINT `fk_promotion_products_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_promotion_products_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotion_products`
--

LOCK TABLES `promotion_products` WRITE;
/*!40000 ALTER TABLE `promotion_products` DISABLE KEYS */;
INSERT INTO `promotion_products` VALUES (1,1),(3,1),(1,2),(3,2),(1,3),(3,3),(1,6),(3,6),(1,7),(3,7),(1,8),(3,8),(1,9),(3,9),(1,10),(3,10),(3,11),(1,12),(3,12),(1,13),(3,13),(3,14),(1,15),(3,15),(3,16),(3,17),(3,18),(3,19);
/*!40000 ALTER TABLE `promotion_products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promotion_variants`
--

DROP TABLE IF EXISTS `promotion_variants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotion_variants` (
  `promotion_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  PRIMARY KEY (`promotion_id`,`variant_id`),
  KEY `idx_promotion_variants_variant` (`variant_id`),
  CONSTRAINT `fk_promotion_variants_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_promotion_variants_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotion_variants`
--

LOCK TABLES `promotion_variants` WRITE;
/*!40000 ALTER TABLE `promotion_variants` DISABLE KEYS */;
INSERT INTO `promotion_variants` VALUES (1,1),(1,2);
/*!40000 ALTER TABLE `promotion_variants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promotions`
--

DROP TABLE IF EXISTS `promotions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotions` (
  `promotion_id` bigint NOT NULL AUTO_INCREMENT,
  `promotion_name` varchar(200) NOT NULL,
  `description` text,
  `discount_percent` decimal(5,2) NOT NULL,
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `campaign_id` bigint DEFAULT NULL,
  PRIMARY KEY (`promotion_id`),
  KEY `fk_promotions_campaign` (`campaign_id`),
  CONSTRAINT `fk_promotions_campaign` FOREIGN KEY (`campaign_id`) REFERENCES `promotion_campaigns` (`campaign_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_promotions_date` CHECK ((`end_date` > `start_date`)),
  CONSTRAINT `chk_promotions_discount` CHECK (((`discount_percent` >= 0) and (`discount_percent` <= 100)))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotions`
--

LOCK TABLES `promotions` WRITE;
/*!40000 ALTER TABLE `promotions` DISABLE KEYS */;
INSERT INTO `promotions` VALUES (1,'Black Fridays','',10.00,'2026-09-24 11:40:00','2026-12-01 23:59:59','INACTIVE',NULL),(2,'Black Fridays','',10.00,'2026-11-28 17:37:00','2026-12-31 17:37:00','ACTIVE',1),(3,'Black Fridays','',10.00,'2026-11-28 17:44:00','2026-11-29 17:44:00','ACTIVE',2);
/*!40000 ALTER TABLE `promotions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase_receipt_details`
--

DROP TABLE IF EXISTS `purchase_receipt_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase_receipt_details` (
  `receipt_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `subtotal` decimal(14,2) NOT NULL,
  PRIMARY KEY (`receipt_id`,`variant_id`),
  KEY `fk_receipt_details_variant` (`variant_id`),
  CONSTRAINT `fk_receipt_details_receipt` FOREIGN KEY (`receipt_id`) REFERENCES `purchase_receipts` (`receipt_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_receipt_details_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`),
  CONSTRAINT `chk_receipt_details_price` CHECK ((`unit_price` >= 0)),
  CONSTRAINT `chk_receipt_details_quantity` CHECK ((`quantity` > 0)),
  CONSTRAINT `chk_receipt_details_subtotal` CHECK ((`subtotal` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_receipt_details`
--

LOCK TABLES `purchase_receipt_details` WRITE;
/*!40000 ALTER TABLE `purchase_receipt_details` DISABLE KEYS */;
INSERT INTO `purchase_receipt_details` VALUES (1,1,100,60000.00,6000000.00),(4,1,10,200000.00,2000000.00),(5,1,10,200000.00,2000000.00),(6,1,100,200000.00,20000000.00),(7,1,100,200000.00,20000000.00),(8,3,2000,200000.00,400000000.00),(10,5,10000,600000.00,6000000000.00),(13,6,10000,900000.00,9000000000.00),(13,7,10000,900000.00,9000000000.00),(13,8,10000,900000.00,9000000000.00),(15,21,10000,400000.00,4000000000.00),(15,22,10000,400000.00,4000000000.00),(15,23,10000,400000.00,4000000000.00),(21,28,10000,1000000.00,10000000000.00),(21,29,10000,1000000.00,10000000000.00),(21,33,10000,1000000.00,10000000000.00),(22,2,10000,800000.00,8000000000.00),(22,11,10000,900000.00,9000000000.00),(22,16,10000,350000.00,3500000000.00),(22,21,10000,800000.00,8000000000.00),(22,29,10000,750000.00,7500000000.00),(22,48,10000,1500000.00,15000000000.00),(22,57,10000,900000.00,9000000000.00),(22,64,10000,4000000.00,40000000000.00),(22,79,10000,2000000.00,20000000000.00),(22,83,10000,1600000.00,16000000000.00),(22,84,10000,1600000.00,16000000000.00),(22,88,10000,1600000.00,16000000000.00),(23,37,10000,1200000.00,12000000000.00),(23,67,10000,3000000.00,30000000000.00),(23,69,10000,3000000.00,30000000000.00),(23,71,10000,3000000.00,30000000000.00),(23,72,10000,3000000.00,30000000000.00),(23,91,10000,2000000.00,20000000000.00),(23,92,10000,2000000.00,20000000000.00),(23,93,10000,700000.00,7000000000.00),(23,94,10000,1000000.00,10000000000.00),(24,95,10000,1000000.00,10000000000.00),(24,96,10000,1000000.00,10000000000.00);
/*!40000 ALTER TABLE `purchase_receipt_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase_receipts`
--

DROP TABLE IF EXISTS `purchase_receipts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase_receipts` (
  `receipt_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `total_amount` decimal(14,2) NOT NULL DEFAULT '0.00',
  `status` enum('DRAFT','COMPLETED','CANCELLED') NOT NULL DEFAULT 'DRAFT',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`receipt_id`),
  KEY `fk_receipts_supplier` (`supplier_id`),
  KEY `fk_receipts_user` (`user_id`),
  CONSTRAINT `fk_receipts_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`),
  CONSTRAINT `fk_receipts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_receipts_total` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_receipts`
--

LOCK TABLES `purchase_receipts` WRITE;
/*!40000 ALTER TABLE `purchase_receipts` DISABLE KEYS */;
INSERT INTO `purchase_receipts` VALUES (1,1,2,6000000.00,'COMPLETED','2026-09-19 22:16:14'),(2,1,2,0.00,'CANCELLED','2026-09-24 11:38:32'),(3,2,2,0.00,'CANCELLED','2026-09-24 11:39:05'),(4,2,2,2000000.00,'COMPLETED','2026-09-25 08:22:45'),(5,2,2,2000000.00,'COMPLETED','2026-09-25 08:24:16'),(6,2,2,20000000.00,'COMPLETED','2026-09-25 08:30:16'),(7,2,2,20000000.00,'COMPLETED','2026-09-25 08:32:46'),(8,2,2,400000000.00,'COMPLETED','2026-09-25 08:33:33'),(9,2,2,0.00,'CANCELLED','2026-09-25 14:26:51'),(10,2,2,6000000000.00,'COMPLETED','2026-09-25 14:57:51'),(11,2,2,0.00,'CANCELLED','2026-09-28 13:20:12'),(12,2,2,0.00,'CANCELLED','2026-09-28 13:34:53'),(13,2,2,27000000000.00,'COMPLETED','2026-09-28 14:17:06'),(14,2,2,0.00,'CANCELLED','2026-09-28 14:38:32'),(15,2,2,12000000000.00,'COMPLETED','2026-11-13 15:21:03'),(16,2,2,0.00,'CANCELLED','2026-11-14 14:41:51'),(17,2,2,0.00,'CANCELLED','2026-11-14 14:42:35'),(18,2,2,0.00,'CANCELLED','2026-11-14 14:44:18'),(19,2,2,0.00,'CANCELLED','2026-11-14 15:11:28'),(20,2,2,0.00,'CANCELLED','2026-11-14 15:57:01'),(21,2,2,30000000000.00,'COMPLETED','2026-11-14 15:57:36'),(22,1,2,168000000000.00,'COMPLETED','2026-11-23 17:04:07'),(23,2,2,189000000000.00,'COMPLETED','2026-11-23 17:07:48'),(24,1,2,20000000000.00,'COMPLETED','2026-11-23 17:10:15');
/*!40000 ALTER TABLE `purchase_receipts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) NOT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `role_name` (`role_name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN'),(3,'CUSTOMER'),(2,'STAFF'),(4,'SUPER_ADMIN');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sizes`
--

DROP TABLE IF EXISTS `sizes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sizes` (
  `size_id` bigint NOT NULL AUTO_INCREMENT,
  `size_name` varchar(20) NOT NULL,
  PRIMARY KEY (`size_id`),
  UNIQUE KEY `size_name` (`size_name`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sizes`
--

LOCK TABLES `sizes` WRITE;
/*!40000 ALTER TABLE `sizes` DISABLE KEYS */;
INSERT INTO `sizes` VALUES (7,'40'),(8,'41'),(9,'42'),(10,'43'),(11,'44'),(4,'L'),(3,'M'),(2,'S'),(5,'XL'),(1,'XS'),(6,'XXL');
/*!40000 ALTER TABLE `sizes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `suppliers`
--

DROP TABLE IF EXISTS `suppliers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `suppliers` (
  `supplier_id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_name` varchar(200) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `address` text,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`supplier_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `suppliers`
--

LOCK TABLES `suppliers` WRITE;
/*!40000 ALTER TABLE `suppliers` DISABLE KEYS */;
INSERT INTO `suppliers` VALUES (1,'MUJI','0123456789','muji@gmail.com','Go Vap, TpHCM','ACTIVE','2026-09-19 22:16:07'),(2,'MIKENCO','0935991480','MIKENCO@gmail.com','Go Vap, TpHCM\r\nQ5, TPHCM','ACTIVE','2026-09-24 11:38:54'),(3,'ADIDAS','0935991480','ABC@gmail.com','Go Vap, TpHCM\r\nQ5, TPHCM','ACTIVE','2026-11-28 17:18:25');
/*!40000 ALTER TABLE `suppliers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL,
  `username` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `full_name` varchar(150) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','LOCKED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  KEY `fk_users_role` (`role_id`),
  CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,3,'letutin','$2a$10$YAUinqJGXo09HJeTsa8KL.BjIo8RQfnzWwncY8UrmyAe9OkStDWCq','Le Tin','0935991480','letutin@gmail.com','ACTIVE','2026-09-19 13:46:19'),(2,1,'QL','$2a$10$RxksS16sZo0dhdosZQAbpedSk/cawNn0XSbOWM2PFjvGcg0u5nNKK','Quản lý',NULL,NULL,'ACTIVE','2026-09-19 14:05:41'),(3,3,'thibro','$2a$10$l.2SEHkKaquOpTi8RTTpP.5XDwvQ.IU.JXhhRtoDb1pwZdi7sKIE2','Thi','0325986656','thibro@gmail.com','ACTIVE','2026-10-02 13:46:43'),(4,4,'ADMIN','$2a$10$kGSlsEel7GhQOVjsDX36PeVfSlf04ar9xQujrxfNLkyhCBb2kofl.','ADMIN',NULL,'ADMIN@lauriel.local','ACTIVE','2026-10-13 22:06:54'),(5,1,'runtime_staff_1791904063','$2a$10$cPwy5PI7m3FnjSJ0s2ajB.UnjqVBYaFBa5OiTS24m1f.jaqhWzIFG','Runtime Staff','0900000001','runtime_staff_1791904063@lauriel.local','INACTIVE','2026-10-13 22:07:43'),(6,1,'runtime_admin_1791904063','$2a$10$TGRRgcZzVNpCYciyUARxR.XZjLp1ctyQT/OXnqK4CMyvkJON6EmQO','Runtime Admin','0900000002','runtime_admin_1791904063@lauriel.local','INACTIVE','2026-10-13 22:07:43'),(7,3,'letutin1608','$2a$10$wePS8aayv/WRJvMPni5VluX8usK7vC707UD9OGxP8XPQ1ekivLgjC','Tự Tin Lê','0935991480','letutin1608@gmail.com','ACTIVE','2026-10-16 22:40:44');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vouchers`
--

DROP TABLE IF EXISTS `vouchers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vouchers` (
  `voucher_id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL,
  `voucher_name` varchar(200) NOT NULL,
  `discount_type` enum('PERCENT','FIXED') NOT NULL,
  `discount_value` decimal(12,2) NOT NULL,
  `min_order_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `max_discount_amount` decimal(12,2) DEFAULT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `campaign_id` bigint DEFAULT NULL,
  PRIMARY KEY (`voucher_id`),
  UNIQUE KEY `code` (`code`),
  KEY `fk_vouchers_campaign` (`campaign_id`),
  CONSTRAINT `fk_vouchers_campaign` FOREIGN KEY (`campaign_id`) REFERENCES `promotion_campaigns` (`campaign_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_vouchers_date` CHECK ((`end_date` > `start_date`)),
  CONSTRAINT `chk_vouchers_discount_value` CHECK ((`discount_value` >= 0)),
  CONSTRAINT `chk_vouchers_max_discount` CHECK (((`max_discount_amount` is null) or (`max_discount_amount` >= 0))),
  CONSTRAINT `chk_vouchers_min_order` CHECK ((`min_order_amount` >= 0)),
  CONSTRAINT `chk_vouchers_quantity` CHECK ((`quantity` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vouchers`
--

LOCK TABLES `vouchers` WRITE;
/*!40000 ALTER TABLE `vouchers` DISABLE KEYS */;
INSERT INTO `vouchers` VALUES (1,'SINHNHAT','VOUCHER SINHNHAT','PERCENT',15.00,200000.00,NULL,25,'2026-09-24 21:30:00','2026-10-30 21:30:00','ACTIVE',NULL),(2,'SN','VOUCHER SINHNHAT','PERCENT',15.00,0.00,NULL,100,'2026-11-28 17:42:00','2026-12-31 17:43:00','ACTIVE',1);
/*!40000 ALTER TABLE `vouchers` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-28 22:52:44
