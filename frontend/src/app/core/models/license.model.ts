export interface IssueLicenseRequest {
  userId: number;
  licenseClass: string;
  licenseType: string;
}

export interface RenewLicenseRequest {
  licenseClass: string;
  notes?: string;
}

export interface LicenseResponse {
  id: number;
  userId: number;
  licenseNumber: string;
  licenseClass: string;
  status: 'PENDING' | 'ACTIVE' | 'EXPIRED' | 'SUSPENDED' | 'REJECTED';
  issueDate: string;
  expiryDate: string;
  feePaid: boolean;
}
