# FreebyZone web

Next.js site for customers, shops and admins.

## Run it

Start the API gateway, auth-service and core-service first, then:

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

## Pages

| Address | What it shows | Who can open it |
|---|---|---|
| `/`, `/offers/…` | Live offers with search | Everyone. Claiming needs a login. |
| `/rooms`, `/rooms/…`, `/shops/…` | Rooms and shops | Everyone |
| `/plans` | What each plan includes | Everyone |
| `/claims` | Claims, codes and prizes | Everyone with an account |
| `/shop/details` | Register a shop, see the answer, change details | Everyone with an account |
| `/shop`, `/shop/offers/…`, `/shop/rooms/…`, `/shop/scan` | Offers, rooms and scanning | Owners of an approved shop |
| `/admin/…` | Review shops and rooms, manage offers and people | `ADMIN` |

- The pages only hide what a person can't use. The backend checks every action again.
- The limits of the plans come from core-service, so the website never needs a change when they do.
- The camera on the scan page needs HTTPS or localhost. Codes can also be typed.

## Where things are

| Folder | Content |
|---|---|
| `src/app` | Pages. Each folder is an address. |
| `src/components` | Parts of pages |
| `src/lib/api` | Calls to the backend and the shape of every answer |
| `src/lib/session` | Login cookies and renewal |
| `src/proxy.ts` | Runs before each page: renews the login and sets the security headers |

## Login rules

- The browser never sees the tokens in JavaScript. They are in HttpOnly cookies.
- `src/proxy.ts` gets new tokens when the access token expires, so people stay logged in for 30 days.
- Browser requests go through `/api/gateway`, which adds the token, allows only known paths and refuses requests from other websites.
- A refresh token works once, so all requests must share one refresh. Run one web instance, or use sticky sessions, until the backend allows a short overlap.
