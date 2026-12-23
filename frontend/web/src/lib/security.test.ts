import { expect, test } from "vitest";
import { contentSecurityPolicy } from "@/lib/csp";
import { normalizePhone } from "@/lib/phone";
import { isSameOrigin } from "@/lib/request-guard";
import { safePath } from "@/lib/safe-path";

test.each([
  "https://evil.example",
  "//evil.example",
  "/\\evil.example",
  "/\t/evil.example",
  "/.//evil.example",
  "javascript:alert(1)",
  "/login?next=/login",
  "/api/auth/logout",
  "",
  null,
  ["/claims"],
])("does not redirect to %j", (value) => {
  expect(safePath(value)).toBe("/");
});

test.each(["/claims", "/offers/free-coffee?from=home#top", "/?q=a//b"])("keeps the local path %s", (value) => {
  expect(safePath(value)).toBe(value);
});

test("accepts only requests from this site", () => {
  const check = (headers: Record<string, string>) => isSameOrigin(new Request("http://localhost/x", { headers }));
  expect(check({ "sec-fetch-site": "same-origin" })).toBe(true);
  expect(check({ "sec-fetch-site": "cross-site" })).toBe(false);
  expect(check({ "sec-fetch-site": "same-site" })).toBe(false);
  expect(check({ origin: "https://evil.example", host: "freebyzone.test" })).toBe(false);
  expect(check({ origin: "https://freebyzone.test", host: "freebyzone.test" })).toBe(true);
  expect(check({})).toBe(false);
});

test("the production policy allows no inline or evaluated scripts", () => {
  const policy = contentSecurityPolicy("abc", false);
  expect(policy).not.toContain("unsafe");
  expect(policy).toContain("'nonce-abc'");
});

test.each([
  ["077 555 0123", "+94775550123"],
  ["+94 77 555 0123", "+94775550123"],
  ["94775550123", "+94775550123"],
  ["0094775550123", "+94775550123"],
  ["+44 20 7946 0958", "+442079460958"],
])("reads the phone number %s", (input, expected) => {
  expect(normalizePhone(input)).toBe(expected);
});
