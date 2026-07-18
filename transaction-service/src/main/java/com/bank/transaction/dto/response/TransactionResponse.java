package com.bank.transaction.dto.response;

import com.bank.transaction.enums.TransactionStatus;
import com.bank.transaction.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {

    private Long transactionId;

    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;

    private TransactionType transactionType;

    private TransactionStatus status;

    private LocalDateTime transactionTime;
}