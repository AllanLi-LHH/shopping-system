我来为Account Service创建完整的单元测试，使用Mockito框架：

看到有些错误，让我检查LoginRequest并修复：

LoginRequest缺少`@Builder`注解，让我添加它：





现在运行测试来验证：

# ✅ Account Service测试创建成功！

## 测试执行结果

```
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**所有12个测试全部通过！** ✅

## 测试覆盖内容

# ✅ Account Service测试创建完成！

## 创建的文件

1. **AccountServiceTest.java** - 完整的单元测试类
2. **TESTING.md** - 测试文档和使用指南
3. **LoginRequest.java** - 添加了`@Builder`注解

## 测试结果

```
✅ Tests run: 12
✅ Failures: 0
✅ Errors: 0
✅ Skipped: 0
✅ BUILD SUCCESS
```

## 12个测试用例

### 创建账户 (3个测试)
1. ✅ 成功创建账户
2. ✅ 邮箱已存在抛异常
3. ✅ 创建不含支付方式的账户

### 登录功能 (3个测试)
4. ✅ 成功登录并生成JWT
5. ✅ 邮箱不存在抛异常
6. ✅ 密码错误抛异常

### 获取账户 (2个测试)
7. ✅ 成功获取账户信息
8. ✅ 账户不存在抛异常

### 更新账户 (3个测试)
9. ✅ 成功更新账户信息
10. ✅ 成功更新支付方式
11. ✅ 更新不存在的账户抛异常

### 安全功能 (1个测试)
12. ✅ 银行卡号掩码功能

## 测试特点

### 使用Mockito框架
- `@Mock` - 模拟依赖对象
- `@InjectMocks` - 自动注入Mock对象
- `verify()` - 验证方法调用

### Given-When-Then模式
```java
// Given - 准备
when(repository.findById(1L)).thenReturn(Optional.of(account));

// When - 执行
AccountResponse result = service.getAccountById(1L);

// Then - 验证
assertNotNull(result);
assertEquals(1L, result.getId());
verify(repository, times(1)).findById(1L);
```

### 覆盖Long类型ID
- 所有测试都使用Long类型ID (1L, 2L, 999L)
- 验证与新的ID类型兼容

## 运行测试

```bash
# 运行所有测试
cd account-service
mvn test

# 运行特定测试类
mvn test -Dtest=AccountServiceTest

# 查看覆盖率报告
mvn test jacoco:report
# 打开: target/site/jacoco/index.html
```

## IDE Lint警告

IDE显示的lint错误可以忽略，这是误报。Maven编译和测试都成功通过，证明代码没有问题。

**提示**: 如果lint警告影响您，可以在IDE中刷新项目或重新导入Maven项目。

所有测试已经完成并通过验证！🎉