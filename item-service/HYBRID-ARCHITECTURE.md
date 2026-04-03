# Item Service 混合数据库架构说明

## 架构概述

Item Service 采用 **MySQL + MongoDB 混合数据库架构**（Polyglot Persistence），充分利用两种数据库的优势。

## 数据存储策略

### MySQL - 存储核心业务数据
**表名**: `items`  
**Entity**: `ItemBasic.java`

存储字段：
- `id` - 商品唯一标识（UUID）
- `name` - 商品名称
- `unit_price` - 单价（关键业务数据）
- `upc` - 通用产品代码（唯一索引）
- `category` - 商品类别
- `available_quantity` - 可用库存（需要事务保证）
- `reserved_quantity` - 预留库存
- `created_at` / `updated_at` - 时间戳

**选择原因**：
- ✅ 价格和库存需要 ACID 事务保证
- ✅ 支持复杂查询（价格区间、类别筛选）
- ✅ 数据一致性要求高

### MongoDB - 存储扩展属性
**Collection**: `item_details`  
**Document**: `ItemDetail.java`

存储字段：
- `id` - 商品ID（与MySQL使用相同ID关联）
- `description` - 详细描述（富文本）
- `imageUrls` - 图片URL列表
- `metadata` - 灵活属性（Map结构）
- `created_at` / `updated_at` - 时间戳

**选择原因**：
- ✅ 灵活Schema - 不同类别商品属性差异大
- ✅ 高读性能 - 商品详情页高并发读取
- ✅ 文档模型适合存储多媒体内容

## 数据关联方式

两个数据库使用 **相同的ID** 进行关联：

```
MySQL (items表)                    MongoDB (item_details集合)
┌─────────────────────┐           ┌─────────────────────┐
│ id: "abc-123"       │◄─────────►│ id: "abc-123"       │
│ name: "iPhone 15"   │   相同ID   │ description: "..."  │
│ price: 999.99       │           │ imageUrls: [...]    │
│ stock: 100          │           │ metadata: {...}     │
└─────────────────────┘           └─────────────────────┘
```

## 核心业务流程

### 1. 创建商品（双写）
```java
@Transactional
public ItemResponse createItem(ItemRequest request) {
    // 1. 保存到MySQL（自动生成ID）
    ItemBasic basic = itemBasicRepository.save(...);
    
    // 2. 使用相同ID保存到MongoDB
    ItemDetail detail = ItemDetail.builder()
        .id(basic.getId())  // 使用MySQL生成的ID
        .build();
    itemDetailRepository.save(detail);
    
    return mapToResponse(basic, detail);
}
```

### 2. 查询商品（双读）
```java
public ItemResponse getItemById(String id) {
    // 并行读取两个数据库
    ItemBasic basic = itemBasicRepository.findById(id);
    ItemDetail detail = itemDetailRepository.findById(id);
    
    // 合并返回
    return mapToResponse(basic, detail);
}
```

### 3. 更新库存（仅MySQL）
```java
@Transactional
public ItemResponse updateInventory(String itemId, ...) {
    // 库存信息只在MySQL中更新（保证事务一致性）
    ItemBasic item = itemBasicRepository.findById(itemId);
    item.setAvailableQuantity(...);
    itemBasicRepository.save(item);
}
```

### 4. 更新详情（双写）
```java
@Transactional
public ItemResponse updateItem(String id, ItemRequest request) {
    // 基本信息更新MySQL
    ItemBasic basic = itemBasicRepository.findById(id);
    if (request.getName() != null) basic.setName(...);
    itemBasicRepository.save(basic);
    
    // 详细信息更新MongoDB
    ItemDetail detail = itemDetailRepository.findById(id);
    if (request.getDescription() != null) detail.setDescription(...);
    itemDetailRepository.save(detail);
}
```

### 5. 删除商品（双删）
```java
@Transactional
public void deleteItem(String id) {
    itemBasicRepository.deleteById(id);
    itemDetailRepository.deleteById(id);
}
```

## 配置说明

### application.yml
```yaml
spring:
  # MySQL配置
  datasource:
    url: jdbc:mysql://38.55.129.239:3306/item_db
    username: root
    password: MyStrongPassword123!
  
  jpa:
    hibernate:
      ddl-auto: update  # 自动创建表结构
  
  # MongoDB配置
  data:
    mongodb:
      host: mongodb
      port: 27017
      database: item_detail_db
```

### pom.xml
```xml
<!-- MySQL支持 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
</dependency>

<!-- MongoDB支持 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
```

## 数据一致性保证

### 1. 事务控制
- MySQL操作在 `@Transactional` 中执行
- MongoDB不支持跨库事务，但单文档操作是原子的

### 2. 双写策略
- 先写MySQL（主数据源）
- 再写MongoDB（辅助数据）
- MySQL失败则整体回滚
- MongoDB失败需要记录日志并告警

### 3. 补偿机制（建议）
```java
try {
    itemBasicRepository.save(basic);
    itemDetailRepository.save(detail);
} catch (MongoException e) {
    log.error("MongoDB写入失败，需要数据同步: itemId={}", basic.getId());
    // 发送到MQ进行异步重试
}
```

## 性能优化建议

1. **读多写少场景** - 添加Redis缓存层
2. **批量查询优化** - MongoDB查询改为批量获取
3. **异步同步** - 使用Kafka进行数据同步
4. **读写分离** - MySQL主从分离

## 架构优势

✅ **灵活性** - 不同类别商品可以有不同的扩展属性  
✅ **性能** - 核心查询走MySQL索引，详情读取用MongoDB  
✅ **扩展性** - 可以单独扩展MySQL或MongoDB  
✅ **技术展示** - 展示微服务异构数据库能力  

## 真实场景对比

| 公司 | Item存储方案 |
|------|-------------|
| 淘宝 | MySQL主库 + Tair缓存 + 搜索引擎 |
| 京东 | MySQL主库 + MongoDB详情 + ES搜索 |
| 亚马逊 | Aurora + DynamoDB + ES |

**本项目方案与京东类似，是业界成熟的实践。**
