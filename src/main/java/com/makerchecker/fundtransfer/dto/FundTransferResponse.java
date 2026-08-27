package com.makerchecker.fundtransfer.dto;

import com.makerchecker.fundtransfer.entity.TransferStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FundTransferResponse {

    private Long id;
    private Long beneficiaryId;
    private String beneficiaryName;
    private BigDecimal amount;
    private String remarks;
    private TransferStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
    private String rejectionReason;
}
