import { expect, test } from "vitest";
import { isAllowedPath } from "@/lib/gateway-paths";
import { areasFor, hasRole, homeFor, type Role } from "@/lib/roles";

test.each<[Role[], string]>([
  [["CUSTOMER"], "/"],
  [["CUSTOMER", "SHOP_OWNER"], "/shop"],
  [["CUSTOMER", "SHOP_STAFF"], "/shop"],
  [["CUSTOMER", "SHOP_OWNER", "ADMIN"], "/admin"],
  [[], "/"],
])("sends %j to %s", (userRoles, home) => {
  expect(homeFor(userRoles)).toBe(home);
});

test("shows each person only their own areas", () => {
  expect(areasFor(["CUSTOMER"])).toEqual([]);
  expect(areasFor(["SHOP_OWNER", "ADMIN"]).map((area) => area.href)).toEqual(["/admin", "/shop"]);
  expect(hasRole(["SHOP_STAFF"], ["SHOP_OWNER"])).toBe(false);
});

test.each([
  [["offers"], true],
  [["claims", "42"], true],
  [["shops", "mine"], true],
  [["rooms", "42", "images"], true],
  [["admin", "summary"], true],
  [["auth", "admin", "users"], true],
  [["businesses"], false],
  [["auth", "login"], false],
  [["auth", "refresh"], false],
  [["auth"], false],
  [["offers", ".."], false],
  [["actuator", "health"], false],
  [[], false],
])("the browser may call %j: %s", (path, allowed) => {
  expect(isAllowedPath(path)).toBe(allowed);
});
