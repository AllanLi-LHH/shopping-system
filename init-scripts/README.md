# 数据库初始化脚本

本目录包含所有数据库的初始化脚本。

## 文件列表

### MySQL
- **mysql-account-init.sql** - Account Service数据库初始化
  - 数据库: `account_db`
  - 表: `accounts`
  - 包含示例用户数据

- **mysql-item-init.sql** - Item Service数据库初始化
  - 数据库: `item_db`
  - 表: `items` (基本属性)
  - 包含示例商品数据
  - ⚠️ 详细属性存储在MongoDB的`item_detail_db`

### MongoDB
- **mongodb-item-init.js** - Item Service详细属性数据库初始化
  - 数据库: `item_detail_db`
  - 集合: `item_details`
  - 包含10个示例商品详细信息
  - ⚠️ _id必须与MySQL的items.id一致

### Cassandra
- **cassandra-init.cql** - Order Service数据库初始化
  - Keyspace: `order_keyspace`
  - UDT: `order_item`
  - 表: `orders`

## 使用方法

### 方式一：自动初始化（推荐）

项目配置了JPA自动建表，启动服务时会自动创建表结构：

```yaml
# application.yml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # 自动创建/更新表
```

**优点**：
- 无需手动执行SQL
- 表结构与实体类自动同步
- 开发环境便捷

**缺点**：
- 生产环境不推荐使用
- 无法预填充示例数据

### 方式二：手动执行SQL

适用于生产环境或需要预填充数据的场景。

#### 1. MySQL

**通过命令行**:
```bash
# 连接到MySQL
mysql -h 38.55.129.239 -P 3306 -u root -p

# 执行Account Service初始化
source /path/to/init-scripts/mysql-account-init.sql;

# 执行Item Service初始化
source /path/to/init-scripts/mysql-item-init.sql;
```

**通过MySQL Workbench**:
1. 连接到 `38.55.129.239:3306`
2. 打开SQL文件
3. 执行脚本

**验证**:
```sql
USE account_db;
SELECT * FROM accounts;

USE item_db;
SELECT * FROM items;
```

#### 2. MongoDB

**通过mongosh执行脚本**:
```bash
# 连接到MongoDB
mongosh "mongodb://root:MyStrongPassword123!@38.55.129.239:27017/admin"

# 执行初始化脚本
load("/path/to/init-scripts/mongodb-item-init.js")
```

**或逐步执行**:
```javascript
// 连接MongoDB
mongosh "mongodb://root:MyStrongPassword123!@38.55.129.239:27017/admin"

// 切换数据库
use item_detail_db

// 执行初始化（创建集合、索引、插入数据）
// 查看 mongodb-item-init.js 获取完整脚本

// 验证
db.item_details.find().pretty()
db.item_details.countDocuments()  // 应该返回10
```

**验证ID同步**:
```javascript
// 查询ID为1的商品详情
db.item_details.findOne({_id: NumberLong(1)})

// 列出所有ID
db.item_details.find({}, {_id: 1, "metadata.brand": 1, "metadata.model": 1})
```

**重要**: MongoDB的`_id`字段必须与MySQL的`items.id`保持一致！

#### 3. Cassandra

```bash
# 连接到Cassandra
cqlsh 38.55.129.239 9042 -u cassandra -p cassandra

# 执行初始化脚本
SOURCE '/path/to/init-scripts/cassandra-init.cql';

# 验证
DESCRIBE KEYSPACE order_keyspace;
DESCRIBE TABLE order_keyspace.orders;
SELECT * FROM order_keyspace.orders;
```

## 数据库配置

### MySQL
```yaml
spring:
  datasource:
    url: jdbc:mysql://38.55.129.239:3306/{database}?createDatabaseIfNotExist=true
    username: root
    password: MyStrongPassword123!
```

使用的数据库：
- `account_db` - Account Service
- `item_db` - Item Service

### MongoDB
```yaml
spring:
  data:
    mongodb:
      host: 38.55.129.239
      port: 27017
      database: item_detail_db
      username: root
      password: MyStrongPassword123!
      authentication-database: admin
```

### Cassandra
```yaml
spring:
  cassandra:
    contact-points: 38.55.129.239
    port: 9042
    keyspace-name: order_keyspace
    username: cassandra
    password: cassandra
```

## 表结构说明

### accounts (MySQL)
- **id**: BIGINT, 自增主键
- **email**: VARCHAR(255), 唯一索引
- **username**: VARCHAR(255)
- **password**: VARCHAR(255), BCrypt加密
- **role**: VARCHAR(50), 默认'USER'
- 支付信息嵌入字段
- 时间戳字段

### items (MySQL)
- **id**: BIGINT, 自增主键
- **name**: VARCHAR(255), 索引
- **unit_price**: DECIMAL(10,2)
- **upc**: VARCHAR(50), 唯一索引
- **category**: VARCHAR(100), 索引
- **available_quantity**: INT, 可用库存
- **reserved_quantity**: INT, 预留库存
- 时间戳字段

### item_details (MongoDB)
- **_id**: Long, 与items.id同步
- **description**: String, 详细描述
- **imageUrls**: Array, 图片URL列表
- **metadata**: Object, 扩展属性
- 时间戳字段

### orders (Cassandra)
- **id**: text, UUID主键
- **user_id**: bigint, 用户ID索引
- **status**: text, 订单状态索引
- **total_amount**: decimal
- **items**: list<frozen<order_item>>
- 地址字段
- 时间戳字段

## 示例数据

SQL文件中包含示例数据：

**Account Service**:
- admin@example.com / password123 (ADMIN)
- user@example.com / password123 (USER)

**Item Service**:
- 10个示例商品（iPhone, MacBook, AirPods等）
- 不同类别和价格

## 生产环境建议

1. **禁用自动建表**:
   ```yaml
   spring:
     jpa:
       hibernate:
         ddl-auto: validate  # 或 none
   ```

2. **使用迁移工具**:
   - Flyway
   - Liquibase

3. **备份策略**:
   - 定期备份MySQL数据
   - MongoDB副本集
   - Cassandra快照

4. **安全考虑**:
   - 修改默认密码
   - 使用环境变量存储凭据
   - 启用SSL/TLS连接

## 清理脚本

如需重置数据库：

```sql
-- MySQL
DROP DATABASE IF EXISTS account_db;
DROP DATABASE IF EXISTS item_db;

-- MongoDB
use item_detail_db
db.dropDatabase()

-- Cassandra
DROP KEYSPACE IF EXISTS order_keyspace;
```

然后重新执行初始化脚本。
