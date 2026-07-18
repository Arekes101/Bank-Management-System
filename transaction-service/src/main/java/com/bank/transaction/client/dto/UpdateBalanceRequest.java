package com.bank.transaction.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateBalanceRequest {

    private BigDecimal balance;

}