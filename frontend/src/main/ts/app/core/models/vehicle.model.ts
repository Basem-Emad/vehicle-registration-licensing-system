export interface Vehicle {
  id?: number;
  vin: string;
  make: string;
  model: string;
  year: number;
  color?: string;
  fuelType?: string;
  transmission?: string;
  vehicleType: string;
  status?: string;
  ownerId?: number;
  createdAt?: Date;
  updatedAt?: Date;
}
