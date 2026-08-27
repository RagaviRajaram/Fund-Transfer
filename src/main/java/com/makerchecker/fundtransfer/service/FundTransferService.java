package com.makerchecker.fundtransfer.service;

import com.makerchecker.fundtransfer.dto.FundTransferRequest;
import com.makerchecker.fundtransfer.dto.FundTransferResponse;
import com.makerchecker.fundtransfer.dto.RejectRequest;
import com.makerchecker.fundtransfer.entity.Account;
import com.makerchecker.fundtransfer.entity.Beneficiary;
import com.makerchecker.fundtransfer.entity.FundTransfer;
import com.makerchecker.fundtransfer.entity.TransferStatus;
import com.makerchecker.fundtransfer.exception.InsufficientBalanceException;
import com.makerchecker.fundtransfer.exception.TransferNotFoundException;
import com.makerchecker.fundtransfer.repository.FundTransferRepository;
import com.yourcompany.rbac.dto.RuleContext;
import com.yourcompany.rbac.service.AccessControlService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FundTransferService {

    private final FundTransferRepository transferRepository;
    private final BeneficiaryService beneficiaryService;
    private final AccountService accountService;
    private final MakerCheckerEngine makerCheckerEngine;
    private final AccessControlService accessControlService;

    public FundTransferService(
            FundTransferRepository transferRepository,
            BeneficiaryService beneficiaryService,
            AccountService accountService,
            MakerCheckerEngine makerCheckerEngine,
            AccessControlService accessControlService) {

        this.transferRepository = transferRepository;
        this.beneficiaryService = beneficiaryService;
        this.accountService = accountService;
        this.makerCheckerEngine = makerCheckerEngine;
        this.accessControlService = accessControlService;
    }

    /*
     * ============================================================
     * CREATE TRANSFER
     * ============================================================
     *
     * POST /api/transfers
     *
     * Example:
     *
     * {
     *   "userId": "maker001",
     *   "beneficiaryId": 1,
     *   "amount": 5000,
     *   "remarks": "Test transfer"
     * }
     */
    @Transactional
    public FundTransferResponse createTransfer(
            FundTransferRequest request) {

        String userId = request.getUserId();

        BigDecimal amount = request.getAmount();

        /*
         * RBAC
         *
         * userId = maker001
         */
        accessControlService.requireAccessForUser(
                userId,
                "CREATE_TRANSFER",
                RuleContext.builder()
                        .amount(amount)
                        .build()
        );

        /*
         * Get beneficiary.
         */
        Beneficiary beneficiary =
                beneficiaryService.getBeneficiaryEntity(
                        request.getBeneficiaryId()
                );

        /*
         * Get account.
         */
        Account account =
                accountService.getAccountEntity();

        /*
         * Check balance.
         */
        if (account.getAvailableBalance()
                .compareTo(amount) < 0) {

            throw new InsufficientBalanceException(
                    "Insufficient balance",
                    account.getAvailableBalance(),
                    amount
            );
        }

        /*
         * Reserve amount.
         */
        account.setAvailableBalance(
                account.getAvailableBalance()
                        .subtract(amount)
        );

        accountService.saveAccount(account);

        /*
         * Create transfer.
         */
        FundTransfer transfer = new FundTransfer();

        transfer.setBeneficiary(beneficiary);
        transfer.setAmount(amount);
        transfer.setRemarks(request.getRemarks());
        transfer.setStatus(TransferStatus.PENDING);
        transfer.setCreatedAt(LocalDateTime.now());

        /*
         * Store maker.
         */
        transfer.setCreatedBy(userId);

        FundTransfer saved =
                transferRepository.save(transfer);

        return toResponse(saved);
    }

    /*
     * ============================================================
     * GET ALL TRANSFERS
     * ============================================================
     *
     * GET /api/transfers/user/maker001
     */
    @Transactional(readOnly = true)
    public List<FundTransferResponse> getAllTransfers(
            String userId) {

        /*
         * RBAC.
         */
        accessControlService.requireAccessForUser(
                userId,
                "VIEW_TRANSFER"
        );

        /*
         * Return transfers created by this user.
         */
        return transferRepository.findAll()
                .stream()
                .filter(transfer ->
                        userId.equals(
                                transfer.getCreatedBy()
                        )
                )
                .map(this::toResponse)
                .toList();
    }

    /*
     * ============================================================
     * GET PENDING TRANSFERS
     * ============================================================
     *
     * GET /api/transfers/user/maker001/pending
     */
    @Transactional(readOnly = true)
    public List<FundTransferResponse> getPendingTransfers(
            String userId) {

        accessControlService.requireAccessForUser(
                userId,
                "VIEW_PENDING_TRANSFERS"
        );

        return transferRepository
                .findByStatus(TransferStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /*
     * ============================================================
     * GET TRANSFER BY ID
     * ============================================================
     *
     * GET /api/transfers/1/maker001
     */
    @Transactional(readOnly = true)
    public FundTransferResponse getTransferById(
            Long id,
            String userId) {

        accessControlService.requireAccessForUser(
                userId,
                "VIEW_TRANSFER"
        );

        FundTransfer transfer =
                transferRepository.findById(id)
                        .orElseThrow(() ->
                                new TransferNotFoundException(
                                        "Transfer not found"
                                )
                        );

        /*
         * Make sure the user can only view
         * their own transfer.
         */
        if (!userId.equals(transfer.getCreatedBy())) {
            throw new TransferNotFoundException(
                    "Transfer not found"
            );
        }

        return toResponse(transfer);
    }

    /*
     * ============================================================
     * APPROVE TRANSFER
     * ============================================================
     *
     * PUT /api/transfers/1/approve/checker001
     *
     * checker001 is explicitly supplied.
     */
    @Transactional
    public FundTransferResponse approveTransfer(
            Long id,
            String checkerUserId) {

        FundTransfer transfer =
                transferRepository.findById(id)
                        .orElseThrow(() ->
                                new TransferNotFoundException(
                                        "Transfer not found"
                                )
                        );

        /*
         * RBAC.
         *
         * checkerUserId = checker001
         *
         * createdBy = maker001
         */
        accessControlService.requireAccessForUser(
                checkerUserId,
                "APPROVE_TRANSFER",
                RuleContext.builder()
                        .amount(transfer.getAmount())
                        .createdBy(transfer.getCreatedBy())
                        .build()
        );

        /*
         * Maker-checker approval.
         */
        makerCheckerEngine.approve(transfer);

        /*
         * Get account.
         */
        Account account =
                accountService.getAccountEntity();

        /*
         * Deduct actual balance.
         */
        account.setBalance(
                account.getBalance()
                        .subtract(
                                transfer.getAmount()
                        )
        );

        accountService.saveAccount(account);

        /*
         * Approval timestamp.
         */
        transfer.setApprovedAt(
                LocalDateTime.now()
        );

        FundTransfer saved =
                transferRepository.save(transfer);

        return toResponse(saved);
    }

    /*
     * ============================================================
     * REJECT TRANSFER
     * ============================================================
     *
     * PUT /api/transfers/1/reject/checker001
     */
    @Transactional
    public FundTransferResponse rejectTransfer(
            Long id,
            String checkerUserId,
            RejectRequest request) {

        FundTransfer transfer =
                transferRepository.findById(id)
                        .orElseThrow(() ->
                                new TransferNotFoundException(
                                        "Transfer not found"
                                )
                        );

        /*
         * RBAC.
         */
        accessControlService.requireAccessForUser(
                checkerUserId,
                "REJECT_TRANSFER"
        );

        /*
         * Maker-checker rejection.
         */
        makerCheckerEngine.reject(transfer);

        /*
         * Return reserved amount.
         */
        Account account =
                accountService.getAccountEntity();

        account.setAvailableBalance(
                account.getAvailableBalance()
                        .add(
                                transfer.getAmount()
                        )
        );

        accountService.saveAccount(account);

        /*
         * Rejection reason.
         */
        transfer.setRejectionReason(
                request.getReason()
        );

        FundTransfer saved =
                transferRepository.save(transfer);

        return toResponse(saved);
    }

    /*
     * ============================================================
     * RESPONSE MAPPING
     * ============================================================
     */
    private FundTransferResponse toResponse(
            FundTransfer transfer) {

        return new FundTransferResponse(
                transfer.getId(),
                transfer.getBeneficiary().getId(),
                transfer.getBeneficiary().getName(),
                transfer.getAmount(),
                transfer.getRemarks(),
                transfer.getStatus(),
                transfer.getCreatedAt(),
                transfer.getApprovedAt(),
                transfer.getRejectionReason()
        );
    }
}