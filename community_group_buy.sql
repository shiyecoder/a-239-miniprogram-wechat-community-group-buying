-- =============================================
-- 保定市莲池区社区团购系统数据库
-- 数据库名: community_group_buy
-- 字符集: utf8mb4
-- =============================================

DROP DATABASE IF EXISTS community_group_buy;
CREATE DATABASE community_group_buy DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE community_group_buy;

-- =============================================
-- 1. 用户表
-- =============================================
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) DEFAULT '' COMMENT '昵称',
  `phone` VARCHAR(20) DEFAULT '' COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT '' COMMENT '邮箱',
  `avatar` VARCHAR(500) DEFAULT '' COMMENT '头像路径',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
  `user_type` TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型：1普通用户 2团长 3供应商 4管理员',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `audit_status` TINYINT DEFAULT 1 COMMENT '审核状态：0待审核 1已通过 2已拒绝',
  `audit_reason` VARCHAR(500) DEFAULT '' COMMENT '审核拒绝原因',
  `address` VARCHAR(500) DEFAULT '' COMMENT '地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 2. 角色表
-- =============================================
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT '' COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =============================================
-- 3. 菜单表
-- =============================================
CREATE TABLE `sys_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `path` VARCHAR(200) DEFAULT '' COMMENT '路由路径',
  `component` VARCHAR(200) DEFAULT '' COMMENT '组件路径',
  `icon` VARCHAR(100) DEFAULT '' COMMENT '菜单图标',
  `menu_type` TINYINT DEFAULT 1 COMMENT '菜单类型：1目录 2菜单 3按钮',
  `permission` VARCHAR(100) DEFAULT '' COMMENT '权限标识',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `visible` TINYINT DEFAULT 1 COMMENT '是否可见：0隐藏 1显示',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =============================================
-- 4. 角色菜单关联表
-- =============================================
CREATE TABLE `sys_role_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =============================================
-- 5. 商品分类表
-- =============================================
CREATE TABLE `goods_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- =============================================
-- 6. 商品表
-- =============================================
CREATE TABLE `goods` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `goods_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `group_price` DECIMAL(10,2) DEFAULT NULL COMMENT '拼团价格',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `sales` INT DEFAULT 0 COMMENT '销量',
  `main_image` VARCHAR(500) DEFAULT '' COMMENT '主图路径',
  `images` VARCHAR(2000) DEFAULT '' COMMENT '商品图片（多张，逗号分隔）',
  `description` TEXT COMMENT '商品描述',
  `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
  `group_num` INT DEFAULT 0 COMMENT '拼团人数（0表示非拼团）',
  `group_hours` INT DEFAULT 24 COMMENT '拼团有效期（小时）',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0待审核 1已上架 2已下架 3审核拒绝',
  `audit_reason` VARCHAR(500) DEFAULT '' COMMENT '审核拒绝原因',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- =============================================
-- 7. 团长信息表
-- =============================================
CREATE TABLE `leader_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `real_name` VARCHAR(50) DEFAULT '' COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT '' COMMENT '联系电话',
  `community_name` VARCHAR(100) DEFAULT '' COMMENT '小区名称',
  `community_address` VARCHAR(500) DEFAULT '' COMMENT '小区地址',
  `pickup_address` VARCHAR(500) DEFAULT '' COMMENT '提货点地址',
  `commission_rate` DECIMAL(5,2) DEFAULT 10.00 COMMENT '佣金比例(%)',
  `total_income` DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计收入',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团长信息表';

-- =============================================
-- 8. 供应商信息表
-- =============================================
CREATE TABLE `supplier_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `company_name` VARCHAR(200) DEFAULT '' COMMENT '公司名称',
  `contact_name` VARCHAR(50) DEFAULT '' COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT '' COMMENT '联系电话',
  `business_license` VARCHAR(500) DEFAULT '' COMMENT '营业执照图片',
  `address` VARCHAR(500) DEFAULT '' COMMENT '公司地址',
  `description` VARCHAR(500) DEFAULT '' COMMENT '公司描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商信息表';

-- =============================================
-- 9. 订单表
-- =============================================
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `leader_id` BIGINT DEFAULT NULL COMMENT '团长ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `goods_name` VARCHAR(200) DEFAULT '' COMMENT '商品名称',
  `goods_image` VARCHAR(500) DEFAULT '' COMMENT '商品图片',
  `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `status` TINYINT DEFAULT 0 COMMENT '订单状态：0待付款 1待发货 2待自提 3已完成 4已取消 5退款中 6待成团',
  `pickup_code` VARCHAR(20) DEFAULT '' COMMENT '提货码',
  `pickup_address` VARCHAR(500) DEFAULT '' COMMENT '提货地址',
  `receiver_name` VARCHAR(50) DEFAULT '' COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) DEFAULT '' COMMENT '收货人手机号',
  `receiver_address` VARCHAR(500) DEFAULT '' COMMENT '收货人详细地址',
  `group_id` BIGINT DEFAULT NULL COMMENT '拼团ID',
  `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
  `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_leader_id` (`leader_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- =============================================
-- 10. 拼团活动表
-- =============================================
CREATE TABLE `group_activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '拼团ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `required_num` INT NOT NULL COMMENT '成团人数',
  `current_num` INT DEFAULT 0 COMMENT '当前人数',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0拼团中 1已成团 2已失败',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';

-- =============================================
-- 11. 收藏表
-- =============================================
CREATE TABLE `user_collection` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- =============================================
-- 12. 广告表
-- =============================================
CREATE TABLE `advertisement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '广告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '广告标题',
  `image` VARCHAR(500) NOT NULL COMMENT '广告图片',
  `link_url` VARCHAR(500) DEFAULT '' COMMENT '链接地址',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广告表';

-- =============================================
-- 13. 公告表
-- =============================================
CREATE TABLE `notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT COMMENT '公告内容',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- =============================================
-- 14. 佣金记录表
-- =============================================
CREATE TABLE `commission_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `leader_id` BIGINT NOT NULL COMMENT '团长ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `order_no` VARCHAR(50) DEFAULT '' COMMENT '订单编号',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '佣金金额',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0待结算 1已结算',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_leader_id` (`leader_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='佣金记录表';

-- =============================================
-- 15. 售后申请表
-- =============================================
CREATE TABLE `after_sale` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `order_no` VARCHAR(50) DEFAULT '' COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` TINYINT DEFAULT 1 COMMENT '类型：1退款 2退货退款',
  `reason` VARCHAR(500) DEFAULT '' COMMENT '原因',
  `amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0待处理 1已同意 2已拒绝',
  `reply` VARCHAR(500) DEFAULT '' COMMENT '回复',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后申请表';

-- =============================================
-- 16. 消息通知表
-- =============================================
CREATE TABLE `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `user_id` BIGINT NOT NULL COMMENT '接收者ID',
  `title` VARCHAR(200) NOT NULL COMMENT '消息标题',
  `content` VARCHAR(500) DEFAULT '' COMMENT '消息内容',
  `type` TINYINT DEFAULT 1 COMMENT '消息类型：1系统通知 2订单通知 3提货提醒',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- =============================================
-- 插入测试数据
-- =============================================

-- 角色数据
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`) VALUES
(1, '管理员', 'ADMIN', '系统管理员，拥有所有权限'),
(2, '供应商', 'SUPPLIER', '供应商角色'),
(3, '团长', 'LEADER', '团长角色'),
(4, '普通用户', 'USER', '普通用户角色');

-- 菜单数据（4个父级菜单 + 首页）
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `icon`, `menu_type`, `sort_order`) VALUES
-- 首页（直接跳转）
(1, 0, '首页', '/dashboard', 'Dashboard', 'House', 2, 1),
-- 商品管理
(2, 0, '商品管理', '/goods', '', 'Goods', 1, 2),
(3, 2, '商品列表', '/goods/list', 'goods/GoodsList', 'List', 2, 1),
(4, 2, '商品审核', '/goods/audit', 'goods/GoodsAudit', 'Check', 2, 2),
(5, 2, '分类管理', '/goods/category', 'goods/CategoryList', 'Menu', 2, 3),
-- 订单管理
(6, 0, '订单管理', '/order', '', 'Document', 1, 3),
(7, 6, '订单列表', '/order/list', 'order/OrderList', 'List', 2, 1),
(8, 6, '售后管理', '/order/aftersale', 'order/AfterSaleList', 'Warning', 2, 2),
(22, 6, '拼团管理', '/order/group', 'order/GroupList', 'Connection', 2, 3),
-- 内容管理（广告+公告）
(9, 0, '内容管理', '/content', '', 'EditPen', 1, 4),
(10, 9, '广告管理', '/ad/list', 'ad/AdList', 'Picture', 2, 1),
(11, 9, '公告管理', '/notice/list', 'notice/NoticeList', 'Bell', 2, 2),
-- 系统管理（合并人员管理 + 角色管理）
(12, 0, '系统管理', '/system', '', 'Setting', 1, 5),
(13, 12, '用户列表', '/user/list', 'user/UserList', 'User', 2, 1),
(14, 12, '团长列表', '/leader/list', 'leader/LeaderList', 'UserFilled', 2, 2),
(15, 12, '团长审核', '/leader/audit', 'leader/LeaderAudit', 'Check', 2, 3),
(16, 12, '供应商列表', '/supplier/list', 'supplier/SupplierList', 'OfficeBuilding', 2, 4),
(17, 12, '供应商审核', '/supplier/audit', 'supplier/SupplierAudit', 'Check', 2, 5),
(18, 12, '角色管理', '/system/role', 'system/RoleList', 'Stamp', 2, 6),
-- 供应商端菜单
(19, 0, '我的商品', '/supplier/goods', 'supplier/MyGoods', 'Goods', 2, 2),
(20, 0, '我的订单', '/supplier/order', 'supplier/MyOrder', 'Document', 2, 3),
(21, 0, '销售数据', '/supplier/sales', 'supplier/SalesData', 'DataLine', 2, 1);

-- 角色菜单关联（按角色分配权限）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
-- 管理员：全部管理菜单
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,22),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),
-- 供应商：销售数据 + 我的商品 + 我的订单
(2,21),(2,19),(2,20),
-- 团长：首页 + 订单管理 + 订单列表
(3,1),(3,6),(3,7);

-- 用户数据（密码均为123456的MD5加密，create_time 分散在近7天以便图表展示）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `phone`, `email`, `gender`, `role_id`, `user_type`, `status`, `audit_status`, `create_time`) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@community.com', 1, 1, 4, 1, 1, DATE_SUB(CURDATE(), INTERVAL 7 DAY)),
(2, 'supplier1', 'e10adc3949ba59abbe56e057f20f883e', '鲜果源供应商', '13800000002', 'supplier1@community.com', 1, 2, 3, 1, 1, DATE_SUB(CURDATE(), INTERVAL 7 DAY)),
(3, 'supplier2', 'e10adc3949ba59abbe56e057f20f883e', '绿源蔬菜供应', '13800000003', 'supplier2@community.com', 1, 2, 3, 1, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY)),
(4, 'supplier3', 'e10adc3949ba59abbe56e057f20f883e', '海鲜之家供应', '13800000004', 'supplier3@community.com', 2, 2, 3, 1, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY)),
(5, 'leader1', 'e10adc3949ba59abbe56e057f20f883e', '阳光社区团长', '13800000005', 'leader1@community.com', 2, 3, 2, 1, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY)),
(6, 'leader2', 'e10adc3949ba59abbe56e057f20f883e', '幸福家园团长', '13800000006', 'leader2@community.com', 1, 3, 2, 1, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(7, 'leader3', 'e10adc3949ba59abbe56e057f20f883e', '和谐小区团长', '13800000007', 'leader3@community.com', 2, 3, 2, 1, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(8, 'user1', 'e10adc3949ba59abbe56e057f20f883e', '小明', '13800000008', 'user1@test.com', 1, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(9, 'user2', 'e10adc3949ba59abbe56e057f20f883e', '小红', '13800000009', 'user2@test.com', 2, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(10, 'user3', 'e10adc3949ba59abbe56e057f20f883e', '小刚', '13800000010', 'user3@test.com', 1, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(11, 'user4', 'e10adc3949ba59abbe56e057f20f883e', '小丽', '13800000011', 'user4@test.com', 2, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
(12, 'user5', 'e10adc3949ba59abbe56e057f20f883e', '张伟', '13800000012', 'user5@test.com', 1, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
(13, 'user6', 'e10adc3949ba59abbe56e057f20f883e', '王芳', '13800000013', 'user6@test.com', 2, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
(14, 'user7', 'e10adc3949ba59abbe56e057f20f883e', '李强', '13800000014', 'user7@test.com', 1, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(15, 'user8', 'e10adc3949ba59abbe56e057f20f883e', '赵静', '13800000015', 'user8@test.com', 2, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(16, 'user9', 'e10adc3949ba59abbe56e057f20f883e', '刘洋', '13800000016', 'user9@test.com', 1, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
(17, 'user10', 'e10adc3949ba59abbe56e057f20f883e', '孙悦', '13800000017', 'user10@test.com', 2, 4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(18, 'user11', 'e10adc3949ba59abbe56e057f20f883e', '周磊', '13800000018', 'user11@test.com', 1, 4, 1, 1, 1, CURDATE()),
(19, 'user12', 'e10adc3949ba59abbe56e057f20f883e', '吴敏', '13800000019', 'user12@test.com', 2, 4, 1, 1, 1, CURDATE());

-- 供应商信息
INSERT INTO `supplier_info` (`user_id`, `company_name`, `contact_name`, `contact_phone`, `address`, `description`) VALUES
(2, '保定鲜果源贸易有限公司', '张建国', '13800000002', '保定市莲池区裕华路156号', '专业水果批发供应，货源产地直供'),
(3, '绿源蔬菜种植合作社', '李秀英', '13800000003', '保定市莲池区农贸路89号', '无公害蔬菜种植基地，新鲜蔬菜直达'),
(4, '渤海海鲜批发中心', '王大海', '13800000004', '保定市莲池区海鲜市场A区', '渤海湾海鲜直供，品质保证');

-- 团长信息
INSERT INTO `leader_info` (`user_id`, `real_name`, `phone`, `community_name`, `community_address`, `pickup_address`, `commission_rate`, `total_income`) VALUES
(5, '陈美玲', '13800000005', '阳光花园小区', '保定市莲池区阳光花园', '阳光花园小区东门物业旁', 10.00, 2580.50),
(6, '刘建军', '13800000006', '幸福家园小区', '保定市莲池区幸福家园', '幸福家园小区北门便利店', 8.00, 1850.00),
(7, '赵小燕', '13800000007', '和谐小区', '保定市莲池区和谐小区', '和谐小区中心广场快递柜旁', 10.00, 3200.00);

-- 商品分类
INSERT INTO `goods_category` (`id`, `category_name`, `sort_order`, `status`) VALUES
(1, '新鲜水果', 1, 1),
(2, '时令蔬菜', 2, 1),
(3, '海鲜水产', 3, 1),
(4, '肉禽蛋品', 4, 1),
(5, '粮油调味', 5, 1),
(6, '乳品烘焙', 6, 1),
(7, '休闲零食', 7, 1),
(8, '日用百货', 8, 1);

-- 商品数据
INSERT INTO `goods` (`id`, `goods_name`, `category_id`, `supplier_id`, `price`, `group_price`, `stock`, `sales`, `unit`, `group_num`, `group_hours`, `status`, `description`) VALUES
(1, '新疆阿克苏冰糖心苹果5斤装', 1, 2, 29.90, 19.90, 200, 156, '箱', 2, 24, 1, '正宗新疆阿克苏冰糖心苹果，果肉细腻，甜度高，产地直发'),
(2, '海南金煌芒果10斤装', 1, 2, 49.90, 39.90, 150, 98, '箱', 2, 24, 1, '海南金煌芒果，个大饱满，香甜多汁'),
(3, '山东烟台红富士苹果5斤', 1, 2, 25.90, 18.90, 300, 210, '箱', 2, 24, 1, '烟台红富士苹果，脆甜可口，新鲜采摘'),
(4, '云南蓝莓125g*4盒', 1, 2, 39.90, 29.90, 100, 67, '份', 2, 12, 1, '云南高山蓝莓，颗颗饱满，酸甜可口'),
(5, '泰国进口山竹5斤装', 1, 2, 59.90, 49.90, 80, 45, '箱', 2, 24, 1, '泰国进口山竹，壳薄肉厚，入口即化'),
(6, '有机西兰花2颗装', 2, 3, 9.90, 6.90, 500, 320, '份', 0, 0, 1, '有机种植，营养丰富，口感鲜嫩'),
(7, '新鲜小白菜500g', 2, 3, 3.50, NULL, 800, 450, '把', 0, 0, 1, '当日采摘，叶片翠绿，口感清甜'),
(8, '本地番茄500g', 2, 3, 5.90, 3.90, 600, 380, '份', 2, 24, 1, '自然成熟番茄，酸甜适中，汁水丰富'),
(9, '紫甘蓝一颗约500g', 2, 3, 6.50, NULL, 300, 120, '颗', 0, 0, 1, '新鲜紫甘蓝，富含花青素，适合凉拌'),
(10, '有机黄瓜500g', 2, 3, 4.90, 3.50, 400, 230, '份', 2, 24, 1, '有机种植黄瓜，清脆爽口'),
(11, '鲜活大闸蟹4两公蟹8只', 3, 4, 168.00, 128.00, 50, 32, '盒', 2, 12, 1, '阳澄湖大闸蟹，膏满黄肥，现捞现发'),
(12, '冷冻大虾仁500g', 3, 4, 45.90, 35.90, 200, 88, '袋', 2, 24, 1, '精选大虾仁，去壳去虾线，方便烹饪'),
(13, '挪威三文鱼刺身200g', 3, 4, 69.90, 55.90, 80, 42, '盒', 2, 12, 1, '挪威进口三文鱼，冰鲜空运，刺身级别'),
(14, '鲜活花蛤2斤装', 3, 4, 15.90, 11.90, 300, 178, '袋', 2, 24, 1, '渤海湾鲜活花蛤，肉质鲜美'),
(15, '冷冻鱿鱼圈500g', 3, 4, 25.90, 19.90, 150, 95, '袋', 2, 24, 1, '精选鱿鱼圈，口感Q弹，方便烹饪'),
(16, '散养土鸡蛋30枚', 4, 3, 29.90, 22.90, 200, 145, '盒', 2, 24, 1, '农家散养土鸡蛋，蛋黄饱满'),
(17, '鲜猪五花肉500g', 4, 3, 19.90, 15.90, 300, 210, '份', 2, 24, 1, '新鲜猪五花，肥瘦相间'),
(18, '东北五常大米10斤', 5, 3, 39.90, 29.90, 400, 268, '袋', 2, 48, 1, '正宗五常大米，香糯可口'),
(19, '金龙鱼花生油5L', 5, 3, 79.90, 69.90, 150, 88, '桶', 2, 48, 1, '压榨一级花生油，浓香四溢'),
(20, '蒙牛纯牛奶250ml*24盒', 6, 2, 49.90, 39.90, 300, 185, '箱', 5, 48, 1, '蒙牛纯牛奶，营养健康');

-- 订单数据（使用 CURDATE() 相对日期，保证数据始终落在近7天内，每天订单数量有波动）
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `leader_id`, `goods_id`, `goods_name`, `goods_image`, `price`, `quantity`, `total_amount`, `status`, `pickup_code`, `pickup_address`, `create_time`, `pay_time`) VALUES
-- 7天前：3单
(1, 'ORD001', 8, 5, 1, '新疆阿克苏冰糖心苹果5斤装', '', 19.90, 2, 39.80, 5, 'PKP001', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 10 HOUR + INTERVAL 23 MINUTE, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 10 HOUR + INTERVAL 25 MINUTE),
(2, 'ORD002', 9, 5, 6, '有机西兰花2颗装', '', 6.90, 3, 20.70, 5, 'PKP002', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 11 HOUR + INTERVAL 5 MINUTE, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 11 HOUR + INTERVAL 8 MINUTE),
(3, 'ORD003', 10, 6, 11, '鲜活大闸蟹4两公蟹8只', '', 128.00, 1, 128.00, 4, 'PKP003', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 14 HOUR + INTERVAL 30 MINUTE, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 14 HOUR + INTERVAL 32 MINUTE),
-- 6天前：5单
(4, 'ORD004', 11, 6, 18, '东北五常大米10斤', '', 29.90, 2, 59.80, 5, 'PKP004', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 9 HOUR + INTERVAL 15 MINUTE, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 9 HOUR + INTERVAL 18 MINUTE),
(5, 'ORD005', 12, 7, 2, '海南金煌芒果10斤装', '', 39.90, 1, 39.90, 4, 'PKP005', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 10 HOUR + INTERVAL 40 MINUTE, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 10 HOUR + INTERVAL 45 MINUTE),
(6, 'ORD006', 13, 7, 8, '本地番茄500g', '', 3.90, 5, 19.50, 5, 'PKP006', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 15 HOUR + INTERVAL 20 MINUTE, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 15 HOUR + INTERVAL 22 MINUTE),
(7, 'ORD007', 8, 5, 20, '蒙牛纯牛奶250ml*24盒', '', 39.90, 1, 39.90, 5, 'PKP007', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 16 HOUR, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 16 HOUR + INTERVAL 3 MINUTE),
(8, 'ORD008', 14, 6, 16, '散养土鸡蛋30枚', '', 22.90, 2, 45.80, 5, 'PKP008', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 17 HOUR + INTERVAL 10 MINUTE, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 17 HOUR + INTERVAL 12 MINUTE),
-- 5天前：4单
(9, 'ORD009', 15, 7, 13, '挪威三文鱼刺身200g', '', 55.90, 2, 111.80, 2, '', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 8 HOUR + INTERVAL 50 MINUTE, DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 8 HOUR + INTERVAL 55 MINUTE),
(10, 'ORD010', 9, 5, 4, '云南蓝莓125g*4盒', '', 29.90, 2, 59.80, 5, 'PKP010', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 9 HOUR, DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 9 HOUR + INTERVAL 5 MINUTE),
(11, 'ORD011', 10, 5, 12, '冷冻大虾仁500g', '', 35.90, 1, 35.90, 0, '', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 10 HOUR + INTERVAL 20 MINUTE, NULL),
(12, 'ORD012', 11, 6, 7, '新鲜小白菜500g', '', 3.50, 10, 35.00, 5, 'PKP012', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 14 HOUR, DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 14 HOUR + INTERVAL 5 MINUTE),
-- 4天前：6单
(13, 'ORD013', 12, 7, 17, '鲜猪五花肉500g', '', 15.90, 2, 31.80, 7, '', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 8 HOUR + INTERVAL 30 MINUTE, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 8 HOUR + INTERVAL 35 MINUTE),
(14, 'ORD014', 13, 5, 19, '金龙鱼花生油5L', '', 69.90, 1, 69.90, 5, 'PKP014', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 9 HOUR + INTERVAL 45 MINUTE, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 9 HOUR + INTERVAL 50 MINUTE),
(15, 'ORD015', 14, 6, 3, '山东烟台红富士苹果5斤', '', 18.90, 3, 56.70, 4, 'PKP015', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 11 HOUR + INTERVAL 15 MINUTE, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 11 HOUR + INTERVAL 20 MINUTE),
(16, 'ORD016', 8, 7, 5, '泰国进口山竹5斤装', '', 49.90, 1, 49.90, 5, 'PKP016', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 13 HOUR, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 13 HOUR + INTERVAL 5 MINUTE),
(17, 'ORD017', 15, 5, 14, '鲜活花蛤2斤装', '', 11.90, 3, 35.70, 5, 'PKP017', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 13 HOUR + INTERVAL 30 MINUTE, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 13 HOUR + INTERVAL 35 MINUTE),
(18, 'ORD018', 9, 6, 10, '有机黄瓜500g', '', 3.50, 4, 14.00, 5, 'PKP018', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 15 HOUR, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 15 HOUR + INTERVAL 5 MINUTE),
-- 3天前：4单
(19, 'ORD019', 10, 7, 15, '冷冻鱿鱼圈500g', '', 19.90, 2, 39.80, 5, 'PKP019', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 9 HOUR + INTERVAL 20 MINUTE, DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 9 HOUR + INTERVAL 25 MINUTE),
(20, 'ORD020', 11, 5, 10, '有机黄瓜500g', '', 3.50, 5, 17.50, 4, 'PKP020', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 11 HOUR, DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 11 HOUR + INTERVAL 5 MINUTE),
(21, 'ORD021', 12, 6, 1, '新疆阿克苏冰糖心苹果5斤装', '', 19.90, 3, 59.70, 5, 'PKP021', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 14 HOUR + INTERVAL 10 MINUTE, DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 14 HOUR + INTERVAL 15 MINUTE),
(22, 'ORD022', 13, 7, 9, '紫甘蓝一颗约500g', '', 6.50, 2, 13.00, 6, '', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 2 DAY) + INTERVAL 15 HOUR, NULL),
-- 2天前：7单（高峰日）
(23, 'ORD023', 14, 5, 2, '海南金煌芒果10斤装', '', 39.90, 2, 79.80, 5, 'PKP023', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 8 HOUR + INTERVAL 20 MINUTE, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 8 HOUR + INTERVAL 25 MINUTE),
(24, 'ORD024', 15, 6, 18, '东北五常大米10斤', '', 29.90, 1, 29.90, 4, 'PKP024', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 9 HOUR, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 9 HOUR + INTERVAL 5 MINUTE),
(25, 'ORD025', 8, 7, 6, '有机西兰花2颗装', '', 6.90, 4, 27.60, 5, 'PKP025', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 10 HOUR + INTERVAL 30 MINUTE, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 10 HOUR + INTERVAL 35 MINUTE),
(26, 'ORD026', 9, 5, 11, '鲜活大闸蟹4两公蟹8只', '', 128.00, 1, 128.00, 2, '', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 11 HOUR + INTERVAL 45 MINUTE, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 11 HOUR + INTERVAL 50 MINUTE),
(27, 'ORD027', 10, 6, 20, '蒙牛纯牛奶250ml*24盒', '', 39.90, 2, 79.80, 5, 'PKP027', '幸福家园小区北门便利店', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR + INTERVAL 5 MINUTE),
(28, 'ORD028', 11, 7, 17, '鲜猪五花肉500g', '', 15.90, 3, 47.70, 5, 'PKP028', '和谐小区中心广场快递柜旁', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 15 HOUR + INTERVAL 30 MINUTE, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 15 HOUR + INTERVAL 35 MINUTE),
(29, 'ORD029', 12, 5, 4, '云南蓝莓125g*4盒', '', 29.90, 1, 29.90, 1, '', '阳光花园小区东门物业旁', DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 16 HOUR + INTERVAL 20 MINUTE, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 16 HOUR + INTERVAL 25 MINUTE),
-- 今天：5单
(30, 'ORD030', 13, 6, 3, '山东烟台红富士苹果5斤', '', 18.90, 2, 37.80, 2, '', '幸福家园小区北门便利店', CURDATE() + INTERVAL 8 HOUR + INTERVAL 10 MINUTE, CURDATE() + INTERVAL 8 HOUR + INTERVAL 15 MINUTE),
(31, 'ORD031', 14, 7, 12, '冷冻大虾仁500g', '', 35.90, 2, 71.80, 4, 'PKP031', '和谐小区中心广场快递柜旁', CURDATE() + INTERVAL 9 HOUR + INTERVAL 30 MINUTE, CURDATE() + INTERVAL 9 HOUR + INTERVAL 35 MINUTE),
(32, 'ORD032', 15, 5, 8, '本地番茄500g', '', 3.90, 6, 23.40, 5, 'PKP032', '阳光花园小区东门物业旁', CURDATE() + INTERVAL 10 HOUR, CURDATE() + INTERVAL 10 HOUR + INTERVAL 5 MINUTE),
(33, 'ORD033', 8, 6, 19, '金龙鱼花生油5L', '', 69.90, 1, 69.90, 0, '', '幸福家园小区北门便利店', CURDATE() + INTERVAL 10 HOUR + INTERVAL 40 MINUTE, NULL),
(34, 'ORD034', 9, 7, 13, '挪威三文鱼刺身200g', '', 55.90, 1, 55.90, 2, '', '和谐小区中心广场快递柜旁', CURDATE() + INTERVAL 11 HOUR + INTERVAL 15 MINUTE, CURDATE() + INTERVAL 11 HOUR + INTERVAL 20 MINUTE);

-- 拼团活动数据
INSERT INTO `group_activity` (`id`, `goods_id`, `required_num`, `current_num`, `status`, `expire_time`, `create_time`) VALUES
(1, 1, 2, 2, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 10 HOUR, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 10 HOUR),
(2, 8, 2, 2, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY) + INTERVAL 15 HOUR, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 15 HOUR),
(3, 11, 2, 1, 0, CURDATE() + INTERVAL 14 HOUR, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR),
(4, 4, 2, 1, 0, CURDATE() + INTERVAL 1 DAY + INTERVAL 9 HOUR, CURDATE() + INTERVAL 9 HOUR),
(5, 2, 2, 1, 0, CURDATE() + INTERVAL 1 DAY + INTERVAL 10 HOUR, CURDATE() + INTERVAL 10 HOUR);

-- 收藏数据
INSERT INTO `user_collection` (`user_id`, `goods_id`) VALUES
(8, 1), (8, 3), (8, 11), (8, 13),
(9, 2), (9, 6), (9, 20),
(10, 4), (10, 8), (10, 15),
(11, 7), (11, 18), (11, 16),
(12, 5), (12, 12), (12, 17),
(13, 9), (13, 14), (13, 19),
(16, 1), (16, 6), (17, 3), (17, 11),
(18, 2), (18, 8), (19, 5), (19, 20);

-- 广告数据
INSERT INTO `advertisement` (`title`, `image`, `sort_order`, `status`) VALUES
('新用户首单立减', '', 1, 1),
('水果季大促销', '', 2, 1),
('海鲜专场满减活动', '', 3, 1),
('春季蔬菜特惠', '', 4, 1);

-- 公告数据
INSERT INTO `notice` (`title`, `content`, `status`) VALUES
('平台上线公告', '欢迎使用保定市莲池区社区团购平台！我们致力于为莲池区居民提供便捷、优惠的团购服务。', 1),
('配送时间调整通知', '自即日起，每日配送时间调整为上午9:00-12:00，下午14:00-18:00，请各位团长注意安排提货。', 1),
('春季水果上新', '春季新品水果已上架，包括云南蓝莓、海南芒果等多款当季水果，欢迎选购！', 1),
('清明节放假通知', '清明节期间（4月4日-4月6日）平台正常运营，但配送可能有所延迟，请提前下单。', 1),
('招募团长公告', '平台正在招募社区团长，佣金比例最高可达12%，欢迎有意者提交入驻申请！', 1);

-- 佣金记录
INSERT INTO `commission_record` (`leader_id`, `order_id`, `order_no`, `amount`, `status`, `create_time`) VALUES
(5, 1, 'ORD001', 3.98, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 10 HOUR + INTERVAL 25 MINUTE),
(5, 2, 'ORD002', 2.07, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 11 HOUR + INTERVAL 8 MINUTE),
(6, 3, 'ORD003', 10.24, 0, DATE_SUB(CURDATE(), INTERVAL 6 DAY) + INTERVAL 14 HOUR + INTERVAL 32 MINUTE),
(6, 4, 'ORD004', 4.78, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 9 HOUR + INTERVAL 18 MINUTE),
(7, 5, 'ORD005', 3.99, 0, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 10 HOUR + INTERVAL 45 MINUTE),
(7, 6, 'ORD006', 1.95, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY) + INTERVAL 15 HOUR + INTERVAL 22 MINUTE),
(5, 14, 'ORD014', 6.99, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY) + INTERVAL 9 HOUR + INTERVAL 50 MINUTE),
(5, 23, 'ORD023', 7.98, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 8 HOUR + INTERVAL 25 MINUTE),
(7, 25, 'ORD025', 2.76, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY) + INTERVAL 10 HOUR + INTERVAL 35 MINUTE),
(5, 32, 'ORD032', 2.34, 0, CURDATE() + INTERVAL 10 HOUR + INTERVAL 5 MINUTE);

-- 售后记录
INSERT INTO `after_sale` (`order_id`, `order_no`, `user_id`, `type`, `reason`, `amount`, `status`) VALUES
(13, 'ORD013', 12, 1, '商品有异味，疑似不新鲜', 31.80, 0);

-- 消息通知
INSERT INTO `message` (`user_id`, `title`, `content`, `type`, `is_read`) VALUES
(5, '新订单通知', '您有一个新订单ORD032，请注意查看', 2, 0),
(5, '平台公告', '春季水果上新，多款当季水果已上架', 1, 1),
(6, '提货提醒', '用户小刚已完成订单ORD003提货', 3, 0),
(7, '新订单通知', '您有一个新订单ORD034，请注意查看', 2, 1),
(8, '订单状态更新', '您的订单ORD026已发货，请注意查收', 2, 0),
(12, '退款进度', '您的售后申请正在处理中，请耐心等待', 2, 0);
