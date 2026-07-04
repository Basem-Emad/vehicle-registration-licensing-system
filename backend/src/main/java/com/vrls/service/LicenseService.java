package com.vrls.service;

import com.vrls.dto.request.IssueLicenseRequestDTO;
import com.vrls.dto.request.RenewLicenseRequestDTO;
import com.vrls.dto.response.LicenseResponseDTO;

import java.util.List;

public interface LicenseService {
    LicenseResponseDTO renewLicense
            (Long userId, RenewLicenseRequestDTO dto);

    LicenseResponseDTO getLicenseById
            (Long id);

    List<LicenseResponseDTO> getExpiredLicenses();

    LicenseResponseDTO payLicenseFee
            (Long id, String paymentMethod, String transactionId);

    LicenseResponseDTO issueLicense(IssueLicenseRequestDTO dto);
}