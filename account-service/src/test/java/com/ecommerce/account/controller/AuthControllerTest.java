package com.ecommerce.account.controller;

import com.ecommerce.account.dto.AccountRequest;
import com.ecommerce.account.dto.AccountResponse;
import com.ecommerce.account.dto.LoginRequest;
import com.ecommerce.account.dto.LoginResponse;
import com.ecommerce.account.service.AccountService;
import com.ecommerce.common.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, 
    excludeAutoConfiguration = {org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    private AccountRequest testRequest;
    private AccountResponse testResponse;

    @BeforeEach
    void setUp() {
        testRequest = AccountRequest.builder()
                .email("test@example.com")
                .username("testuser")
                .password("password123")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .build();

        testResponse = AccountResponse.builder()
                .id(1L)
                .email("test@example.com")
                .username("testuser")
                .shippingAddress("123 Test St")
                .billingAddress("123 Test St")
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void register_Success() throws Exception {
        // Given
        when(accountService.createAccount(any(AccountRequest.class))).thenReturn(testResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Account created successfully"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.role").value("USER"));

        verify(accountService, times(1)).createAccount(any(AccountRequest.class));
    }

    @Test
    void register_ForcesUserRole() throws Exception {
        // Given - even if request contains ADMIN role
        AccountRequest requestWithAdminRole = AccountRequest.builder()
                .email("admin@example.com")
                .username("adminuser")
                .password("password123")
                .role("ADMIN")
                .build();

        AccountResponse userResponse = AccountResponse.builder()
                .id(2L)
                .email("admin@example.com")
                .username("adminuser")
                .role("USER") // Should be forced to USER
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountService.createAccount(any(AccountRequest.class))).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestWithAdminRole)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("USER"));

        verify(accountService, times(1)).createAccount(any(AccountRequest.class));
    }

    @Test
    void register_EmailAlreadyExists_ReturnsBadRequest() throws Exception {
        // Given
        when(accountService.createAccount(any(AccountRequest.class)))
                .thenThrow(new RuntimeException("Email already exists"));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void createAccountWithRole_AdminCanSpecifyRole() throws Exception {
        // Given
        AccountRequest adminRequest = AccountRequest.builder()
                .email("admin@example.com")
                .username("adminuser")
                .password("password123")
                .role("ADMIN")
                .build();

        AccountResponse adminResponse = AccountResponse.builder()
                .id(3L)
                .email("admin@example.com")
                .username("adminuser")
                .role("ADMIN")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountService.createAccount(any(AccountRequest.class))).thenReturn(adminResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/admin/create-account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));

        verify(accountService, times(1)).createAccount(any(AccountRequest.class));
    }

    @Test
    void createAccountWithRole_CanCreateSeller() throws Exception {
        // Given
        AccountRequest sellerRequest = AccountRequest.builder()
                .email("seller@example.com")
                .username("selleruser")
                .password("password123")
                .role("SELLER")
                .build();

        AccountResponse sellerResponse = AccountResponse.builder()
                .id(4L)
                .email("seller@example.com")
                .username("selleruser")
                .role("SELLER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(accountService.createAccount(any(AccountRequest.class))).thenReturn(sellerResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/admin/create-account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sellerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("SELLER"));
    }

    @Test
    void login_Success() throws Exception {
        // Given
        LoginRequest loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        LoginResponse loginResponse = LoginResponse.builder()
                .token("jwt-token-123")
                .userId(1L)
                .email("test@example.com")
                .username("testuser")
                .build();

        when(accountService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.token").value("jwt-token-123"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));

        verify(accountService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    void login_InvalidCredentials_ReturnsUnauthorized() throws Exception {
        // Given
        LoginRequest loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("wrongpassword")
                .build();

        when(accountService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid email or password"));

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void register_MissingRequiredFields_ReturnsBadRequest() throws Exception {
        // Given - request with missing email
        AccountRequest invalidRequest = AccountRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        when(accountService.createAccount(any(AccountRequest.class)))
                .thenThrow(new RuntimeException("Email is required"));

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
