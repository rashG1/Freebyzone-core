import type { z } from "zod";

export type Problems = Record<string, string>;

export function problemsOf(error?: z.ZodError): Problems {
  const problems: Problems = {};
  for (const issue of error?.issues ?? []) problems[String(issue.path[0])] ??= issue.message;
  return problems;
}
