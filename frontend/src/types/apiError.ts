export type FieldError = { field: string; message: string };

export type ProblemDetail = {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  errors?: FieldError[];
  [property: string]: unknown;
};

const PROBLEM_TYPE_PREFIX = "https://easyescala.com.br/problems/";

export class ApiError extends Error {
  readonly status: number;
  readonly type: string;
  readonly title: string;
  readonly fieldErrors: FieldError[];
  readonly properties: Readonly<Record<string, unknown>>;

  constructor(status: number, problem: ProblemDetail) {
    super(problem.detail ?? problem.title ?? `Request failed with status ${status}`);
    this.name = "ApiError";
    this.status = status;
    this.type = problem.type?.replace(PROBLEM_TYPE_PREFIX, "") ?? "about:blank";
    this.title = problem.title ?? "";
    this.fieldErrors = problem.errors ?? [];
    this.properties = problem;
  }

  hasType(type: string): boolean {
    return this.type === type;
  }
}
