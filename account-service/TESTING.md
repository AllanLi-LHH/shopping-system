# Account Service 测试文档

## 测试概述

使用 **JUnit 5** 和 **Mockito** 框架为Account Service编写的单元测试。

## 测试文件

- `src/test/java/com/ecommerce/account/service/AccountServiceTest.java`

## 测试覆盖

### 1. 创建账户测试 (Create Account)

#### ✅ `createAccount_Success`
- **测试内容**: 成功创建新账户
- **验证点**:
  - 检查email不存在
  - 密码正确加密
  - 账户信息保存成功
  - 银行卡号正确掩码 (****9012)
  - 返回正确的账户信息

#### ✅ `createAccount_EmailAlreadyExists_ThrowsException`
- **测试内容**: 邮箱已存在时抛出异常
- **验证点**:
  - 抛出RuntimeException
  - 异常信息为"Email already exists"
  - 不保存重复账户

#### ✅ `createAccount_WithoutPaymentMethod_Success`
- **测试内容**: 创建不含支付方式的账户
- **验证点**:
  - 成功创建账户
  - paymentMethod为null

### 2. 登录测试 (Login)

#### ✅ `login_Success`
- **测试内容**: 成功登录
- **验证点**:
  - 找到账户
  - 密码验证成功
  - 生成JWT token
  - 返回userId (Long类型)
  - 返回用户信息

#### ✅ `login_InvalidEmail_ThrowsException`
- **测试内容**: 邮箱不存在
- **验证点**:
  - 抛出"Invalid email or password"异常
  - 不进行密码验证
  - 不生成token

#### ✅ `login_InvalidPassword_ThrowsException`
- **测试内容**: 密码错误
- **验证点**:
  - 找到账户
  - 密码验证失败
  - 抛出"Invalid email or password"异常
  - 不生成token

### 3. 获取账户测试 (Get Account)

#### ✅ `getAccountById_Success`
- **测试内容**: 通过ID获取账户
- **验证点**:
  - 使用Long类型ID
  - 返回正确的账户信息
  - 银行卡号掩码

#### ✅ `getAccountById_NotFound_ThrowsException`
- **测试内容**: 账户不存在
- **验证点**:
  - 抛出"Account not found"异常

### 4. 更新账户测试 (Update Account)

#### ✅ `updateAccount_Success`
- **测试内容**: 成功更新账户信息
- **验证点**:
  - 更新username
  - 更新shippingAddress
  - 更新billingAddress
  - 保存更新后的账户

#### ✅ `updateAccount_WithPaymentMethod_Success`
- **测试内容**: 更新支付方式
- **验证点**:
  - 更新payment method
  - 新卡号正确掩码 (****4444)
  - 保存成功

#### ✅ `updateAccount_NotFound_ThrowsException`
- **测试内容**: 更新不存在的账户
- **验证点**:
  - 抛出"Account not found"异常
  - 不执行保存操作

### 5. 安全功能测试 (Security)

#### ✅ `cardNumberMasking_WorksCorrectly`
- **测试内容**: 银行卡号掩码功能
- **验证点**:
  - 只显示后4位 (****9012)
  - 原始卡号不暴露
  - 安全保护敏感信息

## 使用的Mock对象

```java
@Mock
private AccountRepository accountRepository;

@Mock
private PasswordEncoder passwordEncoder;

@Mock
private JwtTokenProvider jwtTokenProvider;

@InjectMocks
private AccountService accountService;
```

## 测试数据

### 测试账户
```java
Account testAccount = Account.builder()
    .id(1L)  // Long类型ID
    .email("test@example.com")
    .username("testuser")
    .password("encodedPassword")
    .shippingAddress("123 Test St")
    .billingAddress("123 Test St")
    .paymentMethod(PaymentMethod.builder()
        .cardType("VISA")
        .cardNumber("4532123456789012")
        .cardHolderName("John Doe")
        .expiryDate("12/25")
        .build())
    .role("USER")
    .build();
```

### 测试请求
```java
AccountRequest testAccountRequest = AccountRequest.builder()
    .email("test@example.com")
    .username("testuser")
    .password("password123")
    .shippingAddress("123 Test St")
    .billingAddress("123 Test St")
    .paymentMethod(PaymentMethodDTO.builder()
        .cardType("VISA")
        .cardNumber("4532123456789012")
        .cardHolderName("John Doe")
        .expiryDate("12/25")
        .build())
    .build();
```

## 运行测试

### 运行所有测试
```bash
cd account-service
mvn test
```

### 运行特定测试
```bash
mvn test -Dtest=AccountServiceTest
```

### 运行特定测试方法
```bash
mvn test -Dtest=AccountServiceTest#createAccount_Success
```

### 查看测试覆盖率
```bash
mvn clean test jacoco:report
# 报告位置: target/site/jacoco/index.html
```

## 测试统计

- **总测试数**: 12
- **成功**: 12 ✅
- **失败**: 0
- **错误**: 0
- **跳过**: 0
- **覆盖率**: 详见jacoco报告

## Mock验证

每个测试都验证了Mock对象的正确调用：

```java
// 验证repository调用次数
verify(accountRepository, times(1)).existsByEmail("test@example.com");
verify(accountRepository, times(1)).save(any(Account.class));

// 验证没有调用
verify(accountRepository, never()).save(any(Account.class));

// 验证密码加密
verify(passwordEncoder, times(1)).encode("password123");

// 验证token生成
verify(jwtTokenProvider, times(1)).generateToken(testAccount);
```

## 测试最佳实践

### 1. Given-When-Then 模式
```java
@Test
void createAccount_Success() {
    // Given - 准备测试数据
    when(accountRepository.existsByEmail(anyString())).thenReturn(false);
    
    // When - 执行测试
    AccountResponse response = accountService.createAccount(testAccountRequest);
    
    // Then - 验证结果
    assertNotNull(response);
    assertEquals("test@example.com", response.getEmail());
}
```

### 2. 测试命名规范
- `methodName_condition_expectedResult`
- 例如: `createAccount_EmailAlreadyExists_ThrowsException`

### 3. Mock行为定义
```java
// 返回值
when(repository.findById(1L)).thenReturn(Optional.of(account));

// 返回参数
when(repository.save(any(Account.class)))
    .thenAnswer(invocation -> invocation.getArgument(0));

// 抛出异常
when(repository.findById(999L))
    .thenThrow(new RuntimeException("Not found"));
```

### 4. 断言验证
```java
// 基本断言
assertNotNull(response);
assertEquals(expected, actual);
assertTrue(condition);

// 异常断言
assertThrows(RuntimeException.class, () -> {
    service.method();
});
```

## 下一步

### 1. 集成测试
创建 `AccountServiceIntegrationTest` 使用真实数据库测试。

### 2. Controller测试
创建 `AccountControllerTest` 测试REST API端点。

### 3. 增加测试场景
- 并发测试
- 边界条件测试
- 性能测试

### 4. 提高覆盖率
- 测试异常情况
- 测试边界值
- 测试空值处理

## 参考资料

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
