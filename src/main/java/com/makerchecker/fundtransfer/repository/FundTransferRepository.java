package com.makerchecker.fundtransfer.repository;

import com.makerchecker.fundtransfer.entity.FundTransfer;
import com.makerchecker.fundtransfer.entity.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FundTransferRepository extends JpaRepository<FundTransfer, Long> {

    List<FundTransfer> findByStatus(TransferStatus status);
}
