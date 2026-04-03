package com.ecommerce.account.service;

import com.ecommerce.account.dto.AccountRequest;
import com.ecommerce.account.dto.AccountResponse;
import com.ecommerce.account.dto.LoginRequest;
import com.ecommerce.account.dto.LoginResponse;
import com.ecommerce.account.dto.PaymentMethodDTO;
import com.ecommerce.account.entity.Account;
import com.ecommerce.account.entity.PaymentMethod;
import com.ecommerce.account.repository.AccountRepository;
import com.ecommerce.account.security.JwtTokenProvider;
import com.ecommerce.account.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account testAccount;
    private AccountRequest testAccountRequest;
    private PaymentMethodDTO testPaymentMethodDTO;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testPaymentMethodDTO = PaymentMethodDTO.builder()
                .cardType("VISA")
                .cardNumber("4532123456789012")
                .cardHolderName("John Doe")
                .expiryDate("12/25")
                .build();

        testAccountRequest = AccountRequest.builder()
                .email("test@example.com")
                .username("testuser")
                .password("password123")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .paymentMethod(testPaymentMethodDTO)
                .build();

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .cardType("VISA")
                .cardNumber("4532123456789012")
                .cardHolderName("John Doe")
                .expiryDate("12/25")
                .build();

        testAccount = Account.builder()
                .id(1L)
                .email("test@example.com")
                .username("testuser")
                .password("encodedPassword")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .paymentMethod(paymentMethod)
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup ModelMapper mock behavior (lenient for tests that don't use it)
        lenient().when(modelMapper.map(any(Account.class), eq(AccountResponse.class))).thenAnswer(invocation -> {
            Account acc = invocation.getArgument(0);
            AccountResponse.AccountResponseBuilder builder = AccountResponse.builder()
                    .id(acc.getId())
                    .email(acc.getEmail())
                    .username(acc.getUsername())
                    .shippingAddress(acc.getShippingAddress())
                    .billingAddress(acc.getBillingAddress())
                    .role(acc.getRole())
                    .createdAt(acc.getCreatedAt())
                    .updatedAt(acc.getUpdatedAt());
            
            if (acc.getPaymentMethod() != null) {
                PaymentMethodDTO paymentDTO = PaymentMethodDTO.builder()
                        .cardType(acc.getPaymentMethod().getCardType())
                        .cardNumber("****" + acc.getPaymentMethod().getCardNumber().substring(acc.getPaymentMethod().getCardNumber().length() - 4))
                        .cardHolderName(acc.getPaymentMethod().getCardHolderName())
                        .expiryDate(acc.getPaymentMethod().getExpiryDate())
                        .build();
                builder.paymentMethod(paymentDTO);
            }
            
            return builder.build();
        });
    }

    @Test
    void createAccount_Success() {
        // Given
        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        // When
        AccountResponse response = accountService.createAccount(testAccountRequest);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("testuser", response.getUsername());
        assertEquals("123 Test St", response.getShippingAddress());
        assertNotNull(response.getPaymentMethod());
        assertEquals("****9012", response.getPaymentMethod().getCardNumber()); // Masked

        verify(accountRepository, times(1)).existsByEmail("test@example.com");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void createAccount_EmailAlreadyExists_ThrowsException() {
        // Given
        when(accountRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.createAccount(testAccountRequest);
        });

        assertEquals("Email already exists", exception.getMessage());
        verify(accountRepository, times(1)).existsByEmail("test@example.com");
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void login_Success() {
        // Given
        LoginRequest loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtTokenProvider.generateToken(any(Account.class))).thenReturn("jwt-token-123");

        // When
        LoginResponse response = accountService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token-123", response.getToken());
        assertEquals(1L, response.getUserId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("testuser", response.getUsername());

        verify(accountRepository, times(1)).findByEmail("test@example.com");
        verify(passwordEncoder, times(1)).matches("password123", "encodedPassword");
        verify(jwtTokenProvider, times(1)).generateToken(testAccount);
    }

    @Test
    void login_InvalidEmail_ThrowsException() {
        // Given
        LoginRequest loginRequest = LoginRequest.builder()
                .email("wrong@example.com")
                .password("password123")
                .build();

        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.login(loginRequest);
        });

        assertEquals("Invalid email or password", exception.getMessage());
        verify(accountRepository, times(1)).findByEmail("wrong@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        // Given
        LoginRequest loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("wrongpassword")
                .build();

        when(accountRepository.findByEmail(anyString())).thenReturn(Optional.of(testAccount));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.login(loginRequest);
        });

        assertEquals("Invalid email or password", exception.getMessage());
        verify(passwordEncoder, times(1)).matches("wrongpassword", "encodedPassword");
        verify(jwtTokenProvider, never()).generateToken(any(Account.class));
    }

    @Test
    void getAccountById_Success() {
        // Given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        // When
        AccountResponse response = accountService.getAccountById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("testuser", response.getUsername());

        verify(accountRepository, times(1)).findById(1L);
    }

    @Test
    void getAccountById_NotFound_ThrowsException() {
        // Given
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.getAccountById(999L);
        });

        assertEquals("Account not found", exception.getMessage());
        verify(accountRepository, times(1)).findById(999L);
    }

    @Test
    void updateAccount_Success() {
        // Given
        AccountRequest updateRequest = AccountRequest.builder()
                .username("updateduser")
                .shippingAddress("456 New St")
                .billingAddress("789 New Ave")
                .build();

        Account updatedAccount = Account.builder()
                .id(1L)
                .email("test@example.com")
                .username("updateduser")
                .password("encodedPassword")
                .shippingAddress("456 New St")
                .billingAddress("789 New Ave")
                .role("USER")
                .createdAt(testAccount.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(updatedAccount);

        // When
        AccountResponse response = accountService.updateAccount(1L, updateRequest);

        // Then
        assertNotNull(response);
        assertEquals("updateduser", response.getUsername());
        assertEquals("456 New St", response.getShippingAddress());
        assertEquals("789 New Ave", response.getBillingAddress());

        verify(accountRepository, times(1)).findById(1L);
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void updateAccount_WithPaymentMethod_Success() {
        // Given
        PaymentMethodDTO newPaymentMethod = PaymentMethodDTO.builder()
                .cardType("MASTERCARD")
                .cardNumber("5555555555554444")
                .cardHolderName("Jane Doe")
                .expiryDate("06/26")
                .build();

        AccountRequest updateRequest = AccountRequest.builder()
                .paymentMethod(newPaymentMethod)
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        AccountResponse response = accountService.updateAccount(1L, updateRequest);

        // Then
        assertNotNull(response);
        assertNotNull(response.getPaymentMethod());
        assertEquals("MASTERCARD", response.getPaymentMethod().getCardType());
        assertEquals("****4444", response.getPaymentMethod().getCardNumber()); // Masked

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void updateAccount_NotFound_ThrowsException() {
        // Given
        AccountRequest updateRequest = AccountRequest.builder()
                .username("updateduser")
                .build();

        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            accountService.updateAccount(999L, updateRequest);
        });

        assertEquals("Account not found", exception.getMessage());
        verify(accountRepository, times(1)).findById(999L);
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void createAccount_WithoutPaymentMethod_Success() {
        // Given
        AccountRequest requestWithoutPayment = AccountRequest.builder()
                .email("test2@example.com")
                .username("testuser2")
                .password("password123")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .build();

        Account accountWithoutPayment = Account.builder()
                .id(2L)
                .email("test2@example.com")
                .username("testuser2")
                .password("encodedPassword")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountRepository.save(any(Account.class))).thenReturn(accountWithoutPayment);

        // When
        AccountResponse response = accountService.createAccount(requestWithoutPayment);

        // Then
        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertNull(response.getPaymentMethod());

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void cardNumberMasking_WorksCorrectly() {
        // Given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        // When
        AccountResponse response = accountService.getAccountById(1L);

        // Then
        assertNotNull(response.getPaymentMethod());
        assertEquals("****9012", response.getPaymentMethod().getCardNumber());
        
        // Original card number should not be exposed
        assertNotEquals("4532123456789012", response.getPaymentMethod().getCardNumber());
    }

    @Test
    void createAccount_WithDefaultRole_Success() {
        // Given - request without role
        AccountRequest requestWithoutRole = AccountRequest.builder()
                .email("user@example.com")
                .username("normaluser")
                .password("password123")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .build();

        Account accountWithDefaultRole = Account.builder()
                .id(3L)
                .email("user@example.com")
                .username("normaluser")
                .password("encodedPassword")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountRepository.save(any(Account.class))).thenReturn(accountWithDefaultRole);

        // When
        AccountResponse response = accountService.createAccount(requestWithoutRole);

        // Then
        assertNotNull(response);
        assertEquals("USER", response.getRole());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void createAccount_WithCustomRole_Success() {
        // Given - request with ADMIN role
        AccountRequest requestWithAdminRole = AccountRequest.builder()
                .email("admin@example.com")
                .username("adminuser")
                .password("password123")
                .shippingAddress("123 Admin St")
                .billingAddress("123 Admin St")
                .role("ADMIN")
                .build();

        Account adminAccount = Account.builder()
                .id(4L)
                .email("admin@example.com")
                .username("adminuser")
                .password("encodedPassword")
                .shippingAddress("123 Admin St")
                .billingAddress("123 Admin St")
                .role("ADMIN")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountRepository.save(any(Account.class))).thenReturn(adminAccount);

        // When
        AccountResponse response = accountService.createAccount(requestWithAdminRole);

        // Then
        assertNotNull(response);
        assertEquals("ADMIN", response.getRole());
        assertEquals("admin@example.com", response.getEmail());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void createAccount_WithSellerRole_Success() {
        // Given - request with SELLER role
        AccountRequest requestWithSellerRole = AccountRequest.builder()
                .email("seller@example.com")
                .username("selleruser")
                .password("password123")
                .role("SELLER")
                .build();

        Account sellerAccount = Account.builder()
                .id(5L)
                .email("seller@example.com")
                .username("selleruser")
                .password("encodedPassword")
                .role("SELLER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountRepository.save(any(Account.class))).thenReturn(sellerAccount);

        // When
        AccountResponse response = accountService.createAccount(requestWithSellerRole);

        // Then
        assertNotNull(response);
        assertEquals("SELLER", response.getRole());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void createAccount_RoleNullDefaultsToUser_Success() {
        // Given - explicitly set role to null
        AccountRequest requestWithNullRole = AccountRequest.builder()
                .email("nullrole@example.com")
                .username("nullroleuser")
                .password("password123")
                .role(null)
                .build();

        Account accountWithDefaultRole = Account.builder()
                .id(6L)
                .email("nullrole@example.com")
                .username("nullroleuser")
                .password("encodedPassword")
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(accountRepository.save(any(Account.class))).thenReturn(accountWithDefaultRole);

        // When
        AccountResponse response = accountService.createAccount(requestWithNullRole);

        // Then
        assertNotNull(response);
        assertEquals("USER", response.getRole());
        verify(accountRepository, times(1)).save(any(Account.class));
    }
}
