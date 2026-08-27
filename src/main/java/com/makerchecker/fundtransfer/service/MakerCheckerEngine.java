package com.makerchecker.fundtransfer.service;

import com.makerchecker.fundtransfer.entity.FundTransfer;
import com.makerchecker.fundtransfer.entity.TransferStatus;
import com.makerchecker.fundtransfer.exception.InvalidTransactionStatusException;
import org.springframework.stereotype.Service;

@Service
public class MakerCheckerEngine {

    public void approve(FundTransfer transfer) {
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new InvalidTransactionStatusException("Only pending transactions can be approved");
        }
        transfer.setStatus(TransferStatus.APPROVED);
    }

    public void reject(FundTransfer transfer) {
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new InvalidTransactionStatusException("Only pending transactions can be rejected");
        }
        transfer.setStatus(TransferStatus.REJECTED);
    }
}
