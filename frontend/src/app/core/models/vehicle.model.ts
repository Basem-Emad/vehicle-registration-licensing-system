export interface VehicleRequest {
  vin: string;
  make: string;
  model: string;
  year: number;
  color?: string;
  fuelType?: string;
  transmission?: string;
  engineCapacity?: string;
  chassisNumber?: string;
  vehicleType: string;
}

export interface VehicleResponse {
  id: number;
  vin: string;
  make: string;
  model: string;
  year: number;
  color?: string;
  fuelType?: string;
  transmission?: string;
  engineCapacity?: string;
  chassisNumber?: string;
  vehicleType: string;
  status: 'PENDING_APPROVAL' | 'APPROVED' | 'REJECTED' | 'ACTIVE';
  ownerId: number;
  ownerName: string;
}
