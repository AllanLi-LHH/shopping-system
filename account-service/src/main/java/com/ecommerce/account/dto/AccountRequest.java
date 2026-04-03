package com.ecommerce.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequest {
    private String email;
    private String username;
    private String password;
    private String shippingAddress;
    private String billingAddress;
    private PaymentMethodDTO paymentMethod;
    private String role; // Optional: USER, ADMIN, SELLER, etc.
}
