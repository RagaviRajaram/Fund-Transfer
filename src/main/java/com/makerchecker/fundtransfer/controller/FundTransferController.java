package com.makerchecker.fundtransfer.controller;

import com.makerchecker.fundtransfer.dto.FundTransferRequest;
import com.makerchecker.fundtransfer.dto.FundTransferResponse;
import com.makerchecker.fundtransfer.dto.RejectRequest;
import com.makerchecker.fundtransfer.service.FundTransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class FundTransferController {

    private final FundTransferService fundTransferService;

    public FundTransferController(
            FundTransferService fundTransferService) {
        this.fundTransferService = fundTransferService;
    }

    /*
     * CREATE TRANSFER
     *
     * POST /api/transfers
     *
     * userId is inside request body.
     */
    @PostMapping
    public ResponseEntity<FundTransferResponse> createTransfer(
            @Valid @RequestBody FundTransferRequest request) {

        return ResponseEntity.ok(
                fundTransferService.createTransfer(request)
        );
    }

    /*
     * GET ALL TRANSFERS
     *
     * GET /api/transfers/user/maker001
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FundTransferResponse>> getAllTransfers(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                fundTransferService.getAllTransfers(userId)
        );
    }

    /*
     * GET PENDING TRANSFERS
     *
     * GET /api/transfers/user/maker001/pending
     */
    @GetMapping("/user/{userId}/pending")
    public ResponseEntity<List<FundTransferResponse>> getPendingTransfers(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                fundTransferService.getPendingTransfers(userId)
        );
    }

    /*
     * GET ONE TRANSFER
     *
     * GET /api/transfers/1/maker001
     */
    @GetMapping("/{id}/{userId}")
    public ResponseEntity<FundTransferResponse> getTransferById(
            @PathVariable Long id,
            @PathVariable String userId) {

        return ResponseEntity.ok(
                fundTransferService.getTransferById(id, userId)
        );
    }

    /*
     * APPROVE TRANSFER
     *
     * PUT /api/transfers/1/approve/checker001
     */
    @PutMapping("/{id}/approve/{userId}")
    public ResponseEntity<FundTransferResponse> approveTransfer(
            @PathVariable Long id,
            @PathVariable String userId) {

        return ResponseEntity.ok(
                fundTransferService.approveTransfer(id, userId)
        );
    }

    /*
     * REJECT TRANSFER
     *
     * PUT /api/transfers/1/reject/checker001
     */
    @PutMapping("/{id}/reject/{userId}")
    public ResponseEntity<FundTransferResponse> rejectTransfer(
            @PathVariable Long id,
            @PathVariable String userId,
            @Valid @RequestBody RejectRequest request) {

        return ResponseEntity.ok(
                fundTransferService.rejectTransfer(
                        id,
                        userId,
                        request
                )
        );
    }
}