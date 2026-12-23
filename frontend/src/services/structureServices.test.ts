import { describe, expect, it } from "vitest";
import { page } from "@/test/fixtures/admin";
import { establishment } from "@/test/fixtures/structure";
import { captureRequests } from "@/test/mocks/capture";
import {
  archiveDepartment, createDepartment, listDepartmentOptions, reactivateDepartment, renameDepartment,
} from "./departmentService";
import {
  archiveEstablishment, createEstablishment, listEstablishments, reactivateEstablishment, updateEstablishment,
} from "./establishmentService";

const INPUT = { name: "Posto Centro", state: "PE", city: "Recife" };

describe("establishmentService", () => {
  it("should list establishments by status and page", async () => {
    const calls = captureRequests("get", "*/api/v1/establishments", page([establishment()]));

    const result = await listEstablishments("ARCHIVED", 1);

    expect(calls[0]?.url.searchParams.toString()).toBe("status=ARCHIVED&page=1");
    expect(result.content).toHaveLength(1);
  });

  it("should send the establishment data on create and update", async () => {
    const created = captureRequests("post", "*/api/v1/establishments");
    const updated = captureRequests("put", "*/api/v1/establishments/e-1");

    await createEstablishment(INPUT);
    await updateEstablishment("e-1", INPUT);

    expect(created[0]?.body).toEqual(INPUT);
    expect(updated[0]?.body).toEqual(INPUT);
  });

  it("should archive and reactivate by id", async () => {
    const archived = captureRequests("post", "*/api/v1/establishments/e-1/archive");
    const reactivated = captureRequests("post", "*/api/v1/establishments/e-1/reactivate");

    await archiveEstablishment("e-1");
    await reactivateEstablishment("e-1");

    expect(archived).toHaveLength(1);
    expect(reactivated).toHaveLength(1);
  });
});

describe("departmentService", () => {
  it("should list the department options", async () => {
    captureRequests("get", "*/api/v1/departments", [{ id: "d-1" }]);

    const options = await listDepartmentOptions();

    expect(options).toEqual([{ id: "d-1" }]);
  });

  it("should send the establishment and name on create and only the name on rename", async () => {
    const created = captureRequests("post", "*/api/v1/departments");
    const renamed = captureRequests("put", "*/api/v1/departments/d-1");

    await createDepartment({ establishmentId: "e-1", name: "Pista" });
    await renameDepartment("d-1", "Caixa");

    expect(created[0]?.body).toEqual({ establishmentId: "e-1", name: "Pista" });
    expect(renamed[0]?.body).toEqual({ name: "Caixa" });
  });

  it("should archive and reactivate by id", async () => {
    const archived = captureRequests("post", "*/api/v1/departments/d-1/archive");
    const reactivated = captureRequests("post", "*/api/v1/departments/d-1/reactivate");

    await archiveDepartment("d-1");
    await reactivateDepartment("d-1");

    expect(archived).toHaveLength(1);
    expect(reactivated).toHaveLength(1);
  });
});
