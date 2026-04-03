package com.ecommerce.account.service;


import com.ecommerce.account.dto.AccountRequest;
import com.ecommerce.account.dto.AccountResponse;
import com.ecommerce.account.dto.LoginRequest;
import com.ecommerce.account.dto.LoginResponse;
import com.ecommerce.account.entity.Account;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(AccountRequest request);

    LoginResponse login(LoginRequest request);

    AccountResponse getAccountById(Long id);

    AccountResponse updateAccount(Long id, AccountRequest request);

    List<AccountResponse> getAllAccounts();

    void deleteAccount(Long id);




}
