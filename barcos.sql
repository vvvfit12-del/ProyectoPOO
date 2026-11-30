-- MySQL dump 10.13  Distrib 26.10.0, for Linux (x86_64)
--
-- Host: localhost    Database: poobarcos
-- ------------------------------------------------------
-- Server version	26.10.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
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

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '9b025d8e-ec5a-11f1-b904-5048777b05a8:1-29';

--
-- Table structure for table `atraco`
--

DROP TABLE IF EXISTS `atraco`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `atraco` (
  `id_atraco` int NOT NULL AUTO_INCREMENT,
  `matricula` int NOT NULL,
  `codigo_puerto` int NOT NULL,
  `fecha_hora_entrada` datetime NOT NULL,
  `fecha_hora_salida` datetime DEFAULT NULL,
  PRIMARY KEY (`id_atraco`),
  KEY `idx_atraco_barco` (`matricula`),
  KEY `idx_atraco_puerto` (`codigo_puerto`),
  KEY `idx_atraco_fechas` (`fecha_hora_entrada`,`fecha_hora_salida`),
  CONSTRAINT `fk_atraco_barco` FOREIGN KEY (`matricula`) REFERENCES `barco` (`matricula`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_atraco_puerto` FOREIGN KEY (`codigo_puerto`) REFERENCES `puerto` (`codigo`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_atraco_fechas` CHECK (((`fecha_hora_salida` is null) or (`fecha_hora_salida` >= `fecha_hora_entrada`)))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `atraco`
--

LOCK TABLES `atraco` WRITE;
/*!40000 ALTER TABLE `atraco` DISABLE KEYS */;
INSERT INTO `atraco` VALUES (1,101,10,'2026-11-29 08:00:00','2026-11-29 14:00:00'),(2,102,10,'2026-11-29 09:00:00','2026-11-29 18:00:00');
/*!40000 ALTER TABLE `atraco` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `barco`
--

DROP TABLE IF EXISTS `barco`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `barco` (
  `matricula` int NOT NULL,
  `tipo_barco` enum('CARGA','PASAJEROS','PESQUERO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `bandera` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `peso_ton` int NOT NULL,
  `fecha_botadura` date NOT NULL,
  PRIMARY KEY (`matricula`),
  CONSTRAINT `chk_barco_matricula` CHECK ((`matricula` > 0)),
  CONSTRAINT `chk_barco_peso` CHECK ((`peso_ton` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barco`
--

LOCK TABLES `barco` WRITE;
/*!40000 ALTER TABLE `barco` DISABLE KEYS */;
INSERT INTO `barco` VALUES (101,'PESQUERO','Mexico','El Pescador',500,'2020-05-15'),(102,'CARGA','Panama','Titan',5000,'2018-01-10'),(103,'PASAJEROS','Bahamas','Crucero Sol',3000,'2021-08-20');
/*!40000 ALTER TABLE `barco` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `barco_carga`
--

DROP TABLE IF EXISTS `barco_carga`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `barco_carga` (
  `matricula` int NOT NULL,
  `capacidad_contenedor` int NOT NULL,
  PRIMARY KEY (`matricula`),
  CONSTRAINT `fk_barco_carga_barco` FOREIGN KEY (`matricula`) REFERENCES `barco` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_barco_carga_capacidad` CHECK ((`capacidad_contenedor` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barco_carga`
--

LOCK TABLES `barco_carga` WRITE;
/*!40000 ALTER TABLE `barco_carga` DISABLE KEYS */;
INSERT INTO `barco_carga` VALUES (102,300);
/*!40000 ALTER TABLE `barco_carga` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `barco_pasajeros`
--

DROP TABLE IF EXISTS `barco_pasajeros`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `barco_pasajeros` (
  `matricula` int NOT NULL,
  `capacidad_pasajeros` int NOT NULL,
  `numero_pisos` int NOT NULL,
  `clase_viaje` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`matricula`),
  CONSTRAINT `fk_barco_pasajeros_barco` FOREIGN KEY (`matricula`) REFERENCES `barco` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_barco_pasajeros_capacidad` CHECK ((`capacidad_pasajeros` > 0)),
  CONSTRAINT `chk_barco_pasajeros_pisos` CHECK ((`numero_pisos` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barco_pasajeros`
--

LOCK TABLES `barco_pasajeros` WRITE;
/*!40000 ALTER TABLE `barco_pasajeros` DISABLE KEYS */;
INSERT INTO `barco_pasajeros` VALUES (103,1200,8,'Lujo');
/*!40000 ALTER TABLE `barco_pasajeros` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `barco_pesquero`
--

DROP TABLE IF EXISTS `barco_pesquero`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `barco_pesquero` (
  `matricula` int NOT NULL,
  `capacidad_carga_ton` decimal(10,2) NOT NULL,
  PRIMARY KEY (`matricula`),
  CONSTRAINT `fk_barco_pesquero_barco` FOREIGN KEY (`matricula`) REFERENCES `barco` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_barco_pesquero_capacidad` CHECK ((`capacidad_carga_ton` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barco_pesquero`
--

LOCK TABLES `barco_pesquero` WRITE;
/*!40000 ALTER TABLE `barco_pesquero` DISABLE KEYS */;
INSERT INTO `barco_pesquero` VALUES (101,200.50);
/*!40000 ALTER TABLE `barco_pesquero` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `barco_pesquero_especie`
--

DROP TABLE IF EXISTS `barco_pesquero_especie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `barco_pesquero_especie` (
  `matricula` int NOT NULL,
  `id_especie` int NOT NULL,
  PRIMARY KEY (`matricula`,`id_especie`),
  KEY `fk_bpe_especie` (`id_especie`),
  CONSTRAINT `fk_bpe_barco_pesquero` FOREIGN KEY (`matricula`) REFERENCES `barco_pesquero` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_bpe_especie` FOREIGN KEY (`id_especie`) REFERENCES `especie_pez` (`id_especie`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barco_pesquero_especie`
--

LOCK TABLES `barco_pesquero_especie` WRITE;
/*!40000 ALTER TABLE `barco_pesquero_especie` DISABLE KEYS */;
INSERT INTO `barco_pesquero_especie` VALUES (101,1),(101,2);
/*!40000 ALTER TABLE `barco_pesquero_especie` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `barco_pesquero_zona_pesca`
--

DROP TABLE IF EXISTS `barco_pesquero_zona_pesca`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `barco_pesquero_zona_pesca` (
  `id_estancia_zona` int NOT NULL AUTO_INCREMENT,
  `matricula` int NOT NULL,
  `clave_geolocalizacion` int NOT NULL,
  `fecha_hora_entrada` datetime NOT NULL,
  `fecha_hora_salida` datetime DEFAULT NULL,
  PRIMARY KEY (`id_estancia_zona`),
  KEY `idx_bpzp_matricula` (`matricula`),
  KEY `idx_bpzp_zona` (`clave_geolocalizacion`),
  CONSTRAINT `fk_bpzp_barco_pesquero` FOREIGN KEY (`matricula`) REFERENCES `barco_pesquero` (`matricula`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_bpzp_zona` FOREIGN KEY (`clave_geolocalizacion`) REFERENCES `zona_pesca` (`clave_geolocalizacion`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_bpzp_fechas` CHECK (((`fecha_hora_salida` is null) or (`fecha_hora_salida` >= `fecha_hora_entrada`)))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `barco_pesquero_zona_pesca`
--

LOCK TABLES `barco_pesquero_zona_pesca` WRITE;
/*!40000 ALTER TABLE `barco_pesquero_zona_pesca` DISABLE KEYS */;
INSERT INTO `barco_pesquero_zona_pesca` VALUES (1,101,1,'2026-11-28 06:00:00','2026-11-28 18:00:00');
/*!40000 ALTER TABLE `barco_pesquero_zona_pesca` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `especie_pez`
--

DROP TABLE IF EXISTS `especie_pez`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `especie_pez` (
  `id_especie` int NOT NULL AUTO_INCREMENT,
  `nombre_especie` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_especie`),
  UNIQUE KEY `uq_especie_nombre` (`nombre_especie`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `especie_pez`
--

LOCK TABLES `especie_pez` WRITE;
/*!40000 ALTER TABLE `especie_pez` DISABLE KEYS */;
INSERT INTO `especie_pez` VALUES (1,'Atun'),(3,'Huachinango'),(2,'Sardina');
/*!40000 ALTER TABLE `especie_pez` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `puerto`
--

DROP TABLE IF EXISTS `puerto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `puerto` (
  `codigo` int NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `capacidad_barcos` int NOT NULL,
  `ciudad` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `pais` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`codigo`),
  CONSTRAINT `chk_puerto_capacidad` CHECK ((`capacidad_barcos` > 0)),
  CONSTRAINT `chk_puerto_codigo` CHECK ((`codigo` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `puerto`
--

LOCK TABLES `puerto` WRITE;
/*!40000 ALTER TABLE `puerto` DISABLE KEYS */;
INSERT INTO `puerto` VALUES (10,'Puerto de Veracruz',5,'Veracruz','Mexico'),(20,'Puerto de Mazatlan',4,'Mazatlan','Mexico');
/*!40000 ALTER TABLE `puerto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transaccion_mercantil`
--

DROP TABLE IF EXISTS `transaccion_mercantil`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transaccion_mercantil` (
  `clave` int NOT NULL,
  `fecha_y_hora` datetime NOT NULL,
  `matricula` int NOT NULL,
  `codigo_puerto` int NOT NULL,
  `id_atraco` int NOT NULL,
  `tipo_transaccion` tinyint(1) NOT NULL,
  `cantidad` decimal(12,2) NOT NULL,
  PRIMARY KEY (`clave`),
  KEY `idx_transaccion_barco` (`matricula`),
  KEY `idx_transaccion_puerto` (`codigo_puerto`),
  KEY `idx_transaccion_atraco` (`id_atraco`),
  CONSTRAINT `fk_transaccion_atraco` FOREIGN KEY (`id_atraco`) REFERENCES `atraco` (`id_atraco`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transaccion_barco` FOREIGN KEY (`matricula`) REFERENCES `barco` (`matricula`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transaccion_puerto` FOREIGN KEY (`codigo_puerto`) REFERENCES `puerto` (`codigo`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_transaccion_cantidad` CHECK ((`cantidad` > 0)),
  CONSTRAINT `chk_transaccion_clave` CHECK ((`clave` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaccion_mercantil`
--

LOCK TABLES `transaccion_mercantil` WRITE;
/*!40000 ALTER TABLE `transaccion_mercantil` DISABLE KEYS */;
INSERT INTO `transaccion_mercantil` VALUES (500,'2026-11-29 10:30:00',101,10,1,0,150.50),(501,'2026-11-29 11:00:00',102,10,2,1,120.00);
/*!40000 ALTER TABLE `transaccion_mercantil` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `nombre_usuario` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contrasena` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uq_usuario_nombre` (`nombre_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'admin','1234');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `zona_pesca`
--

DROP TABLE IF EXISTS `zona_pesca`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `zona_pesca` (
  `clave_geolocalizacion` int NOT NULL,
  `latitud` decimal(9,6) NOT NULL,
  `longitud` decimal(9,6) NOT NULL,
  `radio_km` decimal(8,2) NOT NULL,
  PRIMARY KEY (`clave_geolocalizacion`),
  CONSTRAINT `chk_zona_clave` CHECK ((`clave_geolocalizacion` > 0)),
  CONSTRAINT `chk_zona_latitud` CHECK ((`latitud` between -(90.000000) and 90.000000)),
  CONSTRAINT `chk_zona_longitud` CHECK ((`longitud` between -(180.000000) and 180.000000)),
  CONSTRAINT `chk_zona_radio` CHECK ((`radio_km` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `zona_pesca`
--

LOCK TABLES `zona_pesca` WRITE;
/*!40000 ALTER TABLE `zona_pesca` DISABLE KEYS */;
INSERT INTO `zona_pesca` VALUES (1,23.249400,-106.411100,15.00),(2,19.173800,-96.134200,20.00);
/*!40000 ALTER TABLE `zona_pesca` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `zona_pesca_especie`
--

DROP TABLE IF EXISTS `zona_pesca_especie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `zona_pesca_especie` (
  `clave_geolocalizacion` int NOT NULL,
  `id_especie` int NOT NULL,
  PRIMARY KEY (`clave_geolocalizacion`,`id_especie`),
  KEY `fk_zpe_especie` (`id_especie`),
  CONSTRAINT `fk_zpe_especie` FOREIGN KEY (`id_especie`) REFERENCES `especie_pez` (`id_especie`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_zpe_zona` FOREIGN KEY (`clave_geolocalizacion`) REFERENCES `zona_pesca` (`clave_geolocalizacion`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `zona_pesca_especie`
--

LOCK TABLES `zona_pesca_especie` WRITE;
/*!40000 ALTER TABLE `zona_pesca_especie` DISABLE KEYS */;
INSERT INTO `zona_pesca_especie` VALUES (1,1),(1,2),(2,3);
/*!40000 ALTER TABLE `zona_pesca_especie` ENABLE KEYS */;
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

-- Dump completed on 2026-11-29 20:42:31
