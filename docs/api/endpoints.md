# API

All paths start at the API gateway, for example `http://localhost:8080/api/offers`.

- Send the access token as `Authorization: Bearer <token>`.
- Lists look like `{ "items": [...], "more": true }`. Get the next part with `?page=1`.
- Problems use the standard format from RFC 9457. Show `detail` to people.

## Open to everyone

| Request | Answer |
|---|---|
| `GET /api/plans` | Plans and their limits |
| `GET /api/offers?kind=&search=&shopId=&roomId=&page=` | Live offers |
| `GET /api/offers/{id}` | One offer |
| `GET /api/shops/{id}` | One shop |
| `GET /api/rooms`, `GET /api/rooms/{link}` | Rooms |
| `GET /api/images/{id}` | A picture |

## Accounts

| Request | What it does |
|---|---|
| `POST /api/auth/register/code` | Sends a code to a phone number |
| `POST /api/auth/register` | Creates an account and logs in |
| `POST /api/auth/login`, `/refresh`, `/logout` | Starts, continues and ends a login |
| `GET /api/auth/me` | The person who is logged in |

## Customers

| Request | What it does |
|---|---|
| `POST /api/claims` | Claims an offer or enters a draw. `202` means the answer comes later. |
| `GET /api/claims/{offerId}` | The answer for one offer |
| `GET /api/claims` | All own claims with their codes |
| `POST /api/claims/{offerId}/confirm` | Accepts a prize |

## Shops

| Request | What it does |
|---|---|
| `POST /api/shops` | Registers a shop. An admin reviews it. |
| `GET`, `PUT /api/shops/mine` | Reads and changes the shop |
| `GET /api/offers/mine`, `GET /api/offers/mine/{id}` | Own offers |
| `GET /api/offers/places` | Where the shop can publish, with the limits of each plan |
| `POST /api/offers` | Publishes on the common dashboard or in a room |
| `PUT`, `DELETE /api/offers/{id}` | Changes or removes an offer |
| `GET /api/rooms/mine` | Own rooms |
| `POST /api/rooms` | Asks for a room. An admin reviews it. |
| `PUT`, `DELETE /api/rooms/{id}` | Changes or removes a room |
| `POST /api/rooms/{id}/plan` | Asks for another plan or more time |
| `POST /api/rooms/{id}/images`, `DELETE /api/rooms/{id}/images/{imageId}` | Adds or removes a picture |
| `PUT /api/rooms/{id}/banner` | Chooses the banner |
| `POST /api/redemptions/check` | Shows what a code is for |
| `POST /api/redemptions` | Uses a code |
| `GET /api/redemptions/visits` | Visits of the last days |

## Admins

| Request | What it does |
|---|---|
| `GET /api/admin/summary` | Numbers for the start page |
| `GET /api/admin/shops?status=` | Shops |
| `POST /api/admin/shops/{id}/decision` | Approves, refuses, suspends or restores a shop |
| `DELETE /api/admin/shops/{id}` | Deletes a shop |
| `GET /api/admin/rooms?status=`, `GET /api/admin/rooms/waiting` | Rooms |
| `POST /api/admin/rooms/{id}/decision`, `DELETE /api/admin/rooms/{id}` | Reviews or deletes a room |
| `DELETE /api/admin/offers/{id}` | Removes an offer |
| `GET /api/auth/admin/users?search=` | People |
| `POST /api/auth/admin/users/{id}/suspend`, `/restore` | Blocks or unblocks a person |
| `DELETE /api/auth/admin/users/{id}` | Deletes a person |
