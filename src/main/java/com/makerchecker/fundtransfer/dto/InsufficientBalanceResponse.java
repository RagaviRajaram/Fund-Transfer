package com.makerchecker.fundtransfer.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InsufficientBalanceResponse {

    private String message;
    private BigDecimal availableBalance;
    private BigDecimal requestedAmount;
    private int status;
}
