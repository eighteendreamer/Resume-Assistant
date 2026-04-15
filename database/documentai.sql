/*
 Navicat Premium Dump SQL

 Source Server         : Docker_MySQL
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45-0ubuntu0.24.04.1)
 Source Host           : localhost:3307
 Source Schema         : documentai

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45-0ubuntu0.24.04.1)
 File Encoding         : 65001

 Date: 15/04/2026 09:10:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for attachment
-- ----------------------------
DROP TABLE IF EXISTS `attachment`;
CREATE TABLE `attachment`  (
  `attachment_id` int NOT NULL AUTO_INCREMENT COMMENT '文件id',
  `attachment_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件名称',
  `attachment_size` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件大小',
  `attachment_type` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件类型',
  `attachment_url` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件路径',
  `stage_id` int NULL DEFAULT NULL COMMENT '阶段id',
  PRIMARY KEY (`attachment_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of attachment
-- ----------------------------
INSERT INTO `attachment` VALUES (1, '毕业设计任务书标准模板.docx', '96KB', 'docx', '/file/毕业设计任务书标准模板.docx', 3);
INSERT INTO `attachment` VALUES (2, '任务书填写规范及示例.pdf', '1.1MB', 'pdf', '/file/任务书填写规范.pdf', 3);
INSERT INTO `attachment` VALUES (3, '毕业设计安排.doc', '120.5KB', 'doc', '/file/毕业设计安排.doc', 1);
INSERT INTO `attachment` VALUES (4, '表格填写时间.doc', '95.2KB', 'doc', '/file/表格填写时间.doc', 1);
INSERT INTO `attachment` VALUES (5, '浏览器背景.jpg', '891.77 KB', 'image/jpeg', 'http://localhost:9000/documentai/1775280950319_%E6%B5%8F%E8%A7%88%E5%99%A8%E8%83%8C%E6%99%AF.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260404%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260404T053550Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=620f41ec23098abe917fb0e4faf63f66e8effae0912d17bbd102da5e7f1edb3d', NULL);
INSERT INTO `attachment` VALUES (6, 'claude.txt', '175 B', 'text/plain', 'http://localhost:9000/documentai/1775281398018_claude.txt?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260404%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260404T054318Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=f4661d7a345f720a6a570d60630f15f787c27c8f813a20bd9d4969e997e5396b', NULL);
INSERT INTO `attachment` VALUES (7, 'DX.txt', '117.00 KB', 'text/plain', 'http://localhost:9000/documentai/1775281398497_DX.txt?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260404%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260404T054318Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=1b1fbb221ba19cb3335823ef4fd3510d64291bc6f86c1341fcb61d84845de18c', NULL);
INSERT INTO `attachment` VALUES (8, '2022900116-蔡胜沛-实验一：微信小程序 + Spring Boot 开发环境搭建（实验报告）.doc', '2.02 MB', 'application/msword', 'http://localhost:9000/documentai/1775628920733_2022900116-%E8%94%A1%E8%83%9C%E6%B2%9B-%E5%AE%9E%E9%AA%8C%E4%B8%80%EF%BC%9A%E5%BE%AE%E4%BF%A1%E5%B0%8F%E7%A8%8B%E5%BA%8F%20%2B%20Spring%20Boot%20%E5%BC%80%E5%8F%91%E7%8E%AF%E5%A2%83%E6%90%AD%E5%BB%BA%EF%BC%88%E5%AE%9E%E9%AA%8C%E6%8A%A5%E5%91%8A%EF%BC%89.doc?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260408%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260408T061521Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=0a75edfc1ade08f32e8133a93359c9195195ecb613daec75d8dcd5cd0cedaf96', 1);
INSERT INTO `attachment` VALUES (9, '2022900116-蔡胜沛-实验一：微信小程序 + Spring Boot 开发环境搭建（实验报告）.doc', '2.02 MB', 'application/msword', 'http://localhost:9000/documentai/1775629044352_2022900116-%E8%94%A1%E8%83%9C%E6%B2%9B-%E5%AE%9E%E9%AA%8C%E4%B8%80%EF%BC%9A%E5%BE%AE%E4%BF%A1%E5%B0%8F%E7%A8%8B%E5%BA%8F%20%2B%20Spring%20Boot%20%E5%BC%80%E5%8F%91%E7%8E%AF%E5%A2%83%E6%90%AD%E5%BB%BA%EF%BC%88%E5%AE%9E%E9%AA%8C%E6%8A%A5%E5%91%8A%EF%BC%89.doc?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260408%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260408T061724Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=aaf58329755b0b0232dee0c31082a5507c2e191d1be5a512b7dd89b67184a37a', 1);
INSERT INTO `attachment` VALUES (10, '2022900116-蔡胜沛-实验一：微信小程序 + Spring Boot 开发环境搭建（实验报告）.doc', '2.02 MB', 'application/msword', 'http://localhost:9000/documentai/1775629129250_2022900116-%E8%94%A1%E8%83%9C%E6%B2%9B-%E5%AE%9E%E9%AA%8C%E4%B8%80%EF%BC%9A%E5%BE%AE%E4%BF%A1%E5%B0%8F%E7%A8%8B%E5%BA%8F%20%2B%20Spring%20Boot%20%E5%BC%80%E5%8F%91%E7%8E%AF%E5%A2%83%E6%90%AD%E5%BB%BA%EF%BC%88%E5%AE%9E%E9%AA%8C%E6%8A%A5%E5%91%8A%EF%BC%89.doc?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260408%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260408T061849Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=95d74e2c6d2842506a9a70fa829a4c2b9738afa75eba2cc6a7105ac1789365c9', 1);
INSERT INTO `attachment` VALUES (11, '2022900116-蔡胜沛-实验一：微信小程序 + Spring Boot 开发环境搭建（实验报告）.doc', '2.02 MB', 'application/msword', 'http://localhost:9000/documentai/1775629143192_2022900116-%E8%94%A1%E8%83%9C%E6%B2%9B-%E5%AE%9E%E9%AA%8C%E4%B8%80%EF%BC%9A%E5%BE%AE%E4%BF%A1%E5%B0%8F%E7%A8%8B%E5%BA%8F%20%2B%20Spring%20Boot%20%E5%BC%80%E5%8F%91%E7%8E%AF%E5%A2%83%E6%90%AD%E5%BB%BA%EF%BC%88%E5%AE%9E%E9%AA%8C%E6%8A%A5%E5%91%8A%EF%BC%89.doc?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260408%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260408T061903Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=67a7023c95d6f845e8b171399f2131fe6667d036d22115735babce526c508d14', 1);
INSERT INTO `attachment` VALUES (12, '2022900116-蔡胜沛-实验一：微信小程序 + Spring Boot 开发环境搭建（实验报告）.doc', '2.02 MB', 'application/msword', 'http://localhost:9000/documentai/1775629299940_2022900116-%E8%94%A1%E8%83%9C%E6%B2%9B-%E5%AE%9E%E9%AA%8C%E4%B8%80%EF%BC%9A%E5%BE%AE%E4%BF%A1%E5%B0%8F%E7%A8%8B%E5%BA%8F%20%2B%20Spring%20Boot%20%E5%BC%80%E5%8F%91%E7%8E%AF%E5%A2%83%E6%90%AD%E5%BB%BA%EF%BC%88%E5%AE%9E%E9%AA%8C%E6%8A%A5%E5%91%8A%EF%BC%89.doc?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260408%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260408T062140Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=0d0b6eeaa9d22b220516fd609122a2824f83b80db70af66fcbb8a6d37faa3366', 1);
INSERT INTO `attachment` VALUES (13, 'q1tfJzcHf_Gf9a1760a6ebe4aaceeb5ff862eaa1884f.docx', '2.04 MB', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'http://localhost:9000/documentai/1775718298971_q1tfJzcHf_Gf9a1760a6ebe4aaceeb5ff862eaa1884f.docx?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260409%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260409T070459Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=fdb3ceebad215ac82cae246ef8f43221f5f67c711fc357d028bac20482906d4a', 3);
INSERT INTO `attachment` VALUES (14, 'V1XgGQ_AeeE72c044ed16ed7dba487e2ad6807683755.docx', '24.93 KB', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'http://localhost:9000/documentai/1775719973225_V1XgGQ_AeeE72c044ed16ed7dba487e2ad6807683755.docx?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260409%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260409T073253Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=ca7b86da1fece8dc03876eae2b13ad2a31945afb5177cf4982126fdb7ee3fa7b', 3);
INSERT INTO `attachment` VALUES (15, 'KuG7w2kFgyTA2484c2f56ef682b9cb7c668a238de809.docx', '533.12 KB', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'http://localhost:9000/documentai/1775720473965_KuG7w2kFgyTA2484c2f56ef682b9cb7c668a238de809.docx?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260409%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260409T074114Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=b852cd226231d8dbfee7b596a3af68cb808b27661b41f5fb2279ff6dcf262b6f', 3);
INSERT INTO `attachment` VALUES (16, '5qC2AMH_qAOL3c7e0b1ecd5251d2f82af23a7de0e9fe.docx', '28.01 KB', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'http://localhost:9000/documentai/1775720794041_5qC2AMH_qAOL3c7e0b1ecd5251d2f82af23a7de0e9fe.docx?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260409%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260409T074634Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=cc806b627db51ce66f50c60055660e14c946e29404f38b14c61fc0e149c8e599', 3);
INSERT INTO `attachment` VALUES (17, 'KPBsWKuW5wRBc3e19b4cc645dd0d5f4072da7b0a8294.doc', '2.02 MB', 'application/msword', 'http://localhost:9000/documentai/1776046231487_KPBsWKuW5wRBc3e19b4cc645dd0d5f4072da7b0a8294.doc?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260413%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260413T021032Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=fd8c3c49ca33626997d070e7371ec2bd1d371ed26fca8f2a479ba1ce594ee520', 3);

-- ----------------------------
-- Table structure for stage
-- ----------------------------
DROP TABLE IF EXISTS `stage`;
CREATE TABLE `stage`  (
  `stage_id` int NOT NULL AUTO_INCREMENT COMMENT '阶段id',
  `stage_name` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '阶段名称',
  `stage_startTime` date NULL DEFAULT NULL COMMENT '开始时间',
  `stage_endTime` date NULL DEFAULT NULL COMMENT '结束时间',
  `have_file` tinyint NULL DEFAULT NULL COMMENT '是否有文件进行AI评分，1：有，0：无',
  PRIMARY KEY (`stage_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of stage
-- ----------------------------
INSERT INTO `stage` VALUES (1, '启动阶段', '2025-12-01', '2025-12-31', 0);
INSERT INTO `stage` VALUES (2, '选题阶段', '2026-01-01', '2026-01-03', 0);
INSERT INTO `stage` VALUES (3, '任务书阶段', '2026-01-03', '2026-01-04', 1);
INSERT INTO `stage` VALUES (4, '文献综述阶段', '2026-01-13', '2026-01-15', 1);
INSERT INTO `stage` VALUES (5, '开题阶段', '2026-01-09', '2026-01-17', 1);
INSERT INTO `stage` VALUES (6, '论文撰写阶段\r', '2026-01-05', '2026-01-31', 1);
INSERT INTO `stage` VALUES (7, '结题验收阶段\r', '2026-01-05', '2026-01-31', 1);
INSERT INTO `stage` VALUES (8, '评阅阶段\r', '2026-01-05', '2026-01-31', 0);
INSERT INTO `stage` VALUES (9, '答辩阶段\r', '2026-01-05', '2026-01-31', 0);
INSERT INTO `stage` VALUES (10, '综合评分阶段\r', '2026-01-05', '2026-01-31', 0);
INSERT INTO `stage` VALUES (11, '材料归档阶段\r', '2026-01-05', '2026-01-31', 0);
INSERT INTO `stage` VALUES (12, '总结评优阶段\r', '2026-01-05', '2026-01-31', 0);

-- ----------------------------
-- Table structure for task
-- ----------------------------
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task`  (
  `task_id` int NOT NULL AUTO_INCREMENT COMMENT '任务id',
  `stage_id` int NULL DEFAULT NULL COMMENT '阶段id',
  `task_title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '任务标题',
  `task_desc` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '任务介绍',
  PRIMARY KEY (`task_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task
-- ----------------------------
INSERT INTO `task` VALUES (1, 1, '参加动员大会', '认真听取学院关于毕设的整体安排、要求、纪律何重要时间节点');
INSERT INTO `task` VALUES (2, 1, '了解《任务书》', '仔细阅读学院公布的《毕业设计（论文）工作指导书》');
INSERT INTO `task` VALUES (3, 1, '明确领导小组', '指导遇到问题可以向哪些管理人员（教学秘书、辅导员等）咨询');
INSERT INTO `task` VALUES (4, 2, '研读《选题指南》', 'XXXXXXXXXXXXXXXXXXXXXXXXX');
INSERT INTO `task` VALUES (5, 2, '主动联系指导老师', 'XXXXXXXXXXX');
INSERT INTO `task` VALUES (6, 2, '确定最终题目', 'XXXXXXXXXXX');
INSERT INTO `task` VALUES (7, 2, '系统确认选题', 'XXXXXXXXXXX');
INSERT INTO `task` VALUES (8, 3, '接受并理解任务书', '从指导老师或学院系统下载毕业设计任务书标准模板');
INSERT INTO `task` VALUES (9, 3, '填写任务书核心内容', '根据选定题目，填写研究内容、技术路线、进度安排等核心模块');
INSERT INTO `task` VALUES (10, 3, '提交任务书审核', '将填写完成的任务书提交给指导老师审核，根据修改意见完善后定稿');
INSERT INTO `task` VALUES (11, 4, '下载文献综述模板', 'xxxxxxxxxxx');
INSERT INTO `task` VALUES (12, 4, '广泛查阅文献', 'xxxxxxxxx');
INSERT INTO `task` VALUES (13, 4, '撰写、修改与提交', 'xxxxxxxxxxx');
INSERT INTO `task` VALUES (14, 5, '撰写开题报告', 'xxxx');
INSERT INTO `task` VALUES (15, 5, '拟定论文提纲', 'xxxx');
INSERT INTO `task` VALUES (16, 5, '准备开题答辩', 'xxxx');
INSERT INTO `task` VALUES (17, 5, '提交', 'xxxx');
INSERT INTO `task` VALUES (18, 6, '按照提纲开始写作', 'xxxxxxx');
INSERT INTO `task` VALUES (19, 6, '提交过程稿', 'xxxxxxxxxx');
INSERT INTO `task` VALUES (20, 6, '注意规范', 'xxxxxxxxxxx');
INSERT INTO `task` VALUES (21, 6, '完成初稿/修改稿', 'xxxxxxxxxxxx');
INSERT INTO `task` VALUES (22, 7, '提交“答辩稿”', 'xxxx');
INSERT INTO `task` VALUES (23, 7, '进行查重', 'xxxxxxxx');
INSERT INTO `task` VALUES (24, 7, '等待指导老师评分', 'xxxxxxxxxxx');
INSERT INTO `task` VALUES (25, 8, '耐心等待', 'xxxxx');
INSERT INTO `task` VALUES (26, 8, '准备可能的修改', 'xxxxxx');
INSERT INTO `task` VALUES (27, 9, '提交纸质稿', 'xxxx');
INSERT INTO `task` VALUES (28, 9, '准备答辩PPT', 'xxxxxx');
INSERT INTO `task` VALUES (29, 9, '准备问答', 'xxxxxxxxxxx');
INSERT INTO `task` VALUES (30, 9, '参加答辩', 'xxxxxxxxx');
INSERT INTO `task` VALUES (31, 9, '修改论文准备二辩', 'xxxxxxxxx');
INSERT INTO `task` VALUES (32, 10, '答辩成绩录入', 'xxxxxxxxxx');
INSERT INTO `task` VALUES (33, 10, '系统自动总评', 'xxxxxxxxxxx');
INSERT INTO `task` VALUES (34, 11, '根据答辩意见修改最终稿', 'xxxxxxxx');
INSERT INTO `task` VALUES (35, 11, '提交最终电子稿', 'xxxxxxxxxx');
INSERT INTO `task` VALUES (36, 11, '整理并提交纸质存档材料', 'xxxxxxxx');
INSERT INTO `task` VALUES (37, 12, '关注学院通知', 'xxxxxxx');
INSERT INTO `task` VALUES (38, 12, '毕设工作结束', 'xxxxxxxxx');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名称',
  `user_account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户账号',
  `user_password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户密码',
  `user_img` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户头像',
  `stage_id` int NULL DEFAULT NULL COMMENT '用户当前完成阶段',
  `openid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '微信小程序唯一标识',
  `age` int NULL DEFAULT NULL COMMENT '年龄',
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '性别',
  `specialties` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '特长',
  `hobbies` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '爱好',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_openid`(`openid` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'admin', 'admin123456', 'xxxxx.jpg', 1, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `user` VALUES (2, '微信用户_oYWZg7O1', NULL, NULL, 'http://localhost:9000/documentai/1775633055803_Kc5536RSbmMA8261dd834c5b7aaa9691b904d20cb5aa.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=minioadmin%2F20260408%2Fcn-beijing-1%2Fs3%2Faws4_request&X-Amz-Date=20260408T072415Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=f69c5a31b9889d807fc0bb3451e6766037f5c94e4daab2a80bdcd66bd5b37501', NULL, 'oYWZg7O1yvtguScCb0E9Jrmdmzzk', NULL, '男', 'qq', '11');

-- ----------------------------
-- Table structure for user_stage
-- ----------------------------
DROP TABLE IF EXISTS `user_stage`;
CREATE TABLE `user_stage`  (
  `user_id` int NOT NULL COMMENT '用户id',
  `stage_id` int NULL DEFAULT NULL COMMENT '阶段id',
  `score` int NULL DEFAULT NULL COMMENT '阶段成绩',
  `file_path` varchar(999) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '阶段文件路径',
  `arrange_message` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '阶段文件批改信息'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_stage
-- ----------------------------
INSERT INTO `user_stage` VALUES (1, 2, 100, '', NULL);
INSERT INTO `user_stage` VALUES (1, 1, 60, '', '无法评估文档：Error code: 400 - {\'error\': {\'message\': \'<400> InternalError.Algo.InvalidParameter: Range of max_tokens should be [10, 2048]\', \'type\': \'invalid_request_error\', \'param\': None, \'code\': \'invalid_parameter_error\'}, \'id\': \'chatcmpl-86073aad-6556-99c8-b684-8e61a5831db3\', \'request_id\': \'86073aad-6556-99c8-b684-8e61a5831db3\'}');
INSERT INTO `user_stage` VALUES (1, 4, 0, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 5, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 6, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 7, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 8, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 9, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 3, 90, '/file/智能科学与技术-任务书模板d85627e1-7ce7-46d4-90ba-b13ea08dc864.docx', '### 实验二毕设助手小程序页面开发\n\n#### 一、实验目的\n1. 掌握微信小程序 WXML 标签语言的使用规则，能运用view、text等基础组件搭建页面结构，理解其与 HTML 的核心差异。\n2. 熟练运用 WXSS 进行样式设计，掌握rpx自适应单位、Flex 弹性布局的核心属性及使用场景，理解全局样式与局部样式的作用域和优先级。\n3. 掌握微信小程序页面文件的协同工作方式，能通过 JSON 配置页面基础信息、JS 定义页面初始数据，实现数据与视图的基础绑定。\n4. 理解小程序页面布局的模块化设计思想，提升页面结构的可读性和可维护性，为后续交互逻辑开发奠定基础。\n\n#### 二、实验任务与要求\n1. 基于实验一搭建的微信小程序开发环境，完成毕设助手小程序首页的结构搭建，使用 WXML 实现顶部欢迎栏、总体进度区、阶段导航区、当前阶段详情区四大核心模块的布局。\n2. 运用 WXSS 完成页面样式设计，核心采用 Flex 弹性布局，统一使用rpx单位实现适配，完成卡片式设计、样式重置、模块间距等美化操作。\n3. 按要求记录实验过程，整理实验截图（含页面结构编写、样式设置、数据绑定、页面运行效果等关键步骤），分析实验中遇到的问题并给出解决方案，按时提交符合规范的实验报告。\n4. 严格按照实验步骤操作，保证 WXML/WXSS 语法规范、布局结构清晰、样式适配正常，小程序页面在开发者工具模拟器中运行无报错、展示效果符合要求。\n\n#### 三、实验原理\n1. 小程序页面开发核心原理：微信小程序采用WXML（结构）+WXSS（样式）+JS（逻辑）+JSON（配置） 的原生开发模式，WXML 负责搭建页面结构，WXSS 负责样式美化，JS 负责数据管理和逻辑处理，JSON 负责页面基础配置，四者协同工作实现页面的展示与交互。\n2. Flex 弹性布局原理：通过为容器设置display:flex开启弹性布局，通过flex-direction定义主轴方向，justify-content和align-items分别控制主轴和交叉轴的元素对齐方式，实现一维空间的灵活布局，适配小程序各类页面结构设计需求。\n3. 自适应布局原理：小程序提供rpx（响应式像素）单位，规定屏幕宽度为 750rpx，系统会根据不同设备的实际屏幕宽度自动换算像素值，无需手动计算，实现页面在不同尺寸手机上的一致展示效果。\n4. 数据绑定原理：小程序采用 “数据驱动视图” 的思想，将 JS 文件中Page对象的data属性作为数据容器，通过{{数据名}}的模板语法将数据绑定到 WXML 视图中，当data中的数据发生变化时，视图会自动更新，实现数据与视图的联动。\n\n#### 四、实验仪器设备\n1. 计算机（Windows/Mac/Linux 系统均可），需配备稳定网络连接（用于开发者工具调试、相关文档查阅）。\n2. 微信开发者工具最新版（实验一已安装），用于小程序页面的代码编写、样式调试、模拟运行。\n3. 实验一已搭建完成的微信小程序基础项目（含合法 AppID 或测试号，项目结构完整）。\n4. Chrome、Edge 等浏览器最新版，用于查阅小程序官方文档、Flex 布局及 WXSS 样式相关资料。\n\n#### 五、实验步骤\n略...\n\n---\n\n### 评估结果\n\n#### 一、实验目的\n**得分：10/10**\n**评语：** 实验目的明确，涵盖了掌握 WXML、WXSS 和 JSON 的基本知识，并强调了模块化设计的重要性。\n\n#### 二、实验任务与要求\n**得分：10/10**\n**评语：** 实验任务与要求详细，明确了各个阶段的任务和要求，有助于学生逐步理解和掌握小程序开发的基本流程。\n\n#### 三、实验原理\n**得分：10/10**\n**评语：** 实验原理部分详细介绍了小程序开发的关键概念和技术，包括 WXML、WXSS、JSON 和 Flex 布局等，帮助学生理解小程序开发的核心机制。\n\n#### 四、实验仪器设备\n**得分：10/10**\n**评语：** 列出了必要的实验设备和软件，确保学生能够顺利完成实验任务。\n\n#### 五、实验步骤\n**得分：10/10**\n**评语：** 实验步骤详尽，从项目准备到页面构建，再到样式设计和运行验证，提供了完整的指导，便于学生操作。\n\n---\n\n### 六、实验结论及报告要求\n**得分：10/10**\n**评语：** 实验结论和报告要求明确，提出了实验报告的具体格式和内容要求，有助于学生撰写高质量的实验报告。\n\n---\n\n### 总结\n该论文展示了良好的组织结构和清晰的内容阐述，实验步骤详尽，实验原理介绍到位，实验报告要求明确。整体来看，论文达到了较高的学术水平和实践意义，但在某些细节上可以进一步优化。\n\n---\n\n### 综合评分\n**总分：90/100**\n\n**评语：** 该论文展示了良好的组织结构和清晰的内容阐述，实验步骤详尽，实验原理介绍到位，实验报告要求明确。整体来看，论文达到了较高的学术水平和实践意义，但在某些细节上可以进一步优化。\n\n---\n\n### 改进建议\n1. **实验步骤部分：** 可以考虑加入更多具体的示例代码片段，以便学生更好地理解和模仿。\n2. **实验报告要求：** 在实验报告中可以增加一些关于如何有效利用 WXML 和 WXSS 的技巧，以及如何优化 Flex 布局的建议。\n3. **实验结论部分：** 可以增加一些关于如何在实际项目中应用这些技能的经验分享，使读者更有收获。\n\n希望以上建议对你有所帮助，祝你未来的研究之路越走越宽广！');
INSERT INTO `user_stage` VALUES (1, 10, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 11, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (1, 12, NULL, NULL, NULL);
INSERT INTO `user_stage` VALUES (2, 3, 65, NULL, '### 文件拆解结果\n1. **课题基本信息**\n   - 学科方向：数据科学与大数据技术专业\n   - 课题类型：验证性实验\n   - 实验课程名称：企业级全栈开发原理与技术\n   - 实验项目名称：微信小程序 + Spring Boot 开发环境搭建\n   - 实验室：融云楼402/（××教学实验室）\n   - 年级：2023级\n   - 专业：数据科学与大数据技术专业\n   - 班级：2班\n   - 学生姓名：蔡胜沛\n   - 学号：2022900116\n   - 指导教师：冷亚洪\n\n2. **研究背景与意义**\n   - 无详细阐述研究现状痛点、理论价值或实践应用价值。\n\n3. **核心研究内容**\n   - 技术方案选择：微信开发者工具、SpringBoot、MySQL、Navicat、DBeaver、Chrome、Edge等。\n   - 关键难点解决：无具体描述。\n\n4. **研究方法与技术路线**\n   - 方法与内容适配：是。\n   - 技术路线清晰：是。\n\n5. **任务具体要求**\n   - 性能指标：无明确量化指标。\n   - 成果标准：无明确量化指标。\n   - 质量要求：无明确量化指标。\n\n6. **进度安排**\n   - 分阶段设定时间节点：无明确时间节点。\n   - 时间分配合理：无明确时间节点。\n\n7. **预期成果/交付物**\n   - 成果类型：实验报告。\n   - 数量：无明确数量。\n   - 成果呈现形式：无明确形式。\n\n---\n\n### 逐项批阅结果\n\n#### 课题基本信息明确性（10分）\n**得分：8分**\n**评语：** 题目明确，专业方向与课题类型清晰。但缺少具体的实验项目名称和实验仪器设备清单。\n\n#### 研究背景与意义（15分）\n**得分：5分**\n**评语：** 缺乏对研究现状痛点、理论价值或实践应用价值的具体阐述。\n\n#### 核心研究内容（25分）\n**得分：18分**\n**评语：** 明确了微信开发者工具、SpringBoot、MySQL、Navicat、DBeaver、Chrome、Edge等技术方案的选择，但关键难点解决部分为空。\n\n#### 研究方法与技术路线（15分）\n**得分：12分**\n**评语：** 方法与内容适配，技术路线清晰，但缺少具体的时间节点安排。\n\n#### 任务具体要求（15分）\n**得分：5分**\n**评语：** 无明确的量化指标和质量要求。\n\n#### 进度安排（10分）\n**得分：5分**\n**评语：** 无明确的时间节点安排。\n\n#### 预期成果/交付物（10分）\n**得分：5分**\n**评语：** 无明确的成果类型、数量和呈现形式。\n\n---\n\n### 综合评分\n**总分：65分**\n\n**评语：** 该任务书明确了课题的基本信息和技术方案，但在研究背景与意义、任务具体要求、进度安排和预期成果等方面存在不足。建议补充研究现状痛点、理论价值或实践应用价值的具体阐述，并明确量化指标和时间节点安排，以便更好地指导实验过程和最终成果的产出。\n\n---\n\n### 批阅总结\n**评语：** 该任务书在技术方案选择上较为明确，但在整体规划和具体要求方面有待完善。希望学生能在今后的学习中注重这些方面的改进，以提高实验质量和研究成果的质量。当前任务书已达到合格标准，但仍需进一步优化和完善。');

-- ----------------------------
-- Table structure for user_task
-- ----------------------------
DROP TABLE IF EXISTS `user_task`;
CREATE TABLE `user_task`  (
  `task_id` int NULL DEFAULT NULL COMMENT '任务id',
  `user_id` int NULL DEFAULT NULL COMMENT '用户id',
  `completed` tinyint NULL DEFAULT NULL COMMENT '是否完成（1：完成，0：未完成）'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_task
-- ----------------------------
INSERT INTO `user_task` VALUES (2, 1, 1);
INSERT INTO `user_task` VALUES (3, 1, 1);
INSERT INTO `user_task` VALUES (4, 1, 1);
INSERT INTO `user_task` VALUES (5, 1, 1);
INSERT INTO `user_task` VALUES (6, 1, 1);
INSERT INTO `user_task` VALUES (7, 1, 1);
INSERT INTO `user_task` VALUES (8, 1, 1);
INSERT INTO `user_task` VALUES (9, 1, 1);
INSERT INTO `user_task` VALUES (1, 1, 1);
INSERT INTO `user_task` VALUES (10, 1, 1);
INSERT INTO `user_task` VALUES (11, 1, 1);
INSERT INTO `user_task` VALUES (12, 1, 1);
INSERT INTO `user_task` VALUES (13, 1, 1);
INSERT INTO `user_task` VALUES (14, 1, 0);
INSERT INTO `user_task` VALUES (15, 1, 0);
INSERT INTO `user_task` VALUES (16, 1, 0);
INSERT INTO `user_task` VALUES (17, 1, 0);
INSERT INTO `user_task` VALUES (18, 1, 0);
INSERT INTO `user_task` VALUES (19, 1, 0);
INSERT INTO `user_task` VALUES (20, 1, 0);
INSERT INTO `user_task` VALUES (21, 1, 0);
INSERT INTO `user_task` VALUES (22, 1, 0);
INSERT INTO `user_task` VALUES (23, 1, 0);
INSERT INTO `user_task` VALUES (24, 1, 0);
INSERT INTO `user_task` VALUES (25, 1, 0);
INSERT INTO `user_task` VALUES (26, 1, 0);
INSERT INTO `user_task` VALUES (27, 1, 0);
INSERT INTO `user_task` VALUES (28, 1, 0);
INSERT INTO `user_task` VALUES (29, 1, 0);
INSERT INTO `user_task` VALUES (30, 1, 0);
INSERT INTO `user_task` VALUES (31, 1, 0);
INSERT INTO `user_task` VALUES (32, 1, 0);
INSERT INTO `user_task` VALUES (33, 1, 0);
INSERT INTO `user_task` VALUES (34, 1, 0);
INSERT INTO `user_task` VALUES (35, 1, 0);
INSERT INTO `user_task` VALUES (36, 1, 0);
INSERT INTO `user_task` VALUES (37, 1, 0);
INSERT INTO `user_task` VALUES (38, 1, 0);
INSERT INTO `user_task` VALUES (8, 2, 1);
INSERT INTO `user_task` VALUES (9, 2, 1);
INSERT INTO `user_task` VALUES (1, 2, 1);
INSERT INTO `user_task` VALUES (2, 2, 1);
INSERT INTO `user_task` VALUES (3, 2, 1);
INSERT INTO `user_task` VALUES (4, 2, 1);
INSERT INTO `user_task` VALUES (5, 2, 1);
INSERT INTO `user_task` VALUES (6, 2, 1);
INSERT INTO `user_task` VALUES (7, 2, 1);
INSERT INTO `user_task` VALUES (10, 2, 1);
INSERT INTO `user_task` VALUES (11, 2, 1);
INSERT INTO `user_task` VALUES (12, 2, 1);
INSERT INTO `user_task` VALUES (13, 2, 1);
INSERT INTO `user_task` VALUES (14, 2, 1);
INSERT INTO `user_task` VALUES (15, 2, 1);
INSERT INTO `user_task` VALUES (16, 2, 1);
INSERT INTO `user_task` VALUES (17, 2, 1);
INSERT INTO `user_task` VALUES (18, 2, 1);
INSERT INTO `user_task` VALUES (19, 2, 1);
INSERT INTO `user_task` VALUES (20, 2, 1);
INSERT INTO `user_task` VALUES (21, 2, 1);

-- ----------------------------
-- Teacher web migration
-- ----------------------------
ALTER TABLE `attachment`
  ADD COLUMN `user_id` int NULL DEFAULT NULL COMMENT '学生ID，模板文件为空' AFTER `stage_id`,
  ADD COLUMN `attachment_category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'TEMPLATE' COMMENT '附件分类：TEMPLATE模板/SUBMISSION学生提交' AFTER `user_id`,
  ADD COLUMN `review_score` int NULL DEFAULT NULL COMMENT '教师评分' AFTER `attachment_category`,
  ADD COLUMN `review_comment` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '教师评语' AFTER `review_score`,
  ADD COLUMN `review_time` datetime NULL DEFAULT NULL COMMENT '教师评阅时间' AFTER `review_comment`;

UPDATE `attachment`
SET `attachment_category` = 'TEMPLATE'
WHERE `attachment_category` IS NULL OR `attachment_category` = '';

UPDATE `attachment`
SET `user_id` = 2,
    `attachment_category` = 'SUBMISSION',
    `review_score` = 65,
    `review_comment` = '教师已完成初次评阅，请根据评语继续完善过程性文档。',
    `review_time` = '2026-04-13 10:10:32'
WHERE `attachment_id` = 17;

DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`  (
  `teacher_id` int NOT NULL AUTO_INCREMENT COMMENT '教师ID',
  `teacher_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '教师姓名',
  `teacher_account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号',
  `teacher_password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录密码',
  `teacher_title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '教师职称',
  `teacher_college` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属学院',
  `teacher_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'TEACHER' COMMENT '角色：ADMIN/TEACHER',
  PRIMARY KEY (`teacher_id`) USING BTREE,
  UNIQUE INDEX `uk_teacher_account`(`teacher_account` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

INSERT INTO `teacher` VALUES (1, '管理员', 'admin', 'admin123456', '系统管理员', '毕业设计管理中心', '13800000000', 'ADMIN');
INSERT INTO `teacher` VALUES (2, '冷亚洪', 'teacher01', '123456', '指导教师', '信息工程学院', '13900000001', 'TEACHER');

INSERT INTO `teacher` VALUES (3, '测试教师', 'teacher02', '123456', '副教授', '信息工程学院', '13900000002', 'TEACHER');

DROP TABLE IF EXISTS `teacher_student`;
CREATE TABLE `teacher_student`  (
  `teacher_id` int NOT NULL COMMENT '教师ID',
  `user_id` int NOT NULL COMMENT '学生ID'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

INSERT INTO `teacher_student` VALUES (2, 1);
INSERT INTO `teacher_student` VALUES (2, 2);

INSERT INTO `teacher_student` VALUES (3, 1);

SET FOREIGN_KEY_CHECKS = 1;
