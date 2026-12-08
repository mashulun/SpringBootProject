-- 增量脚本：给已有数据库加入“客户信息/客户形象”模块
-- 新库可直接使用 MyShop.sql，本脚本无需执行

CREATE TABLE IF NOT EXISTS `customer` (
  `customer_id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_name` varchar(50) NOT NULL COMMENT '客户姓名',
  `customer_phone` varchar(20) COMMENT '联系电话',
  `customer_email` varchar(100) COMMENT '邮箱',
  `customer_address` varchar(255) COMMENT '地址',
  `customer_avatar` varchar(255) COMMENT '客户形象图片地址',
  `customer_status` int(11) DEFAULT '1' COMMENT '1正常 0停用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`customer_id`)
);

INSERT IGNORE INTO `customer` (`customer_id`, `customer_name`, `customer_phone`, `customer_email`, `customer_address`, `customer_avatar`, `customer_status`, `create_time`) VALUES
(1, '张伟', '13800000001', 'zhangwei@example.com', '北京市朝阳区', '/assets/img/ui-sam.jpg', 1, NOW()),
(2, '李娜', '13800000002', 'lina@example.com', '上海市浦东新区', '/assets/img/ui-zac.jpg', 1, NOW()),
(3, '王强', '13800000003', 'wangqiang@example.com', '广州市天河区', '/assets/img/ui-divya.jpg', 1, NOW());

INSERT IGNORE INTO `operate` (`operate_id`, `operate_name`, `operate_url`) VALUES
(73, '添加客户', '/user/add'),
(74, '修改客户', '/user/update'),
(75, '删除客户', '/user/delete'),
(76, '添加客户执行', '/user/save'),
(77, '修改客户执行', '/user/alter');

INSERT IGNORE INTO `permission` (`permission_id`, `permission_name`, `pid`) VALUES
(54, '添加客户', 9),
(55, '修改客户', 9),
(56, '删除客户', 9);

INSERT IGNORE INTO `permission_operate` (`permission_id`, `operate_id`) VALUES
(54, 73), (55, 74), (56, 75), (54, 76), (55, 77);

INSERT IGNORE INTO `role_permission` (`role_id`, `permission_id`) VALUES
(1, 54), (1, 55), (1, 56);
