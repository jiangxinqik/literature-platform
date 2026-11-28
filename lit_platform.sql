/*
 Navicat Premium Dump SQL

 Source Server         : lit_platform
 Source Server Type    : MySQL
 Source Server Version : 80410 (8.4.10)
 Source Host           : localhost:3306
 Source Schema         : lit_platform

 Target Server Type    : MySQL
 Target Server Version : 80410 (8.4.10)
 File Encoding         : 65001

 Date: 12/09/2026 20:26:26
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_article
-- ----------------------------
DROP TABLE IF EXISTS `sys_article`;
CREATE TABLE `sys_article`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '作品ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '作品标题',
  `subtitle` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '副标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '作品正文（单篇作品使用）',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '作品摘要',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片URL',
  `author_id` bigint NOT NULL COMMENT '作者ID',
  `author_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '作者昵称',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0-草稿 1-已发布 2-已撤回 3-审核中 4-已拒绝',
  `visibility` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PUBLIC' COMMENT 'PUBLIC/PRIVATE/PAID',
  `price` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '付费价格',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览量',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `collect_count` int NULL DEFAULT 0 COMMENT '收藏数',
  `comment_count` int NULL DEFAULT 0 COMMENT '评论数',
  `word_count` int NULL DEFAULT 0 COMMENT '字数',
  `is_original` tinyint(1) NULL DEFAULT 1 COMMENT '1-原创 0-转载',
  `source_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '转载来源',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '0-未删除 1-已删除',
  `is_serial` tinyint(1) NULL DEFAULT 0 COMMENT '是否连载：0-单篇，1-连载',
  `serial_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '连载状态：ONGOING-连载中，FINISHED-已完结',
  `novel_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '小说类型：玄幻/都市/言情等',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_author_id`(`author_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_publish_time`(`publish_time` DESC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_article
-- ----------------------------
INSERT INTO `sys_article` VALUES (1, '修改后的标题', '副标题', '修改后的内容', '摘要', NULL, 6, '作者6', '小说', '玄幻,修仙', 1, 'PRIVATE', NULL, 1, 0, 0, 0, 0, 1, NULL, '2026-06-30 11:22:21', '2026-06-30 11:34:17', '2026-06-30 11:22:20', 1, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (2, '我的草稿', NULL, '草稿内容', NULL, NULL, 6, '作者6', NULL, NULL, 0, 'PUBLIC', NULL, 0, 0, 0, 0, 0, NULL, NULL, NULL, NULL, '2026-06-30 11:33:41', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (3, '读者尝试发布', NULL, '应该返回403', NULL, NULL, 6, '作者6', NULL, NULL, 1, 'PUBLIC', NULL, 38, 1, 2, 0, 0, NULL, NULL, '2026-06-30 11:35:02', NULL, '2026-06-30 11:35:01', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (4, '测试发布', NULL, '这是一篇测试文章的内容', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 32, 2, 2, 0, 0, 1, NULL, '2026-07-01 10:45:59', NULL, '2026-07-01 10:45:59', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (5, '这是一篇测试文章', NULL, '这是一篇测试文章的内容', NULL, NULL, 12, '作者12', NULL, NULL, 0, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, NULL, '2026-07-01 11:00:43', '2026-07-01 10:46:17', 1, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (6, 'a', NULL, 'a', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-01 11:00:49', '2026-07-01 11:01:06', '2026-07-01 11:00:48', 1, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (7, 'hi', NULL, 'hi', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-02 10:49:03', NULL, '2026-07-02 10:49:03', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (8, 'hi2', NULL, 'hi2', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-02 10:51:57', NULL, '2026-07-02 10:51:57', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (9, 'hi3', NULL, 'hi3', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-02 10:54:12', NULL, '2026-07-02 10:54:12', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (10, 'hi4', NULL, 'hi', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-02 11:10:45', NULL, '2026-07-02 11:10:45', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (11, 'hi5', NULL, 'hi5', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-02 11:12:10', NULL, '2026-07-02 11:12:10', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (12, 'tuo', NULL, '1', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 2, 0, 0, 0, 0, 1, NULL, '2026-07-02 11:31:49', NULL, '2026-07-02 11:31:49', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (13, 'a', NULL, 'a', NULL, NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 1, 0, 0, 0, 0, 1, NULL, '2026-07-02 11:38:01', NULL, '2026-07-02 11:38:01', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (14, 'a', NULL, 'a', NULL, '/uploads/31706b27-0338-4705-ab8d-0d86e2f2e8d7.jpg', 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 5, 1, 1, 0, 0, 1, NULL, '2026-07-02 14:28:55', NULL, '2026-07-02 14:28:54', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (15, 'hhjghjk', 'ujkhk', 'jhljl;', NULL, NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-20 17:40:44', NULL, '2026-07-20 17:40:43', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (16, 'gjkhkjl', NULL, 'dgfjkl;k', NULL, NULL, 11, '作者11', NULL, NULL, 0, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, NULL, NULL, '2026-07-20 17:42:34', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (17, 'jhnekl.jbhlek', NULL, 'jfwhkgnk.w', NULL, NULL, 11, '作者11', '散文', NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-20 17:43:11', NULL, '2026-07-20 17:43:10', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (18, 'bhgj,emwngh.,wgh', NULL, 'gygtilkwjgl;ewrgh', NULL, NULL, 11, '作者11', '小说', NULL, 1, 'PUBLIC', NULL, 2, 0, 0, 0, 0, 1, NULL, '2026-07-20 17:43:26', NULL, '2026-07-20 17:43:25', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (19, 'hi测试日志', NULL, 'woowoooo', NULL, NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 2, 1, 1, 0, 0, 1, NULL, '2026-07-29 15:18:32', NULL, '2026-07-29 15:18:31', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (20, 'a', NULL, 'a', NULL, NULL, 15, '作者15', NULL, NULL, 1, 'PUBLIC', NULL, 1, 0, 0, 0, 0, 1, NULL, '2026-07-30 10:47:14', NULL, '2026-07-30 10:47:14', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (21, '回国', NULL, NULL, NULL, NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:14:42', NULL, '2026-07-30 14:14:42', 0, 1, 'ONGOING', '玄幻');
INSERT INTO `sys_article` VALUES (22, '测试', NULL, NULL, NULL, NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:22:32', NULL, '2026-07-30 14:22:32', 0, 1, 'ONGOING', '都市');
INSERT INTO `sys_article` VALUES (23, '一', NULL, NULL, NULL, NULL, 11, '作者11', '散文', NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:32:49', NULL, '2026-07-30 14:32:48', 0, 1, 'FINISHED', '玄幻');
INSERT INTO `sys_article` VALUES (24, '测试小说1', NULL, '刚到家啊回复哈卡经发局补给卡', '我就不信了', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:43:22', '2026-07-30 14:43:34', '2026-07-30 14:43:22', 0, 1, 'ONGOING', '玄幻');
INSERT INTO `sys_article` VALUES (25, '测试咯', NULL, NULL, '一定可以啊', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:44:20', NULL, '2026-07-30 14:44:20', 0, 1, 'ONGOING', '玄幻');
INSERT INTO `sys_article` VALUES (26, '正文', NULL, '很好喝河南健康就开了', '测试啊', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:45:27', '2026-07-30 14:45:34', '2026-07-30 14:45:27', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (27, '测试章节', NULL, '其他约定负压管KUFHAIKLDESHN', '黑胡椒噶金科股份激发好啦', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:48:05', '2026-07-30 14:48:12', '2026-07-30 14:48:04', 0, 1, 'ONGOING', '玄幻');
INSERT INTO `sys_article` VALUES (28, '单片', NULL, '法国哈福晶科技材料科技啊u防护合法干嘛吃麻辣昆明理工买了似乎v健康那开吗看就看拉法基上课啦记录卡', '嘿嘿嘿嘿嘿', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:53:37', '2026-07-30 14:53:49', '2026-07-30 14:53:37', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (29, '小说', NULL, '刚回到家阿萨德很尬考虑进啦规划局啊见客户看看', '给发个健康卡九阿哥AKLDFJHJY', NULL, 11, '作者11', '小说', NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:54:19', '2026-07-30 14:58:26', '2026-07-30 14:54:19', 0, 1, 'ONGOING', '都市');
INSERT INTO `sys_article` VALUES (30, '小说测试哦', NULL, NULL, '同一个档卡户看就看索拉卡', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 3, 0, 0, 0, 0, 1, NULL, '2026-07-30 14:58:53', NULL, '2026-07-30 14:58:52', 0, 1, 'ONGOING', '都市');
INSERT INTO `sys_article` VALUES (31, 'i我姑父我来', NULL, NULL, '干豆腐啊考虑好v啊可能才买，久啊笔记本开不开发北京国际科技发吧v就不卡年卡', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 7, 0, 0, 0, 0, 1, NULL, '2026-07-30 15:07:37', NULL, '2026-07-30 15:07:37', 0, 1, 'ONGOING', '玄幻');
INSERT INTO `sys_article` VALUES (32, '发发啊', NULL, 'klsvjlask1', '阿发噶', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 13, 0, 0, 0, 0, 1, NULL, '2026-07-30 15:16:36', '2026-07-30 15:18:35', '2026-07-30 15:16:35', 0, 1, 'ONGOING', '玄幻');
INSERT INTO `sys_article` VALUES (33, '测试单82', NULL, '放高压锅房间卡不计成本久啊哈迪乌鸦报价部分v金卡更好覅卡拉季加不加班v界面比较明白飞机看哈就能加快VB考虑能否，那，卡好可怜看看女卡回风口累进税率', '复活甲卡首付款啦发件方换卡率', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 1, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:30:51', '2026-08-02 22:31:03', '2026-08-02 22:30:51', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (34, '测试', NULL, NULL, '擦可靠放假了去看看', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:31:29', NULL, '2026-08-02 22:31:28', 0, 1, 'ONGOING', '言情');
INSERT INTO `sys_article` VALUES (35, '有力测试', NULL, '规范化就感觉不行吗那就开具i', '附件啊哈付了款', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 1, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:37:27', '2026-08-02 22:37:30', '2026-08-02 22:37:27', 0, 0, NULL, NULL);
INSERT INTO `sys_article` VALUES (36, '测试环境搭建可', NULL, NULL, '复活甲啊赶紧看看从哪买克拉拉', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 2, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:37:51', NULL, '2026-08-02 22:37:50', 0, 1, 'ONGOING', '悬疑');
INSERT INTO `sys_article` VALUES (37, 'youlailjgjdfgagjkhk', NULL, NULL, '东莞哈哥房间卡好可怜发哈捡垃圾了', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:50:46', NULL, '2026-08-02 22:50:46', 0, 1, 'ONGOING', '言情');
INSERT INTO `sys_article` VALUES (38, '有客户房间卡很好看', NULL, NULL, '发过火噶几快快乐乐', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 0, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:53:32', NULL, '2026-08-02 22:53:32', 0, 1, 'ONGOING', '历史');
INSERT INTO `sys_article` VALUES (39, '房管局卡好可怜记录卡', NULL, NULL, '方塔园覅哦啊u哦IP', NULL, 11, '作者11', NULL, NULL, 1, 'PUBLIC', NULL, 13, 0, 0, 0, 0, 1, NULL, '2026-08-02 22:55:21', NULL, '2026-08-02 22:55:20', 0, 1, 'ONGOING', '言情');
INSERT INTO `sys_article` VALUES (40, 'vhfjsbj', NULL, NULL, 'gfsjkgfis', NULL, 12, '作者12', NULL, NULL, 1, 'PUBLIC', NULL, 7, 0, 0, 0, 0, 1, NULL, '2026-09-08 18:03:14', '2026-09-12 15:16:15', '2026-09-08 18:03:13', 0, 1, 'ONGOING', '悬疑');

-- ----------------------------
-- Table structure for sys_banner
-- ----------------------------
DROP TABLE IF EXISTS `sys_banner`;
CREATE TABLE `sys_banner`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标题',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '图片URL',
  `link_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '跳转链接',
  `link_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ARTICLE' COMMENT '链接类型：ARTICLE-作品，URL-外部链接',
  `link_id` bigint NULL DEFAULT NULL COMMENT '关联ID（作品ID等）',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序号（数字越小越靠前）',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '轮播图表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_banner
-- ----------------------------
INSERT INTO `sys_banner` VALUES (1, '测试轮播', '/uploads/659cbe5e-8b5d-475f-83f0-24933bf033e8.png', '/article/4', 'ARTICLE', NULL, 1, 1, '2026-07-26 11:16:00', '2026-07-26 11:48:13');
INSERT INTO `sys_banner` VALUES (2, '测试轮播', '/uploads/b058c2ef-966a-4050-b82b-90820949e874.png', '/article/4', 'ARTICLE', NULL, 1, 1, '2026-07-26 11:16:01', '2026-07-26 11:48:04');
INSERT INTO `sys_banner` VALUES (3, '测试轮播', '/uploads/122e3591-8115-49fd-82a8-395d5d2cebaf.png', '/article/4', 'ARTICLE', NULL, 1, 1, '2026-07-26 11:16:04', '2026-07-26 11:48:36');
INSERT INTO `sys_banner` VALUES (4, '测试轮播', '/uploads/2681f59b-cd8d-49cf-8457-9ef9b2299c3e.png', '/article/4', 'ARTICLE', NULL, 1, 1, '2026-07-26 11:16:06', '2026-07-26 11:47:43');
INSERT INTO `sys_banner` VALUES (6, '添加lunbo2', '/uploads/a6e6be4a-7ae6-4584-8df6-cabcced4abb8.png', '/article/4', 'ARTICLE', NULL, 1, 1, '2026-07-26 11:21:23', '2026-07-26 11:47:30');

-- ----------------------------
-- Table structure for sys_category
-- ----------------------------
DROP TABLE IF EXISTS `sys_category`;
CREATE TABLE `sys_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类描述',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_category
-- ----------------------------
INSERT INTO `sys_category` VALUES (1, '小说', '小说类作品', 1, 1, '2026-07-18 15:51:20', NULL);
INSERT INTO `sys_category` VALUES (2, '散文', '散文类作品', 2, 1, '2026-07-18 15:51:20', NULL);
INSERT INTO `sys_category` VALUES (3, '诗歌', '诗歌类作品', 3, 1, '2026-07-18 15:51:20', NULL);
INSERT INTO `sys_category` VALUES (4, '随笔', '随笔类作品', 4, 1, '2026-07-18 15:51:20', NULL);
INSERT INTO `sys_category` VALUES (5, '其他', '其他类型作品', 5, 1, '2026-07-18 15:51:20', NULL);

-- ----------------------------
-- Table structure for sys_chapter
-- ----------------------------
DROP TABLE IF EXISTS `sys_chapter`;
CREATE TABLE `sys_chapter`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '章节ID',
  `article_id` bigint NOT NULL COMMENT '所属作品ID',
  `chapter_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '章节号（作者自定义，如\"序章\"、\"第3章\"、\"番外篇\"）',
  `chapter_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '章节名（选填）',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '章节正文',
  `word_count` int NULL DEFAULT 0 COMMENT '字数',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览量',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序序号（用于章节列表排序）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_article_id`(`article_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '章节表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_chapter
-- ----------------------------
INSERT INTO `sys_chapter` VALUES (1, 21, '第1章', NULL, 'hi', 2, 0, 0, '2026-07-30 14:14:42', NULL);
INSERT INTO `sys_chapter` VALUES (2, 22, '第1章', NULL, 'hi', 2, 0, 0, '2026-07-30 14:22:32', NULL);
INSERT INTO `sys_chapter` VALUES (3, 23, '第1章', NULL, '一', 1, 0, 0, '2026-07-30 14:32:49', NULL);
INSERT INTO `sys_chapter` VALUES (4, 29, '第1章', 'GAFAFGJKHKAJK', 'FYGAUKAGHFILHNLV.NA AJHGSDIOUOAL;KBB', 36, 0, 1, '2026-07-30 14:54:27', NULL);
INSERT INTO `sys_chapter` VALUES (5, 30, '第1章', '又来了', '发嘎哈公交卡不哭不闹看啥饭卡', 14, 0, 1, '2026-07-30 14:59:01', NULL);
INSERT INTO `sys_chapter` VALUES (6, 31, '第1章', '好久好久回家看看', '都是一个ivu啊还上班v吗，啊金蘑菇几个局VB啊采集卡把卡，1', 31, 0, 1, '2026-07-30 15:07:48', NULL);
INSERT INTO `sys_chapter` VALUES (7, 32, '第1章', '哈哈哈哈哈哈哈哈哈', 'i啊掉头发u一覅', 8, 0, 1, '2026-07-30 15:16:42', NULL);
INSERT INTO `sys_chapter` VALUES (8, 34, '第1章', '111111', '发鼓风机可好看了就像你好卡hi', 15, 0, 1, '2026-08-02 22:31:37', NULL);
INSERT INTO `sys_chapter` VALUES (9, 36, '第1章', 'yyyyyy', '发噶发哈精喹禾灵吃噶基本你看，你，明年不采纳搏击长空能力强阿妈明白吗，插板，吗，你，1没出门，俺们，难看买不买吧不付款，阿吧美女吗，办法吗帮忙明白吗，部分，阿贝多，苦闷忙吧阿女擦吗，你的吗，1买吧没办法嘛不对吗，1不出门，安保费，没吧，吗吗办法吗不得分麻痹几把烦麻痹多方面，吧吗，不能发帮忙，德国版，1没办，白富美，啊不对吗，吧忙吗，阿吧，吗', 171, 0, 1, '2026-08-02 22:38:16', NULL);
INSERT INTO `sys_chapter` VALUES (10, 37, '第1章', '一直好贱啊房间卡还款', '阿法狗很尬见客户到啦合法卡拉季不拿行吧没拿，。1', 24, 0, 1, '2026-08-02 22:50:55', NULL);
INSERT INTO `sys_chapter` VALUES (11, 38, '第1章', 'vbcvnmzb,,.1111', 'agfjahklhkjlk', 13, 0, 1, '2026-08-02 22:53:46', NULL);
INSERT INTO `sys_chapter` VALUES (12, 39, '第1章', '计划v开始的话概括哈喽', '噶四合扣拉回家鬼哭狼嚎扩大会工卡花洒补给卡不拿卡捡垃圾', 27, 0, 1, '2026-08-02 22:55:31', NULL);
INSERT INTO `sys_chapter` VALUES (13, 39, '第2章', '费尽口舌饭卡阿基拉', 'v阿好几个几哈拉开距离', 11, 0, 2, '2026-08-02 23:07:53', NULL);
INSERT INTO `sys_chapter` VALUES (14, 39, '第3章', '见客户噶看看六角恐龙', 'fuygIFIjlo', 10, 0, 3, '2026-08-02 23:10:59', NULL);
INSERT INTO `sys_chapter` VALUES (15, 40, '第1章', '护具板块', '噶胡发觉', 4, 0, 1, '2026-09-08 18:03:21', NULL);
INSERT INTO `sys_chapter` VALUES (16, 40, '第2章', NULL, 'ghshjl', 6, 0, 2, '2026-09-08 18:03:30', NULL);
INSERT INTO `sys_chapter` VALUES (17, 40, '第3章', NULL, '发吧没办法感觉啊好可怜', 11, 0, 3, '2026-09-12 14:48:55', NULL);

-- ----------------------------
-- Table structure for sys_collect
-- ----------------------------
DROP TABLE IF EXISTS `sys_collect`;
CREATE TABLE `sys_collect`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `article_id` bigint NOT NULL COMMENT '作品ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_article`(`user_id` ASC, `article_id` ASC) USING BTREE COMMENT '同一用户对同一作品只能收藏一次'
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_collect
-- ----------------------------
INSERT INTO `sys_collect` VALUES (2, 12, 4, '2026-07-01 11:16:57');
INSERT INTO `sys_collect` VALUES (3, 12, 3, '2026-07-01 11:29:29');
INSERT INTO `sys_collect` VALUES (4, 11, 14, '2026-07-20 17:40:04');
INSERT INTO `sys_collect` VALUES (5, 11, 3, '2026-07-26 10:45:25');
INSERT INTO `sys_collect` VALUES (6, 11, 4, '2026-07-26 10:45:35');
INSERT INTO `sys_collect` VALUES (7, 11, 19, '2026-07-29 15:18:46');

-- ----------------------------
-- Table structure for sys_comment
-- ----------------------------
DROP TABLE IF EXISTS `sys_comment`;
CREATE TABLE `sys_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `article_id` bigint NOT NULL COMMENT '作品ID',
  `user_id` bigint NOT NULL COMMENT '评论人ID',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父评论ID（0表示顶级评论）',
  `reply_to_user_id` bigint NULL DEFAULT NULL COMMENT '回复目标用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '评论内容',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `status` tinyint NULL DEFAULT 1 COMMENT '0-已删除，1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_article_id`(`article_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_comment
-- ----------------------------
INSERT INTO `sys_comment` VALUES (1, 4, 12, 0, NULL, '123456', 0, 1, '2026-07-02 08:54:33', NULL, 0);
INSERT INTO `sys_comment` VALUES (2, 4, 12, 0, NULL, '123456', 0, 1, '2026-07-02 08:54:36', NULL, 0);
INSERT INTO `sys_comment` VALUES (3, 4, 12, 0, NULL, '123456', 0, 0, '2026-07-02 08:55:35', '2026-07-02 09:23:40', 0);
INSERT INTO `sys_comment` VALUES (4, 4, 12, 0, NULL, '1', 0, 0, '2026-07-02 08:55:42', '2026-07-02 09:23:03', 0);
INSERT INTO `sys_comment` VALUES (5, 4, 11, 0, NULL, '危', 0, 0, '2026-07-02 08:56:17', '2026-07-02 09:23:42', 0);
INSERT INTO `sys_comment` VALUES (6, 4, 11, 0, NULL, 'a', 0, 1, '2026-07-02 09:01:52', NULL, 0);
INSERT INTO `sys_comment` VALUES (7, 4, 11, 0, NULL, 'wo', 0, 0, '2026-07-02 09:17:09', '2026-07-02 09:22:58', 0);
INSERT INTO `sys_comment` VALUES (8, 4, 11, 7, NULL, 'hao', 0, 0, '2026-07-02 09:17:39', '2026-07-02 09:22:55', 0);
INSERT INTO `sys_comment` VALUES (9, 4, 12, 0, NULL, '1', 0, 0, '2026-07-02 09:28:16', '2026-07-02 09:28:32', 0);
INSERT INTO `sys_comment` VALUES (10, 4, 12, 0, NULL, '2', 0, 0, '2026-07-02 09:28:19', '2026-07-02 09:39:46', 0);
INSERT INTO `sys_comment` VALUES (11, 4, 12, 10, NULL, '1', 0, 0, '2026-07-02 09:28:23', '2026-07-02 09:39:44', 0);
INSERT INTO `sys_comment` VALUES (12, 4, 12, 9, NULL, '1', 0, 0, '2026-07-02 09:28:26', '2026-07-02 09:28:30', 0);
INSERT INTO `sys_comment` VALUES (13, 4, 12, 0, NULL, '3', 0, 1, '2026-07-02 09:28:35', NULL, 0);
INSERT INTO `sys_comment` VALUES (14, 4, 12, 13, NULL, '3', 0, 1, '2026-07-02 09:28:39', NULL, 0);
INSERT INTO `sys_comment` VALUES (15, 4, 7, 0, NULL, '1', 0, 0, '2026-07-02 09:30:19', '2026-07-02 09:38:45', 0);
INSERT INTO `sys_comment` VALUES (16, 4, 7, 0, NULL, '2', 0, 0, '2026-07-02 09:30:21', '2026-07-02 09:39:37', 0);
INSERT INTO `sys_comment` VALUES (17, 4, 7, 0, NULL, '3', 0, 1, '2026-07-02 09:30:22', NULL, 0);
INSERT INTO `sys_comment` VALUES (18, 4, 7, 15, NULL, '1', 0, 0, '2026-07-02 09:30:28', '2026-07-02 09:38:43', 0);
INSERT INTO `sys_comment` VALUES (19, 4, 7, 16, NULL, '2', 0, 0, '2026-07-02 09:30:31', '2026-07-02 09:39:35', 0);
INSERT INTO `sys_comment` VALUES (20, 4, 7, 17, NULL, '3', 0, 1, '2026-07-02 09:30:34', NULL, 0);
INSERT INTO `sys_comment` VALUES (21, 4, 7, 0, NULL, 'a', 0, 0, '2026-07-02 09:34:22', '2026-07-02 09:40:20', 0);
INSERT INTO `sys_comment` VALUES (22, 4, 11, 0, NULL, 'a', 0, 0, '2026-07-02 09:39:52', '2026-07-02 09:39:54', 0);
INSERT INTO `sys_comment` VALUES (23, 15, 11, 0, NULL, 'hi', 0, 1, '2026-07-20 17:41:03', NULL, 0);
INSERT INTO `sys_comment` VALUES (24, 3, 11, 0, NULL, 'hi', 0, 1, '2026-07-26 10:45:30', NULL, 0);
INSERT INTO `sys_comment` VALUES (25, 4, 11, 0, NULL, 'hihihi', 0, 1, '2026-07-26 10:45:41', NULL, 0);
INSERT INTO `sys_comment` VALUES (26, 12, 11, 0, NULL, 'hihihihihihi', 0, 1, '2026-07-26 10:45:50', NULL, 0);
INSERT INTO `sys_comment` VALUES (27, 3, 11, 0, NULL, 'hjiiiiii1', 0, 1, '2026-07-26 10:50:57', NULL, 0);
INSERT INTO `sys_comment` VALUES (28, 3, 11, 0, NULL, '又来了', 0, 1, '2026-07-26 10:51:07', NULL, 0);
INSERT INTO `sys_comment` VALUES (29, 4, 11, 0, NULL, '又来了', 0, 1, '2026-07-26 10:51:32', NULL, 0);
INSERT INTO `sys_comment` VALUES (30, 4, 11, 0, NULL, '又来了', 0, 1, '2026-07-26 10:51:38', NULL, 0);
INSERT INTO `sys_comment` VALUES (31, 4, 11, 0, NULL, 'zuozhe12wlail', 0, 1, '2026-07-26 10:54:35', NULL, 0);
INSERT INTO `sys_comment` VALUES (32, 3, 11, 0, NULL, 'zuozliu1wlail1', 0, 1, '2026-07-26 10:54:48', NULL, 0);
INSERT INTO `sys_comment` VALUES (33, 19, 11, 0, NULL, '真棒', 0, 1, '2026-07-29 15:18:41', NULL, 0);
INSERT INTO `sys_comment` VALUES (34, 4, 11, 0, NULL, '危', 0, 1, '2026-07-29 15:20:34', NULL, 0);

-- ----------------------------
-- Table structure for sys_like
-- ----------------------------
DROP TABLE IF EXISTS `sys_like`;
CREATE TABLE `sys_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `article_id` bigint NOT NULL COMMENT '作品ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_article`(`user_id` ASC, `article_id` ASC) USING BTREE COMMENT '同一用户对同一作品只能点赞一次'
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_like
-- ----------------------------
INSERT INTO `sys_like` VALUES (2, 26, 4, '2026-07-01 10:54:57');
INSERT INTO `sys_like` VALUES (3, 11, 14, '2026-07-20 17:40:03');
INSERT INTO `sys_like` VALUES (4, 11, 3, '2026-07-26 10:45:24');
INSERT INTO `sys_like` VALUES (5, 11, 4, '2026-07-26 10:45:34');
INSERT INTO `sys_like` VALUES (6, 11, 19, '2026-07-29 15:18:45');

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '操作用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型',
  `method` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '请求参数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '浏览器信息',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态：0-失败，1-成功',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '错误信息',
  `cost_time` bigint NULL DEFAULT 0 COMMENT '耗时（毫秒）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_operation`(`operation` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 105 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------
INSERT INTO `sys_log` VALUES (1, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 71, '2026-07-29 15:18:09');
INSERT INTO `sys_log` VALUES (2, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 18, '2026-07-29 15:18:31');
INSERT INTO `sys_log` VALUES (3, NULL, 'admin', 'COMMENT', 'POST /api/comment/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 10, '2026-07-29 15:18:41');
INSERT INTO `sys_log` VALUES (4, NULL, 'admin', 'LIKE', 'POST /api/like/19', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 11, '2026-07-29 15:18:45');
INSERT INTO `sys_log` VALUES (5, NULL, 'admin', 'COLLECT', 'POST /api/collect/19', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 11, '2026-07-29 15:18:46');
INSERT INTO `sys_log` VALUES (6, NULL, 'admin', 'COMMENT', 'POST /api/comment/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 12, '2026-07-29 15:20:34');
INSERT INTO `sys_log` VALUES (7, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 130, '2026-07-30 10:46:23');
INSERT INTO `sys_log` VALUES (8, NULL, 'guest', 'UPDATE', 'PUT /api/user/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 4, '2026-07-30 10:46:34');
INSERT INTO `sys_log` VALUES (9, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 30, '2026-07-30 10:47:14');
INSERT INTO `sys_log` VALUES (10, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 58, '2026-07-30 10:50:24');
INSERT INTO `sys_log` VALUES (11, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 49, '2026-07-30 10:59:43');
INSERT INTO `sys_log` VALUES (12, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 68, '2026-07-30 11:20:03');
INSERT INTO `sys_log` VALUES (13, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 58, '2026-07-30 11:20:12');
INSERT INTO `sys_log` VALUES (14, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 58, '2026-07-30 11:20:44');
INSERT INTO `sys_log` VALUES (15, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 61, '2026-07-30 13:23:42');
INSERT INTO `sys_log` VALUES (16, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 93, '2026-07-30 13:53:03');
INSERT INTO `sys_log` VALUES (17, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 90, '2026-07-30 13:59:17');
INSERT INTO `sys_log` VALUES (18, NULL, 'admin', 'CREATE', 'POST /api/file/upload', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 4, '2026-07-30 14:04:11');
INSERT INTO `sys_log` VALUES (19, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\n; Column \'content\' cannot be null', 165, '2026-07-30 14:04:15');
INSERT INTO `sys_log` VALUES (20, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\n; Column \'content\' cannot be null', 8, '2026-07-30 14:04:17');
INSERT INTO `sys_log` VALUES (21, NULL, 'admin', 'CREATE', 'POST /api/file/upload', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 6, '2026-07-30 14:09:06');
INSERT INTO `sys_log` VALUES (22, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\n; Column \'content\' cannot be null', 170, '2026-07-30 14:09:07');
INSERT INTO `sys_log` VALUES (23, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\n; Column \'content\' cannot be null', 8, '2026-07-30 14:10:22');
INSERT INTO `sys_log` VALUES (24, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\n; Column \'content\' cannot be null', 835, '2026-07-30 14:12:26');
INSERT INTO `sys_log` VALUES (25, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'content\' cannot be null\n; Column \'content\' cannot be null', 8, '2026-07-30 14:12:42');
INSERT INTO `sys_log` VALUES (26, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 792, '2026-07-30 14:14:42');
INSERT INTO `sys_log` VALUES (27, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 17, '2026-07-30 14:14:42');
INSERT INTO `sys_log` VALUES (28, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 14:22:32');
INSERT INTO `sys_log` VALUES (29, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 10, '2026-07-30 14:22:32');
INSERT INTO `sys_log` VALUES (30, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 47, '2026-07-30 14:32:48');
INSERT INTO `sys_log` VALUES (31, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 20, '2026-07-30 14:32:49');
INSERT INTO `sys_log` VALUES (32, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 12, '2026-07-30 14:43:22');
INSERT INTO `sys_log` VALUES (33, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 14, '2026-07-30 14:43:34');
INSERT INTO `sys_log` VALUES (34, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 14:44:20');
INSERT INTO `sys_log` VALUES (35, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 11, '2026-07-30 14:45:27');
INSERT INTO `sys_log` VALUES (36, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 12, '2026-07-30 14:45:34');
INSERT INTO `sys_log` VALUES (37, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 42, '2026-07-30 14:48:04');
INSERT INTO `sys_log` VALUES (38, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 15, '2026-07-30 14:48:12');
INSERT INTO `sys_log` VALUES (39, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 14:53:37');
INSERT INTO `sys_log` VALUES (40, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 22, '2026-07-30 14:53:49');
INSERT INTO `sys_log` VALUES (41, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 14:54:19');
INSERT INTO `sys_log` VALUES (42, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 10, '2026-07-30 14:54:27');
INSERT INTO `sys_log` VALUES (43, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 14:58:19');
INSERT INTO `sys_log` VALUES (44, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 12, '2026-07-30 14:58:26');
INSERT INTO `sys_log` VALUES (45, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 14:58:52');
INSERT INTO `sys_log` VALUES (46, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 9, '2026-07-30 14:59:01');
INSERT INTO `sys_log` VALUES (47, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 31, '2026-07-30 15:07:37');
INSERT INTO `sys_log` VALUES (48, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 11, '2026-07-30 15:07:48');
INSERT INTO `sys_log` VALUES (49, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 11, '2026-07-30 15:16:35');
INSERT INTO `sys_log` VALUES (50, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 12, '2026-07-30 15:16:42');
INSERT INTO `sys_log` VALUES (51, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/150.0.0.0 Safari/537.36 Edg/150.0.0.0', 1, NULL, 13, '2026-07-30 15:18:35');
INSERT INTO `sys_log` VALUES (52, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 96, '2026-08-02 22:19:24');
INSERT INTO `sys_log` VALUES (53, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 5, '2026-08-02 22:19:37');
INSERT INTO `sys_log` VALUES (54, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-08-02 22:20:32');
INSERT INTO `sys_log` VALUES (55, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 6, '2026-08-02 22:26:25');
INSERT INTO `sys_log` VALUES (56, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 5, '2026-08-02 22:26:32');
INSERT INTO `sys_log` VALUES (57, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 5, '2026-08-02 22:29:03');
INSERT INTO `sys_log` VALUES (58, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 75, '2026-08-02 22:30:30');
INSERT INTO `sys_log` VALUES (59, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 11, '2026-08-02 22:30:51');
INSERT INTO `sys_log` VALUES (60, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 11, '2026-08-02 22:31:03');
INSERT INTO `sys_log` VALUES (61, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 9, '2026-08-02 22:31:28');
INSERT INTO `sys_log` VALUES (62, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 18, '2026-08-02 22:31:37');
INSERT INTO `sys_log` VALUES (63, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 11, '2026-08-02 22:37:27');
INSERT INTO `sys_log` VALUES (64, NULL, NULL, 'UPDATE', 'PUT /api/article/update', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 10, '2026-08-02 22:37:30');
INSERT INTO `sys_log` VALUES (65, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 10, '2026-08-02 22:37:50');
INSERT INTO `sys_log` VALUES (66, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 10, '2026-08-02 22:38:16');
INSERT INTO `sys_log` VALUES (67, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 50, '2026-08-02 22:40:51');
INSERT INTO `sys_log` VALUES (68, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 22, '2026-08-02 22:50:46');
INSERT INTO `sys_log` VALUES (69, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 9, '2026-08-02 22:50:55');
INSERT INTO `sys_log` VALUES (70, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 11, '2026-08-02 22:53:32');
INSERT INTO `sys_log` VALUES (71, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 9, '2026-08-02 22:53:46');
INSERT INTO `sys_log` VALUES (72, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 10, '2026-08-02 22:55:20');
INSERT INTO `sys_log` VALUES (73, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 9, '2026-08-02 22:55:31');
INSERT INTO `sys_log` VALUES (74, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 SLBrowser/9.0.8.3131 SLBChan/111 SLBVPV/64-bit', 1, NULL, 14, '2026-08-02 23:07:53');
INSERT INTO `sys_log` VALUES (75, NULL, 'admin', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Code/1.126.0 Chrome/148.0.7778.97 Electron/42.2.0 Safari/537.36', 1, NULL, 16, '2026-08-02 23:10:59');
INSERT INTO `sys_log` VALUES (76, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 214, '2026-09-08 18:02:28');
INSERT INTO `sys_log` VALUES (77, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 6, '2026-09-08 18:02:33');
INSERT INTO `sys_log` VALUES (78, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 6, '2026-09-08 18:02:35');
INSERT INTO `sys_log` VALUES (79, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 1, NULL, 86, '2026-09-08 18:02:59');
INSERT INTO `sys_log` VALUES (80, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 1, NULL, 14, '2026-09-08 18:03:13');
INSERT INTO `sys_log` VALUES (81, NULL, 'author', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 1, NULL, 9, '2026-09-08 18:03:21');
INSERT INTO `sys_log` VALUES (82, NULL, 'author', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36 Edg/152.0.0.0', 1, NULL, 9, '2026-09-08 18:03:30');
INSERT INTO `sys_log` VALUES (83, NULL, NULL, 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '请先登录', 0, '2026-09-12 14:46:29');
INSERT INTO `sys_log` VALUES (84, NULL, NULL, 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '请先登录', 4, '2026-09-12 14:46:45');
INSERT INTO `sys_log` VALUES (85, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 98, '2026-09-12 14:47:26');
INSERT INTO `sys_log` VALUES (86, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 3, '2026-09-12 14:47:28');
INSERT INTO `sys_log` VALUES (87, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 8, '2026-09-12 14:47:28');
INSERT INTO `sys_log` VALUES (88, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:28');
INSERT INTO `sys_log` VALUES (89, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 8, '2026-09-12 14:47:28');
INSERT INTO `sys_log` VALUES (90, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:28');
INSERT INTO `sys_log` VALUES (91, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 5, '2026-09-12 14:47:28');
INSERT INTO `sys_log` VALUES (92, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 7, '2026-09-12 14:47:29');
INSERT INTO `sys_log` VALUES (93, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 5, '2026-09-12 14:47:29');
INSERT INTO `sys_log` VALUES (94, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:29');
INSERT INTO `sys_log` VALUES (95, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:29');
INSERT INTO `sys_log` VALUES (96, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:29');
INSERT INTO `sys_log` VALUES (97, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:29');
INSERT INTO `sys_log` VALUES (98, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:30');
INSERT INTO `sys_log` VALUES (99, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 4, '2026-09-12 14:47:30');
INSERT INTO `sys_log` VALUES (100, NULL, NULL, 'CREATE', 'POST /api/article/create', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 0, '\r\n### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\r\n### The error may exist in com/literature/literature_platform/mapper/ArticleMapper.java (best guess)\r\n### The error may involve com.literature.literature_platform.mapper.ArticleMapper.insert-Inline\r\n### The error occurred while setting parameters\r\n### SQL: INSERT INTO sys_article(title, subtitle, content, summary, cover_image, author_id, author_name, category, tags, status, visibility, price, is_original, source_url, publish_time, create_time, is_serial, serial_status, novel_type) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?)\r\n### Cause: java.sql.SQLIntegrityConstraintViolationException: Column \'author_id\' cannot be null\n; Column \'author_id\' cannot be null', 9, '2026-09-12 14:47:30');
INSERT INTO `sys_log` VALUES (101, NULL, NULL, 'LOGIN', 'POST /api/user/login', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 1, NULL, 67, '2026-09-12 14:48:43');
INSERT INTO `sys_log` VALUES (102, NULL, 'author', 'CREATE', 'POST /api/chapter/add', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 1, NULL, 7, '2026-09-12 14:48:55');
INSERT INTO `sys_log` VALUES (103, NULL, NULL, 'UPDATE', 'PUT /api/article/serial-status', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 1, NULL, 13, '2026-09-12 15:16:13');
INSERT INTO `sys_log` VALUES (104, NULL, NULL, 'UPDATE', 'PUT /api/article/serial-status', NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Safari/537.36 Edg/153.0.0.0', 1, NULL, 11, '2026-09-12 15:16:15');

-- ----------------------------
-- Table structure for sys_notification
-- ----------------------------
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `user_id` bigint NOT NULL COMMENT '接收消息的用户ID',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息类型：SYSTEM-系统通知，COMMENT-评论，REPLY-回复，LIKE-点赞，COLLECT-收藏',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息标题',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `source_id` bigint NULL DEFAULT NULL COMMENT '来源ID（作品ID/评论ID等）',
  `source_user_id` bigint NULL DEFAULT NULL COMMENT '触发消息的用户ID（谁点赞/评论的）',
  `source_user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '触发消息的用户名',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_is_read`(`is_read` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '消息通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_notification
-- ----------------------------
INSERT INTO `sys_notification` VALUES (1, 6, 'LIKE', '有人赞了你的作品', '管理员t 赞了你的作品《读者尝试发布》', 3, 11, '管理员t', 0, '2026-07-26 10:45:24');
INSERT INTO `sys_notification` VALUES (2, 6, 'COLLECT', '有人收藏了你的作品', '管理员t 收藏了你的作品《读者尝试发布》', 3, 11, '管理员t', 0, '2026-07-26 10:45:25');
INSERT INTO `sys_notification` VALUES (3, 6, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《读者尝试发布》：hi', 3, 11, '管理员t', 0, '2026-07-26 10:45:30');
INSERT INTO `sys_notification` VALUES (4, 12, 'LIKE', '有人赞了你的作品', '管理员t 赞了你的作品《测试发布》', 4, 11, '管理员t', 1, '2026-07-26 10:45:34');
INSERT INTO `sys_notification` VALUES (5, 12, 'COLLECT', '有人收藏了你的作品', '管理员t 收藏了你的作品《测试发布》', 4, 11, '管理员t', 1, '2026-07-26 10:45:35');
INSERT INTO `sys_notification` VALUES (6, 12, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《测试发布》：hihihi', 4, 11, '管理员t', 1, '2026-07-26 10:45:41');
INSERT INTO `sys_notification` VALUES (7, 12, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《tuo》：hihihihihihi', 12, 11, '管理员t', 1, '2026-07-26 10:45:50');
INSERT INTO `sys_notification` VALUES (8, 6, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《读者尝试发布》：hjiiiiii1', 3, 11, '管理员t', 0, '2026-07-26 10:50:57');
INSERT INTO `sys_notification` VALUES (9, 6, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《读者尝试发布》：又来了', 3, 11, '管理员t', 0, '2026-07-26 10:51:07');
INSERT INTO `sys_notification` VALUES (10, 12, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《测试发布》：又来了', 4, 11, '管理员t', 1, '2026-07-26 10:51:32');
INSERT INTO `sys_notification` VALUES (11, 12, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《测试发布》：又来了', 4, 11, '管理员t', 1, '2026-07-26 10:51:38');
INSERT INTO `sys_notification` VALUES (12, 12, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《测试发布》：zuozhe12wlail', 4, 11, '管理员t', 1, '2026-07-26 10:54:36');
INSERT INTO `sys_notification` VALUES (13, 6, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《读者尝试发布》：zuozliu1wlail1', 3, 11, '管理员t', 0, '2026-07-26 10:54:48');
INSERT INTO `sys_notification` VALUES (14, 12, 'COMMENT', '有人评论了你的作品', '管理员t 评论了你的作品《测试发布》：危', 4, 11, '管理员t', 0, '2026-07-29 15:20:34');

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限标识',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父权限ID',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型：1=菜单 2=按钮 3=接口',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1=启用 0=禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_permission_code`(`permission_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` VALUES (1, '用户管理', 'user:manage', 0, 1, 1, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (2, '用户列表', 'user:list', 0, 2, 1, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (3, '用户封禁', 'user:ban', 0, 3, 2, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (4, '角色管理', 'role:manage', 0, 1, 2, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (5, '角色分配', 'role:assign', 0, 3, 1, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (6, '作品管理', 'article:manage', 0, 1, 3, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (7, '发布作品', 'article:create', 0, 3, 1, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (8, '编辑作品', 'article:update', 0, 3, 2, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (9, '删除作品', 'article:delete', 0, 3, 3, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (10, '作品列表', 'article:list', 0, 2, 4, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (11, '审核管理', 'audit:manage', 0, 1, 4, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (12, '审核通过', 'audit:pass', 0, 3, 1, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (13, '审核驳回', 'audit:reject', 0, 3, 2, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (14, '推荐管理', 'recommend:manage', 0, 1, 5, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');
INSERT INTO `sys_permission` VALUES (15, '设置推荐', 'recommend:set', 0, 3, 1, 1, '2026-06-30 09:03:21', '2026-06-30 09:03:21');

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色编码',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_code` ASC, `permission_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------
INSERT INTO `sys_role_permission` VALUES (1, 'ADMIN', 7, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (2, 'ADMIN', 9, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (3, 'ADMIN', 10, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (4, 'ADMIN', 6, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (5, 'ADMIN', 8, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (6, 'ADMIN', 11, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (7, 'ADMIN', 12, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (8, 'ADMIN', 13, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (9, 'ADMIN', 14, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (10, 'ADMIN', 15, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (11, 'ADMIN', 5, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (12, 'ADMIN', 4, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (13, 'ADMIN', 3, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (14, 'ADMIN', 2, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (15, 'ADMIN', 1, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (16, 'AUTHOR', 7, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (17, 'AUTHOR', 10, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (18, 'AUTHOR', 8, '2026-06-30 09:03:21');
INSERT INTO `sys_role_permission` VALUES (19, 'READER', 10, '2026-06-30 09:03:21');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '加密密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'user' COMMENT '角色：admin/user',
  `status` tinyint NULL DEFAULT 1,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (6, 'test', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '测试用户', 'test@test.com', 'ADMIN', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (7, 'test3', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '????3', 'test3@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (8, 'test4', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '测试用户4', 'test4@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (9, 'test5', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '测试用户5', 'test5@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (10, 'test6', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '测试用户6', 'test6@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (11, 'admin', '$2a$10$7G2P/wc29tSyTM2rTYR4QeHAzgnrrdf.glLvhMna.IQUSpAH0XOO6', '管理员t', 'admin@test.com', 'ADMIN', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (12, 'author', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '作者小张', 'author@test.com', 'AUTHOR', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (13, 'moderator', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '版主小李', 'moderator@test.com', 'MODERATOR', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (15, 'guest', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '游客小刘', 'guest@test.com', 'GUEST', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (26, 'reader', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '普通读者', 'reader@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (27, 'reader2', '$2a$10$caOu3Rz6vycWzMH0nlfAXOlqJHudkIugicRAaV/XcGqVo5/Plwmgi', '普通读者2', 'reader2@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (28, 'testuser', '$2a$10$Vw6u8yQ6sQv8KOw7h1l3VunQRW/ki.4Ure8RHikOIYAk0vawtf7vi', '测试用户', 'testuser@email.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (29, 'testn', '$2a$10$8FSeKK7BQNRHL5VTu49V6.BG.gF28.cbhQVKHmja8pBI3y9.2f8.u', '测试用户n', 'testn@email.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (30, 'aa', '$2a$10$K41D.anFpIa07uXWYnJvtumgAMjZIbTXNY/9XbmneuVMYL0QMbB6y', 'aa', 'aa@email.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (31, 'bb', '$2a$10$Io5YnzLqpE/jt08aPMXGhePURTc.GOjWUF3bwtbbVwYDPuVwkjY9q', 'bb', 'bb@email.com', 'READER', 1, NULL, 0, '2026-07-20 17:31:01');
INSERT INTO `sys_user` VALUES (32, 'test_today_001', '$2a$10$KttBccvWlQTiOema/pAnA.TUwF/l4ohmhw8fOu8aKAaM25eK2dsTS', '今日測試001', 'test_today_001@test.com', 'READER', 1, NULL, 0, '2026-07-20 17:39:08');

SET FOREIGN_KEY_CHECKS = 1;
