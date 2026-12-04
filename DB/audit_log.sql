-- 增量脚本：操作日志表，不需要重建 MyShop.sql 里的其他表
CREATE TABLE IF NOT EXISTS `operate_log` (
  `log_id` int(11) NOT NULL AUTO_INCREMENT,
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人账号',
  `module` varchar(50) DEFAULT NULL COMMENT '模块',
  `action` varchar(50) DEFAULT NULL COMMENT '动作',
  `detail` varchar(500) DEFAULT NULL COMMENT '详情',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
