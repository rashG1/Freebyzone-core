const site = process.argv[2] ?? "http://localhost:3000";
const WAIT_MS = 180_000;

const pages = [
  { path: "/", text: "offers from local shops" },
  { path: "/rooms", text: "Shop rooms" },
  { path: "/plans", text: "Premium" },
  { path: "/login", text: "Welcome back" },
];

const unknownPerson = {
  method: "POST",
  headers: { "Content-Type": "application/json", Origin: site },
  body: JSON.stringify({ phone: "+94775550199", password: "nobody has this password" }),
};

async function read(path, options) {
  const answer = await fetch(site + path, { signal: AbortSignal.timeout(15_000), ...options });
  return { status: answer.status, text: await answer.text() };
}

async function until(name, findProblem) {
  const end = Date.now() + WAIT_MS;
  for (;;) {
    const problem = await findProblem().catch((error) => error.cause?.message ?? error.message);
    if (!problem) return console.log(`ok    ${name}`);
    if (Date.now() > end) {
      console.error(`FAIL  ${name}: ${problem}`);
      process.exit(1);
    }
    await new Promise((done) => setTimeout(done, 3_000));
  }
}

for (const { path, text } of pages) {
  await until(`${path} opens`, async () => {
    const answer = await read(path);
    if (answer.status !== 200) return `status ${answer.status}`;
    if (!answer.text.includes(text)) return `"${text}" is missing`;
  });
}

await until("a wrong login is refused", async () => {
  const answer = await read("/api/auth/login", unknownPerson);
  if (answer.status !== 401) return `status ${answer.status}`;
});
