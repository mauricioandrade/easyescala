export type CompanyRole = "COMPANY_ADMIN" | "MANAGER" | "EMPLOYEE";

export type SessionUser = {
  id: string;
  name: string;
  email: string;
  platformAdmin: boolean;
};

export type Membership = {
  companyId: string;
  companyName: string;
  role: CompanyRole;
};

export type Session = {
  user: SessionUser;
  memberships: Membership[];
  activeCompanyId?: string;
};
