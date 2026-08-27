package com.makerchecker.fundtransfer.service;

import com.makerchecker.fundtransfer.dto.BeneficiaryRequest;
import com.makerchecker.fundtransfer.dto.BeneficiaryResponse;
import com.makerchecker.fundtransfer.entity.Beneficiary;
import com.makerchecker.fundtransfer.exception.BeneficiaryNotFoundException;
import com.makerchecker.fundtransfer.repository.BeneficiaryRepository;
import com.makerchecker.fundtransfer.util.UserContextHolder;
import com.yourcompany.rbac.service.AccessControlService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final AccessControlService accessControlService;

    public BeneficiaryService(
            BeneficiaryRepository beneficiaryRepository,
            AccessControlService accessControlService) {

        this.beneficiaryRepository = beneficiaryRepository;
        this.accessControlService = accessControlService;
    }

    public BeneficiaryResponse createBeneficiary(BeneficiaryRequest request) {

        UserContextHolder.setUserId(request.getUserId());

        accessControlService.requireAccess("CREATE_BENEFICIARY");

        Beneficiary beneficiary = new Beneficiary();

        beneficiary.setName(request.getName());
        beneficiary.setAccountNumber(request.getAccountNumber());
        beneficiary.setBankName(request.getBankName());
        beneficiary.setIfscCode(request.getIfscCode());

        Beneficiary saved = beneficiaryRepository.save(beneficiary);

        return toResponse(saved);
    }

    public List<BeneficiaryResponse> getAllBeneficiaries() {
        return beneficiaryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BeneficiaryResponse getBeneficiaryById(Long id) {

        Beneficiary beneficiary = beneficiaryRepository.findById(id)
                .orElseThrow(() ->
                        new BeneficiaryNotFoundException("Beneficiary not found"));

        return toResponse(beneficiary);
    }

    Beneficiary getBeneficiaryEntity(Long id) {

        return beneficiaryRepository.findById(id)
                .orElseThrow(() ->
                        new BeneficiaryNotFoundException("Beneficiary not found"));
    }

    private BeneficiaryResponse toResponse(Beneficiary beneficiary) {

        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getName(),
                beneficiary.getAccountNumber(),
                beneficiary.getBankName(),
                beneficiary.getIfscCode()
        );
    }
}