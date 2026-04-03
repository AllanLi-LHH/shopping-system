# Item Service 测试文档

## 测试概述

使用 **JUnit 5** 和 **Mockito** 框架为Item Service编写的单元测试。

## 测试文件
   - 数据库: item_db（自动创建）

2. **MongoDB运行中**
   - 地址: mongodb:27017
   - 数据库: item_detail_db

3. **启动Item Service**
   ```bash
   cd item-service
   mvn spring-boot:run
   ```

## API测试示例

### 1. 创建商品（测试双写）

```bash
POST http://localhost:8082/api/items
Content-Type: application/json

{
  "name": "iPhone 15 Pro",
  "unitPrice": 999.99,
  "upc": "APP-IP15-001",
  "category": "Electronics",
  "availableQuantity": 100,
  "description": "最新款iPhone 15 Pro，搭载A17 Pro芯片，钛金属边框设计",
  "imageUrls": [
    "https://example.com/iphone15-1.jpg",
    "https://example.com/iphone15-2.jpg"
  ],
  "metadata": {
    "屏幕尺寸": "6.7英寸",
    "处理器": "A17 Pro",
    "内存": "8GB",
    "存储": "256GB",
    "颜色": "深空黑"
  }
}
```

**预期结果**：
- ✅ MySQL `items` 表插入一条记录（基本信息）
- ✅ MongoDB `item_details` 集合插入一条文档（详细信息）
- ✅ 两者使用相同的ID

### 2. 验证MySQL数据

连接到MySQL并查询：
```sql
USE item_db;

-- 查看商品基本信息
SELECT id, name, unit_price, category, available_quantity 
FROM items;

-- 查看表结构
DESCRIBE items;
```

### 3. 验证MongoDB数据

使用MongoDB客户端：
```javascript
use item_detail_db

// 查看商品详细信息
db.item_details.find().pretty()

// 查看特定商品
db.item_details.findOne({"_id": "your-item-id"})
```

### 4. 查询商品（测试双读）

```bash
GET http://localhost:8082/api/items/{id}
```

**预期结果**：返回合并后的完整数据
```json
{
  "status": "success",
  "data": {
    "id": "abc-123",
    "name": "iPhone 15 Pro",
    "unitPrice": 999.99,
    "category": "Electronics",
    "availableQuantity": 100,
    "description": "最新款iPhone 15 Pro...",
    "imageUrls": ["..."],
    "metadata": {
      "屏幕尺寸": "6.7英寸",
      ...
    }
  }
}
```

### 5. 更新库存（仅MySQL）

```bash
PUT http://localhost:8082/api/items/{id}/inventory
Content-Type: application/json

{
  "operation": "RESERVE",
  "quantity": 10,
  "orderId": "order-123"
}
```

**验证**：
- MySQL中 `available_quantity` 减少10
- MongoDB不受影响

### 6. 更新商品详情（双写）

```bash
PUT http://localhost:8082/api/items/{id}
Content-Type: application/json

{
  "name": "iPhone 15 Pro Max",
  "unitPrice": 1199.99,
  "description": "更新后的描述信息",
  "metadata": {
    "屏幕尺寸": "6.9英寸"
  }
}
```

**验证**：
- MySQL中 `name` 和 `unit_price` 更新
- MongoDB中 `description` 和 `metadata` 更新

### 7. 删除商品（双删）

```bash
DELETE http://localhost:8082/api/items/{id}
```

**验证**：
- MySQL记录被删除
- MongoDB文档被删除

## 数据一致性测试

### 测试场景1：MySQL成功，MongoDB失败

1. 暂停MongoDB服务
2. 尝试创建商品
3. **预期**：整个事务失败（如果在事务内）

### 测试场景2：ID关联验证

```bash
# 创建商品后，记录返回的ID
POST /api/items
-> 返回 id: "abc-123"

# 在MySQL中查询
SELECT * FROM items WHERE id = 'abc-123';

# 在MongoDB中查询
db.item_details.findOne({"_id": "abc-123"})

# 两者ID应该完全一致
```

## 使用Postman测试

导入项目根目录的 `Ecommerce-API.postman_collection.json`，包含所有Item Service的API测试。

## Swagger UI测试

访问：http://localhost:8082/swagger-ui.html

可以直观地测试所有API接口。

## 性能测试

### 测试查询性能
```bash
# 创建100个商品
for i in {1..100}; do
  curl -X POST http://localhost:8082/api/items \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"Product $i\", ...}"
done

# 测试查询速度
time curl http://localhost:8082/api/items
```

## 故障恢复测试

1. **MySQL宕机恢复**
   - 停止MySQL -> 启动服务报错
   - 恢复MySQL -> 服务正常

2. **MongoDB宕机恢复**
   - 停止MongoDB -> 详细信息返回null
   - 恢复MongoDB -> 完整信息恢复

## 常见问题

**Q: 为什么有些商品没有description？**  
A: 可能MongoDB写入失败，可以通过日志查看错误信息。

**Q: 两个数据库的ID不一致怎么办？**  
A: 这是严重的数据一致性问题，需要使用数据同步工具修复。

**Q: 如何批量同步数据？**  
A: 可以编写脚本从MySQL读取所有ID，然后查询MongoDB确认是否存在对应文档。
