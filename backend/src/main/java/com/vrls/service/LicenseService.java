package com.vrls.service;

import com.vrls.dto.request.IssueLicenseRequestDTO;
import com.vrls.dto.request.RenewLicenseRequestDTO;
import com.vrls.dto.response.LicenseResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LicenseService {

    LicenseResponseDTO issueLicense(IssueLicenseRequestDTO dto);

    LicenseResponseDTO renewLicense(RenewLicenseRequestDTO dto);

    LicenseResponseDTO getLicenseById(Long id);

    LicenseResponseDTO getCurrentUserLicense();

    List<LicenseResponseDTO> getExpiredLicenses();

    Page<LicenseResponseDTO> getExpiredLicenses(Pageable pageable);

    LicenseResponseDTO payLicenseFee(
            Long id,
            String paymentMethod,
            String transactionId
    );

}