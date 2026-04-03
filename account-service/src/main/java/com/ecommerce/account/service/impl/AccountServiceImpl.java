package com.ecommerce.account.service.impl;

import com.ecommerce.account.dto.*;
import com.ecommerce.account.entity.Account;
import com.ecommerce.account.entity.PaymentMethod;
import com.ecommerce.account.repository.AccountRepository;
import com.ecommerce.account.security.JwtTokenProvider;
import com.ecommerce.account.service.AccountService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.PropertyDescriptor;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ModelMapper modelMapper;

    public AccountServiceImpl(AccountRepository accountRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider, ModelMapper modelMapper) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.modelMapper = modelMapper;
    }

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        PaymentMethod paymentMethod = null;
        if (request.getPaymentMethod() != null) {
            paymentMethod = PaymentMethod.builder()
                    .cardType(request.getPaymentMethod().getCardType())
                    .cardNumber(request.getPaymentMethod().getCardNumber())
                    .cardHolderName(request.getPaymentMethod().getCardHolderName())
                    .expiryDate(request.getPaymentMethod().getExpiryDate())
                    .build();
        }

        Account account = Account.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .shippingAddress(request.getShippingAddress())
                .billingAddress(request.getBillingAddress())
                .paymentMethod(paymentMethod)
                .role(request.getRole() != null ? request.getRole() : "USER")
                .build();

        Account savedAccount = accountRepository.save(account);
        return mapToResponse(savedAccount);
    }


    @Transactional
    public void deleteAccount(Long id) {
        accountRepository.deleteById(id);
    }

    public LoginResponse login(LoginRequest request) {
        Account account = accountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(account);

        return LoginResponse.builder()
                .token(token)
                .userId(account.getId())
                .email(account.getEmail())
                .username(account.getUsername())
                .build();
    }

    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return mapToResponse(account);
    }

    @Override
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public AccountResponse updateAccount(Long id, AccountRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // 只复制非 null 的属性
        copyNonNullProperties(request, account);
        
        // 特殊处理 PaymentMethod
        if (request.getPaymentMethod() != null) {
            PaymentMethod paymentMethod = PaymentMethod.builder()
                    .cardType(request.getPaymentMethod().getCardType())
                    .cardNumber(request.getPaymentMethod().getCardNumber())
                    .cardHolderName(request.getPaymentMethod().getCardHolderName())
                    .expiryDate(request.getPaymentMethod().getExpiryDate())
                    .build();
            account.setPaymentMethod(paymentMethod);
        }

        Account updatedAccount = accountRepository.save(account);
        return mapToResponse(updatedAccount);
    }


    private AccountResponse mapToResponse(Account account) {
        AccountResponse response = modelMapper.map(account, AccountResponse.class);
        
        // Apply card masking for payment method
        if (account.getPaymentMethod() != null && response.getPaymentMethod() != null) {
            response.getPaymentMethod().setCardNumber(
                maskCardNumber(account.getPaymentMethod().getCardNumber())
            );
        }
        
        return response;
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }

    /**
     * 复制源对象中所有非 null 的属性到目标对象
     * 使用 Spring BeanUtils，忽略 null 值和特殊属性
     */
    private void copyNonNullProperties(Object source, Object target) {
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
    }

    /**
     * 获取对象中所有值为 null 的属性名称
     * 以及需要特殊处理的属性（如 password, paymentMethod）
     */
    private String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        PropertyDescriptor[] pds = src.getPropertyDescriptors();
        Set<String> emptyNames = new HashSet<>();
        
        for (PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            // 忽略 null 值
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        
        // 添加需要特殊处理或不应该被更新的字段
        emptyNames.add("id");
        emptyNames.add("password"); // 密码应该通过专门的接口更新
        emptyNames.add("email");    // 邮箱通常不允许更改
        emptyNames.add("createdAt");
        emptyNames.add("updatedAt");
        emptyNames.add("paymentMethod"); // 需要特殊处理
        emptyNames.add("role");     // 角色应该通过专门的接口更新
        
        return emptyNames.toArray(new String[0]);
    }
}
