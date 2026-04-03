# Item Service ID类型更改说明

## 更改内容

将Item的ID从 `String (UUID)` 改为 `Long (自增)`

## 修改的文件

### 1. Entity层
- **ItemBasic.java** - ID从String改为Long，使用IDENTITY自增策略
  ```java
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  ```

- **ItemDetail.java** - ID从String改为Long（与MySQL保持一致）
  ```java
  @Id
  private Long id;  // 与MySQL中的ItemBasic使用相同的ID
  ```

### 2. Repository层
- **ItemBasicRepository.java** - 泛型参数从`JpaRepository<ItemBasic, String>`改为`JpaRepository<ItemBasic, Long>`
- **ItemDetailRepository.java** - 泛型参数从`MongoRepository<ItemDetail, String>`改为`MongoRepository<ItemDetail, Long>`

### 3. DTO层
- **ItemResponse.java** - id字段从String改为Long
  ```java
  private Long id;
  ```

### 4. Service层
- **ItemService.java** - 所有方法参数从String id改为Long id
  - `getItemById(Long id)`
  - `updateItem(Long id, ItemRequest request)`
  - `deleteItem(Long id)`
  - `updateInventory(Long itemId, InventoryUpdateRequest request)`
  - `publishInventoryEvent(Long itemId, ...)`

### 5. Controller层
- **ItemController.java** - 所有@PathVariable从String id改为Long id
  - `getItem(@PathVariable Long id)`
  - `updateItem(@PathVariable Long id, ...)`
  - `deleteItem(@PathVariable Long id)`
  - `updateInventory(@PathVariable Long id, ...)`

### 6. Common模块
- **InventoryEvent.java** - itemId字段从String改为Long
  ```java
  private Long itemId;
  ```

## 数据库影响

### MySQL表结构变化
```sql
-- 之前
id VARCHAR(36) PRIMARY KEY

-- 现在
id BIGINT AUTO_INCREMENT PRIMARY KEY
```

### MongoDB集合变化
```javascript
// 之前
{ "_id": "abc-123-uuid-456", ... }

// 现在  
{ "_id": 1, ... }
{ "_id": 2, ... }
```

## API调用变化

### 之前（UUID）
```bash
GET /api/items/abc-123-uuid-456
PUT /api/items/abc-123-uuid-456
DELETE /api/items/abc-123-uuid-456
```

### 现在（自增Long）
```bash
GET /api/items/1
PUT /api/items/2
DELETE /api/items/3
```

## 优势

✅ **URL更简洁** - `/api/items/1` 比 `/api/items/abc-123-uuid-456` 更友好  
✅ **性能更好** - Long类型索引查询比字符串快  
✅ **节省存储** - BIGINT(8字节) < VARCHAR(36字节)  
✅ **符合习惯** - 大多数API使用数字ID  

## 注意事项

⚠️ **ID可预测性** - 自增ID可以被猜测，如需安全性考虑可在业务层添加权限控制  
⚠️ **分布式场景** - 如果未来需要分布式部署，自增ID可能需要改为分布式ID生成策略  
⚠️ **数据迁移** - 如果已有UUID数据，需要数据迁移脚本  

## 测试文件

旧的测试文件 `ItemServiceTest.java` 需要重写，因为：
- 引用了已删除的 `Item` 类
- 引用了已删除的 `ItemRepository` 接口
- 使用了String类型的ID

建议：
1. 删除旧测试或
2. 重写测试使用新的 `ItemBasic`、`ItemDetail` 和 Long类型ID

## 兼容性

**不向后兼容** - 此更改会影响：
- 所有使用Item ID的外部系统
- Order Service（需要更新关联字段）
- 已存在的数据库数据

建议在开发环境验证后再部署。
