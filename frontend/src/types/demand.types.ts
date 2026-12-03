export interface DemandRequest {
  projectId: string;
  requesterName: string;
  requesterEmail?: string;
  deliveryLead: string;
  requestedDate: string;
  requiredRole: string;
  requiredSeniority: string;
  startDate: string;
  endDate: string;
  numberOfResources: number;
  requestSource: string;
  notes?: string;
  skillIds: string[];
}

export interface Demand extends Omit<DemandRequest, 'skillIds' | 'requesterEmail' | 'notes'> {
  id: string;
  projectName: string;
  registeredById: string;
  status: 'DRAFT';
  requesterEmail: string | null;
  notes: string | null;
  skills: { id: string; name: string }[];
  createdAt: string;
  updatedAt: string;
}
