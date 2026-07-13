export interface IssueFineRequest {
  vehicleId: number;
  userId: number;
  violationType: string;
  violationDescription?: string;
  amount: number;
  dueDate: string;
}

export interface FineResponse {
  id: number;
  fineNumber: string;
  violationType: string;
  violationDescription?: string;
  amount: number;
  paymentStatus: 'UNPAID' | 'PAID';
  paymentMethod?: string;
  paymentDate?: string;
  transactionId?: string;
  dueDate: string;
  vehicleId: number;
  userId: number;
  issuedByUsername: string;
}
