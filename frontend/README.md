# FreebyZone web

Next.js site for customers, shops and admins.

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

## Areas

| Address | Who can open it |
|---|---|
| `/` | Everyone |
| `/shop` | `SHOP_OWNER` and `SHOP_STAFF`. Only an owner can create offers. |
| `/admin` | `ADMIN` |

- Every shop and admin page calls `requireRole`. The backend must check the role again for every action.
- Sample data is in `src/lib/sample` and `src/lib/offers.ts`. Only "Add a shop owner" changes real data.
- The camera on the scan page needs HTTPS or localhost.

## Login rules

- The browser never sees the tokens in JavaScript. They are in HttpOnly cookies.
- `src/proxy.ts` gets new tokens when the access token expires.
- A refresh token works once, so all requests must share one refresh. Run one web instance, or use sticky sessions, until the backend allows a short overlap.
- Offers and shops are public sample data until the offer service is ready.
