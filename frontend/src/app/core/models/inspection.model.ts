export interface ScheduleInspectionRequest {
  vehicleId: number;
  inspectionType: string;
  appointmentDate: string;
  appointmentTime: string;
}

export interface CompleteInspectionRequest {
  isPassed: boolean;
  brakesCondition: string;
  tiresCondition: string;
  lightsCondition: string;
  emissionLevel: number;
  remarks?: string;
}

export interface InspectionResponse {
  id: number;
  vehicleId: number;
  inspectorName: string;
  inspectionDate: string;
  status: 'SCHEDULED' | 'PASSED' | 'FAILED';
  remarks?: string;
  brakesCondition?: string;
  tiresCondition?: string;
  lightsCondition?: string;
  emissionLevel?: number;
  nextInspectionDate?: string;
}
