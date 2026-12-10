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

-- SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '3b6d01a6-4b56-11f1-bebb-d03957e471cc:1-4413';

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
INSERT INTO `customer_activity` VALUES (3,'2026-10-02 13:48:06'),(7,'2026-10-17 12:17:40'),(15,'2026-11-29 11:06:30'),(16,'2026-11-29 11:08:10'),(9,'2026-11-29 11:09:07'),(14,'2026-11-29 11:10:10'),(13,'2026-11-29 11:11:55'),(11,'2026-11-29 11:15:07'),(12,'2026-11-29 11:15:51'),(19,'2026-11-29 11:18:19'),(10,'2026-12-06 17:33:25'),(2,'2026-12-08 16:02:39'),(1,'2026-12-10 17:30:11');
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
  `shipping_province` varchar(100) DEFAULT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`address_id`),
  KEY `idx_customer_addresses_customer` (`customer_id`,`is_default`,`address_id`),
  CONSTRAINT `fk_customer_addresses_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_customer_addresses_text` CHECK ((char_length(trim(`address_text`)) > 0))
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer_addresses`
--

LOCK TABLES `customer_addresses` WRITE;
/*!40000 ALTER TABLE `customer_addresses` DISABLE KEYS */;
INSERT INTO `customer_addresses` VALUES (1,1,'Tòa D1, Vinhomes Q9 TPHCM',NULL,1,'2026-10-17 11:50:15'),(2,2,'Long An, VietNam',NULL,1,'2026-10-17 11:50:15'),(4,1,'Số 159 Võ Nguyên Giáp (Xa lộ Hà Nội), P. Thảo Điền, TP. Thủ Đức, TP. HCM.',NULL,0,'2026-10-17 12:25:02'),(5,15,'19 Võ Nguyên Giáp, TP. Thủ Đức, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(6,11,'34 Nguyễn Văn Linh, Quận 7, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(7,7,'45 Lê Lợi, Quận 1, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(8,14,'56 Hoàng Văn Thụ, Tân Bình, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(9,6,'12 Nguyễn Huệ, Quận 1, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(10,10,'15 Phan Xích Long, Phú Nhuận, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(11,9,'210 Cách Mạng Tháng 8, Quận 10, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(12,12,'79 Điện Biên Phủ, Bình Thạnh, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(13,8,'88 Võ Văn Tần, Quận 3, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(14,13,'102 Quang Trung, Gò Vấp, TP. HCM',NULL,1,'2026-11-28 23:09:08'),(20,1,'Tòa D1, Vinhomes Q9',NULL,0,'2026-12-06 15:35:06'),(21,6,'12 Nguyễn Huệ, Quận 1',NULL,0,'2026-12-06 17:01:54'),(22,6,'34 phố cổ',NULL,0,'2026-12-06 17:11:58'),(23,6,'12 Nguyễn Huệ',NULL,0,'2026-12-06 17:17:08'),(24,6,'102 phố cổ','Hà Nội',0,'2026-12-06 17:28:36');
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
INSERT INTO `customer_cart_items` VALUES (1,92,1,'2026-12-10 17:30:11'),(2,6,1,'2026-12-08 16:02:39'),(2,8,1,'2026-12-08 16:02:39'),(2,59,2,'2026-12-08 16:02:39'),(3,3,1,'2026-10-02 13:48:06'),(3,6,1,'2026-10-02 13:48:06'),(7,3,4,'2026-10-17 12:17:40');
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
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,1,'Le Tin','0935991480','Tòa D1, Vinhomes Q9 TPHCM','2026-09-19 13:46:19'),(2,3,'Thi','0325986656','Long An, VietNam','2026-10-02 13:46:43'),(3,7,'Tự Tin Lê','0935991480',NULL,'2026-10-16 22:40:44'),(4,8,'Tự Tin Lê','0935991480',NULL,'2026-11-28 23:02:43'),(5,9,'A',NULL,NULL,'2026-11-28 23:03:27'),(6,10,'Nguyễn Minh Anh','0901234501','12 Nguyễn Huệ, Quận 1, TP. HCM','2026-11-28 23:09:08'),(7,11,'Trần Hoàng Nam','0901234502','45 Lê Lợi, Quận 1, TP. HCM','2026-11-28 23:09:08'),(8,12,'Lê Thu Hằng','0901234503','88 Võ Văn Tần, Quận 3, TP. HCM','2026-11-28 23:09:08'),(9,13,'Phạm Quốc Bảo','0901234504','210 Cách Mạng Tháng 8, Quận 10, TP. HCM','2026-11-28 23:09:08'),(10,14,'Võ Ngọc Linh','0901234505','15 Phan Xích Long, Phú Nhuận, TP. HCM','2026-11-28 23:09:08'),(11,15,'Đặng Gia Bảo','0901234506','34 Nguyễn Văn Linh, Quận 7, TP. HCM','2026-11-28 23:09:08'),(12,16,'Bùi Thanh Vy','0901234507','79 Điện Biên Phủ, Bình Thạnh, TP. HCM','2026-11-28 23:09:08'),(13,17,'Hoàng Tuấn Anh','0901234508','102 Quang Trung, Gò Vấp, TP. HCM','2026-11-28 23:09:08'),(14,18,'Đỗ Khánh Ly','0901234509','56 Hoàng Văn Thụ, Tân Bình, TP. HCM','2026-11-28 23:09:08'),(15,19,'Ngô Đức Mạnh','0901234510','19 Võ Nguyên Giáp, TP. Thủ Đức, TP. HCM','2026-11-28 23:09:08');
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
) ENGINE=InnoDB AUTO_INCREMENT=607 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory_transactions`
--

LOCK TABLES `inventory_transactions` WRITE;
/*!40000 ALTER TABLE `inventory_transactions` DISABLE KEYS */;
INSERT INTO `inventory_transactions` VALUES (174,2,2,'IMPORT',10,'PURCHASE_RECEIPT',26,'Seed nhap kho 2025','2025-02-10 09:30:00'),(175,3,2,'IMPORT',10,'PURCHASE_RECEIPT',26,'Seed nhap kho 2025','2025-02-10 09:30:00'),(176,3,2,'SALE',2,'ORDER',39,'Seed don hang 2025','2025-02-15 14:15:00'),(177,6,20,'SALE',2,'ORDER',40,'Seed don hang 2025','2025-02-20 14:15:00'),(178,9,2,'SALE',2,'ORDER',41,'Seed don hang 2025','2025-02-25 14:15:00'),(179,4,20,'IMPORT',10,'PURCHASE_RECEIPT',27,'Seed nhap kho 2025','2025-05-10 09:30:00'),(180,5,20,'IMPORT',10,'PURCHASE_RECEIPT',27,'Seed nhap kho 2025','2025-05-10 09:30:00'),(181,12,20,'SALE',2,'ORDER',42,'Seed don hang 2025','2025-05-15 14:15:00'),(182,15,2,'SALE',2,'ORDER',43,'Seed don hang 2025','2025-05-20 14:15:00'),(183,23,20,'SALE',2,'ORDER',44,'Seed don hang 2025','2025-05-25 14:15:00'),(184,6,2,'IMPORT',10,'PURCHASE_RECEIPT',28,'Seed nhap kho 2025','2025-08-10 09:30:00'),(185,7,2,'IMPORT',10,'PURCHASE_RECEIPT',28,'Seed nhap kho 2025','2025-08-10 09:30:00'),(186,26,2,'SALE',2,'ORDER',45,'Seed don hang 2025','2025-08-15 14:15:00'),(187,29,20,'SALE',2,'ORDER',46,'Seed don hang 2025','2025-08-20 14:15:00'),(188,32,2,'SALE',2,'ORDER',47,'Seed don hang 2025','2025-08-25 14:15:00'),(189,8,20,'IMPORT',10,'PURCHASE_RECEIPT',29,'Seed nhap kho 2025','2025-11-10 09:30:00'),(190,9,20,'IMPORT',10,'PURCHASE_RECEIPT',29,'Seed nhap kho 2025','2025-11-10 09:30:00'),(191,35,20,'SALE',2,'ORDER',48,'Seed don hang 2025','2025-11-15 14:15:00'),(192,38,2,'SALE',2,'ORDER',49,'Seed don hang 2025','2025-11-20 14:15:00'),(193,41,20,'SALE',2,'ORDER',50,'Seed don hang 2025','2025-11-25 14:15:00'),(194,3,2,'IMPORT',10,'PURCHASE_RECEIPT',30,'Seed nhap kho 2026','2026-01-05 09:00:00'),(195,4,2,'IMPORT',12,'PURCHASE_RECEIPT',30,'Seed nhap kho 2026','2026-01-05 09:00:00'),(196,5,2,'IMPORT',8,'PURCHASE_RECEIPT',30,'Seed nhap kho 2026','2026-01-05 09:00:00'),(197,1,2,'SALE',2,'ORDER',51,'Seed don hang 2026','2026-01-08 15:00:00'),(198,2,2,'SALE',1,'ORDER',51,'Seed don hang 2026','2026-01-08 15:00:00'),(199,3,20,'SALE',1,'ORDER',52,'Seed don hang 2026','2026-01-14 15:00:00'),(200,4,20,'SALE',1,'ORDER',52,'Seed don hang 2026','2026-01-14 15:00:00'),(201,5,2,'SALE',2,'ORDER',53,'Seed don hang 2026','2026-01-20 15:00:00'),(202,6,2,'SALE',1,'ORDER',53,'Seed don hang 2026','2026-01-20 15:00:00'),(203,7,20,'SALE',1,'ORDER',54,'Seed don hang 2026','2026-01-26 15:00:00'),(204,8,20,'SALE',1,'ORDER',54,'Seed don hang 2026','2026-01-26 15:00:00'),(205,6,20,'IMPORT',12,'PURCHASE_RECEIPT',31,'Seed nhap kho 2026','2026-02-05 09:00:00'),(206,7,20,'IMPORT',8,'PURCHASE_RECEIPT',31,'Seed nhap kho 2026','2026-02-05 09:00:00'),(207,8,20,'IMPORT',10,'PURCHASE_RECEIPT',31,'Seed nhap kho 2026','2026-02-05 09:00:00'),(208,9,2,'SALE',2,'ORDER',55,'Seed don hang 2026','2026-02-08 15:00:00'),(209,10,2,'SALE',1,'ORDER',55,'Seed don hang 2026','2026-02-08 15:00:00'),(210,11,20,'SALE',1,'ORDER',56,'Seed don hang 2026','2026-02-14 15:00:00'),(211,12,20,'SALE',1,'ORDER',56,'Seed don hang 2026','2026-02-14 15:00:00'),(212,13,2,'SALE',2,'ORDER',57,'Seed don hang 2026','2026-02-20 15:00:00'),(213,14,2,'SALE',1,'ORDER',57,'Seed don hang 2026','2026-02-20 15:00:00'),(214,15,20,'SALE',1,'ORDER',58,'Seed don hang 2026','2026-02-26 15:00:00'),(215,21,20,'SALE',1,'ORDER',58,'Seed don hang 2026','2026-02-26 15:00:00'),(216,9,2,'IMPORT',8,'PURCHASE_RECEIPT',32,'Seed nhap kho 2026','2026-03-05 09:00:00'),(217,10,2,'IMPORT',10,'PURCHASE_RECEIPT',32,'Seed nhap kho 2026','2026-03-05 09:00:00'),(218,11,2,'IMPORT',12,'PURCHASE_RECEIPT',32,'Seed nhap kho 2026','2026-03-05 09:00:00'),(219,22,2,'SALE',2,'ORDER',59,'Seed don hang 2026','2026-03-08 15:00:00'),(220,23,2,'SALE',1,'ORDER',59,'Seed don hang 2026','2026-03-08 15:00:00'),(221,24,20,'SALE',1,'ORDER',60,'Seed don hang 2026','2026-03-14 15:00:00'),(222,25,20,'SALE',1,'ORDER',60,'Seed don hang 2026','2026-03-14 15:00:00'),(223,26,2,'SALE',2,'ORDER',61,'Seed don hang 2026','2026-03-20 15:00:00'),(224,27,2,'SALE',1,'ORDER',61,'Seed don hang 2026','2026-03-20 15:00:00'),(225,28,20,'SALE',1,'ORDER',62,'Seed don hang 2026','2026-03-26 15:00:00'),(226,29,20,'SALE',1,'ORDER',62,'Seed don hang 2026','2026-03-26 15:00:00'),(227,12,20,'IMPORT',10,'PURCHASE_RECEIPT',33,'Seed nhap kho 2026','2026-04-05 09:00:00'),(228,13,20,'IMPORT',12,'PURCHASE_RECEIPT',33,'Seed nhap kho 2026','2026-04-05 09:00:00'),(229,14,20,'IMPORT',8,'PURCHASE_RECEIPT',33,'Seed nhap kho 2026','2026-04-05 09:00:00'),(230,30,2,'SALE',2,'ORDER',63,'Seed don hang 2026','2026-04-08 15:00:00'),(231,31,2,'SALE',1,'ORDER',63,'Seed don hang 2026','2026-04-08 15:00:00'),(232,32,20,'SALE',1,'ORDER',64,'Seed don hang 2026','2026-04-14 15:00:00'),(233,33,20,'SALE',1,'ORDER',64,'Seed don hang 2026','2026-04-14 15:00:00'),(234,34,2,'SALE',2,'ORDER',65,'Seed don hang 2026','2026-04-20 15:00:00'),(235,35,2,'SALE',1,'ORDER',65,'Seed don hang 2026','2026-04-20 15:00:00'),(236,36,20,'SALE',1,'ORDER',66,'Seed don hang 2026','2026-04-26 15:00:00'),(237,37,20,'SALE',1,'ORDER',66,'Seed don hang 2026','2026-04-26 15:00:00'),(238,15,2,'IMPORT',12,'PURCHASE_RECEIPT',34,'Seed nhap kho 2026','2026-05-05 09:00:00'),(239,21,2,'IMPORT',8,'PURCHASE_RECEIPT',34,'Seed nhap kho 2026','2026-05-05 09:00:00'),(240,22,2,'IMPORT',10,'PURCHASE_RECEIPT',34,'Seed nhap kho 2026','2026-05-05 09:00:00'),(241,38,2,'SALE',2,'ORDER',67,'Seed don hang 2026','2026-05-08 15:00:00'),(242,39,2,'SALE',1,'ORDER',67,'Seed don hang 2026','2026-05-08 15:00:00'),(243,40,20,'SALE',1,'ORDER',68,'Seed don hang 2026','2026-05-14 15:00:00'),(244,41,20,'SALE',1,'ORDER',68,'Seed don hang 2026','2026-05-14 15:00:00'),(245,42,2,'SALE',2,'ORDER',69,'Seed don hang 2026','2026-05-20 15:00:00'),(246,43,2,'SALE',1,'ORDER',69,'Seed don hang 2026','2026-05-20 15:00:00'),(247,44,20,'SALE',1,'ORDER',70,'Seed don hang 2026','2026-05-26 15:00:00'),(248,45,20,'SALE',1,'ORDER',70,'Seed don hang 2026','2026-05-26 15:00:00'),(249,23,20,'IMPORT',8,'PURCHASE_RECEIPT',35,'Seed nhap kho 2026','2026-06-05 09:00:00'),(250,24,20,'IMPORT',10,'PURCHASE_RECEIPT',35,'Seed nhap kho 2026','2026-06-05 09:00:00'),(251,25,20,'IMPORT',12,'PURCHASE_RECEIPT',35,'Seed nhap kho 2026','2026-06-05 09:00:00'),(252,46,2,'SALE',2,'ORDER',71,'Seed don hang 2026','2026-06-08 15:00:00'),(253,47,2,'SALE',1,'ORDER',71,'Seed don hang 2026','2026-06-08 15:00:00'),(254,48,20,'SALE',1,'ORDER',72,'Seed don hang 2026','2026-06-14 15:00:00'),(255,49,20,'SALE',1,'ORDER',72,'Seed don hang 2026','2026-06-14 15:00:00'),(256,50,2,'SALE',2,'ORDER',73,'Seed don hang 2026','2026-06-20 15:00:00'),(257,51,2,'SALE',1,'ORDER',73,'Seed don hang 2026','2026-06-20 15:00:00'),(258,52,20,'SALE',1,'ORDER',74,'Seed don hang 2026','2026-06-26 15:00:00'),(259,53,20,'SALE',1,'ORDER',74,'Seed don hang 2026','2026-06-26 15:00:00'),(260,26,2,'IMPORT',10,'PURCHASE_RECEIPT',36,'Seed nhap kho 2026','2026-07-05 09:00:00'),(261,27,2,'IMPORT',12,'PURCHASE_RECEIPT',36,'Seed nhap kho 2026','2026-07-05 09:00:00'),(262,28,2,'IMPORT',8,'PURCHASE_RECEIPT',36,'Seed nhap kho 2026','2026-07-05 09:00:00'),(263,54,2,'SALE',2,'ORDER',75,'Seed don hang 2026','2026-07-08 15:00:00'),(264,55,2,'SALE',1,'ORDER',75,'Seed don hang 2026','2026-07-08 15:00:00'),(265,56,20,'SALE',1,'ORDER',76,'Seed don hang 2026','2026-07-14 15:00:00'),(266,57,20,'SALE',1,'ORDER',76,'Seed don hang 2026','2026-07-14 15:00:00'),(267,58,2,'SALE',2,'ORDER',77,'Seed don hang 2026','2026-07-20 15:00:00'),(268,59,2,'SALE',1,'ORDER',77,'Seed don hang 2026','2026-07-20 15:00:00'),(269,60,20,'SALE',1,'ORDER',78,'Seed don hang 2026','2026-07-26 15:00:00'),(270,61,20,'SALE',1,'ORDER',78,'Seed don hang 2026','2026-07-26 15:00:00'),(271,29,20,'IMPORT',12,'PURCHASE_RECEIPT',37,'Seed nhap kho 2026','2026-08-05 09:00:00'),(272,30,20,'IMPORT',8,'PURCHASE_RECEIPT',37,'Seed nhap kho 2026','2026-08-05 09:00:00'),(273,31,20,'IMPORT',10,'PURCHASE_RECEIPT',37,'Seed nhap kho 2026','2026-08-05 09:00:00'),(274,62,2,'SALE',2,'ORDER',79,'Seed don hang 2026','2026-08-08 15:00:00'),(275,63,2,'SALE',1,'ORDER',79,'Seed don hang 2026','2026-08-08 15:00:00'),(276,64,20,'SALE',1,'ORDER',80,'Seed don hang 2026','2026-08-14 15:00:00'),(277,65,20,'SALE',1,'ORDER',80,'Seed don hang 2026','2026-08-14 15:00:00'),(278,66,2,'SALE',2,'ORDER',81,'Seed don hang 2026','2026-08-20 15:00:00'),(279,67,2,'SALE',1,'ORDER',81,'Seed don hang 2026','2026-08-20 15:00:00'),(280,68,20,'SALE',1,'ORDER',82,'Seed don hang 2026','2026-08-26 15:00:00'),(281,69,20,'SALE',1,'ORDER',82,'Seed don hang 2026','2026-08-26 15:00:00'),(282,32,2,'IMPORT',8,'PURCHASE_RECEIPT',38,'Seed nhap kho 2026','2026-09-05 09:00:00'),(283,33,2,'IMPORT',10,'PURCHASE_RECEIPT',38,'Seed nhap kho 2026','2026-09-05 09:00:00'),(284,34,2,'IMPORT',12,'PURCHASE_RECEIPT',38,'Seed nhap kho 2026','2026-09-05 09:00:00'),(285,70,2,'SALE',2,'ORDER',83,'Seed don hang 2026','2026-09-08 15:00:00'),(286,71,2,'SALE',1,'ORDER',83,'Seed don hang 2026','2026-09-08 15:00:00'),(287,72,20,'SALE',1,'ORDER',84,'Seed don hang 2026','2026-09-14 15:00:00'),(288,73,20,'SALE',1,'ORDER',84,'Seed don hang 2026','2026-09-14 15:00:00'),(289,74,2,'SALE',2,'ORDER',85,'Seed don hang 2026','2026-09-20 15:00:00'),(290,75,2,'SALE',1,'ORDER',85,'Seed don hang 2026','2026-09-20 15:00:00'),(291,76,20,'SALE',1,'ORDER',86,'Seed don hang 2026','2026-09-26 15:00:00'),(292,77,20,'SALE',1,'ORDER',86,'Seed don hang 2026','2026-09-26 15:00:00'),(293,35,20,'IMPORT',10,'PURCHASE_RECEIPT',39,'Seed nhap kho 2026','2026-10-05 09:00:00'),(294,36,20,'IMPORT',12,'PURCHASE_RECEIPT',39,'Seed nhap kho 2026','2026-10-05 09:00:00'),(295,37,20,'IMPORT',8,'PURCHASE_RECEIPT',39,'Seed nhap kho 2026','2026-10-05 09:00:00'),(296,78,2,'SALE',2,'ORDER',87,'Seed don hang 2026','2026-10-08 15:00:00'),(297,79,2,'SALE',1,'ORDER',87,'Seed don hang 2026','2026-10-08 15:00:00'),(298,80,20,'SALE',1,'ORDER',88,'Seed don hang 2026','2026-10-14 15:00:00'),(299,81,20,'SALE',1,'ORDER',88,'Seed don hang 2026','2026-10-14 15:00:00'),(300,82,2,'SALE',2,'ORDER',89,'Seed don hang 2026','2026-10-20 15:00:00'),(301,83,2,'SALE',1,'ORDER',89,'Seed don hang 2026','2026-10-20 15:00:00'),(302,84,20,'SALE',1,'ORDER',90,'Seed don hang 2026','2026-10-26 15:00:00'),(303,85,20,'SALE',1,'ORDER',90,'Seed don hang 2026','2026-10-26 15:00:00'),(304,38,2,'IMPORT',12,'PURCHASE_RECEIPT',40,'Seed nhap kho 2026','2026-11-05 09:00:00'),(305,39,2,'IMPORT',8,'PURCHASE_RECEIPT',40,'Seed nhap kho 2026','2026-11-05 09:00:00'),(306,40,2,'IMPORT',10,'PURCHASE_RECEIPT',40,'Seed nhap kho 2026','2026-11-05 09:00:00'),(307,86,2,'SALE',2,'ORDER',91,'Seed don hang 2026','2026-11-08 15:00:00'),(308,87,2,'SALE',1,'ORDER',91,'Seed don hang 2026','2026-11-08 15:00:00'),(309,88,20,'SALE',1,'ORDER',92,'Seed don hang 2026','2026-11-14 15:00:00'),(310,89,20,'SALE',1,'ORDER',92,'Seed don hang 2026','2026-11-14 15:00:00'),(311,90,2,'SALE',2,'ORDER',93,'Seed don hang 2026','2026-11-20 15:00:00'),(312,94,2,'SALE',1,'ORDER',93,'Seed don hang 2026','2026-11-20 15:00:00'),(313,93,20,'SALE',1,'ORDER',94,'Seed don hang 2026','2026-11-26 15:00:00'),(314,91,20,'SALE',1,'ORDER',94,'Seed don hang 2026','2026-11-26 15:00:00'),(315,41,20,'IMPORT',8,'PURCHASE_RECEIPT',41,'Seed nhap kho 2026','2026-12-05 09:00:00'),(316,42,20,'IMPORT',10,'PURCHASE_RECEIPT',41,'Seed nhap kho 2026','2026-12-05 09:00:00'),(317,43,20,'IMPORT',12,'PURCHASE_RECEIPT',41,'Seed nhap kho 2026','2026-12-05 09:00:00'),(318,95,2,'SALE',2,'ORDER',95,'Seed don hang 2026','2026-12-08 15:00:00'),(319,96,2,'SALE',1,'ORDER',95,'Seed don hang 2026','2026-12-08 15:00:00'),(320,97,20,'SALE',1,'ORDER',96,'Seed don hang 2026','2026-12-14 15:00:00'),(321,92,20,'SALE',1,'ORDER',96,'Seed don hang 2026','2026-12-14 15:00:00'),(322,1,2,'SALE',2,'ORDER',97,'Seed don hang 2026','2026-12-20 15:00:00'),(323,2,2,'SALE',1,'ORDER',97,'Seed don hang 2026','2026-12-20 15:00:00'),(324,3,20,'SALE',1,'ORDER',98,'Seed don hang 2026','2026-12-26 15:00:00'),(325,4,20,'SALE',1,'ORDER',98,'Seed don hang 2026','2026-12-26 15:00:00'),(326,1,21,'IMPORT',10,'PURCHASE_RECEIPT',43,'Nhap kho boi Nguyễn Lan Anh','2026-01-04 11:00:00'),(327,2,21,'IMPORT',10,'PURCHASE_RECEIPT',43,'Nhap kho boi Nguyễn Lan Anh','2026-01-04 11:00:00'),(328,3,21,'IMPORT',10,'PURCHASE_RECEIPT',43,'Nhap kho boi Nguyễn Lan Anh','2026-01-04 11:00:00'),(329,4,21,'IMPORT',10,'PURCHASE_RECEIPT',43,'Nhap kho boi Nguyễn Lan Anh','2026-01-04 11:00:00'),(330,5,21,'IMPORT',10,'PURCHASE_RECEIPT',43,'Nhap kho boi Nguyễn Lan Anh','2026-01-04 11:00:00'),(331,6,22,'IMPORT',10,'PURCHASE_RECEIPT',44,'Nhap kho boi Trần Minh Tuấn','2026-02-05 11:00:00'),(332,7,22,'IMPORT',10,'PURCHASE_RECEIPT',44,'Nhap kho boi Trần Minh Tuấn','2026-02-05 11:00:00'),(333,8,22,'IMPORT',10,'PURCHASE_RECEIPT',44,'Nhap kho boi Trần Minh Tuấn','2026-02-05 11:00:00'),(334,9,22,'IMPORT',10,'PURCHASE_RECEIPT',44,'Nhap kho boi Trần Minh Tuấn','2026-02-05 11:00:00'),(335,10,22,'IMPORT',10,'PURCHASE_RECEIPT',44,'Nhap kho boi Trần Minh Tuấn','2026-02-05 11:00:00'),(336,11,23,'IMPORT',10,'PURCHASE_RECEIPT',45,'Nhap kho boi Lê Hoàng Yến','2026-03-06 11:00:00'),(337,12,23,'IMPORT',10,'PURCHASE_RECEIPT',45,'Nhap kho boi Lê Hoàng Yến','2026-03-06 11:00:00'),(338,13,23,'IMPORT',10,'PURCHASE_RECEIPT',45,'Nhap kho boi Lê Hoàng Yến','2026-03-06 11:00:00'),(339,14,23,'IMPORT',10,'PURCHASE_RECEIPT',45,'Nhap kho boi Lê Hoàng Yến','2026-03-06 11:00:00'),(340,15,23,'IMPORT',10,'PURCHASE_RECEIPT',45,'Nhap kho boi Lê Hoàng Yến','2026-03-06 11:00:00'),(341,21,24,'IMPORT',10,'PURCHASE_RECEIPT',46,'Nhap kho boi Phạm Quốc Huy','2026-04-07 11:00:00'),(342,22,24,'IMPORT',10,'PURCHASE_RECEIPT',46,'Nhap kho boi Phạm Quốc Huy','2026-04-07 11:00:00'),(343,23,24,'IMPORT',10,'PURCHASE_RECEIPT',46,'Nhap kho boi Phạm Quốc Huy','2026-04-07 11:00:00'),(344,24,24,'IMPORT',10,'PURCHASE_RECEIPT',46,'Nhap kho boi Phạm Quốc Huy','2026-04-07 11:00:00'),(345,25,24,'IMPORT',10,'PURCHASE_RECEIPT',46,'Nhap kho boi Phạm Quốc Huy','2026-04-07 11:00:00'),(346,26,25,'IMPORT',10,'PURCHASE_RECEIPT',47,'Nhap kho boi Võ Thu Thảo','2026-05-08 11:00:00'),(347,27,25,'IMPORT',10,'PURCHASE_RECEIPT',47,'Nhap kho boi Võ Thu Thảo','2026-05-08 11:00:00'),(348,28,25,'IMPORT',10,'PURCHASE_RECEIPT',47,'Nhap kho boi Võ Thu Thảo','2026-05-08 11:00:00'),(349,29,25,'IMPORT',10,'PURCHASE_RECEIPT',47,'Nhap kho boi Võ Thu Thảo','2026-05-08 11:00:00'),(350,30,25,'IMPORT',10,'PURCHASE_RECEIPT',47,'Nhap kho boi Võ Thu Thảo','2026-05-08 11:00:00'),(351,31,26,'IMPORT',10,'PURCHASE_RECEIPT',48,'Nhap kho boi Đặng Đức Thịnh','2026-06-09 11:00:00'),(352,32,26,'IMPORT',10,'PURCHASE_RECEIPT',48,'Nhap kho boi Đặng Đức Thịnh','2026-06-09 11:00:00'),(353,33,26,'IMPORT',10,'PURCHASE_RECEIPT',48,'Nhap kho boi Đặng Đức Thịnh','2026-06-09 11:00:00'),(354,34,26,'IMPORT',10,'PURCHASE_RECEIPT',48,'Nhap kho boi Đặng Đức Thịnh','2026-06-09 11:00:00'),(355,35,26,'IMPORT',10,'PURCHASE_RECEIPT',48,'Nhap kho boi Đặng Đức Thịnh','2026-06-09 11:00:00'),(356,36,27,'IMPORT',10,'PURCHASE_RECEIPT',49,'Nhap kho boi Bùi Bảo Trâm','2026-07-10 11:00:00'),(357,37,27,'IMPORT',10,'PURCHASE_RECEIPT',49,'Nhap kho boi Bùi Bảo Trâm','2026-07-10 11:00:00'),(358,38,27,'IMPORT',10,'PURCHASE_RECEIPT',49,'Nhap kho boi Bùi Bảo Trâm','2026-07-10 11:00:00'),(359,39,27,'IMPORT',10,'PURCHASE_RECEIPT',49,'Nhap kho boi Bùi Bảo Trâm','2026-07-10 11:00:00'),(360,40,27,'IMPORT',10,'PURCHASE_RECEIPT',49,'Nhap kho boi Bùi Bảo Trâm','2026-07-10 11:00:00'),(361,41,28,'IMPORT',10,'PURCHASE_RECEIPT',50,'Nhap kho boi Hoàng Thành Đạt','2026-08-11 11:00:00'),(362,42,28,'IMPORT',10,'PURCHASE_RECEIPT',50,'Nhap kho boi Hoàng Thành Đạt','2026-08-11 11:00:00'),(363,43,28,'IMPORT',10,'PURCHASE_RECEIPT',50,'Nhap kho boi Hoàng Thành Đạt','2026-08-11 11:00:00'),(364,44,28,'IMPORT',10,'PURCHASE_RECEIPT',50,'Nhap kho boi Hoàng Thành Đạt','2026-08-11 11:00:00'),(365,45,28,'IMPORT',10,'PURCHASE_RECEIPT',50,'Nhap kho boi Hoàng Thành Đạt','2026-08-11 11:00:00'),(366,46,29,'IMPORT',10,'PURCHASE_RECEIPT',51,'Nhap kho boi Đỗ Diễm My','2026-09-12 11:00:00'),(367,47,29,'IMPORT',10,'PURCHASE_RECEIPT',51,'Nhap kho boi Đỗ Diễm My','2026-09-12 11:00:00'),(368,48,29,'IMPORT',10,'PURCHASE_RECEIPT',51,'Nhap kho boi Đỗ Diễm My','2026-09-12 11:00:00'),(369,49,29,'IMPORT',10,'PURCHASE_RECEIPT',51,'Nhap kho boi Đỗ Diễm My','2026-09-12 11:00:00'),(370,50,29,'IMPORT',10,'PURCHASE_RECEIPT',51,'Nhap kho boi Đỗ Diễm My','2026-09-12 11:00:00'),(371,51,30,'IMPORT',10,'PURCHASE_RECEIPT',52,'Nhap kho boi Ngô Minh Trí','2026-10-13 11:00:00'),(372,52,30,'IMPORT',10,'PURCHASE_RECEIPT',52,'Nhap kho boi Ngô Minh Trí','2026-10-13 11:00:00'),(373,53,30,'IMPORT',10,'PURCHASE_RECEIPT',52,'Nhap kho boi Ngô Minh Trí','2026-10-13 11:00:00'),(374,54,30,'IMPORT',10,'PURCHASE_RECEIPT',52,'Nhap kho boi Ngô Minh Trí','2026-10-13 11:00:00'),(375,55,30,'IMPORT',10,'PURCHASE_RECEIPT',52,'Nhap kho boi Ngô Minh Trí','2026-10-13 11:00:00'),(376,56,21,'IMPORT',10,'PURCHASE_RECEIPT',53,'Nhap kho boi Nguyễn Lan Anh','2026-11-04 11:00:00'),(377,57,21,'IMPORT',10,'PURCHASE_RECEIPT',53,'Nhap kho boi Nguyễn Lan Anh','2026-11-04 11:00:00'),(378,58,21,'IMPORT',10,'PURCHASE_RECEIPT',53,'Nhap kho boi Nguyễn Lan Anh','2026-11-04 11:00:00'),(379,59,21,'IMPORT',10,'PURCHASE_RECEIPT',53,'Nhap kho boi Nguyễn Lan Anh','2026-11-04 11:00:00'),(380,60,21,'IMPORT',10,'PURCHASE_RECEIPT',53,'Nhap kho boi Nguyễn Lan Anh','2026-11-04 11:00:00'),(381,61,22,'IMPORT',10,'PURCHASE_RECEIPT',54,'Nhap kho boi Trần Minh Tuấn','2026-12-05 11:00:00'),(382,62,22,'IMPORT',10,'PURCHASE_RECEIPT',54,'Nhap kho boi Trần Minh Tuấn','2026-12-05 11:00:00'),(383,63,22,'IMPORT',10,'PURCHASE_RECEIPT',54,'Nhap kho boi Trần Minh Tuấn','2026-12-05 11:00:00'),(384,64,22,'IMPORT',10,'PURCHASE_RECEIPT',54,'Nhap kho boi Trần Minh Tuấn','2026-12-05 11:00:00'),(385,65,22,'IMPORT',10,'PURCHASE_RECEIPT',54,'Nhap kho boi Trần Minh Tuấn','2026-12-05 11:00:00'),(386,66,23,'IMPORT',10,'PURCHASE_RECEIPT',55,'Nhap kho boi Lê Hoàng Yến','2026-01-06 11:00:00'),(387,67,23,'IMPORT',10,'PURCHASE_RECEIPT',55,'Nhap kho boi Lê Hoàng Yến','2026-01-06 11:00:00'),(388,68,23,'IMPORT',10,'PURCHASE_RECEIPT',55,'Nhap kho boi Lê Hoàng Yến','2026-01-06 11:00:00'),(389,69,23,'IMPORT',10,'PURCHASE_RECEIPT',55,'Nhap kho boi Lê Hoàng Yến','2026-01-06 11:00:00'),(390,70,23,'IMPORT',10,'PURCHASE_RECEIPT',55,'Nhap kho boi Lê Hoàng Yến','2026-01-06 11:00:00'),(391,71,24,'IMPORT',10,'PURCHASE_RECEIPT',56,'Nhap kho boi Phạm Quốc Huy','2026-02-07 11:00:00'),(392,72,24,'IMPORT',10,'PURCHASE_RECEIPT',56,'Nhap kho boi Phạm Quốc Huy','2026-02-07 11:00:00'),(393,73,24,'IMPORT',10,'PURCHASE_RECEIPT',56,'Nhap kho boi Phạm Quốc Huy','2026-02-07 11:00:00'),(394,74,24,'IMPORT',10,'PURCHASE_RECEIPT',56,'Nhap kho boi Phạm Quốc Huy','2026-02-07 11:00:00'),(395,75,24,'IMPORT',10,'PURCHASE_RECEIPT',56,'Nhap kho boi Phạm Quốc Huy','2026-02-07 11:00:00'),(396,76,25,'IMPORT',10,'PURCHASE_RECEIPT',57,'Nhap kho boi Võ Thu Thảo','2026-03-08 11:00:00'),(397,77,25,'IMPORT',10,'PURCHASE_RECEIPT',57,'Nhap kho boi Võ Thu Thảo','2026-03-08 11:00:00'),(398,78,25,'IMPORT',10,'PURCHASE_RECEIPT',57,'Nhap kho boi Võ Thu Thảo','2026-03-08 11:00:00'),(399,79,25,'IMPORT',10,'PURCHASE_RECEIPT',57,'Nhap kho boi Võ Thu Thảo','2026-03-08 11:00:00'),(400,80,25,'IMPORT',10,'PURCHASE_RECEIPT',57,'Nhap kho boi Võ Thu Thảo','2026-03-08 11:00:00'),(401,81,26,'IMPORT',10,'PURCHASE_RECEIPT',58,'Nhap kho boi Đặng Đức Thịnh','2026-04-09 11:00:00'),(402,82,26,'IMPORT',10,'PURCHASE_RECEIPT',58,'Nhap kho boi Đặng Đức Thịnh','2026-04-09 11:00:00'),(403,83,26,'IMPORT',10,'PURCHASE_RECEIPT',58,'Nhap kho boi Đặng Đức Thịnh','2026-04-09 11:00:00'),(404,84,26,'IMPORT',10,'PURCHASE_RECEIPT',58,'Nhap kho boi Đặng Đức Thịnh','2026-04-09 11:00:00'),(405,85,26,'IMPORT',10,'PURCHASE_RECEIPT',58,'Nhap kho boi Đặng Đức Thịnh','2026-04-09 11:00:00'),(406,86,27,'IMPORT',10,'PURCHASE_RECEIPT',59,'Nhap kho boi Bùi Bảo Trâm','2026-05-10 11:00:00'),(407,87,27,'IMPORT',10,'PURCHASE_RECEIPT',59,'Nhap kho boi Bùi Bảo Trâm','2026-05-10 11:00:00'),(408,88,27,'IMPORT',10,'PURCHASE_RECEIPT',59,'Nhap kho boi Bùi Bảo Trâm','2026-05-10 11:00:00'),(409,89,27,'IMPORT',10,'PURCHASE_RECEIPT',59,'Nhap kho boi Bùi Bảo Trâm','2026-05-10 11:00:00'),(410,90,27,'IMPORT',10,'PURCHASE_RECEIPT',59,'Nhap kho boi Bùi Bảo Trâm','2026-05-10 11:00:00'),(411,94,28,'IMPORT',10,'PURCHASE_RECEIPT',60,'Nhap kho boi Hoàng Thành Đạt','2026-06-11 11:00:00'),(412,93,28,'IMPORT',10,'PURCHASE_RECEIPT',60,'Nhap kho boi Hoàng Thành Đạt','2026-06-11 11:00:00'),(413,91,28,'IMPORT',10,'PURCHASE_RECEIPT',60,'Nhap kho boi Hoàng Thành Đạt','2026-06-11 11:00:00'),(414,95,28,'IMPORT',10,'PURCHASE_RECEIPT',60,'Nhap kho boi Hoàng Thành Đạt','2026-06-11 11:00:00'),(415,96,28,'IMPORT',10,'PURCHASE_RECEIPT',60,'Nhap kho boi Hoàng Thành Đạt','2026-06-11 11:00:00'),(416,97,29,'IMPORT',10,'PURCHASE_RECEIPT',61,'Nhap kho boi Đỗ Diễm My','2026-07-12 11:00:00'),(417,92,29,'IMPORT',10,'PURCHASE_RECEIPT',61,'Nhap kho boi Đỗ Diễm My','2026-07-12 11:00:00'),(418,1,29,'IMPORT',10,'PURCHASE_RECEIPT',61,'Nhap kho boi Đỗ Diễm My','2026-07-12 11:00:00'),(419,2,29,'IMPORT',10,'PURCHASE_RECEIPT',61,'Nhap kho boi Đỗ Diễm My','2026-07-12 11:00:00'),(420,3,29,'IMPORT',10,'PURCHASE_RECEIPT',61,'Nhap kho boi Đỗ Diễm My','2026-07-12 11:00:00'),(421,4,30,'IMPORT',10,'PURCHASE_RECEIPT',62,'Nhap kho boi Ngô Minh Trí','2026-08-13 11:00:00'),(422,5,30,'IMPORT',10,'PURCHASE_RECEIPT',62,'Nhap kho boi Ngô Minh Trí','2026-08-13 11:00:00'),(423,6,30,'IMPORT',10,'PURCHASE_RECEIPT',62,'Nhap kho boi Ngô Minh Trí','2026-08-13 11:00:00'),(424,7,30,'IMPORT',10,'PURCHASE_RECEIPT',62,'Nhap kho boi Ngô Minh Trí','2026-08-13 11:00:00'),(425,8,30,'IMPORT',10,'PURCHASE_RECEIPT',62,'Nhap kho boi Ngô Minh Trí','2026-08-13 11:00:00'),(426,1,21,'SALE',2,'ORDER',104,'Xac nhan ban boi Nguyễn Lan Anh','2026-01-09 14:30:00'),(427,2,21,'SALE',2,'ORDER',104,'Xac nhan ban boi Nguyễn Lan Anh','2026-01-09 14:30:00'),(428,3,22,'SALE',2,'ORDER',105,'Xac nhan ban boi Trần Minh Tuấn','2026-02-10 14:30:00'),(429,4,22,'SALE',2,'ORDER',105,'Xac nhan ban boi Trần Minh Tuấn','2026-02-10 14:30:00'),(430,5,23,'SALE',2,'ORDER',106,'Xac nhan ban boi Lê Hoàng Yến','2026-03-11 14:30:00'),(431,6,23,'SALE',2,'ORDER',106,'Xac nhan ban boi Lê Hoàng Yến','2026-03-11 14:30:00'),(432,7,24,'SALE',2,'ORDER',107,'Xac nhan ban boi Phạm Quốc Huy','2026-01-12 14:30:00'),(433,8,24,'SALE',2,'ORDER',107,'Xac nhan ban boi Phạm Quốc Huy','2026-01-12 14:30:00'),(434,9,25,'SALE',2,'ORDER',108,'Xac nhan ban boi Võ Thu Thảo','2026-02-13 14:30:00'),(435,10,25,'SALE',2,'ORDER',108,'Xac nhan ban boi Võ Thu Thảo','2026-02-13 14:30:00'),(436,11,26,'SALE',2,'ORDER',109,'Xac nhan ban boi Đặng Đức Thịnh','2026-03-14 14:30:00'),(437,12,26,'SALE',2,'ORDER',109,'Xac nhan ban boi Đặng Đức Thịnh','2026-03-14 14:30:00'),(438,13,27,'SALE',2,'ORDER',110,'Xac nhan ban boi Bùi Bảo Trâm','2026-01-15 14:30:00'),(439,14,27,'SALE',2,'ORDER',110,'Xac nhan ban boi Bùi Bảo Trâm','2026-01-15 14:30:00'),(440,15,28,'SALE',2,'ORDER',111,'Xac nhan ban boi Hoàng Thành Đạt','2026-02-16 14:30:00'),(441,21,28,'SALE',2,'ORDER',111,'Xac nhan ban boi Hoàng Thành Đạt','2026-02-16 14:30:00'),(442,22,29,'SALE',2,'ORDER',112,'Xac nhan ban boi Đỗ Diễm My','2026-03-17 14:30:00'),(443,23,29,'SALE',2,'ORDER',112,'Xac nhan ban boi Đỗ Diễm My','2026-03-17 14:30:00'),(444,24,30,'SALE',2,'ORDER',113,'Xac nhan ban boi Ngô Minh Trí','2026-01-18 14:30:00'),(445,25,30,'SALE',2,'ORDER',113,'Xac nhan ban boi Ngô Minh Trí','2026-01-18 14:30:00'),(446,26,21,'SALE',2,'ORDER',114,'Xac nhan ban boi Nguyễn Lan Anh','2026-04-09 14:30:00'),(447,27,21,'SALE',2,'ORDER',114,'Xac nhan ban boi Nguyễn Lan Anh','2026-04-09 14:30:00'),(448,28,22,'SALE',2,'ORDER',115,'Xac nhan ban boi Trần Minh Tuấn','2026-05-10 14:30:00'),(449,29,22,'SALE',2,'ORDER',115,'Xac nhan ban boi Trần Minh Tuấn','2026-05-10 14:30:00'),(450,30,23,'SALE',2,'ORDER',116,'Xac nhan ban boi Lê Hoàng Yến','2026-06-11 14:30:00'),(451,31,23,'SALE',2,'ORDER',116,'Xac nhan ban boi Lê Hoàng Yến','2026-06-11 14:30:00'),(452,32,24,'SALE',2,'ORDER',117,'Xac nhan ban boi Phạm Quốc Huy','2026-04-12 14:30:00'),(453,33,24,'SALE',2,'ORDER',117,'Xac nhan ban boi Phạm Quốc Huy','2026-04-12 14:30:00'),(454,34,25,'SALE',2,'ORDER',118,'Xac nhan ban boi Võ Thu Thảo','2026-05-13 14:30:00'),(455,35,25,'SALE',2,'ORDER',118,'Xac nhan ban boi Võ Thu Thảo','2026-05-13 14:30:00'),(456,36,26,'SALE',2,'ORDER',119,'Xac nhan ban boi Đặng Đức Thịnh','2026-06-14 14:30:00'),(457,37,26,'SALE',2,'ORDER',119,'Xac nhan ban boi Đặng Đức Thịnh','2026-06-14 14:30:00'),(458,38,27,'SALE',2,'ORDER',120,'Xac nhan ban boi Bùi Bảo Trâm','2026-04-15 14:30:00'),(459,39,27,'SALE',2,'ORDER',120,'Xac nhan ban boi Bùi Bảo Trâm','2026-04-15 14:30:00'),(460,40,28,'SALE',2,'ORDER',121,'Xac nhan ban boi Hoàng Thành Đạt','2026-05-16 14:30:00'),(461,41,28,'SALE',2,'ORDER',121,'Xac nhan ban boi Hoàng Thành Đạt','2026-05-16 14:30:00'),(462,42,29,'SALE',2,'ORDER',122,'Xac nhan ban boi Đỗ Diễm My','2026-06-17 14:30:00'),(463,43,29,'SALE',2,'ORDER',122,'Xac nhan ban boi Đỗ Diễm My','2026-06-17 14:30:00'),(464,44,30,'SALE',2,'ORDER',123,'Xac nhan ban boi Ngô Minh Trí','2026-04-18 14:30:00'),(465,45,30,'SALE',2,'ORDER',123,'Xac nhan ban boi Ngô Minh Trí','2026-04-18 14:30:00'),(466,46,21,'SALE',2,'ORDER',124,'Xac nhan ban boi Nguyễn Lan Anh','2026-07-09 14:30:00'),(467,47,21,'SALE',2,'ORDER',124,'Xac nhan ban boi Nguyễn Lan Anh','2026-07-09 14:30:00'),(468,48,22,'SALE',2,'ORDER',125,'Xac nhan ban boi Trần Minh Tuấn','2026-08-10 14:30:00'),(469,49,22,'SALE',2,'ORDER',125,'Xac nhan ban boi Trần Minh Tuấn','2026-08-10 14:30:00'),(470,50,23,'SALE',2,'ORDER',126,'Xac nhan ban boi Lê Hoàng Yến','2026-09-11 14:30:00'),(471,51,23,'SALE',2,'ORDER',126,'Xac nhan ban boi Lê Hoàng Yến','2026-09-11 14:30:00'),(472,52,24,'SALE',2,'ORDER',127,'Xac nhan ban boi Phạm Quốc Huy','2026-07-12 14:30:00'),(473,53,24,'SALE',2,'ORDER',127,'Xac nhan ban boi Phạm Quốc Huy','2026-07-12 14:30:00'),(474,54,25,'SALE',2,'ORDER',128,'Xac nhan ban boi Võ Thu Thảo','2026-08-13 14:30:00'),(475,55,25,'SALE',2,'ORDER',128,'Xac nhan ban boi Võ Thu Thảo','2026-08-13 14:30:00'),(476,56,26,'SALE',2,'ORDER',129,'Xac nhan ban boi Đặng Đức Thịnh','2026-09-14 14:30:00'),(477,57,26,'SALE',2,'ORDER',129,'Xac nhan ban boi Đặng Đức Thịnh','2026-09-14 14:30:00'),(478,58,27,'SALE',2,'ORDER',130,'Xac nhan ban boi Bùi Bảo Trâm','2026-07-15 14:30:00'),(479,59,27,'SALE',2,'ORDER',130,'Xac nhan ban boi Bùi Bảo Trâm','2026-07-15 14:30:00'),(480,60,28,'SALE',2,'ORDER',131,'Xac nhan ban boi Hoàng Thành Đạt','2026-08-16 14:30:00'),(481,61,28,'SALE',2,'ORDER',131,'Xac nhan ban boi Hoàng Thành Đạt','2026-08-16 14:30:00'),(482,62,29,'SALE',2,'ORDER',132,'Xac nhan ban boi Đỗ Diễm My','2026-09-17 14:30:00'),(483,63,29,'SALE',2,'ORDER',132,'Xac nhan ban boi Đỗ Diễm My','2026-09-17 14:30:00'),(484,64,30,'SALE',2,'ORDER',133,'Xac nhan ban boi Ngô Minh Trí','2026-07-18 14:30:00'),(485,65,30,'SALE',2,'ORDER',133,'Xac nhan ban boi Ngô Minh Trí','2026-07-18 14:30:00'),(486,66,21,'SALE',2,'ORDER',134,'Xac nhan ban boi Nguyễn Lan Anh','2026-10-09 14:30:00'),(487,67,21,'SALE',2,'ORDER',134,'Xac nhan ban boi Nguyễn Lan Anh','2026-10-09 14:30:00'),(488,68,22,'SALE',2,'ORDER',135,'Xac nhan ban boi Trần Minh Tuấn','2026-11-10 14:30:00'),(489,69,22,'SALE',2,'ORDER',135,'Xac nhan ban boi Trần Minh Tuấn','2026-11-10 14:30:00'),(490,70,23,'SALE',2,'ORDER',136,'Xac nhan ban boi Lê Hoàng Yến','2026-12-11 14:30:00'),(491,71,23,'SALE',2,'ORDER',136,'Xac nhan ban boi Lê Hoàng Yến','2026-12-11 14:30:00'),(492,72,24,'SALE',2,'ORDER',137,'Xac nhan ban boi Phạm Quốc Huy','2026-10-12 14:30:00'),(493,73,24,'SALE',2,'ORDER',137,'Xac nhan ban boi Phạm Quốc Huy','2026-10-12 14:30:00'),(494,74,25,'SALE',2,'ORDER',138,'Xac nhan ban boi Võ Thu Thảo','2026-11-13 14:30:00'),(495,75,25,'SALE',2,'ORDER',138,'Xac nhan ban boi Võ Thu Thảo','2026-11-13 14:30:00'),(496,76,26,'SALE',2,'ORDER',139,'Xac nhan ban boi Đặng Đức Thịnh','2026-12-14 14:30:00'),(497,77,26,'SALE',2,'ORDER',139,'Xac nhan ban boi Đặng Đức Thịnh','2026-12-14 14:30:00'),(498,78,27,'SALE',2,'ORDER',140,'Xac nhan ban boi Bùi Bảo Trâm','2026-10-15 14:30:00'),(499,79,27,'SALE',2,'ORDER',140,'Xac nhan ban boi Bùi Bảo Trâm','2026-10-15 14:30:00'),(500,80,28,'SALE',2,'ORDER',141,'Xac nhan ban boi Hoàng Thành Đạt','2026-11-16 14:30:00'),(501,81,28,'SALE',2,'ORDER',141,'Xac nhan ban boi Hoàng Thành Đạt','2026-11-16 14:30:00'),(502,82,29,'SALE',2,'ORDER',142,'Xac nhan ban boi Đỗ Diễm My','2026-12-17 14:30:00'),(503,83,29,'SALE',2,'ORDER',142,'Xac nhan ban boi Đỗ Diễm My','2026-12-17 14:30:00'),(504,84,30,'SALE',2,'ORDER',143,'Xac nhan ban boi Ngô Minh Trí','2026-10-18 14:30:00'),(505,85,30,'SALE',2,'ORDER',143,'Xac nhan ban boi Ngô Minh Trí','2026-10-18 14:30:00'),(506,1,2,'IMPORT',5,'PURCHASE_RECEIPT',42,NULL,'2026-12-05 14:47:45'),(507,92,1,'SALE',10,'ORDER',144,NULL,'2026-12-05 15:26:00'),(508,92,2,'IMPORT',20,'PURCHASE_RECEIPT',63,NULL,'2026-12-05 15:31:33'),(509,6,1,'SALE',1,'ORDER',145,NULL,'2026-12-06 15:35:50'),(510,75,10,'SALE',1,'ORDER',146,NULL,'2026-12-06 15:55:07'),(511,92,10,'SALE',2,'ORDER',146,NULL,'2026-12-06 15:55:07'),(512,3,2,'IMPORT',1,'PURCHASE_RECEIPT',67,NULL,'2026-12-06 16:19:58'),(513,21,2,'IMPORT',1,'PURCHASE_RECEIPT',67,NULL,'2026-12-06 16:19:58'),(514,91,2,'IMPORT',1,'PURCHASE_RECEIPT',67,NULL,'2026-12-06 16:19:58'),(515,21,2,'IMPORT',1,'PURCHASE_RECEIPT',68,NULL,'2026-12-06 16:39:42'),(516,29,2,'IMPORT',1,'PURCHASE_RECEIPT',68,NULL,'2026-12-06 16:39:42'),(517,57,2,'IMPORT',1,'PURCHASE_RECEIPT',68,NULL,'2026-12-06 16:39:42'),(518,63,2,'IMPORT',20,'PURCHASE_RECEIPT',68,NULL,'2026-12-06 16:39:42'),(519,35,10,'SALE',2,'ORDER',147,NULL,'2026-12-06 17:02:02'),(520,59,10,'SALE',1,'ORDER',147,NULL,'2026-12-06 17:02:02'),(521,92,10,'SALE',2,'ORDER',148,NULL,'2026-12-06 17:08:37'),(522,63,10,'SALE',1,'ORDER',149,NULL,'2026-12-06 17:12:03'),(523,83,10,'SALE',1,'ORDER',150,NULL,'2026-12-06 17:17:12'),(524,92,10,'SALE',1,'ORDER',151,NULL,'2026-12-06 17:26:28'),(525,95,10,'SALE',1,'ORDER',152,NULL,'2026-12-06 17:28:43'),(526,91,10,'SALE',1,'ORDER',153,NULL,'2026-12-06 17:33:24'),(527,59,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(528,67,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(529,75,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(530,91,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(531,92,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(532,83,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(533,43,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(534,35,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(535,51,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(536,6,21,'IMPORT',5,'PURCHASE_RECEIPT',69,'Bổ sung tồn kho Q1/2026','2026-02-10 09:30:00'),(537,59,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(538,67,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(539,75,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(540,91,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(541,92,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(542,83,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(543,43,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(544,35,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(545,51,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(546,6,22,'IMPORT',5,'PURCHASE_RECEIPT',70,'Bổ sung tồn kho Q2/2026','2026-05-10 09:30:00'),(547,59,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(548,67,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(549,75,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(550,91,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(551,92,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(552,83,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(553,43,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(554,35,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(555,51,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(556,6,23,'IMPORT',5,'PURCHASE_RECEIPT',71,'Bổ sung tồn kho Q3/2026','2026-08-10 09:30:00'),(557,59,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(558,67,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(559,75,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(560,91,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(561,92,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(562,83,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(563,43,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(564,35,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(565,51,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(566,6,24,'IMPORT',5,'PURCHASE_RECEIPT',72,'Bổ sung tồn kho Q4/2026','2026-11-10 09:30:00'),(567,59,21,'SALE',3,'ORDER',154,'Bán hàng Q1/2026','2026-02-15 11:00:00'),(568,67,21,'SALE',3,'ORDER',154,'Bán hàng Q1/2026','2026-02-15 11:00:00'),(569,75,21,'SALE',4,'ORDER',154,'Bán hàng Q1/2026','2026-02-15 11:00:00'),(570,91,21,'SALE',3,'ORDER',154,'Bán hàng Q1/2026','2026-02-15 11:00:00'),(571,92,21,'SALE',2,'ORDER',154,'Bán hàng Q1/2026','2026-02-15 11:00:00'),(572,83,22,'SALE',3,'ORDER',155,'Bán hàng Q1/2026','2026-02-22 14:50:00'),(573,43,22,'SALE',3,'ORDER',155,'Bán hàng Q1/2026','2026-02-22 14:50:00'),(574,35,22,'SALE',4,'ORDER',155,'Bán hàng Q1/2026','2026-02-22 14:50:00'),(575,51,22,'SALE',4,'ORDER',155,'Bán hàng Q1/2026','2026-02-22 14:50:00'),(576,6,22,'SALE',3,'ORDER',155,'Bán hàng Q1/2026','2026-02-22 14:50:00'),(577,59,22,'SALE',2,'ORDER',156,'Bán hàng Q2/2026','2026-05-15 11:00:00'),(578,67,22,'SALE',4,'ORDER',156,'Bán hàng Q2/2026','2026-05-15 11:00:00'),(579,75,22,'SALE',3,'ORDER',156,'Bán hàng Q2/2026','2026-05-15 11:00:00'),(580,91,22,'SALE',2,'ORDER',156,'Bán hàng Q2/2026','2026-05-15 11:00:00'),(581,92,22,'SALE',3,'ORDER',156,'Bán hàng Q2/2026','2026-05-15 11:00:00'),(582,83,23,'SALE',4,'ORDER',157,'Bán hàng Q2/2026','2026-05-22 14:50:00'),(583,43,23,'SALE',2,'ORDER',157,'Bán hàng Q2/2026','2026-05-22 14:50:00'),(584,35,23,'SALE',3,'ORDER',157,'Bán hàng Q2/2026','2026-05-22 14:50:00'),(585,51,23,'SALE',3,'ORDER',157,'Bán hàng Q2/2026','2026-05-22 14:50:00'),(586,6,23,'SALE',4,'ORDER',157,'Bán hàng Q2/2026','2026-05-22 14:50:00'),(587,59,23,'SALE',4,'ORDER',158,'Bán hàng Q3/2026','2026-08-15 11:00:00'),(588,67,23,'SALE',2,'ORDER',158,'Bán hàng Q3/2026','2026-08-15 11:00:00'),(589,75,23,'SALE',3,'ORDER',158,'Bán hàng Q3/2026','2026-08-15 11:00:00'),(590,91,23,'SALE',3,'ORDER',158,'Bán hàng Q3/2026','2026-08-15 11:00:00'),(591,92,23,'SALE',2,'ORDER',158,'Bán hàng Q3/2026','2026-08-15 11:00:00'),(592,83,24,'SALE',2,'ORDER',159,'Bán hàng Q3/2026','2026-08-22 14:50:00'),(593,43,24,'SALE',4,'ORDER',159,'Bán hàng Q3/2026','2026-08-22 14:50:00'),(594,35,24,'SALE',3,'ORDER',159,'Bán hàng Q3/2026','2026-08-22 14:50:00'),(595,51,24,'SALE',4,'ORDER',159,'Bán hàng Q3/2026','2026-08-22 14:50:00'),(596,6,24,'SALE',3,'ORDER',159,'Bán hàng Q3/2026','2026-08-22 14:50:00'),(597,59,24,'SALE',3,'ORDER',160,'Bán hàng Q4/2026','2026-11-15 11:00:00'),(598,67,24,'SALE',3,'ORDER',160,'Bán hàng Q4/2026','2026-11-15 11:00:00'),(599,75,24,'SALE',2,'ORDER',160,'Bán hàng Q4/2026','2026-11-15 11:00:00'),(600,91,24,'SALE',4,'ORDER',160,'Bán hàng Q4/2026','2026-11-15 11:00:00'),(601,92,24,'SALE',3,'ORDER',160,'Bán hàng Q4/2026','2026-11-15 11:00:00'),(602,83,25,'SALE',3,'ORDER',161,'Bán hàng Q4/2026','2026-11-22 14:50:00'),(603,43,25,'SALE',3,'ORDER',161,'Bán hàng Q4/2026','2026-11-22 14:50:00'),(604,35,25,'SALE',4,'ORDER',161,'Bán hàng Q4/2026','2026-11-22 14:50:00'),(605,51,25,'SALE',3,'ORDER',161,'Bán hàng Q4/2026','2026-11-22 14:50:00'),(606,6,25,'SALE',4,'ORDER',161,'Bán hàng Q4/2026','2026-11-22 14:50:00');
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
INSERT INTO `order_details` VALUES (39,3,2,900000.00,0.00,1800000.00),(40,6,2,900000.00,0.00,1800000.00),(41,9,2,900000.00,0.00,1800000.00),(42,12,2,900000.00,0.00,1800000.00),(43,15,2,900000.00,0.00,1800000.00),(44,23,2,800000.00,0.00,1600000.00),(45,26,2,800000.00,0.00,1600000.00),(46,29,2,750000.00,0.00,1500000.00),(47,32,2,750000.00,0.00,1500000.00),(48,35,2,1200000.00,0.00,2400000.00),(49,38,2,1200000.00,0.00,2400000.00),(50,41,2,1200000.00,0.00,2400000.00),(51,1,2,100000.00,0.00,200000.00),(51,2,1,100000.00,0.00,100000.00),(52,3,1,900000.00,0.00,900000.00),(52,4,1,900000.00,0.00,900000.00),(53,5,2,900000.00,0.00,1800000.00),(53,6,1,900000.00,0.00,900000.00),(54,7,1,900000.00,0.00,900000.00),(54,8,1,900000.00,0.00,900000.00),(55,9,2,900000.00,0.00,1800000.00),(55,10,1,900000.00,0.00,900000.00),(56,11,1,900000.00,0.00,900000.00),(56,12,1,900000.00,0.00,900000.00),(57,13,2,900000.00,0.00,1800000.00),(57,14,1,900000.00,0.00,900000.00),(58,15,1,900000.00,0.00,900000.00),(58,21,1,800000.00,0.00,800000.00),(59,22,2,800000.00,0.00,1600000.00),(59,23,1,800000.00,0.00,800000.00),(60,24,1,800000.00,0.00,800000.00),(60,25,1,800000.00,0.00,800000.00),(61,26,2,800000.00,0.00,1600000.00),(61,27,1,750000.00,0.00,750000.00),(62,28,1,750000.00,0.00,750000.00),(62,29,1,750000.00,0.00,750000.00),(63,30,2,750000.00,0.00,1500000.00),(63,31,1,750000.00,0.00,750000.00),(64,32,1,750000.00,0.00,750000.00),(64,33,1,750000.00,0.00,750000.00),(65,34,2,750000.00,0.00,1500000.00),(65,35,1,1200000.00,0.00,1200000.00),(66,36,1,1200000.00,0.00,1200000.00),(66,37,1,1200000.00,0.00,1200000.00),(67,38,2,1200000.00,0.00,2400000.00),(67,39,1,1200000.00,0.00,1200000.00),(68,40,1,1200000.00,0.00,1200000.00),(68,41,1,1200000.00,0.00,1200000.00),(69,42,2,1200000.00,0.00,2400000.00),(69,43,1,1500000.00,0.00,1500000.00),(70,44,1,1500000.00,0.00,1500000.00),(70,45,1,1500000.00,0.00,1500000.00),(71,46,2,1500000.00,0.00,3000000.00),(71,47,1,1500000.00,0.00,1500000.00),(72,48,1,1500000.00,0.00,1500000.00),(72,49,1,1500000.00,0.00,1500000.00),(73,50,2,1500000.00,0.00,3000000.00),(73,51,1,900000.00,0.00,900000.00),(74,52,1,900000.00,0.00,900000.00),(74,53,1,900000.00,0.00,900000.00),(75,54,2,900000.00,0.00,1800000.00),(75,55,1,900000.00,0.00,900000.00),(76,56,1,900000.00,0.00,900000.00),(76,57,1,900000.00,0.00,900000.00),(77,58,2,900000.00,0.00,1800000.00),(77,59,1,4000000.00,0.00,4000000.00),(78,60,1,4000000.00,0.00,4000000.00),(78,61,1,4000000.00,0.00,4000000.00),(79,62,2,4000000.00,0.00,8000000.00),(79,63,1,4000000.00,0.00,4000000.00),(80,64,1,4000000.00,0.00,4000000.00),(80,65,1,4000000.00,0.00,4000000.00),(81,66,2,4000000.00,0.00,8000000.00),(81,67,1,3000000.00,0.00,3000000.00),(82,68,1,3000000.00,0.00,3000000.00),(82,69,1,3000000.00,0.00,3000000.00),(83,70,2,3000000.00,0.00,6000000.00),(83,71,1,3000000.00,0.00,3000000.00),(84,72,1,3000000.00,0.00,3000000.00),(84,73,1,3000000.00,0.00,3000000.00),(85,74,2,3000000.00,0.00,6000000.00),(85,75,1,2000000.00,0.00,2000000.00),(86,76,1,2000000.00,0.00,2000000.00),(86,77,1,2000000.00,0.00,2000000.00),(87,78,2,2000000.00,0.00,4000000.00),(87,79,1,2000000.00,0.00,2000000.00),(88,80,1,2000000.00,0.00,2000000.00),(88,81,1,2000000.00,0.00,2000000.00),(89,82,2,2000000.00,0.00,4000000.00),(89,83,1,1600000.00,0.00,1600000.00),(90,84,1,1600000.00,0.00,1600000.00),(90,85,1,1600000.00,0.00,1600000.00),(91,86,2,1600000.00,0.00,3200000.00),(91,87,1,1600000.00,0.00,1600000.00),(92,88,1,1600000.00,0.00,1600000.00),(92,89,1,1600000.00,0.00,1600000.00),(93,90,2,1600000.00,0.00,3200000.00),(93,94,1,1000000.00,0.00,1000000.00),(94,91,1,2000000.00,0.00,2000000.00),(94,93,1,700000.00,0.00,700000.00),(95,95,2,100000.00,0.00,200000.00),(95,96,1,100000.00,0.00,100000.00),(96,92,1,2000000.00,0.00,2000000.00),(96,97,1,100000.00,0.00,100000.00),(97,1,2,100000.00,0.00,200000.00),(97,2,1,100000.00,0.00,100000.00),(98,3,1,900000.00,0.00,900000.00),(98,4,1,900000.00,0.00,900000.00),(99,1,2,100000.00,0.00,200000.00),(100,2,2,100000.00,0.00,200000.00),(101,3,2,900000.00,0.00,1800000.00),(102,4,2,900000.00,0.00,1800000.00),(103,5,2,900000.00,0.00,1800000.00),(104,1,2,100000.00,0.00,200000.00),(104,2,2,100000.00,0.00,200000.00),(105,3,2,900000.00,0.00,1800000.00),(105,4,2,900000.00,0.00,1800000.00),(106,5,2,900000.00,0.00,1800000.00),(106,6,2,900000.00,0.00,1800000.00),(107,7,2,900000.00,0.00,1800000.00),(107,8,2,900000.00,0.00,1800000.00),(108,9,2,900000.00,0.00,1800000.00),(108,10,2,900000.00,0.00,1800000.00),(109,11,2,900000.00,0.00,1800000.00),(109,12,2,900000.00,0.00,1800000.00),(110,13,2,900000.00,0.00,1800000.00),(110,14,2,900000.00,0.00,1800000.00),(111,15,2,900000.00,0.00,1800000.00),(111,21,2,800000.00,0.00,1600000.00),(112,22,2,800000.00,0.00,1600000.00),(112,23,2,800000.00,0.00,1600000.00),(113,24,2,800000.00,0.00,1600000.00),(113,25,2,800000.00,0.00,1600000.00),(114,26,2,800000.00,0.00,1600000.00),(114,27,2,750000.00,0.00,1500000.00),(115,28,2,750000.00,0.00,1500000.00),(115,29,2,750000.00,0.00,1500000.00),(116,30,2,750000.00,0.00,1500000.00),(116,31,2,750000.00,0.00,1500000.00),(117,32,2,750000.00,0.00,1500000.00),(117,33,2,750000.00,0.00,1500000.00),(118,34,2,750000.00,0.00,1500000.00),(118,35,2,1200000.00,0.00,2400000.00),(119,36,2,1200000.00,0.00,2400000.00),(119,37,2,1200000.00,0.00,2400000.00),(120,38,2,1200000.00,0.00,2400000.00),(120,39,2,1200000.00,0.00,2400000.00),(121,40,2,1200000.00,0.00,2400000.00),(121,41,2,1200000.00,0.00,2400000.00),(122,42,2,1200000.00,0.00,2400000.00),(122,43,2,1500000.00,0.00,3000000.00),(123,44,2,1500000.00,0.00,3000000.00),(123,45,2,1500000.00,0.00,3000000.00),(124,46,2,1500000.00,0.00,3000000.00),(124,47,2,1500000.00,0.00,3000000.00),(125,48,2,1500000.00,0.00,3000000.00),(125,49,2,1500000.00,0.00,3000000.00),(126,50,2,1500000.00,0.00,3000000.00),(126,51,2,900000.00,0.00,1800000.00),(127,52,2,900000.00,0.00,1800000.00),(127,53,2,900000.00,0.00,1800000.00),(128,54,2,900000.00,0.00,1800000.00),(128,55,2,900000.00,0.00,1800000.00),(129,56,2,900000.00,0.00,1800000.00),(129,57,2,900000.00,0.00,1800000.00),(130,58,2,900000.00,0.00,1800000.00),(130,59,2,4000000.00,0.00,8000000.00),(131,60,2,4000000.00,0.00,8000000.00),(131,61,2,4000000.00,0.00,8000000.00),(132,62,2,4000000.00,0.00,8000000.00),(132,63,2,4000000.00,0.00,8000000.00),(133,64,2,4000000.00,0.00,8000000.00),(133,65,2,4000000.00,0.00,8000000.00),(134,66,2,4000000.00,0.00,8000000.00),(134,67,2,3000000.00,0.00,6000000.00),(135,68,2,3000000.00,0.00,6000000.00),(135,69,2,3000000.00,0.00,6000000.00),(136,70,2,3000000.00,0.00,6000000.00),(136,71,2,3000000.00,0.00,6000000.00),(137,72,2,3000000.00,0.00,6000000.00),(137,73,2,3000000.00,0.00,6000000.00),(138,74,2,3000000.00,0.00,6000000.00),(138,75,2,2000000.00,0.00,4000000.00),(139,76,2,2000000.00,0.00,4000000.00),(139,77,2,2000000.00,0.00,4000000.00),(140,78,2,2000000.00,0.00,4000000.00),(140,79,2,2000000.00,0.00,4000000.00),(141,80,2,2000000.00,0.00,4000000.00),(141,81,2,2000000.00,0.00,4000000.00),(142,82,2,2000000.00,0.00,4000000.00),(142,83,2,1600000.00,0.00,3200000.00),(143,84,2,1600000.00,0.00,3200000.00),(143,85,2,1600000.00,0.00,3200000.00),(144,92,10,2000000.00,0.00,20000000.00),(145,6,1,810000.00,90000.00,810000.00),(146,75,1,2000000.00,0.00,2000000.00),(146,92,2,2000000.00,0.00,4000000.00),(147,35,2,1080000.00,120000.00,2160000.00),(147,59,1,4000000.00,0.00,4000000.00),(148,92,2,2000000.00,0.00,4000000.00),(149,63,1,4000000.00,0.00,4000000.00),(150,83,1,1600000.00,0.00,1600000.00),(151,92,1,2000000.00,0.00,2000000.00),(152,95,1,100000.00,0.00,100000.00),(153,91,1,2000000.00,0.00,2000000.00),(154,59,3,4000000.00,0.00,12000000.00),(154,67,3,3000000.00,0.00,9000000.00),(154,75,4,2000000.00,0.00,8000000.00),(154,91,3,2000000.00,0.00,6000000.00),(154,92,2,2000000.00,0.00,4000000.00),(155,6,3,900000.00,0.00,2700000.00),(155,35,4,1200000.00,0.00,4800000.00),(155,43,3,1500000.00,0.00,4500000.00),(155,51,4,900000.00,0.00,3600000.00),(155,83,3,1600000.00,0.00,4800000.00),(156,59,2,4000000.00,0.00,8000000.00),(156,67,4,3000000.00,0.00,12000000.00),(156,75,3,2000000.00,0.00,6000000.00),(156,91,2,2000000.00,0.00,4000000.00),(156,92,3,2000000.00,0.00,6000000.00),(157,6,4,900000.00,0.00,3600000.00),(157,35,3,1200000.00,0.00,3600000.00),(157,43,2,1500000.00,0.00,3000000.00),(157,51,3,900000.00,0.00,2700000.00),(157,83,4,1600000.00,0.00,6400000.00),(158,59,4,4000000.00,0.00,16000000.00),(158,67,2,3000000.00,0.00,6000000.00),(158,75,3,2000000.00,0.00,6000000.00),(158,91,3,2000000.00,0.00,6000000.00),(158,92,2,2000000.00,0.00,4000000.00),(159,6,3,900000.00,0.00,2700000.00),(159,35,3,1200000.00,0.00,3600000.00),(159,43,4,1500000.00,0.00,6000000.00),(159,51,4,900000.00,0.00,3600000.00),(159,83,2,1600000.00,0.00,3200000.00),(160,59,3,4000000.00,0.00,12000000.00),(160,67,3,3000000.00,0.00,9000000.00),(160,75,2,2000000.00,0.00,4000000.00),(160,91,4,2000000.00,0.00,8000000.00),(160,92,3,2000000.00,0.00,6000000.00),(161,6,4,900000.00,0.00,3600000.00),(161,35,4,1200000.00,0.00,4800000.00),(161,43,3,1500000.00,0.00,4500000.00),(161,51,3,900000.00,0.00,2700000.00),(161,83,3,1600000.00,0.00,4800000.00);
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
  `promotion_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `min_order_amount` decimal(14,2) NOT NULL,
  `discount_percent` decimal(5,2) NOT NULL,
  `max_discount_amount` decimal(14,2) DEFAULT NULL,
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `campaign_id` bigint DEFAULT NULL,
  `additional_tiers` json DEFAULT NULL,
  PRIMARY KEY (`order_promotion_id`),
  KEY `idx_order_promotions_eligibility` (`status`,`start_date`,`end_date`,`min_order_amount`),
  KEY `fk_order_promotions_campaign` (`campaign_id`),
  CONSTRAINT `fk_order_promotions_campaign` FOREIGN KEY (`campaign_id`) REFERENCES `promotion_campaigns` (`campaign_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_order_promotions_cap` CHECK (((`max_discount_amount` is null) or (`max_discount_amount` > 0))),
  CONSTRAINT `chk_order_promotions_dates` CHECK ((`start_date` < `end_date`)),
  CONSTRAINT `chk_order_promotions_min` CHECK ((`min_order_amount` >= 0)),
  CONSTRAINT `chk_order_promotions_percent` CHECK (((`discount_percent` > 0) and (`discount_percent` <= 100)))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_promotions`
--

LOCK TABLES `order_promotions` WRITE;
/*!40000 ALTER TABLE `order_promotions` DISABLE KEYS */;
INSERT INTO `order_promotions` (`order_promotion_id`,`promotion_name`,`description`,`min_order_amount`,`discount_percent`,`max_discount_amount`,`start_date`,`end_date`,`status`,`campaign_id`) VALUES (1,'Voucher 10% cho đơn từ 1tr đồng','Giảm giá 10% cho đơn hàng từ 1.000.000đ tối đa 50k',1000000.00,10.00,50000.00,'2026-10-03 11:43:00','2027-11-11 11:44:00','INACTIVE',NULL),(2,'Premium','',1000000.00,10.00,50000.00,'2026-11-28 17:43:00','2027-11-25 17:43:00','ACTIVE',NULL),(3,'MUA NHIỀU GIẢM SÂU','',1000000.00,20.00,NULL,'2026-12-01 17:32:00','2027-01-31 17:32:00','ACTIVE',3);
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
  `shipping_province` varchar(100) DEFAULT NULL,
  `sales_channel` enum('WEB','MOBILE','UNKNOWN') NOT NULL DEFAULT 'UNKNOWN',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `confirmed_by_user_id` bigint DEFAULT NULL,
  `confirmed_by_name` varchar(150) DEFAULT NULL,
  `confirmed_at` datetime DEFAULT NULL,
  PRIMARY KEY (`order_id`),
  KEY `fk_orders_customer` (`customer_id`),
  KEY `fk_orders_voucher` (`voucher_id`),
  KEY `idx_orders_order_promotion` (`order_promotion_id`),
  KEY `idx_orders_sales_channel_created_at` (`sales_channel`,`created_at`),
  KEY `fk_orders_confirmed_by` (`confirmed_by_user_id`),
  CONSTRAINT `fk_orders_confirmed_by` FOREIGN KEY (`confirmed_by_user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_orders_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`),
  CONSTRAINT `fk_orders_order_promotion` FOREIGN KEY (`order_promotion_id`) REFERENCES `order_promotions` (`order_promotion_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_orders_voucher` FOREIGN KEY (`voucher_id`) REFERENCES `vouchers` (`voucher_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_orders_discount` CHECK ((`discount_amount` >= 0)),
  CONSTRAINT `chk_orders_final` CHECK ((`final_amount` >= 0)),
  CONSTRAINT `chk_orders_order_promotion_discount` CHECK ((`order_promotion_discount` >= 0)),
  CONSTRAINT `chk_orders_shipping_fee` CHECK ((`shipping_fee` >= 0)),
  CONSTRAINT `chk_orders_total` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=162 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (39,1,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2025-02-15 14:15:00','2026-12-06 15:43:45',2,'Quản lý','2025-02-15 15:15:00'),(40,2,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2025-02-20 14:15:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2025-02-20 15:15:00'),(41,3,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2025-02-25 14:15:00','2026-12-06 15:43:45',2,'Quản lý','2025-02-25 15:15:00'),(42,4,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2025-05-15 14:15:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2025-05-15 15:15:00'),(43,5,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2025-05-20 14:15:00','2026-12-06 15:43:45',2,'Quản lý','2025-05-20 15:15:00'),(44,6,NULL,NULL,1600000.00,0.00,NULL,NULL,0.00,0.00,1600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2025-05-25 14:15:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2025-05-25 15:15:00'),(45,7,NULL,NULL,1600000.00,0.00,NULL,NULL,0.00,0.00,1600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2025-08-15 14:15:00','2026-12-06 15:43:45',2,'Quản lý','2025-08-15 15:15:00'),(46,8,NULL,NULL,1500000.00,0.00,NULL,NULL,0.00,0.00,1500000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2025-08-20 14:15:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2025-08-20 15:15:00'),(47,9,NULL,NULL,1500000.00,0.00,NULL,NULL,0.00,0.00,1500000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2025-08-25 14:15:00','2026-12-06 15:43:45',2,'Quản lý','2025-08-25 15:15:00'),(48,10,NULL,NULL,2400000.00,0.00,NULL,NULL,0.00,0.00,2400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2025-11-15 14:15:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2025-11-15 15:15:00'),(49,11,NULL,NULL,2400000.00,0.00,NULL,NULL,0.00,0.00,2400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2025-11-20 14:15:00','2026-12-06 15:43:45',2,'Quản lý','2025-11-20 15:15:00'),(50,12,NULL,NULL,2400000.00,0.00,NULL,NULL,0.00,0.00,2400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2025-11-25 14:15:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2025-11-25 15:15:00'),(51,1,NULL,NULL,300000.00,0.00,NULL,NULL,0.00,0.00,300000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-01-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-01-08 15:30:00'),(52,2,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-01-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-01-14 15:30:00'),(53,3,NULL,NULL,2700000.00,0.00,NULL,NULL,0.00,0.00,2700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-01-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-01-20 15:30:00'),(54,4,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-01-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-01-26 15:30:00'),(55,5,NULL,NULL,2700000.00,0.00,NULL,NULL,0.00,0.00,2700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-02-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-02-08 15:30:00'),(56,6,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-02-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-02-14 15:30:00'),(57,7,NULL,NULL,2700000.00,0.00,NULL,NULL,0.00,0.00,2700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-02-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-02-20 15:30:00'),(58,8,NULL,NULL,1700000.00,0.00,NULL,NULL,0.00,0.00,1700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-02-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-02-26 15:30:00'),(59,9,NULL,NULL,2400000.00,0.00,NULL,NULL,0.00,0.00,2400000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-03-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-03-08 15:30:00'),(60,10,NULL,NULL,1600000.00,0.00,NULL,NULL,0.00,0.00,1600000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-03-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-03-14 15:30:00'),(61,11,NULL,NULL,2350000.00,0.00,NULL,NULL,0.00,0.00,2350000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-03-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-03-20 15:30:00'),(62,12,NULL,NULL,1500000.00,0.00,NULL,NULL,0.00,0.00,1500000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-03-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-03-26 15:30:00'),(63,13,NULL,NULL,2250000.00,0.00,NULL,NULL,0.00,0.00,2250000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-04-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-04-08 15:30:00'),(64,14,NULL,NULL,1500000.00,0.00,NULL,NULL,0.00,0.00,1500000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-04-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-04-14 15:30:00'),(65,15,NULL,NULL,2700000.00,0.00,NULL,NULL,0.00,0.00,2700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-04-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-04-20 15:30:00'),(66,1,NULL,NULL,2400000.00,0.00,NULL,NULL,0.00,0.00,2400000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-04-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-04-26 15:30:00'),(67,2,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-05-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-05-08 15:30:00'),(68,3,NULL,NULL,2400000.00,0.00,NULL,NULL,0.00,0.00,2400000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-05-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-05-14 15:30:00'),(69,4,NULL,NULL,3900000.00,0.00,NULL,NULL,0.00,0.00,3900000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-05-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-05-20 15:30:00'),(70,5,NULL,NULL,3000000.00,0.00,NULL,NULL,0.00,0.00,3000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-05-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-05-26 15:30:00'),(71,6,NULL,NULL,4500000.00,0.00,NULL,NULL,0.00,0.00,4500000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-06-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-06-08 15:30:00'),(72,7,NULL,NULL,3000000.00,0.00,NULL,NULL,0.00,0.00,3000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-06-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-06-14 15:30:00'),(73,8,NULL,NULL,3900000.00,0.00,NULL,NULL,0.00,0.00,3900000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-06-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-06-20 15:30:00'),(74,9,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-06-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-06-26 15:30:00'),(75,10,NULL,NULL,2700000.00,0.00,NULL,NULL,0.00,0.00,2700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-07-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-07-08 15:30:00'),(76,11,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-07-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-07-14 15:30:00'),(77,12,NULL,NULL,5800000.00,0.00,NULL,NULL,0.00,0.00,5800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-07-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-07-20 15:30:00'),(78,13,NULL,NULL,8000000.00,0.00,NULL,NULL,0.00,0.00,8000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-07-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-07-26 15:30:00'),(79,14,NULL,NULL,12000000.00,0.00,NULL,NULL,0.00,0.00,12000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-08-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-08-08 15:30:00'),(80,15,NULL,NULL,8000000.00,0.00,NULL,NULL,0.00,0.00,8000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-08-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-08-14 15:30:00'),(81,1,NULL,NULL,11000000.00,0.00,NULL,NULL,0.00,0.00,11000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-08-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-08-20 15:30:00'),(82,2,NULL,NULL,6000000.00,0.00,NULL,NULL,0.00,0.00,6000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-08-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-08-26 15:30:00'),(83,3,NULL,NULL,9000000.00,0.00,NULL,NULL,0.00,0.00,9000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-09-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-09-08 15:30:00'),(84,4,NULL,NULL,6000000.00,0.00,NULL,NULL,0.00,0.00,6000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-09-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-09-14 15:30:00'),(85,5,NULL,NULL,8000000.00,0.00,NULL,NULL,0.00,0.00,8000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-09-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-09-20 15:30:00'),(86,6,NULL,NULL,4000000.00,0.00,NULL,NULL,0.00,0.00,4000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-09-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-09-26 15:30:00'),(87,7,NULL,NULL,6000000.00,0.00,NULL,NULL,0.00,0.00,6000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-10-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-10-08 15:30:00'),(88,8,NULL,NULL,4000000.00,0.00,NULL,NULL,0.00,0.00,4000000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-10-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-10-14 15:30:00'),(89,9,NULL,NULL,5600000.00,0.00,NULL,NULL,0.00,0.00,5600000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-10-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-10-20 15:30:00'),(90,10,NULL,NULL,3200000.00,0.00,NULL,NULL,0.00,0.00,3200000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-10-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-10-26 15:30:00'),(91,11,NULL,NULL,4800000.00,0.00,NULL,NULL,0.00,0.00,4800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-11-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-11-08 15:30:00'),(92,12,NULL,NULL,3200000.00,0.00,NULL,NULL,0.00,0.00,3200000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-11-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-11-14 15:30:00'),(93,13,NULL,NULL,4200000.00,0.00,NULL,NULL,0.00,0.00,4200000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-11-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-11-20 15:30:00'),(94,14,NULL,NULL,2700000.00,0.00,NULL,NULL,0.00,0.00,2700000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-11-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-11-26 15:30:00'),(95,15,NULL,NULL,300000.00,0.00,NULL,NULL,0.00,0.00,300000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-08 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-12-08 15:30:00'),(96,1,NULL,NULL,2100000.00,0.00,NULL,NULL,0.00,0.00,2100000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-12-14 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-12-14 15:30:00'),(97,2,NULL,NULL,300000.00,0.00,NULL,NULL,0.00,0.00,300000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-20 15:00:00','2026-12-06 15:43:45',2,'Quản lý','2026-12-20 15:30:00'),(98,3,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Quan 1, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-12-26 15:00:00','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-12-26 15:30:00'),(99,1,NULL,NULL,200000.00,0.00,NULL,NULL,0.00,0.00,200000.00,'DELIVERED','Thu Duc, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-05 14:13:47','2026-12-06 15:43:45',2,'Quản lý','2026-12-05 14:13:47'),(100,2,NULL,NULL,200000.00,0.00,NULL,NULL,0.00,0.00,200000.00,'DELIVERED','Thu Duc, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-12-04 14:13:47','2026-12-06 15:43:45',2,'Quản lý','2026-12-05 14:27:16'),(101,3,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Thu Duc, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-03 14:13:47','2026-12-06 15:43:45',2,'Quản lý','2026-12-03 14:13:47'),(102,4,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'DELIVERED','Thu Duc, TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-12-02 14:13:47','2026-12-06 15:43:45',20,'Tự Tin Lê','2026-12-02 14:13:47'),(103,5,NULL,NULL,1800000.00,0.00,NULL,NULL,0.00,0.00,1800000.00,'CANCELLED','Thu Duc, TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-01 14:13:47','2026-12-06 15:43:45',NULL,NULL,NULL),(104,1,NULL,NULL,400000.00,0.00,NULL,NULL,0.00,0.00,400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-01-09 14:30:00','2026-12-06 15:43:45',21,'Nguyễn Lan Anh','2026-01-09 15:00:00'),(105,2,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-02-10 14:30:00','2026-12-06 15:43:45',22,'Trần Minh Tuấn','2026-02-10 15:00:00'),(106,3,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-03-11 14:30:00','2026-12-06 15:43:45',23,'Lê Hoàng Yến','2026-03-11 15:00:00'),(107,4,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-01-12 14:30:00','2026-12-06 15:43:45',24,'Phạm Quốc Huy','2026-01-12 15:00:00'),(108,5,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-02-13 14:30:00','2026-12-06 15:43:45',25,'Võ Thu Thảo','2026-02-13 15:00:00'),(109,6,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-03-14 14:30:00','2026-12-06 15:43:45',26,'Đặng Đức Thịnh','2026-03-14 15:00:00'),(110,7,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-01-15 14:30:00','2026-12-06 15:43:45',27,'Bùi Bảo Trâm','2026-01-15 15:00:00'),(111,8,NULL,NULL,3400000.00,0.00,NULL,NULL,0.00,0.00,3400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-02-16 14:30:00','2026-12-06 15:43:45',28,'Hoàng Thành Đạt','2026-02-16 15:00:00'),(112,9,NULL,NULL,3200000.00,0.00,NULL,NULL,0.00,0.00,3200000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-03-17 14:30:00','2026-12-06 15:43:45',29,'Đỗ Diễm My','2026-03-17 15:00:00'),(113,10,NULL,NULL,3200000.00,0.00,NULL,NULL,0.00,0.00,3200000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-01-18 14:30:00','2026-12-06 15:43:45',30,'Ngô Minh Trí','2026-01-18 15:00:00'),(114,11,NULL,NULL,3100000.00,0.00,NULL,NULL,0.00,0.00,3100000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-04-09 14:30:00','2026-12-06 15:43:45',21,'Nguyễn Lan Anh','2026-04-09 15:00:00'),(115,12,NULL,NULL,3000000.00,0.00,NULL,NULL,0.00,0.00,3000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-05-10 14:30:00','2026-12-06 15:43:45',22,'Trần Minh Tuấn','2026-05-10 15:00:00'),(116,13,NULL,NULL,3000000.00,0.00,NULL,NULL,0.00,0.00,3000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-06-11 14:30:00','2026-12-06 15:43:45',23,'Lê Hoàng Yến','2026-06-11 15:00:00'),(117,14,NULL,NULL,3000000.00,0.00,NULL,NULL,0.00,0.00,3000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-04-12 14:30:00','2026-12-06 15:43:45',24,'Phạm Quốc Huy','2026-04-12 15:00:00'),(118,15,NULL,NULL,3900000.00,0.00,NULL,NULL,0.00,0.00,3900000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-05-13 14:30:00','2026-12-06 15:43:45',25,'Võ Thu Thảo','2026-05-13 15:00:00'),(119,1,NULL,NULL,4800000.00,0.00,NULL,NULL,0.00,0.00,4800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-06-14 14:30:00','2026-12-06 15:43:45',26,'Đặng Đức Thịnh','2026-06-14 15:00:00'),(120,2,NULL,NULL,4800000.00,0.00,NULL,NULL,0.00,0.00,4800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-04-15 14:30:00','2026-12-06 15:43:45',27,'Bùi Bảo Trâm','2026-04-15 15:00:00'),(121,3,NULL,NULL,4800000.00,0.00,NULL,NULL,0.00,0.00,4800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-05-16 14:30:00','2026-12-06 15:43:45',28,'Hoàng Thành Đạt','2026-05-16 15:00:00'),(122,4,NULL,NULL,5400000.00,0.00,NULL,NULL,0.00,0.00,5400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-06-17 14:30:00','2026-12-06 15:43:45',29,'Đỗ Diễm My','2026-06-17 15:00:00'),(123,5,NULL,NULL,6000000.00,0.00,NULL,NULL,0.00,0.00,6000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-04-18 14:30:00','2026-12-06 15:43:45',30,'Ngô Minh Trí','2026-04-18 15:00:00'),(124,6,NULL,NULL,6000000.00,0.00,NULL,NULL,0.00,0.00,6000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-07-09 14:30:00','2026-12-06 15:43:45',21,'Nguyễn Lan Anh','2026-07-09 15:00:00'),(125,7,NULL,NULL,6000000.00,0.00,NULL,NULL,0.00,0.00,6000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-08-10 14:30:00','2026-12-06 15:43:45',22,'Trần Minh Tuấn','2026-08-10 15:00:00'),(126,8,NULL,NULL,4800000.00,0.00,NULL,NULL,0.00,0.00,4800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-09-11 14:30:00','2026-12-06 15:43:45',23,'Lê Hoàng Yến','2026-09-11 15:00:00'),(127,9,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-07-12 14:30:00','2026-12-06 15:43:45',24,'Phạm Quốc Huy','2026-07-12 15:00:00'),(128,10,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-08-13 14:30:00','2026-12-06 15:43:45',25,'Võ Thu Thảo','2026-08-13 15:00:00'),(129,11,NULL,NULL,3600000.00,0.00,NULL,NULL,0.00,0.00,3600000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-09-14 14:30:00','2026-12-06 15:43:45',26,'Đặng Đức Thịnh','2026-09-14 15:00:00'),(130,12,NULL,NULL,9800000.00,0.00,NULL,NULL,0.00,0.00,9800000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-07-15 14:30:00','2026-12-06 15:43:45',27,'Bùi Bảo Trâm','2026-07-15 15:00:00'),(131,13,NULL,NULL,16000000.00,0.00,NULL,NULL,0.00,0.00,16000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-08-16 14:30:00','2026-12-06 15:43:45',28,'Hoàng Thành Đạt','2026-08-16 15:00:00'),(132,14,NULL,NULL,16000000.00,0.00,NULL,NULL,0.00,0.00,16000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-09-17 14:30:00','2026-12-06 15:43:45',29,'Đỗ Diễm My','2026-09-17 15:00:00'),(133,15,NULL,NULL,16000000.00,0.00,NULL,NULL,0.00,0.00,16000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-07-18 14:30:00','2026-12-06 15:43:45',30,'Ngô Minh Trí','2026-07-18 15:00:00'),(134,1,NULL,NULL,14000000.00,0.00,NULL,NULL,0.00,0.00,14000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-10-09 14:30:00','2026-12-06 15:43:45',21,'Nguyễn Lan Anh','2026-10-09 15:00:00'),(135,2,NULL,NULL,12000000.00,0.00,NULL,NULL,0.00,0.00,12000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-11-10 14:30:00','2026-12-06 15:43:45',22,'Trần Minh Tuấn','2026-11-10 15:00:00'),(136,3,NULL,NULL,12000000.00,0.00,NULL,NULL,0.00,0.00,12000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-11 14:30:00','2026-12-06 15:43:45',23,'Lê Hoàng Yến','2026-12-11 15:00:00'),(137,4,NULL,NULL,12000000.00,0.00,NULL,NULL,0.00,0.00,12000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-10-12 14:30:00','2026-12-06 15:43:45',24,'Phạm Quốc Huy','2026-10-12 15:00:00'),(138,5,NULL,NULL,10000000.00,0.00,NULL,NULL,0.00,0.00,10000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-11-13 14:30:00','2026-12-06 15:43:45',25,'Võ Thu Thảo','2026-11-13 15:00:00'),(139,6,NULL,NULL,8000000.00,0.00,NULL,NULL,0.00,0.00,8000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-12-14 14:30:00','2026-12-06 15:43:45',26,'Đặng Đức Thịnh','2026-12-14 15:00:00'),(140,7,NULL,NULL,8000000.00,0.00,NULL,NULL,0.00,0.00,8000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-10-15 14:30:00','2026-12-06 15:43:45',27,'Bùi Bảo Trâm','2026-10-15 15:00:00'),(141,8,NULL,NULL,8000000.00,0.00,NULL,NULL,0.00,0.00,8000000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-11-16 14:30:00','2026-12-06 15:43:45',28,'Hoàng Thành Đạt','2026-11-16 15:00:00'),(142,9,NULL,NULL,7200000.00,0.00,NULL,NULL,0.00,0.00,7200000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','MOBILE','2026-12-17 14:30:00','2026-12-06 15:43:45',29,'Đỗ Diễm My','2026-12-17 15:00:00'),(143,10,NULL,NULL,6400000.00,0.00,NULL,NULL,0.00,0.00,6400000.00,'DELIVERED','TP. Ho Chi Minh','TP. Hồ Chí Minh','WEB','2026-10-18 14:30:00','2026-12-06 15:43:45',30,'Ngô Minh Trí','2026-10-18 15:00:00'),(144,1,2,2,20000000.00,2992500.00,'Premium',10.00,50000.00,0.00,16957500.00,'DELIVERED','Tòa D1, Vinhomes Q9 TPHCM','TP. Hồ Chí Minh','WEB','2026-12-05 15:26:00','2026-12-06 15:43:45',2,'Quản lý','2026-12-05 15:29:55'),(145,1,2,NULL,810000.00,121500.00,NULL,NULL,0.00,0.00,688500.00,'DELIVERED','Tòa D1, Vinhomes Q9','TP. Hồ Chí Minh','WEB','2026-12-06 15:35:50','2026-12-06 15:36:33',2,'Quản lý','2026-12-06 15:36:33'),(146,6,2,2,6000000.00,892500.00,'Premium',10.00,50000.00,0.00,5057500.00,'DELIVERED','12 Nguyễn Huệ','An Giang','WEB','2026-12-06 15:55:07','2026-12-06 15:55:44',2,'Quản lý','2026-12-06 15:55:44'),(147,6,2,2,6160000.00,916500.00,'Premium',10.00,50000.00,0.00,5193500.00,'PENDING','12 Nguyễn Huệ, Quận 1','Hà Nội','WEB','2026-12-06 17:02:02','2026-12-06 17:02:02',NULL,NULL,NULL),(148,6,2,2,4000000.00,592500.00,'Premium',10.00,50000.00,0.00,3357500.00,'DELIVERED','12 Nguyễn Huệ','Hà Nội','WEB','2026-12-06 17:08:37','2026-12-06 17:33:55',2,'Quản lý','2026-12-06 17:33:56'),(149,6,2,2,4000000.00,592500.00,'Premium',10.00,50000.00,0.00,3357500.00,'DELIVERED','34 phố cổ','Hà Nội','WEB','2026-12-06 17:12:03','2026-12-06 17:33:48',2,'Quản lý','2026-12-06 17:33:49'),(150,6,NULL,2,1600000.00,0.00,'Premium',10.00,50000.00,0.00,1550000.00,'DELIVERED','12 Nguyễn Huệ','Hà Nội','WEB','2026-12-06 17:17:12','2026-12-06 17:33:45',2,'Quản lý','2026-12-06 17:33:46'),(151,6,2,2,2000000.00,292500.00,'Premium',10.00,50000.00,0.00,1657500.00,'DELIVERED','12 Nguyễn Huệ, Quận 1, TP. HCM','Hà Nội','WEB','2026-12-06 17:26:28','2026-12-06 17:33:39',2,'Quản lý','2026-12-06 17:33:40'),(152,6,2,NULL,100000.00,15000.00,NULL,NULL,0.00,0.00,85000.00,'DELIVERED','102 phố cổ','Hà Nội','WEB','2026-12-06 17:28:43','2026-12-06 17:33:43',2,'Quản lý','2026-12-06 17:33:43'),(153,6,NULL,2,2000000.00,0.00,'Premium',10.00,50000.00,0.00,1950000.00,'DELIVERED','102 phố cổ','Hà Nội','WEB','2026-12-06 17:33:24','2026-12-06 17:33:36',2,'Quản lý','2026-12-06 17:33:36'),(154,6,NULL,NULL,39000000.00,0.00,NULL,NULL,0.00,0.00,39000000.00,'DELIVERED','12 Nguyễn Huệ, Quận 1','Thành phố Hồ Chí Minh','WEB','2026-02-15 10:30:00','2026-02-15 11:00:00',21,'Nguyễn Lan Anh','2026-02-15 11:00:00'),(155,7,NULL,NULL,20400000.00,0.00,NULL,NULL,0.00,0.00,20400000.00,'DELIVERED','45 Lê Lợi, Hoàn Kiếm','Hà Nội','MOBILE','2026-02-22 14:20:00','2026-02-22 14:50:00',22,'Trần Minh Tuấn','2026-02-22 14:50:00'),(156,8,NULL,NULL,36000000.00,0.00,NULL,NULL,0.00,0.00,36000000.00,'DELIVERED','88 Tràng Tiền, Hoàn Kiếm','Hà Nội','WEB','2026-05-15 10:30:00','2026-05-15 11:00:00',22,'Trần Minh Tuấn','2026-05-15 11:00:00'),(157,9,NULL,NULL,19300000.00,0.00,NULL,NULL,0.00,0.00,19300000.00,'DELIVERED','210 Cách Mạng Tháng 8, Quận 10','Thành phố Hồ Chí Minh','MOBILE','2026-05-22 14:20:00','2026-05-22 14:50:00',23,'Lê Hoàng Yến','2026-05-22 14:50:00'),(158,10,NULL,NULL,38000000.00,0.00,NULL,NULL,0.00,0.00,38000000.00,'DELIVERED','15 Bạch Đằng, Hải Châu','Đà Nẵng','WEB','2026-08-15 10:30:00','2026-08-15 11:00:00',23,'Lê Hoàng Yến','2026-08-15 11:00:00'),(159,11,NULL,NULL,19100000.00,0.00,NULL,NULL,0.00,0.00,19100000.00,'DELIVERED','34 Trần Phú, Sơn Trà','Đà Nẵng','MOBILE','2026-08-22 14:20:00','2026-08-22 14:50:00',24,'Phạm Quốc Huy','2026-08-22 14:50:00'),(160,12,NULL,NULL,39000000.00,0.00,NULL,NULL,0.00,0.00,39000000.00,'DELIVERED','79 Hai Bà Trưng, Ninh Kiều','Cần Thơ','WEB','2026-11-15 10:30:00','2026-11-15 11:00:00',24,'Phạm Quốc Huy','2026-11-15 11:00:00'),(161,13,NULL,NULL,20400000.00,0.00,NULL,NULL,0.00,0.00,20400000.00,'DELIVERED','102 Quang Trung, Gò Vấp','Thành phố Hồ Chí Minh','MOBILE','2026-11-22 14:20:00','2026-11-22 14:50:00',25,'Võ Thu Thảo','2026-11-22 14:50:00');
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
) ENGINE=InnoDB AUTO_INCREMENT=114 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,39,'COD',1800000.00,'PAID',NULL,'2025-02-17 14:15:00','2025-02-15 14:15:00'),(2,40,'COD',1800000.00,'PAID',NULL,'2025-02-22 14:15:00','2025-02-20 14:15:00'),(3,41,'COD',1800000.00,'PAID',NULL,'2025-02-27 14:15:00','2025-02-25 14:15:00'),(4,42,'COD',1800000.00,'PAID',NULL,'2025-05-17 14:15:00','2025-05-15 14:15:00'),(5,43,'COD',1800000.00,'PAID',NULL,'2025-05-22 14:15:00','2025-05-20 14:15:00'),(6,44,'COD',1600000.00,'PAID',NULL,'2025-05-27 14:15:00','2025-05-25 14:15:00'),(7,45,'COD',1600000.00,'PAID',NULL,'2025-08-17 14:15:00','2025-08-15 14:15:00'),(8,46,'COD',1500000.00,'PAID',NULL,'2025-08-22 14:15:00','2025-08-20 14:15:00'),(9,47,'COD',1500000.00,'PAID',NULL,'2025-08-27 14:15:00','2025-08-25 14:15:00'),(10,48,'COD',2400000.00,'PAID',NULL,'2025-11-17 14:15:00','2025-11-15 14:15:00'),(11,49,'COD',2400000.00,'PAID',NULL,'2025-11-22 14:15:00','2025-11-20 14:15:00'),(12,50,'COD',2400000.00,'PAID',NULL,'2025-11-27 14:15:00','2025-11-25 14:15:00'),(13,51,'BANKING',300000.00,'PAID',NULL,'2026-01-09 15:00:00','2026-01-08 15:00:00'),(14,52,'VNPAY',1800000.00,'PAID',NULL,'2026-01-15 15:00:00','2026-01-14 15:00:00'),(15,53,'MOMO',2700000.00,'PAID',NULL,'2026-01-21 15:00:00','2026-01-20 15:00:00'),(16,54,'COD',1800000.00,'PAID',NULL,'2026-01-27 15:00:00','2026-01-26 15:00:00'),(17,55,'BANKING',2700000.00,'PAID',NULL,'2026-02-09 15:00:00','2026-02-08 15:00:00'),(18,56,'VNPAY',1800000.00,'PAID',NULL,'2026-02-15 15:00:00','2026-02-14 15:00:00'),(19,57,'MOMO',2700000.00,'PAID',NULL,'2026-02-21 15:00:00','2026-02-20 15:00:00'),(20,58,'COD',1700000.00,'PAID',NULL,'2026-02-27 15:00:00','2026-02-26 15:00:00'),(21,59,'BANKING',2400000.00,'PAID',NULL,'2026-03-09 15:00:00','2026-03-08 15:00:00'),(22,60,'VNPAY',1600000.00,'PAID',NULL,'2026-03-15 15:00:00','2026-03-14 15:00:00'),(23,61,'MOMO',2350000.00,'PAID',NULL,'2026-03-21 15:00:00','2026-03-20 15:00:00'),(24,62,'COD',1500000.00,'PAID',NULL,'2026-03-27 15:00:00','2026-03-26 15:00:00'),(25,63,'BANKING',2250000.00,'PAID',NULL,'2026-04-09 15:00:00','2026-04-08 15:00:00'),(26,64,'VNPAY',1500000.00,'PAID',NULL,'2026-04-15 15:00:00','2026-04-14 15:00:00'),(27,65,'MOMO',2700000.00,'PAID',NULL,'2026-04-21 15:00:00','2026-04-20 15:00:00'),(28,66,'COD',2400000.00,'PAID',NULL,'2026-04-27 15:00:00','2026-04-26 15:00:00'),(29,67,'BANKING',3600000.00,'PAID',NULL,'2026-05-09 15:00:00','2026-05-08 15:00:00'),(30,68,'VNPAY',2400000.00,'PAID',NULL,'2026-05-15 15:00:00','2026-05-14 15:00:00'),(31,69,'MOMO',3900000.00,'PAID',NULL,'2026-05-21 15:00:00','2026-05-20 15:00:00'),(32,70,'COD',3000000.00,'PAID',NULL,'2026-05-27 15:00:00','2026-05-26 15:00:00'),(33,71,'BANKING',4500000.00,'PAID',NULL,'2026-06-09 15:00:00','2026-06-08 15:00:00'),(34,72,'VNPAY',3000000.00,'PAID',NULL,'2026-06-15 15:00:00','2026-06-14 15:00:00'),(35,73,'MOMO',3900000.00,'PAID',NULL,'2026-06-21 15:00:00','2026-06-20 15:00:00'),(36,74,'COD',1800000.00,'PAID',NULL,'2026-06-27 15:00:00','2026-06-26 15:00:00'),(37,75,'BANKING',2700000.00,'PAID',NULL,'2026-07-09 15:00:00','2026-07-08 15:00:00'),(38,76,'VNPAY',1800000.00,'PAID',NULL,'2026-07-15 15:00:00','2026-07-14 15:00:00'),(39,77,'MOMO',5800000.00,'PAID',NULL,'2026-07-21 15:00:00','2026-07-20 15:00:00'),(40,78,'COD',8000000.00,'PAID',NULL,'2026-07-27 15:00:00','2026-07-26 15:00:00'),(41,79,'BANKING',12000000.00,'PAID',NULL,'2026-08-09 15:00:00','2026-08-08 15:00:00'),(42,80,'VNPAY',8000000.00,'PAID',NULL,'2026-08-15 15:00:00','2026-08-14 15:00:00'),(43,81,'MOMO',11000000.00,'PAID',NULL,'2026-08-21 15:00:00','2026-08-20 15:00:00'),(44,82,'COD',6000000.00,'PAID',NULL,'2026-08-27 15:00:00','2026-08-26 15:00:00'),(45,83,'BANKING',9000000.00,'PAID',NULL,'2026-09-09 15:00:00','2026-09-08 15:00:00'),(46,84,'VNPAY',6000000.00,'PAID',NULL,'2026-09-15 15:00:00','2026-09-14 15:00:00'),(47,85,'MOMO',8000000.00,'PAID',NULL,'2026-09-21 15:00:00','2026-09-20 15:00:00'),(48,86,'COD',4000000.00,'PAID',NULL,'2026-09-27 15:00:00','2026-09-26 15:00:00'),(49,87,'BANKING',6000000.00,'PAID',NULL,'2026-10-09 15:00:00','2026-10-08 15:00:00'),(50,88,'VNPAY',4000000.00,'PAID',NULL,'2026-10-15 15:00:00','2026-10-14 15:00:00'),(51,89,'MOMO',5600000.00,'PAID',NULL,'2026-10-21 15:00:00','2026-10-20 15:00:00'),(52,90,'COD',3200000.00,'PAID',NULL,'2026-10-27 15:00:00','2026-10-26 15:00:00'),(53,91,'BANKING',4800000.00,'PAID',NULL,'2026-11-09 15:00:00','2026-11-08 15:00:00'),(54,92,'VNPAY',3200000.00,'PAID',NULL,'2026-11-15 15:00:00','2026-11-14 15:00:00'),(55,93,'MOMO',4200000.00,'PAID',NULL,'2026-11-21 15:00:00','2026-11-20 15:00:00'),(56,94,'COD',2700000.00,'PAID',NULL,'2026-11-27 15:00:00','2026-11-26 15:00:00'),(57,95,'BANKING',300000.00,'PAID',NULL,'2026-12-09 15:00:00','2026-12-08 15:00:00'),(58,96,'VNPAY',2100000.00,'PAID',NULL,'2026-12-15 15:00:00','2026-12-14 15:00:00'),(59,97,'MOMO',300000.00,'PAID',NULL,'2026-12-21 15:00:00','2026-12-20 15:00:00'),(60,98,'COD',1800000.00,'PAID',NULL,'2026-12-27 15:00:00','2026-12-26 15:00:00'),(61,99,'COD',200000.00,'PAID',NULL,'2026-12-05 14:13:47','2026-12-05 14:13:47'),(62,100,'COD',200000.00,'PENDING',NULL,NULL,'2026-12-04 14:13:47'),(63,101,'COD',1800000.00,'PENDING',NULL,NULL,'2026-12-03 14:13:47'),(64,102,'COD',1800000.00,'PENDING',NULL,NULL,'2026-12-02 14:13:47'),(65,103,'COD',1800000.00,'PENDING',NULL,NULL,'2026-12-01 14:13:47'),(66,104,'BANKING',400000.00,'PAID',NULL,'2026-01-10 14:30:00','2026-01-09 14:30:00'),(67,105,'VNPAY',3600000.00,'PAID',NULL,'2026-02-11 14:30:00','2026-02-10 14:30:00'),(68,106,'MOMO',3600000.00,'PAID',NULL,'2026-03-12 14:30:00','2026-03-11 14:30:00'),(69,107,'COD',3600000.00,'PAID',NULL,'2026-01-13 14:30:00','2026-01-12 14:30:00'),(70,108,'BANKING',3600000.00,'PAID',NULL,'2026-02-14 14:30:00','2026-02-13 14:30:00'),(71,109,'VNPAY',3600000.00,'PAID',NULL,'2026-03-15 14:30:00','2026-03-14 14:30:00'),(72,110,'MOMO',3600000.00,'PAID',NULL,'2026-01-16 14:30:00','2026-01-15 14:30:00'),(73,111,'COD',3400000.00,'PAID',NULL,'2026-02-17 14:30:00','2026-02-16 14:30:00'),(74,112,'BANKING',3200000.00,'PAID',NULL,'2026-03-18 14:30:00','2026-03-17 14:30:00'),(75,113,'VNPAY',3200000.00,'PAID',NULL,'2026-01-19 14:30:00','2026-01-18 14:30:00'),(76,114,'MOMO',3100000.00,'PAID',NULL,'2026-04-10 14:30:00','2026-04-09 14:30:00'),(77,115,'COD',3000000.00,'PAID',NULL,'2026-05-11 14:30:00','2026-05-10 14:30:00'),(78,116,'BANKING',3000000.00,'PAID',NULL,'2026-06-12 14:30:00','2026-06-11 14:30:00'),(79,117,'VNPAY',3000000.00,'PAID',NULL,'2026-04-13 14:30:00','2026-04-12 14:30:00'),(80,118,'MOMO',3900000.00,'PAID',NULL,'2026-05-14 14:30:00','2026-05-13 14:30:00'),(81,119,'COD',4800000.00,'PAID',NULL,'2026-06-15 14:30:00','2026-06-14 14:30:00'),(82,120,'BANKING',4800000.00,'PAID',NULL,'2026-04-16 14:30:00','2026-04-15 14:30:00'),(83,121,'VNPAY',4800000.00,'PAID',NULL,'2026-05-17 14:30:00','2026-05-16 14:30:00'),(84,122,'MOMO',5400000.00,'PAID',NULL,'2026-06-18 14:30:00','2026-06-17 14:30:00'),(85,123,'COD',6000000.00,'PAID',NULL,'2026-04-19 14:30:00','2026-04-18 14:30:00'),(86,124,'BANKING',6000000.00,'PAID',NULL,'2026-07-10 14:30:00','2026-07-09 14:30:00'),(87,125,'VNPAY',6000000.00,'PAID',NULL,'2026-08-11 14:30:00','2026-08-10 14:30:00'),(88,126,'MOMO',4800000.00,'PAID',NULL,'2026-09-12 14:30:00','2026-09-11 14:30:00'),(89,127,'COD',3600000.00,'PAID',NULL,'2026-07-13 14:30:00','2026-07-12 14:30:00'),(90,128,'BANKING',3600000.00,'PAID',NULL,'2026-08-14 14:30:00','2026-08-13 14:30:00'),(91,129,'VNPAY',3600000.00,'PAID',NULL,'2026-09-15 14:30:00','2026-09-14 14:30:00'),(92,130,'MOMO',9800000.00,'PAID',NULL,'2026-07-16 14:30:00','2026-07-15 14:30:00'),(93,131,'COD',16000000.00,'PAID',NULL,'2026-08-17 14:30:00','2026-08-16 14:30:00'),(94,132,'BANKING',16000000.00,'PAID',NULL,'2026-09-18 14:30:00','2026-09-17 14:30:00'),(95,133,'VNPAY',16000000.00,'PAID',NULL,'2026-07-19 14:30:00','2026-07-18 14:30:00'),(96,134,'MOMO',14000000.00,'PAID',NULL,'2026-10-10 14:30:00','2026-10-09 14:30:00'),(97,135,'COD',12000000.00,'PAID',NULL,'2026-11-11 14:30:00','2026-11-10 14:30:00'),(98,136,'BANKING',12000000.00,'PAID',NULL,'2026-12-12 14:30:00','2026-12-11 14:30:00'),(99,137,'VNPAY',12000000.00,'PAID',NULL,'2026-10-13 14:30:00','2026-10-12 14:30:00'),(100,138,'MOMO',10000000.00,'PAID',NULL,'2026-11-14 14:30:00','2026-11-13 14:30:00'),(101,139,'COD',8000000.00,'PAID',NULL,'2026-12-15 14:30:00','2026-12-14 14:30:00'),(102,140,'BANKING',8000000.00,'PAID',NULL,'2026-10-16 14:30:00','2026-10-15 14:30:00'),(103,141,'VNPAY',8000000.00,'PAID',NULL,'2026-11-17 14:30:00','2026-11-16 14:30:00'),(104,142,'MOMO',7200000.00,'PAID',NULL,'2026-12-18 14:30:00','2026-12-17 14:30:00'),(105,143,'COD',6400000.00,'PAID',NULL,'2026-10-19 14:30:00','2026-10-18 14:30:00'),(106,154,'BANKING',39000000.00,'PAID','SEED-Q1A-154','2026-02-15 11:00:00','2026-02-15 10:30:00'),(107,155,'VNPAY',20400000.00,'PAID','SEED-Q1B-155','2026-02-22 14:50:00','2026-02-22 14:20:00'),(108,156,'MOMO',36000000.00,'PAID','SEED-Q2A-156','2026-05-15 11:00:00','2026-05-15 10:30:00'),(109,157,'COD',19300000.00,'PAID','SEED-Q2B-157','2026-05-22 14:50:00','2026-05-22 14:20:00'),(110,158,'BANKING',38000000.00,'PAID','SEED-Q3A-158','2026-08-15 11:00:00','2026-08-15 10:30:00'),(111,159,'VNPAY',19100000.00,'PAID','SEED-Q3B-159','2026-08-22 14:50:00','2026-08-22 14:20:00'),(112,160,'MOMO',39000000.00,'PAID','SEED-Q4A-160','2026-11-15 11:00:00','2026-11-15 10:30:00'),(113,161,'COD',20400000.00,'PAID','SEED-Q4B-161','2026-11-22 14:50:00','2026-11-22 14:20:00');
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
INSERT INTO `product_variants` VALUES (1,1,3,5,'2',100000.00,23,'ACTIVE'),(2,1,4,5,'3',100000.00,18,'ACTIVE'),(3,2,3,4,'1',900000.00,19,'ACTIVE'),(4,2,1,2,'SP-2-S1-C2',900000.00,18,'ACTIVE'),(5,2,2,5,'SP-2-S2-C5',900000.00,18,'ACTIVE'),(6,3,4,2,'SP-3-S4-C2',900000.00,23,'ACTIVE'),(7,3,3,2,'SP-3-S3-C2',900000.00,18,'ACTIVE'),(8,3,2,2,'SP-3-S2-C2',900000.00,18,'ACTIVE'),(9,3,5,2,'SP-3-S5-C2',900000.00,8,'ACTIVE'),(10,3,4,5,'SP-3-S4-C5',900000.00,8,'ACTIVE'),(11,3,3,5,'SP-3-S3-C5',900000.00,8,'ACTIVE'),(12,3,2,5,'SP-3-S2-C5',900000.00,8,'ACTIVE'),(13,3,5,5,'SP-3-S5-C5',900000.00,8,'ACTIVE'),(14,3,1,5,'SP-3-S1-C5',900000.00,8,'ACTIVE'),(15,3,1,2,'SP-3-S1-C2',900000.00,8,'ACTIVE'),(16,4,4,4,'SP01-L-Đen',350000.00,0,'ACTIVE'),(17,4,3,4,'SP01-M-Đen',350000.00,0,'ACTIVE'),(18,4,2,1,'SP01-S-Đỏ',350000.00,0,'ACTIVE'),(19,5,4,1,'SP02-L-Đỏ',450000.00,0,'ACTIVE'),(20,5,3,1,'SP02-M-Đỏ',450000.00,0,'ACTIVE'),(21,6,4,5,'SP-6-S4-C5',800000.00,10,'ACTIVE'),(22,6,3,5,'SP-6-S3-C5',800000.00,8,'ACTIVE'),(23,6,2,5,'SP-6-S2-C5',800000.00,8,'ACTIVE'),(24,6,5,5,'SP-6-S5-C5',800000.00,8,'ACTIVE'),(25,6,1,5,'SP-6-S1-C5',800000.00,8,'ACTIVE'),(26,6,6,5,'SP-6-S6-C5',800000.00,8,'ACTIVE'),(27,7,2,4,'SP-7-S2-C4',750000.00,8,'ACTIVE'),(28,7,3,4,'SP-7-S3-C4',750000.00,8,'ACTIVE'),(29,7,4,4,'SP-7-S4-C4',750000.00,9,'ACTIVE'),(30,7,5,4,'SP-7-S5-C4',750000.00,8,'ACTIVE'),(31,7,2,5,'SP-7-S2-C5',750000.00,8,'ACTIVE'),(32,7,3,5,'SP-7-S3-C5',750000.00,8,'ACTIVE'),(33,7,4,5,'SP-7-S4-C5',750000.00,8,'ACTIVE'),(34,7,5,5,'SP-7-S5-C5',750000.00,8,'ACTIVE'),(35,8,2,4,'SP-8-S2-C4',1200000.00,12,'ACTIVE'),(36,8,3,4,'SP-8-S3-C4',1200000.00,8,'ACTIVE'),(37,8,4,4,'SP-8-S4-C4',1200000.00,8,'ACTIVE'),(38,8,5,4,'SP-8-S5-C4',1200000.00,8,'ACTIVE'),(39,8,2,5,'SP-8-S2-C5',1200000.00,8,'ACTIVE'),(40,8,3,5,'SP-8-S3-C5',1200000.00,8,'ACTIVE'),(41,8,4,5,'SP-8-S4-C5',1200000.00,8,'ACTIVE'),(42,8,5,5,'SP-8-S5-C5',1200000.00,8,'ACTIVE'),(43,9,2,2,'SP-9-S2-C2',1500000.00,16,'ACTIVE'),(44,9,3,2,'SP-9-S3-C2',1500000.00,8,'ACTIVE'),(45,9,4,2,'SP-9-S4-C2',1500000.00,8,'ACTIVE'),(46,9,5,2,'SP-9-S5-C2',1500000.00,8,'ACTIVE'),(47,9,2,4,'SP-9-S2-C4',1500000.00,8,'ACTIVE'),(48,9,3,4,'SP-9-S3-C4',1500000.00,8,'ACTIVE'),(49,9,4,4,'SP-9-S4-C4',1500000.00,8,'ACTIVE'),(50,9,5,4,'SP-9-S5-C4',1500000.00,8,'ACTIVE'),(51,10,2,1,'SP-10-S2-C1',900000.00,14,'ACTIVE'),(52,10,3,1,'SP-10-S3-C1',900000.00,8,'ACTIVE'),(53,10,4,1,'SP-10-S4-C1',900000.00,8,'ACTIVE'),(54,10,5,1,'SP-10-S5-C1',900000.00,8,'ACTIVE'),(55,10,2,4,'SP-10-S2-C4',900000.00,8,'ACTIVE'),(56,10,3,4,'SP-10-S3-C4',900000.00,8,'ACTIVE'),(57,10,4,4,'SP-10-S4-C4',900000.00,9,'ACTIVE'),(58,10,5,4,'SP-10-S5-C4',900000.00,8,'ACTIVE'),(59,11,7,5,'SP-11-S7-C5',4000000.00,15,'ACTIVE'),(60,11,8,5,'SP-11-S8-C5',4000000.00,8,'ACTIVE'),(61,11,9,5,'SP-11-S9-C5',4000000.00,8,'ACTIVE'),(62,11,10,5,'SP-11-S10-C5',4000000.00,8,'ACTIVE'),(63,11,7,4,'SP-11-S7-C4',4000000.00,27,'ACTIVE'),(64,11,8,4,'SP-11-S8-C4',4000000.00,8,'ACTIVE'),(65,11,9,4,'SP-11-S9-C4',4000000.00,8,'ACTIVE'),(66,11,10,4,'SP-11-S10-C4',4000000.00,8,'ACTIVE'),(67,12,7,5,'SP-12-S7-C5',3000000.00,16,'ACTIVE'),(68,12,8,5,'SP-12-S8-C5',3000000.00,8,'ACTIVE'),(69,12,9,5,'SP-12-S9-C5',3000000.00,8,'ACTIVE'),(70,12,10,5,'SP-12-S10-C5',3000000.00,8,'ACTIVE'),(71,12,7,3,'SP-12-S7-C3',3000000.00,8,'ACTIVE'),(72,12,8,3,'SP-12-S8-C3',3000000.00,8,'ACTIVE'),(73,12,9,3,'SP-12-S9-C3',3000000.00,8,'ACTIVE'),(74,12,10,3,'SP-12-S10-C3',3000000.00,8,'ACTIVE'),(75,13,7,5,'SP-13-S7-C5',2000000.00,15,'ACTIVE'),(76,13,8,5,'SP-13-S8-C5',2000000.00,8,'ACTIVE'),(77,13,9,5,'SP-13-S9-C5',2000000.00,8,'ACTIVE'),(78,13,10,5,'SP-13-S10-C5',2000000.00,8,'ACTIVE'),(79,13,7,1,'SP-13-S7-C1',2000000.00,8,'ACTIVE'),(80,13,8,1,'SP-13-S8-C1',2000000.00,8,'ACTIVE'),(81,13,9,1,'SP-13-S9-C1',2000000.00,8,'ACTIVE'),(82,13,10,1,'SP-13-S10-C1',2000000.00,8,'ACTIVE'),(83,14,7,4,'SP-14-S7-C4',1600000.00,15,'ACTIVE'),(84,14,8,4,'SP-14-S8-C4',1600000.00,8,'ACTIVE'),(85,14,9,4,'SP-14-S9-C4',1600000.00,8,'ACTIVE'),(86,14,10,4,'SP-14-S10-C4',1600000.00,10,'ACTIVE'),(87,14,7,5,'SP-14-S7-C5',1600000.00,10,'ACTIVE'),(88,14,8,5,'SP-14-S8-C5',1600000.00,10,'ACTIVE'),(89,14,9,5,'SP-14-S9-C5',1600000.00,10,'ACTIVE'),(90,14,10,5,'SP-14-S10-C5',1600000.00,10,'ACTIVE'),(91,17,4,4,'SP-17-S4-C4',2000000.00,18,'ACTIVE'),(92,19,4,8,'SP-19-S4-C8',2000000.00,25,'ACTIVE'),(93,16,4,2,'SP-16-S4-C2',700000.00,10,'ACTIVE'),(94,15,4,5,'SP-15-S4-C5',1000000.00,10,'ACTIVE'),(95,18,4,5,'SP-18-S4-C5',100000.00,9,'ACTIVE'),(96,18,3,5,'SP-18-S3-C5',100000.00,10,'ACTIVE'),(97,18,2,5,'SP-18-S2-C5',100000.00,10,'ACTIVE');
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
  `category_id` bigint NOT NULL,
  `product_name` varchar(200) NOT NULL,
  `description` text,
  `price` decimal(12,2) NOT NULL,
  `img_url` text,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_id`),
  KEY `idx_products_category` (`category_id`),
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`),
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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotion_campaigns`
--

LOCK TABLES `promotion_campaigns` WRITE;
/*!40000 ALTER TABLE `promotion_campaigns` DISABLE KEYS */;
INSERT INTO `promotion_campaigns` VALUES (3,'CTKM-261201-001','SALE THÁNG 12','2026-12-01 17:32:00','2027-01-31 17:32:00','ACTIVE');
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
INSERT INTO `promotion_products` VALUES (1,1),(2,1),(3,1),(1,2),(2,2),(3,2),(1,3),(2,3),(3,3),(5,3),(1,6),(2,6),(3,6),(5,6),(1,7),(2,7),(3,7),(5,7),(1,8),(2,8),(3,8),(1,9),(2,9),(3,9),(1,10),(2,10),(3,10),(5,10),(3,11),(4,11),(5,11),(1,12),(3,12),(4,12),(5,12),(1,13),(3,13),(4,13),(5,13),(3,14),(4,14),(5,14),(1,15),(3,15),(3,16),(3,17),(5,17),(3,18),(5,18),(3,19),(5,19);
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
  `category_rates` json DEFAULT NULL,
  PRIMARY KEY (`promotion_id`),
  KEY `fk_promotions_campaign` (`campaign_id`),
  CONSTRAINT `fk_promotions_campaign` FOREIGN KEY (`campaign_id`) REFERENCES `promotion_campaigns` (`campaign_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_promotions_date` CHECK ((`end_date` > `start_date`)),
  CONSTRAINT `chk_promotions_discount` CHECK (((`discount_percent` >= 0) and (`discount_percent` <= 100)))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotions`
--

LOCK TABLES `promotions` WRITE;
/*!40000 ALTER TABLE `promotions` DISABLE KEYS */;
INSERT INTO `promotions` (`promotion_id`,`promotion_name`,`description`,`discount_percent`,`start_date`,`end_date`,`status`,`campaign_id`) VALUES (1,'Black Fridays','',10.00,'2026-09-24 11:40:00','2026-12-01 23:59:59','INACTIVE',NULL),(2,'Black Fridays','',10.00,'2026-11-28 17:37:00','2026-12-31 17:37:00','ACTIVE',NULL),(3,'Black Fridays','',10.00,'2026-11-28 17:44:00','2026-11-29 17:44:00','ACTIVE',NULL),(4,'SALE GIÀY','',10.00,'2026-12-03 22:33:00','2026-12-31 22:33:00','INACTIVE',NULL),(5,'Black Friday','',10.00,'2026-12-01 17:33:00','2026-12-31 17:33:00','ACTIVE',3);
/*!40000 ALTER TABLE `promotions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `provinces`
--

DROP TABLE IF EXISTS `provinces`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `provinces` (
  `province_id` bigint NOT NULL AUTO_INCREMENT,
  `province_name` varchar(100) NOT NULL,
  `display_order` int NOT NULL DEFAULT '0',
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`province_id`),
  UNIQUE KEY `uq_province_name` (`province_name`),
  KEY `idx_provinces_active_order` (`status`,`display_order`,`province_id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `provinces`
--

LOCK TABLES `provinces` WRITE;
/*!40000 ALTER TABLE `provinces` DISABLE KEYS */;
INSERT INTO `provinces` VALUES (1,'Hà Nội',1,'ACTIVE'),(2,'Cao Bằng',2,'ACTIVE'),(3,'Tuyên Quang',3,'ACTIVE'),(4,'Điện Biên',4,'ACTIVE'),(5,'Lai Châu',5,'ACTIVE'),(6,'Sơn La',6,'ACTIVE'),(7,'Lào Cai',7,'ACTIVE'),(8,'Thái Nguyên',8,'ACTIVE'),(9,'Lạng Sơn',9,'ACTIVE'),(10,'Quảng Ninh',10,'ACTIVE'),(11,'Bắc Ninh',11,'ACTIVE'),(12,'Phú Thọ',12,'ACTIVE'),(13,'Hải Phòng',13,'ACTIVE'),(14,'Hưng Yên',14,'ACTIVE'),(15,'Ninh Bình',15,'ACTIVE'),(16,'Thanh Hóa',16,'ACTIVE'),(17,'Nghệ An',17,'ACTIVE'),(18,'Hà Tĩnh',18,'ACTIVE'),(19,'Quảng Trị',19,'ACTIVE'),(20,'Huế',20,'ACTIVE'),(21,'Đà Nẵng',21,'ACTIVE'),(22,'Quảng Ngãi',22,'ACTIVE'),(23,'Gia Lai',23,'ACTIVE'),(24,'Khánh Hòa',24,'ACTIVE'),(25,'Đắk Lắk',25,'ACTIVE'),(26,'Lâm Đồng',26,'ACTIVE'),(27,'Đồng Nai',27,'ACTIVE'),(28,'Tây Ninh',28,'ACTIVE'),(29,'Thành phố Hồ Chí Minh',29,'ACTIVE'),(30,'Đồng Tháp',30,'ACTIVE'),(31,'Vĩnh Long',31,'ACTIVE'),(32,'An Giang',32,'ACTIVE'),(33,'Cần Thơ',33,'ACTIVE'),(34,'Cà Mau',34,'ACTIVE');
/*!40000 ALTER TABLE `provinces` ENABLE KEYS */;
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
INSERT INTO `purchase_receipt_details` VALUES (26,2,10,55000.00,550000.00),(26,3,10,495000.00,4950000.00),(27,4,10,495000.00,4950000.00),(27,5,10,495000.00,4950000.00),(28,6,10,495000.00,4950000.00),(28,7,10,495000.00,4950000.00),(29,8,10,495000.00,4950000.00),(29,9,10,495000.00,4950000.00),(30,3,10,495000.00,4950000.00),(30,4,12,495000.00,5940000.00),(30,5,8,495000.00,3960000.00),(31,6,12,495000.00,5940000.00),(31,7,8,495000.00,3960000.00),(31,8,10,495000.00,4950000.00),(32,9,8,495000.00,3960000.00),(32,10,10,495000.00,4950000.00),(32,11,12,495000.00,5940000.00),(33,12,10,495000.00,4950000.00),(33,13,12,495000.00,5940000.00),(33,14,8,495000.00,3960000.00),(34,15,12,495000.00,5940000.00),(34,21,8,440000.00,3520000.00),(34,22,10,440000.00,4400000.00),(35,23,8,440000.00,3520000.00),(35,24,10,440000.00,4400000.00),(35,25,12,440000.00,5280000.00),(36,26,10,440000.00,4400000.00),(36,27,12,412500.00,4950000.00),(36,28,8,412500.00,3300000.00),(37,29,12,412500.00,4950000.00),(37,30,8,412500.00,3300000.00),(37,31,10,412500.00,4125000.00),(38,32,8,412500.00,3300000.00),(38,33,10,412500.00,4125000.00),(38,34,12,412500.00,4950000.00),(39,35,10,660000.00,6600000.00),(39,36,12,660000.00,7920000.00),(39,37,8,660000.00,5280000.00),(40,38,12,660000.00,7920000.00),(40,39,8,660000.00,5280000.00),(40,40,10,660000.00,6600000.00),(41,41,8,660000.00,5280000.00),(41,42,10,660000.00,6600000.00),(41,43,12,825000.00,9900000.00),(42,1,5,55000.00,275000.00),(43,1,10,55000.00,550000.00),(43,2,10,55000.00,550000.00),(43,3,10,495000.00,4950000.00),(43,4,10,495000.00,4950000.00),(43,5,10,495000.00,4950000.00),(44,6,10,495000.00,4950000.00),(44,7,10,495000.00,4950000.00),(44,8,10,495000.00,4950000.00),(44,9,10,495000.00,4950000.00),(44,10,10,495000.00,4950000.00),(45,11,10,495000.00,4950000.00),(45,12,10,495000.00,4950000.00),(45,13,10,495000.00,4950000.00),(45,14,10,495000.00,4950000.00),(45,15,10,495000.00,4950000.00),(46,21,10,440000.00,4400000.00),(46,22,10,440000.00,4400000.00),(46,23,10,440000.00,4400000.00),(46,24,10,440000.00,4400000.00),(46,25,10,440000.00,4400000.00),(47,26,10,440000.00,4400000.00),(47,27,10,412500.00,4125000.00),(47,28,10,412500.00,4125000.00),(47,29,10,412500.00,4125000.00),(47,30,10,412500.00,4125000.00),(48,31,10,412500.00,4125000.00),(48,32,10,412500.00,4125000.00),(48,33,10,412500.00,4125000.00),(48,34,10,412500.00,4125000.00),(48,35,10,660000.00,6600000.00),(49,36,10,660000.00,6600000.00),(49,37,10,660000.00,6600000.00),(49,38,10,660000.00,6600000.00),(49,39,10,660000.00,6600000.00),(49,40,10,660000.00,6600000.00),(50,41,10,660000.00,6600000.00),(50,42,10,660000.00,6600000.00),(50,43,10,825000.00,8250000.00),(50,44,10,825000.00,8250000.00),(50,45,10,825000.00,8250000.00),(51,46,10,825000.00,8250000.00),(51,47,10,825000.00,8250000.00),(51,48,10,825000.00,8250000.00),(51,49,10,825000.00,8250000.00),(51,50,10,825000.00,8250000.00),(52,51,10,495000.00,4950000.00),(52,52,10,495000.00,4950000.00),(52,53,10,495000.00,4950000.00),(52,54,10,495000.00,4950000.00),(52,55,10,495000.00,4950000.00),(53,56,10,495000.00,4950000.00),(53,57,10,495000.00,4950000.00),(53,58,10,495000.00,4950000.00),(53,59,10,2200000.00,22000000.00),(53,60,10,2200000.00,22000000.00),(54,61,10,2200000.00,22000000.00),(54,62,10,2200000.00,22000000.00),(54,63,10,2200000.00,22000000.00),(54,64,10,2200000.00,22000000.00),(54,65,10,2200000.00,22000000.00),(55,66,10,2200000.00,22000000.00),(55,67,10,1650000.00,16500000.00),(55,68,10,1650000.00,16500000.00),(55,69,10,1650000.00,16500000.00),(55,70,10,1650000.00,16500000.00),(56,71,10,1650000.00,16500000.00),(56,72,10,1650000.00,16500000.00),(56,73,10,1650000.00,16500000.00),(56,74,10,1650000.00,16500000.00),(56,75,10,1100000.00,11000000.00),(57,76,10,1100000.00,11000000.00),(57,77,10,1100000.00,11000000.00),(57,78,10,1100000.00,11000000.00),(57,79,10,1100000.00,11000000.00),(57,80,10,1100000.00,11000000.00),(58,81,10,1100000.00,11000000.00),(58,82,10,1100000.00,11000000.00),(58,83,10,880000.00,8800000.00),(58,84,10,880000.00,8800000.00),(58,85,10,880000.00,8800000.00),(59,86,10,880000.00,8800000.00),(59,87,10,880000.00,8800000.00),(59,88,10,880000.00,8800000.00),(59,89,10,880000.00,8800000.00),(59,90,10,880000.00,8800000.00),(60,91,10,1100000.00,11000000.00),(60,93,10,385000.00,3850000.00),(60,94,10,550000.00,5500000.00),(60,95,10,55000.00,550000.00),(60,96,10,55000.00,550000.00),(61,1,10,55000.00,550000.00),(61,2,10,55000.00,550000.00),(61,3,10,495000.00,4950000.00),(61,92,10,1100000.00,11000000.00),(61,97,10,55000.00,550000.00),(62,4,10,495000.00,4950000.00),(62,5,10,495000.00,4950000.00),(62,6,10,495000.00,4950000.00),(62,7,10,495000.00,4950000.00),(62,8,10,495000.00,4950000.00),(63,92,20,500000.00,10000000.00),(67,3,1,900000.00,900000.00),(67,21,1,800000.00,800000.00),(67,91,1,2000000.00,2000000.00),(68,21,1,800000.00,800000.00),(68,29,1,750000.00,750000.00),(68,57,1,900000.00,900000.00),(68,63,20,4000000.00,80000000.00),(69,6,5,495000.00,2475000.00),(69,35,5,660000.00,3300000.00),(69,43,5,825000.00,4125000.00),(69,51,5,495000.00,2475000.00),(69,59,5,2200000.00,11000000.00),(69,67,5,1650000.00,8250000.00),(69,75,5,1100000.00,5500000.00),(69,83,5,880000.00,4400000.00),(69,91,5,1100000.00,5500000.00),(69,92,5,1100000.00,5500000.00),(70,6,5,495000.00,2475000.00),(70,35,5,660000.00,3300000.00),(70,43,5,825000.00,4125000.00),(70,51,5,495000.00,2475000.00),(70,59,5,2200000.00,11000000.00),(70,67,5,1650000.00,8250000.00),(70,75,5,1100000.00,5500000.00),(70,83,5,880000.00,4400000.00),(70,91,5,1100000.00,5500000.00),(70,92,5,1100000.00,5500000.00),(71,6,5,495000.00,2475000.00),(71,35,5,660000.00,3300000.00),(71,43,5,825000.00,4125000.00),(71,51,5,495000.00,2475000.00),(71,59,5,2200000.00,11000000.00),(71,67,5,1650000.00,8250000.00),(71,75,5,1100000.00,5500000.00),(71,83,5,880000.00,4400000.00),(71,91,5,1100000.00,5500000.00),(71,92,5,1100000.00,5500000.00),(72,6,5,495000.00,2475000.00),(72,35,5,660000.00,3300000.00),(72,43,5,825000.00,4125000.00),(72,51,5,495000.00,2475000.00),(72,59,5,2200000.00,11000000.00),(72,67,5,1650000.00,8250000.00),(72,75,5,1100000.00,5500000.00),(72,83,5,880000.00,4400000.00),(72,91,5,1100000.00,5500000.00),(72,92,5,1100000.00,5500000.00);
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
  `created_by_name` varchar(150) DEFAULT NULL,
  `completed_by_user_id` bigint DEFAULT NULL,
  `completed_by_name` varchar(150) DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  PRIMARY KEY (`receipt_id`),
  KEY `fk_receipts_supplier` (`supplier_id`),
  KEY `fk_receipts_user` (`user_id`),
  KEY `fk_receipts_completed_by` (`completed_by_user_id`),
  CONSTRAINT `fk_receipts_completed_by` FOREIGN KEY (`completed_by_user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_receipts_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`supplier_id`),
  CONSTRAINT `fk_receipts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_receipts_total` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=73 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_receipts`
--

LOCK TABLES `purchase_receipts` WRITE;
/*!40000 ALTER TABLE `purchase_receipts` DISABLE KEYS */;
INSERT INTO `purchase_receipts` VALUES (26,1,2,5500000.00,'COMPLETED','2025-02-10 09:30:00','Quản lý',2,'Quản lý','2025-02-10 11:30:00'),(27,2,20,9900000.00,'COMPLETED','2025-05-10 09:30:00','Tự Tin Lê',20,'Tự Tin Lê','2025-05-10 11:30:00'),(28,3,2,9900000.00,'COMPLETED','2025-08-10 09:30:00','Quản lý',2,'Quản lý','2025-08-10 11:30:00'),(29,1,20,9900000.00,'COMPLETED','2025-11-10 09:30:00','Tự Tin Lê',20,'Tự Tin Lê','2025-11-10 11:30:00'),(30,1,2,14850000.00,'COMPLETED','2026-01-05 09:00:00','Quản lý',2,'Quản lý','2026-01-05 11:00:00'),(31,2,20,14850000.00,'COMPLETED','2026-02-05 09:00:00','Tự Tin Lê',20,'Tự Tin Lê','2026-02-05 11:00:00'),(32,3,2,14850000.00,'COMPLETED','2026-03-05 09:00:00','Quản lý',2,'Quản lý','2026-03-05 11:00:00'),(33,1,20,14850000.00,'COMPLETED','2026-04-05 09:00:00','Tự Tin Lê',20,'Tự Tin Lê','2026-04-05 11:00:00'),(34,2,2,13860000.00,'COMPLETED','2026-05-05 09:00:00','Quản lý',2,'Quản lý','2026-05-05 11:00:00'),(35,3,20,13200000.00,'COMPLETED','2026-06-05 09:00:00','Tự Tin Lê',20,'Tự Tin Lê','2026-06-05 11:00:00'),(36,1,2,12650000.00,'COMPLETED','2026-07-05 09:00:00','Quản lý',2,'Quản lý','2026-07-05 11:00:00'),(37,2,20,12375000.00,'COMPLETED','2026-08-05 09:00:00','Tự Tin Lê',20,'Tự Tin Lê','2026-08-05 11:00:00'),(38,3,2,12375000.00,'COMPLETED','2026-09-05 09:00:00','Quản lý',2,'Quản lý','2026-09-05 11:00:00'),(39,1,20,19800000.00,'COMPLETED','2026-10-05 09:00:00','Tự Tin Lê',20,'Tự Tin Lê','2026-10-05 11:00:00'),(40,2,2,19800000.00,'COMPLETED','2026-11-05 09:00:00','Quản lý',2,'Quản lý','2026-11-05 11:00:00'),(41,3,20,21780000.00,'COMPLETED','2026-12-05 09:00:00','Tự Tin Lê',20,'Tự Tin Lê','2026-12-05 11:00:00'),(42,1,2,275000.00,'COMPLETED','2026-12-05 14:13:47','Quản lý',2,'Quản lý','2026-12-05 14:47:46'),(43,1,21,15950000.00,'COMPLETED','2026-01-04 10:00:00','Nguyễn Lan Anh',21,'Nguyễn Lan Anh','2026-01-04 11:00:00'),(44,2,22,24750000.00,'COMPLETED','2026-02-05 10:00:00','Trần Minh Tuấn',22,'Trần Minh Tuấn','2026-02-05 11:00:00'),(45,3,23,24750000.00,'COMPLETED','2026-03-06 10:00:00','Lê Hoàng Yến',23,'Lê Hoàng Yến','2026-03-06 11:00:00'),(46,1,24,22000000.00,'COMPLETED','2026-04-07 10:00:00','Phạm Quốc Huy',24,'Phạm Quốc Huy','2026-04-07 11:00:00'),(47,2,25,20900000.00,'COMPLETED','2026-05-08 10:00:00','Võ Thu Thảo',25,'Võ Thu Thảo','2026-05-08 11:00:00'),(48,3,26,23100000.00,'COMPLETED','2026-06-09 10:00:00','Đặng Đức Thịnh',26,'Đặng Đức Thịnh','2026-06-09 11:00:00'),(49,1,27,33000000.00,'COMPLETED','2026-07-10 10:00:00','Bùi Bảo Trâm',27,'Bùi Bảo Trâm','2026-07-10 11:00:00'),(50,2,28,37950000.00,'COMPLETED','2026-08-11 10:00:00','Hoàng Thành Đạt',28,'Hoàng Thành Đạt','2026-08-11 11:00:00'),(51,3,29,41250000.00,'COMPLETED','2026-09-12 10:00:00','Đỗ Diễm My',29,'Đỗ Diễm My','2026-09-12 11:00:00'),(52,1,30,24750000.00,'COMPLETED','2026-10-13 10:00:00','Ngô Minh Trí',30,'Ngô Minh Trí','2026-10-13 11:00:00'),(53,2,21,58850000.00,'COMPLETED','2026-11-04 10:00:00','Nguyễn Lan Anh',21,'Nguyễn Lan Anh','2026-11-04 11:00:00'),(54,3,22,110000000.00,'COMPLETED','2026-12-05 10:00:00','Trần Minh Tuấn',22,'Trần Minh Tuấn','2026-12-05 11:00:00'),(55,1,23,88000000.00,'COMPLETED','2026-01-06 10:00:00','Lê Hoàng Yến',23,'Lê Hoàng Yến','2026-01-06 11:00:00'),(56,2,24,77000000.00,'COMPLETED','2026-02-07 10:00:00','Phạm Quốc Huy',24,'Phạm Quốc Huy','2026-02-07 11:00:00'),(57,3,25,55000000.00,'COMPLETED','2026-03-08 10:00:00','Võ Thu Thảo',25,'Võ Thu Thảo','2026-03-08 11:00:00'),(58,1,26,48400000.00,'COMPLETED','2026-04-09 10:00:00','Đặng Đức Thịnh',26,'Đặng Đức Thịnh','2026-04-09 11:00:00'),(59,2,27,44000000.00,'COMPLETED','2026-05-10 10:00:00','Bùi Bảo Trâm',27,'Bùi Bảo Trâm','2026-05-10 11:00:00'),(60,3,28,21450000.00,'COMPLETED','2026-06-11 10:00:00','Hoàng Thành Đạt',28,'Hoàng Thành Đạt','2026-06-11 11:00:00'),(61,1,29,17600000.00,'COMPLETED','2026-07-12 10:00:00','Đỗ Diễm My',29,'Đỗ Diễm My','2026-07-12 11:00:00'),(62,2,30,24750000.00,'COMPLETED','2026-08-13 10:00:00','Ngô Minh Trí',30,'Ngô Minh Trí','2026-08-13 11:00:00'),(63,3,2,10000000.00,'COMPLETED','2026-12-05 15:30:45','Quản lý',2,'Quản lý','2026-12-05 15:31:34'),(64,1,2,0.00,'CANCELLED','2026-12-05 15:31:49','Quản lý',NULL,NULL,NULL),(65,1,2,0.00,'CANCELLED','2026-12-06 15:29:12','Quản lý',NULL,NULL,NULL),(66,1,2,0.00,'CANCELLED','2026-12-06 16:01:14','Quản lý',NULL,NULL,NULL),(67,1,2,3700000.00,'COMPLETED','2026-12-06 16:19:58','Quản lý',2,'Quản lý','2026-12-06 16:19:59'),(68,2,2,82450000.00,'COMPLETED','2026-12-06 16:39:06','Quản lý',2,'Quản lý','2026-12-06 16:39:43'),(69,1,21,52525000.00,'COMPLETED','2026-02-10 09:00:00','Nguyễn Lan Anh',2,'Quản lý','2026-02-10 09:30:00'),(70,2,22,52525000.00,'COMPLETED','2026-05-10 09:00:00','Trần Minh Tuấn',2,'Quản lý','2026-05-10 09:30:00'),(71,3,23,52525000.00,'COMPLETED','2026-08-10 09:00:00','Lê Hoàng Yến',2,'Quản lý','2026-08-10 09:30:00'),(72,1,24,52525000.00,'COMPLETED','2026-11-10 09:00:00','Phạm Quốc Huy',2,'Quản lý','2026-11-10 09:30:00');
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
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (3,'CUSTOMER'),(5,'MANAGE'),(7,'STAFF'),(4,'SUPER_ADMIN');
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
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,3,'letutin','$2a$10$YAUinqJGXo09HJeTsa8KL.BjIo8RQfnzWwncY8UrmyAe9OkStDWCq','Le Tin','0935991480','letutin@gmail.com','ACTIVE','2026-09-19 13:46:19'),(2,5,'QL','$2a$10$RxksS16sZo0dhdosZQAbpedSk/cawNn0XSbOWM2PFjvGcg0u5nNKK','Quản lý',NULL,NULL,'ACTIVE','2026-09-19 14:05:41'),(3,3,'thibro','$2a$10$l.2SEHkKaquOpTi8RTTpP.5XDwvQ.IU.JXhhRtoDb1pwZdi7sKIE2','Thi','0325986656','thibro@gmail.com','ACTIVE','2026-10-02 13:46:43'),(4,4,'ADMIN','$2a$10$kGSlsEel7GhQOVjsDX36PeVfSlf04ar9xQujrxfNLkyhCBb2kofl.','ADMIN',NULL,'ADMIN@lauriel.local','ACTIVE','2026-10-13 22:06:54'),(5,5,'runtime_staff_1791904063','$2a$10$cPwy5PI7m3FnjSJ0s2ajB.UnjqVBYaFBa5OiTS24m1f.jaqhWzIFG','Runtime Staff','0900000001','runtime_staff_1791904063@lauriel.local','INACTIVE','2026-10-13 22:07:43'),(6,5,'runtime_admin_1791904063','$2a$10$TGRRgcZzVNpCYciyUARxR.XZjLp1ctyQT/OXnqK4CMyvkJON6EmQO','Runtime Admin','0900000002','runtime_admin_1791904063@lauriel.local','INACTIVE','2026-10-13 22:07:43'),(7,3,'letutin1608','$2a$10$wePS8aayv/WRJvMPni5VluX8usK7vC707UD9OGxP8XPQ1ekivLgjC','Tự Tin Lê','0935991480','letutin1608@gmail.com','ACTIVE','2026-10-16 22:40:44'),(8,3,'letutiuu','$2a$10$3klI3E9l1XwpqrzxGkBEiufYaYPA6i.E/0x8VdOezkhKFubqQz4Im','Tự Tin Lê','0935991480','let@gmail.com','ACTIVE','2026-11-28 23:02:43'),(9,3,'A','$2a$10$gFH4SzdCulpG5auX9Zw2MuICismc4JXYCoCXwUDR.HHbZcf4bCjy6','A',NULL,'A@mail','ACTIVE','2026-11-28 23:03:27'),(10,3,'khach_minhanh01','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Nguyễn Minh Anh','0901234501','minhanh01@gmail.com','ACTIVE','2026-11-28 23:09:08'),(11,3,'khach_hoangnam02','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Trần Hoàng Nam','0901234502','hoangnam02@gmail.com','ACTIVE','2026-11-28 23:09:08'),(12,3,'khach_thuhang03','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Lê Thu Hằng','0901234503','thuhang03@gmail.com','ACTIVE','2026-11-28 23:09:08'),(13,3,'khach_quocbao04','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Phạm Quốc Bảo','0901234504','quocbao04@gmail.com','ACTIVE','2026-11-28 23:09:08'),(14,3,'khach_ngoclinh05','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Võ Ngọc Linh','0901234505','ngoclinh05@gmail.com','ACTIVE','2026-11-28 23:09:08'),(15,3,'khach_giabao06','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Đặng Gia Bảo','0901234506','giabao06@gmail.com','ACTIVE','2026-11-28 23:09:08'),(16,3,'khach_thanhvy07','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Bùi Thanh Vy','0901234507','thanhvy07@gmail.com','ACTIVE','2026-11-28 23:09:08'),(17,3,'khach_tuananh08','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Hoàng Tuấn Anh','0901234508','tuananh08@gmail.com','ACTIVE','2026-11-28 23:09:08'),(18,3,'khach_khanhly09','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Đỗ Khánh Ly','0901234509','khanhly09@gmail.com','ACTIVE','2026-11-28 23:09:08'),(19,3,'khach_ducmanh10','$2a$10$tax2G.CRReHCWPGHgzHlBOU28.Xgc5Z6TNrf4sdmBYMGxx5TEcFDK','Ngô Đức Mạnh','0901234510','ducmanh10@gmail.com','ACTIVE','2026-11-28 23:09:08'),(20,7,'NV','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Tự Tin Lê','0935991480','letutifd@gmail.com','ACTIVE','2026-12-04 14:44:14'),(21,7,'nv_lananh01','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Nguyễn Lan Anh','0912000101','nv_lananh01@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(22,7,'nv_minhtuan02','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Trần Minh Tuấn','0912000102','nv_minhtuan02@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(23,7,'nv_hoangyen03','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Lê Hoàng Yến','0912000103','nv_hoangyen03@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(24,7,'nv_quochuy04','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Phạm Quốc Huy','0912000104','nv_quochuy04@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(25,7,'nv_thuthao05','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Võ Thu Thảo','0912000105','nv_thuthao05@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(26,7,'nv_ducthinh06','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Đặng Đức Thịnh','0912000106','nv_ducthinh06@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(27,7,'nv_baotram07','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Bùi Bảo Trâm','0912000107','nv_baotram07@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(28,7,'nv_thanhdat08','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Hoàng Thành Đạt','0912000108','nv_thanhdat08@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(29,7,'nv_diemmy09','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Đỗ Diễm My','0912000109','nv_diemmy09@lauriel.local','ACTIVE','2026-12-05 14:16:32'),(30,7,'nv_minhtri10','$2a$10$Dd6aebZa8h0Ww5G8S4r48Otih58Tr3EEJgc.Du2xbVRs9geUbHIYC','Ngô Minh Trí','0912000110','nv_minhtri10@lauriel.local','ACTIVE','2026-12-05 14:16:32');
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
  `min_completed_orders` int NOT NULL DEFAULT '0',
  `min_total_spent` decimal(14,2) NOT NULL DEFAULT '0.00',
  `max_usage_per_customer` int DEFAULT NULL,
  `new_customer_only` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`voucher_id`),
  UNIQUE KEY `code` (`code`),
  KEY `fk_vouchers_campaign` (`campaign_id`),
  CONSTRAINT `fk_vouchers_campaign` FOREIGN KEY (`campaign_id`) REFERENCES `promotion_campaigns` (`campaign_id`) ON DELETE SET NULL,
  CONSTRAINT `chk_vouchers_date` CHECK ((`end_date` > `start_date`)),
  CONSTRAINT `chk_vouchers_discount_value` CHECK ((`discount_value` >= 0)),
  CONSTRAINT `chk_vouchers_max_discount` CHECK (((`max_discount_amount` is null) or (`max_discount_amount` >= 0))),
  CONSTRAINT `chk_vouchers_min_order` CHECK ((`min_order_amount` >= 0)),
  CONSTRAINT `chk_vouchers_quantity` CHECK ((`quantity` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vouchers`
--

LOCK TABLES `vouchers` WRITE;
/*!40000 ALTER TABLE `vouchers` DISABLE KEYS */;
INSERT INTO `vouchers` VALUES (1,'SINHNHAT','VOUCHER SINHNHAT','PERCENT',15.00,200000.00,NULL,25,'2026-09-24 21:30:00','2026-10-30 21:30:00','INACTIVE',NULL,0,0.00,NULL,0),(2,'TRIAN','VOUCHER TRI ÂN KHÁCH HÀNG','PERCENT',15.00,0.00,NULL,10,'2026-11-28 17:42:00','2026-12-31 17:43:00','INACTIVE',NULL,2,0.00,1,0),(3,'SALETHANG11','VOUCHER sale tháng 11','FIXED',100000.00,0.00,NULL,99,'2026-11-29 14:47:00','2026-11-30 14:47:00','ACTIVE',NULL,0,0.00,NULL,0),(4,'TRIANKH','VOUCHER TRI ÂN KHÁCH HÀNG','PERCENT',15.00,0.00,NULL,10,'2026-12-01 17:32:00','2027-01-31 17:32:00','ACTIVE',3,2,0.00,1,0);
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

-- Dump completed on 2026-12-10 17:45:13
