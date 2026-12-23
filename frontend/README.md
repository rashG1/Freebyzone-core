# FreebyZone web

Next.js site for customers. Shop and admin areas will be added to the same app.

## Run it

Start the API gateway and auth-service first, then:

```bash
cd frontend/web
cp .env.example .env.local
npm ci
npm run dev
```

Open http://localhost:3000. Start auth-service with `SMS_PROVIDER=screen` to see the phone code on the Join page. With `SMS_PROVIDER=log`, the code is in the auth-service log. Use neither in production.

## Check it

```bash
npm run lint
npm run typecheck
npm test
npm run build
```

## Login rules

- The browser never sees the tokens in JavaScript. They are in HttpOnly cookies.
- `src/proxy.ts` gets new tokens when the access token expires.
- A refresh token works once, so all requests must share one refresh. Run one web instance, or use sticky sessions, until the backend allows a short overlap.
- Offers and shops are public sample data until the offer service is ready.
