import { expect, test } from "vitest";
import { readTestMessage } from "@/lib/test-message";

const reply = (body: unknown) => Response.json(body, { status: 202 });

test("shows the test message during development", async () => {
  expect(await readTestMessage(reply({ testMessage: "Your code is 123456" }), false)).toBe("Your code is 123456");
});

test("never shows the test message in production", async () => {
  expect(await readTestMessage(reply({ testMessage: "Your code is 123456" }), true)).toBeUndefined();
});

test("shows nothing when the server sends a real SMS", async () => {
  expect(await readTestMessage(reply({}), false)).toBeUndefined();
  expect(await readTestMessage(new Response(null, { status: 202 }), false)).toBeUndefined();
});
