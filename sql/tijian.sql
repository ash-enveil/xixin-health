-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: tijian
-- ------------------------------------------------------
-- Server version	8.0.41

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

--
-- Current Database: `tijian`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tijian` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tijian`;

-- ============================================================================
-- 数据库：tijian（熙心健康体检预约系统）
-- 本库共 11 张表，分为三类：
--   1) 字典/基础数据：checkitem(检查项目)、checkitemdetailed(检查指标)、
--      setmeal(体检套餐)、hospital(体检机构)、users(用户)、doctor(医生)
--   2) 关联表：setmealdetailed(套餐-检查项目 多对多关联)
--   3) 业务数据：orders(预约订单)、cireport(报告分组)、
--      cidetailedreport(报告明细)、overallresult(总检结论)
-- 核心链路：用户下单(orders) -> 体检完成 -> 按订单生成报告(cireport/cidetailedreport)
--           与总检结论(overallresult) -> 用户端按订单号查询查看。
-- ============================================================================

--
-- Table structure for table `checkitem`
--

-- ============================================================
-- 表名：checkitem（检查项目表 / 字典表）
-- 用途：定义体检中心的"检查项目大类"字典（一般检查、血压、内科、外科、血常规等），
--       供 setmealdetailed（套餐-项目关联）与 cireport（报告分组）通过 CIID 引用。
-- 关键字段：CIID 检查项目编号(主键自增)；NAME 检查项目名称。
-- 测试数据：预置 12 个常见体检大类（编号 1~12）。
-- ============================================================

DROP TABLE IF EXISTS `checkitem`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `checkitem` (
  `CIID` int NOT NULL AUTO_INCREMENT COMMENT '检查项目编号',
  `NAME` varchar(64) NOT NULL COMMENT '检查项目名称',
  PRIMARY KEY (`CIID`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检查项目表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `checkitem`
--

LOCK TABLES `checkitem` WRITE;
/*!40000 ALTER TABLE `checkitem` DISABLE KEYS */;
INSERT INTO `checkitem` VALUES (1,'一般检查'),(2,'血压'),(3,'内科'),(4,'外科'),(5,'血常规'),(6,'尿常规'),(7,'肾功能'),(8,'肝功能'),(9,'妇科'),(10,'心电图'),(11,'胸片'),(12,'腹部彩超');
/*!40000 ALTER TABLE `checkitem` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `checkitemdetailed`
--

-- ============================================================
-- 表名：checkitemdetailed（检查项目明细表 / 字典表）
-- 用途：定义每个检查项目下的"具体指标"及参考范围（如血常规下白细胞 4-10），
--       是生成个人报告 cidetailedreport 的模板来源（报告行复制本表的标准范围）。
-- 关键字段：CDID 明细编号(主键)；CIID 所属检查项目编号(关联 checkitem)；
--          MINRANGE/MAXRANGE 参考范围上下限；TYPE 判断方式 1数值范围 2相等 3无需验证 4描述 5其它；
--          NORMALVALUE/NORMALVALUESTRING 正常值(数值型/文字型两套字段)。
-- 测试数据：预置 33 条指标（身高体重BMI、血常规、尿常规、肝肾功能、内外科描述项等）。
-- ============================================================

DROP TABLE IF EXISTS `checkitemdetailed`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `checkitemdetailed` (
  `CDID` int NOT NULL AUTO_INCREMENT COMMENT '明细编号',
  `NAME` varchar(64) NOT NULL COMMENT '明细名称',
  `UNIT` varchar(32) DEFAULT NULL COMMENT '单位',
  `MINRANGE` double DEFAULT NULL COMMENT '最小值',
  `MAXRANGE` double DEFAULT NULL COMMENT '最大值',
  `NORMALVALUE` varchar(255) DEFAULT NULL COMMENT '正常值',
  `NORMALVALUESTRING` varchar(255) DEFAULT NULL COMMENT '正常值描述',
  `TYPE` int DEFAULT '1' COMMENT '类型 1数值范围 2相等 3无需验证 4描述 5其它',
  `CIID` int NOT NULL COMMENT '所属检查项目编号',
  `REMARKS` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`CDID`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检查项目明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `checkitemdetailed`
--

LOCK TABLES `checkitemdetailed` WRITE;
/*!40000 ALTER TABLE `checkitemdetailed` DISABLE KEYS */;
INSERT INTO `checkitemdetailed` VALUES (1,'身高','cm',NULL,NULL,NULL,NULL,3,1,NULL),(2,'体重','kg',NULL,NULL,NULL,NULL,3,1,NULL),(3,'BMI(体重指数)','kg/m²',18.5,23.9,NULL,'18.5-23.9',1,1,NULL),(4,'心率','次/分',60,100,NULL,'60-100次/分',1,1,NULL),(5,'收缩压','mmHg',90,140,NULL,'90-140mmHg',1,2,NULL),(6,'舒张压','mmHg',60,90,NULL,'60-90mmHg',1,2,NULL),(7,'肺',NULL,NULL,NULL,'正常','正常',4,3,NULL),(8,'腹',NULL,NULL,NULL,'正常','正常',4,3,NULL),(9,'皮肤',NULL,NULL,NULL,'正常','正常',4,4,NULL),(10,'甲状腺',NULL,NULL,NULL,'正常','正常',4,4,NULL),(11,'白细胞','10^9/L',4,10,NULL,'4-10',1,5,NULL),(12,'红细胞','10^12/L',3.5,5.5,NULL,'3.5-5.5',1,5,NULL),(13,'血小板','10^9/L',100,300,NULL,'100-300',1,5,NULL),(14,'血红蛋白','g/L',110,160,NULL,'110-160',1,5,NULL),(15,'淋巴细胞百分比','%',18.3,47.9,NULL,'18.3-47.9%',1,5,NULL),(16,'尿酸碱度(pH)',NULL,5.5,6.5,NULL,'5.5-6.5',1,6,NULL),(17,'尿比重',NULL,1.015,1.025,NULL,'1.015-1.025',1,6,NULL),(18,'尿亚硝酸盐',NULL,NULL,NULL,'阴性','阴性',2,6,NULL),(19,'尿白细胞',NULL,NULL,NULL,'阴性','阴性',2,6,NULL),(20,'尿蛋白质',NULL,NULL,NULL,'阴性','阴性',2,6,NULL),(21,'尿维生素C',NULL,NULL,NULL,'阴性','阴性',2,6,NULL),(22,'肌酐','umol/L',41,111,NULL,'41-111',1,7,NULL),(23,'尿素氮','mmol/L',2.85,7.14,NULL,'2.85-7.14',1,7,NULL),(24,'尿酸','umol/L',208,428,NULL,'208-428',1,7,NULL),(25,'谷丙转氨酶(ALT)','U/L',9,50,NULL,'9-50',1,8,NULL),(26,'谷草转氨酶(AST)','U/L',15,40,NULL,'15-40',1,8,NULL),(27,'总胆红素','umol/L',3.4,20.5,NULL,'3.4-20.5',1,8,NULL),(28,'盆腔',NULL,NULL,NULL,'正常','正常',4,9,NULL),(29,'乳腺',NULL,NULL,NULL,'正常','正常',4,9,NULL),(30,'子宫',NULL,NULL,NULL,'正常','正常',4,9,NULL),(31,'心电图结论',NULL,NULL,NULL,NULL,NULL,5,10,NULL),(32,'胸片结论',NULL,NULL,NULL,NULL,NULL,5,11,NULL),(33,'彩超结论',NULL,NULL,NULL,NULL,NULL,5,12,NULL);
/*!40000 ALTER TABLE `checkitemdetailed` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cidetailedreport`
--

-- ============================================================
-- 表名：cidetailedreport（检查报告明细表 / 业务数据表）
-- 用途：保存某次体检(某订单)每个指标的"实测值与异常判断"，是报告详情页的明细行。
-- 关键字段：CIDRID 明细报告编号(主键)；VALUE 实测检查值；ISERROR 是否异常 0正常 1异常；
--          CIID 所属报告编号(注意：实际关联 cireport 表的 CIRID)；
--          ORDERID 预约编号(关联 orders)。
-- 测试数据：订单 100569822（含 BMI 超标、血压偏高、白细胞偏低等异常示例，ISERROR=1）
--          与订单 100569823（全正常示例）的明细。
-- ============================================================

DROP TABLE IF EXISTS `cidetailedreport`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cidetailedreport` (
  `CIDRID` int NOT NULL AUTO_INCREMENT COMMENT '明细报告编号',
  `NAME` varchar(64) DEFAULT NULL COMMENT '明细名称',
  `UNIT` varchar(32) DEFAULT NULL COMMENT '单位',
  `MINRANGE` double DEFAULT NULL COMMENT '最小值',
  `MAXRANGE` double DEFAULT NULL COMMENT '最大值',
  `NORMALVALUE` varchar(255) DEFAULT NULL COMMENT '正常值',
  `NORMALVALUESTRING` varchar(255) DEFAULT NULL COMMENT '正常值描述',
  `TYPE` int DEFAULT '1' COMMENT '类型 1数值范围 2相等 3无需验证 4描述 5其它',
  `VALUE` varchar(255) DEFAULT NULL COMMENT '检查值',
  `ISERROR` int DEFAULT '0' COMMENT '是否异常 0正常 1异常',
  `CIID` int NOT NULL COMMENT '所属报告编号(父CIREPORT的CIRID)',
  `ORDERID` bigint NOT NULL COMMENT '预约编号',
  PRIMARY KEY (`CIDRID`)
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检查报告明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cidetailedreport`
--

LOCK TABLES `cidetailedreport` WRITE;
/*!40000 ALTER TABLE `cidetailedreport` DISABLE KEYS */;
INSERT INTO `cidetailedreport` VALUES (1,'身高','cm',NULL,NULL,NULL,NULL,3,'176',0,1,100569822),(2,'体重','kg',NULL,NULL,NULL,NULL,3,'80',0,1,100569822),(3,'BMI(体重指数)','kg/m²',18.5,23.9,NULL,'18.5-23.9',1,'25.6',1,1,100569822),(4,'心率','次/分',60,100,NULL,'60-100次/分',1,'76',0,1,100569822),(5,'收缩压','mmHg',90,140,NULL,'90-140mmHg',1,'200',1,2,100569822),(6,'舒张压','mmHg',60,90,NULL,'60-90mmHg',1,'95',1,2,100569822),(7,'肺',NULL,NULL,NULL,'正常','正常',4,'正常',0,3,100569822),(8,'腹',NULL,NULL,NULL,'正常','正常',4,'正常',0,3,100569822),(9,'皮肤',NULL,NULL,NULL,'正常','正常',4,'正常',0,4,100569822),(10,'甲状腺',NULL,NULL,NULL,'正常','正常',4,'正常',0,4,100569822),(11,'白细胞','10^9/L',4,10,NULL,'4-10',1,'3.55',1,5,100569822),(12,'红细胞','10^12/L',3.5,5.5,NULL,'3.5-5.5',1,'4.8',0,5,100569822),(13,'血小板','10^9/L',100,300,NULL,'100-300',1,'220',0,5,100569822),(14,'血红蛋白','g/L',110,160,NULL,'110-160',1,'150',0,5,100569822),(15,'淋巴细胞百分比','%',18.3,47.9,NULL,'18.3-47.9%',1,'30.2',0,5,100569822),(16,'尿酸碱度(pH)',NULL,5.5,6.5,NULL,'5.5-6.5',1,'6.0',0,6,100569822),(17,'尿比重',NULL,1.015,1.025,NULL,'1.015-1.025',1,'1.020',0,6,100569822),(18,'尿亚硝酸盐',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,6,100569822),(19,'尿白细胞',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,6,100569822),(20,'尿蛋白质',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,6,100569822),(21,'尿维生素C',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,6,100569822),(22,'心电图结论',NULL,NULL,NULL,NULL,NULL,5,'窦性心律',0,7,100569822),(23,'身高','cm',NULL,NULL,NULL,NULL,3,'175',0,8,100569823),(24,'体重','kg',NULL,NULL,NULL,NULL,3,'70',0,8,100569823),(25,'BMI(体重指数)','kg/m²',18.5,23.9,NULL,'18.5-23.9',1,'22.9',0,8,100569823),(26,'心率','次/分',60,100,NULL,'60-100次/分',1,'72',0,8,100569823),(27,'收缩压','mmHg',90,140,NULL,'90-140mmHg',1,'120',0,9,100569823),(28,'舒张压','mmHg',60,90,NULL,'60-90mmHg',1,'80',0,9,100569823),(29,'肺',NULL,NULL,NULL,'正常','正常',4,'正常',0,10,100569823),(30,'腹',NULL,NULL,NULL,'正常','正常',4,'正常',0,10,100569823),(31,'皮肤',NULL,NULL,NULL,'正常','正常',4,'正常',0,11,100569823),(32,'甲状腺',NULL,NULL,NULL,'正常','正常',4,'正常',0,11,100569823),(33,'白细胞','10^9/L',4,10,NULL,'4-10',1,'6.5',0,12,100569823),(34,'红细胞','10^12/L',3.5,5.5,NULL,'3.5-5.5',1,'4.5',0,12,100569823),(35,'血小板','10^9/L',100,300,NULL,'100-300',1,'210',0,12,100569823),(36,'血红蛋白','g/L',110,160,NULL,'110-160',1,'145',0,12,100569823),(37,'淋巴细胞百分比','%',18.3,47.9,NULL,'18.3-47.9%',1,'28.0',0,12,100569823),(38,'尿酸碱度(pH)',NULL,5.5,6.5,NULL,'5.5-6.5',1,'6.0',0,13,100569823),(39,'尿比重',NULL,1.015,1.025,NULL,'1.015-1.025',1,'1.020',0,13,100569823),(40,'尿亚硝酸盐',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,13,100569823),(41,'尿白细胞',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,13,100569823),(42,'尿蛋白质',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,13,100569823),(43,'尿维生素C',NULL,NULL,NULL,'阴性','阴性',2,'阴性',0,13,100569823),(44,'心电图结论',NULL,NULL,NULL,NULL,NULL,5,'窦性心律',0,14,100569823);
/*!40000 ALTER TABLE `cidetailedreport` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cireport`
--

-- ============================================================
-- 表名：cireport（检查报告表 / 业务数据表，报告"分组"层）
-- 用途：按检查项目大类生成分组报告（如"血常规""尿常规"一个分组一行），
--       与 cidetailedreport 构成"分组-明细"两级报告结构，前端按分组折叠展示。
-- 关键字段：CIRID 报告编号(主键，同时被 cidetailedreport.CIID 引用做父子关联)；
--          CIID/CINAME 检查项目编号与名称(冗余存名称便于直接展示)；ORDERID 预约编号。
-- 测试数据：订单 100569822 与 100569823 各 7 个分组
--          （一般检查、血压、内科、外科、血常规、尿常规、心电图）。
-- ============================================================

DROP TABLE IF EXISTS `cireport`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cireport` (
  `CIRID` int NOT NULL AUTO_INCREMENT COMMENT '报告编号',
  `CIID` int NOT NULL COMMENT '检查项目编号',
  `CINAME` varchar(64) DEFAULT NULL COMMENT '检查项目名称',
  `ORDERID` bigint NOT NULL COMMENT '预约编号',
  PRIMARY KEY (`CIRID`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检查报告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cireport`
--

LOCK TABLES `cireport` WRITE;
/*!40000 ALTER TABLE `cireport` DISABLE KEYS */;
INSERT INTO `cireport` VALUES (1,1,'一般检查',100569822),(2,2,'血压',100569822),(3,3,'内科',100569822),(4,4,'外科',100569822),(5,5,'血常规',100569822),(6,6,'尿常规',100569822),(7,10,'心电图',100569822),(8,1,'一般检查',100569823),(9,2,'血压',100569823),(10,3,'内科',100569823),(11,4,'外科',100569823),(12,5,'血常规',100569823),(13,6,'尿常规',100569823),(14,10,'心电图',100569823);
/*!40000 ALTER TABLE `cireport` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `doctor`
--

-- ============================================================
-- 表名：doctor（医生表）
-- 用途：体检医生/总检医生账号，供管理端(医生工作台)登录使用，与用户端 users 表互不干扰。
-- 关键字段：DOCID 医生编号(主键)；DOCCODE 医生编码(唯一键，登录账号)；
--          PASSWORD 密码；SEX 性别 1男 0女；DEPTNO 科室 1检验科 2内科 3外科。
-- 测试数据：2 名演示医生（doc001 孙思逸 / doc002 张仲景，密码均为 123456）。
-- ============================================================

DROP TABLE IF EXISTS `doctor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `doctor` (
  `DOCID` int NOT NULL AUTO_INCREMENT COMMENT '医生编号',
  `DOCCODE` varchar(32) NOT NULL COMMENT '医生编码',
  `REALNAME` varchar(32) DEFAULT NULL COMMENT '真实姓名',
  `PASSWORD` varchar(64) NOT NULL COMMENT '密码',
  `SEX` int DEFAULT '1' COMMENT '性别 1男 0女',
  `DEPTNO` int DEFAULT '1' COMMENT '科室 1检验科 2内科 3外科',
  PRIMARY KEY (`DOCID`),
  UNIQUE KEY `UK_DOCCODE` (`DOCCODE`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='医生表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doctor`
--

LOCK TABLES `doctor` WRITE;
/*!40000 ALTER TABLE `doctor` DISABLE KEYS */;
INSERT INTO `doctor` VALUES (1,'doc001','孙思逸','123456',1,2),(2,'doc002','张仲景','123456',1,1);
/*!40000 ALTER TABLE `doctor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hospital`
--

-- ============================================================
-- 表名：hospital（体检机构表）
-- 用途：可预约体检的医院/体检中心信息，是医院列表页、详情页的数据源，
--       也是预约日历"每日名额"的配置来源。
-- 关键字段：HPID 机构编号(主键)；PICTURE 图片路径(静态资源地址)；RULE 每日可预约名额(默认200)；
--          DEADLINE 采血截止时间；STATE 状态 1开启(营业中) 0关闭(休息中，列表不展示)。
-- 测试数据：沈阳 4 家"熙心健康"院区（编号 4 云医院 STATE=0，用于演示"关闭不显示"效果）。
-- ============================================================

DROP TABLE IF EXISTS `hospital`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hospital` (
  `HPID` int NOT NULL AUTO_INCREMENT COMMENT '机构编号',
  `NAME` varchar(64) NOT NULL COMMENT '机构名称',
  `PICTURE` mediumtext COMMENT '机构图片',
  `TELEPHONE` varchar(32) DEFAULT NULL COMMENT '机构电话',
  `ADDRESS` varchar(255) DEFAULT NULL COMMENT '机构地址',
  `BUSINESSHOURS` varchar(128) DEFAULT NULL COMMENT '营业时间',
  `DEADLINE` varchar(64) DEFAULT NULL COMMENT '采血截止时间',
  `RULE` int DEFAULT '200' COMMENT '每日可预约名额',
  `STATE` int DEFAULT '1' COMMENT '状态 1开启 0关闭',
  PRIMARY KEY (`HPID`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='体检机构表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hospital`
--

LOCK TABLES `hospital` WRITE;
/*!40000 ALTER TABLE `hospital` DISABLE KEYS */;
INSERT INTO `hospital` VALUES (1,'熙心健康和平院区','/images/hospital1.jpg','4006297568','沈阳市和平区南京北街206号','周一至周日 7:30-16:00','上午10:30',200,1),(2,'熙心健康浑南院区','/images/hospital2.jpg','4006297568','沈阳市浑南区全运五路435号','周一至周日 7:30-16:00','上午10:30',200,1),(3,'熙心健康世贸健康管理中心','/images/hospital3.jpg','4006297568','沈阳市沈河区青年大街3号世贸大厦5层','周一至周日 7:30-15:30','上午10:00',200,1),(4,'熙心健康云医院','/images/hospital4.jpg','4006297568','沈阳市铁西区兴华南街58号','周一至周五 8:00-16:30','上午10:30',200,0);
/*!40000 ALTER TABLE `hospital` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

-- ============================================================
-- 表名：orders（预约订单表，系统核心业务表）
-- 用途：记录用户的每一次体检预约：谁(USERID)在什么日期(ORDERDATE)去哪家机构(HPID)
--       做哪个套餐(SMID)；报告(cireport/cidetailedreport)与总检(overallresult)都挂在订单下。
-- 关键字段：ORDERID 预约编号(主键自增，业务层插入后回填给前端作为订单号)；
--          ORDERDATE 预约体检日期；STATE 状态 1未归档(待体检) 2已归档(已检完出报告)。
-- 测试数据：13 条订单，覆盖待体检(STATE=1)与已检完(STATE=2)两种状态，日期 2021~2026 年。
-- ============================================================

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `ORDERID` bigint NOT NULL AUTO_INCREMENT COMMENT '预约编号',
  `ORDERDATE` date DEFAULT NULL COMMENT '体检日期',
  `USERID` varchar(11) NOT NULL COMMENT '用户账号',
  `HPID` int NOT NULL COMMENT '体检机构编号',
  `SMID` int NOT NULL COMMENT '体检套餐编号',
  `STATE` int DEFAULT '1' COMMENT '状态 1未归档 2已归档',
  PRIMARY KEY (`ORDERID`)
) ENGINE=InnoDB AUTO_INCREMENT=100569840 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (100569819,'2026-11-05','15862458528',2,4,1),(100569820,'2026-11-23','15862458531',1,8,1),(100569821,'2026-11-23','15862458534',1,4,1),(100569822,'2021-11-24','15862458526',3,1,2),(100569823,'2022-01-12','15862458526',1,1,2),(100569824,'2026-11-08','15862458527',2,8,1),(100569825,'2026-11-12','15862458535',3,1,1),(100569826,'2026-11-15','15862458532',2,4,1),(100569827,'2026-11-18','12345678222',3,12,1),(100569828,'2026-11-22','15862458533',1,1,1),(100569829,'2026-11-25','15862458529',2,12,1),(100569830,'2026-10-30','15862458530',3,1,1),(100569831,'2026-11-20','15862458526',1,4,1);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `overallresult`
--

-- ============================================================
-- 表名：overallresult（总检结果表）
-- 用途：医生对一次体检给出的"总检结论"（总结标题+建议），一个订单可有多条结论，
--       报告页最后以醒目样式展示。
-- 关键字段：ORID 总检编号(主键)；TITLE 结论标题(如"超重""血压增高")；
--          CONTENT 结论/建议内容；ORDERID 预约编号(关联 orders)。
-- 测试数据：订单 100569822 有 3 条异常结论，订单 100569823 有 1 条正常结论。
-- ============================================================

DROP TABLE IF EXISTS `overallresult`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `overallresult` (
  `ORID` int NOT NULL AUTO_INCREMENT COMMENT '总检编号',
  `TITLE` varchar(128) DEFAULT NULL COMMENT '总检结论标题',
  `CONTENT` varchar(512) DEFAULT NULL COMMENT '总检建议内容',
  `ORDERID` bigint NOT NULL COMMENT '预约编号',
  PRIMARY KEY (`ORID`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='总检结果表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `overallresult`
--

LOCK TABLES `overallresult` WRITE;
/*!40000 ALTER TABLE `overallresult` DISABLE KEYS */;
INSERT INTO `overallresult` VALUES (1,'超重','控制饮食，加强锻炼，减少油脂类食物摄入。',100569822),(2,'血压增高','低盐低脂饮食，注意休息，建议复查血压。',100569822),(3,'血常规异常','白细胞偏低，建议一周后复查血常规。',100569822),(4,'体检未见明显异常','请保持良好的生活习惯，定期参加健康体检。',100569823);
/*!40000 ALTER TABLE `overallresult` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `setmeal`
--

-- ============================================================
-- 表名：setmeal（体检套餐表）
-- 用途：可购买的体检套餐（名称+价格），下单时被 orders.SMID 引用。
-- 关键字段：SMID 套餐编号(主键)；TYPE 套餐类型 1男士 0女士(前端按性别分 Tab 展示)；
--          PRICE 套餐价格(元)。
-- 测试数据：12 个套餐（基础/胃病/肝病/肾病/脑血管筛查等，260~620 元不等）。
-- ============================================================

DROP TABLE IF EXISTS `setmeal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `setmeal` (
  `SMID` int NOT NULL AUTO_INCREMENT COMMENT '套餐编号',
  `NAME` varchar(128) NOT NULL COMMENT '套餐名称',
  `TYPE` int DEFAULT '1' COMMENT '套餐类型 1男士 0女士',
  `PRICE` double DEFAULT '0' COMMENT '套餐价格',
  PRIMARY KEY (`SMID`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='体检套餐表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `setmeal`
--

LOCK TABLES `setmeal` WRITE;
/*!40000 ALTER TABLE `setmeal` DISABLE KEYS */;
INSERT INTO `setmeal` VALUES (1,'普通男士客户基础套餐',1,350),(2,'普通男士客户脑血管疾病筛查套餐',1,620),(3,'普通男士客户肝病筛查套餐',1,450),(4,'男士-基础套餐',1,260),(5,'男士-胃病套餐',1,300),(6,'男士-肝病套餐',1,320),(7,'男士-肾病套餐',1,330),(8,'女士-基础套餐',0,280),(9,'女士-胃病套餐',0,300),(10,'女士-肝病套餐',0,320),(11,'女士-肾病套餐',0,330),(12,'普通女士客户基础套餐',0,380);
/*!40000 ALTER TABLE `setmeal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `setmealdetailed`
--

-- ============================================================
-- 表名：setmealdetailed（套餐检查项目关联表 / 多对多中间表）
-- 用途：维护"套餐↔检查项目"多对多关系：一个套餐包含多个检查项目，
--       用户做该套餐体检时具体查什么由此表决定。
-- 关键字段：SMDS 主键自增；SMID 套餐编号(关联 setmeal)；CIID 检查项目编号(关联 checkitem)。
-- 测试数据：68 条关联记录，如套餐1=一般检查+血压+内科+外科+血常规+尿常规+心电图。
-- ============================================================

DROP TABLE IF EXISTS `setmealdetailed`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `setmealdetailed` (
  `SMDS` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `SMID` int NOT NULL COMMENT '套餐编号',
  `CIID` int NOT NULL COMMENT '检查项目编号',
  PRIMARY KEY (`SMDS`)
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='套餐检查项目关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `setmealdetailed`
--

LOCK TABLES `setmealdetailed` WRITE;
/*!40000 ALTER TABLE `setmealdetailed` DISABLE KEYS */;
INSERT INTO `setmealdetailed` VALUES (1,1,1),(2,1,2),(3,1,3),(4,1,4),(5,1,5),(6,1,6),(7,1,10),(8,2,1),(9,2,2),(10,2,3),(11,2,4),(12,2,5),(13,2,6),(14,2,7),(15,2,8),(16,2,10),(17,2,11),(18,2,12),(19,3,5),(20,3,8),(21,3,12),(22,4,1),(23,4,2),(24,4,3),(25,4,4),(26,4,5),(27,4,6),(28,4,10),(29,5,3),(30,5,4),(31,5,5),(32,5,6),(33,5,12),(34,6,5),(35,6,8),(36,6,12),(37,7,5),(38,7,6),(39,7,7),(40,8,1),(41,8,2),(42,8,3),(43,8,4),(44,8,5),(45,8,6),(46,8,9),(47,8,10),(48,9,3),(49,9,4),(50,9,5),(51,9,6),(52,9,12),(53,10,5),(54,10,8),(55,10,12),(56,11,5),(57,11,6),(58,11,7),(59,12,1),(60,12,2),(61,12,3),(62,12,4),(63,12,5),(64,12,6),(65,12,9),(66,12,10),(67,12,11),(68,12,12);
/*!40000 ALTER TABLE `setmealdetailed` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

-- ============================================================
-- 表名：users（用户表，用户端登录账号）
-- 用途：H5 用户端注册/登录账号，存储体检人基本信息；下单时 USERID 写入 orders。
-- 关键字段：USERID 账号(11位手机号，主键，登录凭证)；PASSWORD 密码(演示为明文存储)；
--          SEX 性别 1男 0女；IDENTITYCARD 身份证号(18位)；USERTYPE 用户类型 1普通用户。
-- 测试数据：11 个演示账号（密码均为 123456，如 15862458526 黄药师、12345678222 东方延绪）。
-- ============================================================

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `USERID` varchar(11) NOT NULL COMMENT '账号(手机号)',
  `PASSWORD` varchar(64) NOT NULL COMMENT '密码',
  `REALNAME` varchar(32) DEFAULT NULL COMMENT '真实姓名',
  `SEX` int DEFAULT '1' COMMENT '性别 1男 0女',
  `IDENTITYCARD` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `BIRTHDAY` date DEFAULT NULL COMMENT '生日',
  `USERTYPE` int DEFAULT '1' COMMENT '用户类型 1普通用户',
  PRIMARY KEY (`USERID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES ('12345678222','123456','东方延绪',0,'210102199911114512','1999-11-11',1),('15862458526','123456','黄药师',1,'210102198705054510','1987-05-05',1),('15862458527','123456','叶文洁',0,'210102197908084511','1979-08-08',1),('15862458528','123456','托马斯维德',1,'210102197202024513','1972-02-02',1),('15862458529','123456','杨冬',0,'210102198504044514','1985-04-04',1),('15862458530','123456','丁仪',1,'210102198006064515','1980-06-06',1),('15862458531','123456','程心',0,'210102199303034516','1993-03-03',1),('15862458532','123456','云天明',1,'210102198807074517','1988-07-07',1),('15862458533','123456','章北海',1,'210102197610104518','1976-10-10',1),('15862458534','123456','罗辑',1,'210102198212124519','1982-12-12',1),('15862458535','123456','史强',1,'210102196909094520','1969-09-09',1);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-26 11:03:47
