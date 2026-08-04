import { Role } from '../../enums/role.enum';

export interface LoginResponse {
  token: string;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  email: string;
  role: Role;
}
