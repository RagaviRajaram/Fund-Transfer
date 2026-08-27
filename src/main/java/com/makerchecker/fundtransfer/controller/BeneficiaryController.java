package com.makerchecker.fundtransfer.controller;

import com.makerchecker.fundtransfer.dto.BeneficiaryRequest;
import com.makerchecker.fundtransfer.dto.BeneficiaryResponse;
import com.makerchecker.fundtransfer.service.BeneficiaryService;
import com.yourcompany.audit.annotation.Auditable;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping
    @Auditable(
            action = "CREATE",
            resource = "BENEFICIARY"
    )
    public ResponseEntity<BeneficiaryResponse> createBeneficiary(
            @Valid @RequestBody BeneficiaryRequest request) {

        return ResponseEntity.ok(
                beneficiaryService.createBeneficiary(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<BeneficiaryResponse>> getAllBeneficiaries() {
        return ResponseEntity.ok(
                beneficiaryService.getAllBeneficiaries()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<BeneficiaryResponse> getBeneficiaryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                beneficiaryService.getBeneficiaryById(id)
        );
    }
}