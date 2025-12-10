CREATE TABLE `arthas_session` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` varchar(64) NOT NULL COMMENT '会话ID',
  `pid` varchar(20) NOT NULL COMMENT '目标进程PID',
  `client_ip` varchar(32) DEFAULT NULL COMMENT '连接客户端IP',
  `create_time` bigint(13) NOT NULL COMMENT '会话创建时间',
  `update_time` bigint(13) NOT NULL COMMENT '会话更新时间',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '会话状态 1:活跃 0:关闭',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注信息',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_session_id` (`session_id`),
  KEY `idx_pid` (`pid`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Arthas会话管理表';
