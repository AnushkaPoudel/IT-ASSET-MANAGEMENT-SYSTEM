import { Role } from '../../enums/role.enum';
import { EmployeeStatus } from '../../enums/employee-status.enum';

export interface EmployeeResponse {
  employeeId: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  department: string;
  designation: string;
  joiningDate?: string;
  role: Role;
  status: EmployeeStatus;
  managerId?: number;
  managerName?: string;
}
