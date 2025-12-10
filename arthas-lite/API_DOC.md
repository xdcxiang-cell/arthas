# Arthas Lite API 文档

## 一、项目概述

Arthas Lite 是一个轻量级的 Java 诊断工具，提供线程栈查看和方法耗时跟踪功能，并包含完整的会话管理模块。

## 二、CLI 命令使用

### 1. Thread 命令 - 查看线程栈

```bash
java -jar arthas-lite-3.7.0.jar thread
```

**功能：** 打印所有线程的栈信息和状态统计

### 2. Trace 命令 - 跟踪方法执行耗时

```bash
java -jar arthas-lite-3.7.0.jar trace -c com.alibaba.arthas.lite.test.MathGame -m primeFactors
```

**参数说明：**
- `-c, --class`：要跟踪的类名支持通配符
- `-m, --method`：要跟踪的方法名支持通配符

## 三、会话管理 RESTful API

### 1. 创建会话

**接口地址：** POST /api/session

**请求体：**
```json
{
  "sessionId": "optional-uuid",
  "pid": "12345",
  "clientIp": "127.0.0.1",
  "remark": "test session"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "sessionId": "generated-uuid",
    "pid": "12345",
    "clientIp": "127.0.0.1",
    "createTime": 1765372521000,
    "updateTime": 1765372521000,
    "status": 1,
    "remark": "test session"
  }
}
```

### 2. 查询会话详情

**接口地址：** GET /api/session/{id}

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "sessionId": "generated-uuid",
    "pid": "12345",
    "clientIp": "127.0.0.1",
    "createTime": 1765372521000,
    "updateTime": 1765372521000,
    "status": 1,
    "remark": "test session"
  }
}
```

### 3. 根据会话ID查询

**接口地址：** GET /api/session/sessionId/{sessionId}

### 4. 查询活跃会话列表

**接口地址：** GET /api/session/active

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "sessionId": "uuid-1",
      "pid": "12345",
      "clientIp": "127.0.0.1",
      "status": 1
    },
    {
      "id": 2,
      "sessionId": "uuid-2",
      "pid": "67890",
      "clientIp": "192.168.1.1",
      "status": 1
    }
  ]
}
```

### 5. 更新会话

**接口地址：** PUT /api/session

**请求体：**
```json
{
  "id": 1,
  "pid": "123456",
  "remark": "updated session"
}
```

### 6. 关闭会话

**接口地址：** PUT /api/session/{id}/close

### 7. 删除会话

**接口地址：** DELETE /api/session/{id}

## 四、数据库操作说明

### 1. 建表语句

执行 `src/main/resources/sql/session.sql` 文件创建会话表：

```sql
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
```

### 2. 实体类映射

| 数据库字段 | 实体类属性 | 类型         | 说明           |
|------------|------------|--------------|----------------|
| id         | id         | Long         | 主键ID         |
| session_id | sessionId  | String       | 会话ID         |
| pid        | pid        | String       | 目标进程PID    |
| client_ip  | clientIp   | String       | 客户端IP       |
| create_time| createTime | Long         | 创建时间戳     |
| update_time| updateTime | Long         | 更新时间戳     |
| status     | status     | Integer      | 会话状态       |
| remark     | remark     | String       | 备注信息       |

## 五、技术栈说明

1.  **核心功能：** Java Instrumentation + ASM 字节码增强
2.  **命令行解析：** commons-cli
3.  **日志框架：** log4j
4.  **会话管理：** Spring Boot + MyBatis
5.  **构建工具：** Maven + maven-shade-plugin
