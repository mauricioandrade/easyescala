import type { CoverageRequirement } from "@/types/schedule";
import { withQuery } from "@/utils/queryString";
import { requestVersioned, type Versioned } from "./apiClient";

function coverageUrl(departmentId: string): string {
  return withQuery("/api/v1/coverage-requirements", { departmentId });
}

export function getCoverage(departmentId: string): Promise<Versioned<CoverageRequirement[]>> {
  return requestVersioned<CoverageRequirement[]>("GET", coverageUrl(departmentId));
}

export function saveCoverage(
  departmentId: string, requirements: CoverageRequirement[], etag: string,
): Promise<Versioned<CoverageRequirement[]>> {
  return requestVersioned<CoverageRequirement[]>("PUT", coverageUrl(departmentId),
    { body: requirements, ifMatch: etag });
}
