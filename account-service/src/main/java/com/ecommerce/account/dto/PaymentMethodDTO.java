package com.ecommerce.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodDTO {
    private String cardType;
    private String cardNumber;
    private String cardHolderName;
    private String expiryDate;
}
