export type ArchiveStatus = "ACTIVE" | "ARCHIVED";

export type Department = {
  id: string;
  name: string;
  establishmentId: string;
  archived: boolean;
};

export type Establishment = {
  id: string;
  name: string;
  state: string;
  city: string;
  archived: boolean;
  departments: Department[];
};

export type DepartmentOption = {
  id: string;
  name: string;
  establishmentId: string;
  establishmentName: string;
};

export type EstablishmentInput = { name: string; state: string; city: string };

export type StructureItem = { kind: "establishment" | "department"; id: string; name: string };
