# Hello Krushi

Firebase Hosting projects for Hello Krushi.

| Folder | What it is |
|---|---|
| `website-shop/` | Customer shop website |
| `admin-store/` | Store admin panel |
| `admin-panel-2023-03-24/` | Admin panel snapshot from 24 March 2023 |
| `old-version/` | Older version of the site |
| `admin-upgraded/` | Upgraded admin panel, with Cloud Functions in `functions/` |
| `admin-panel-2023-03-24-upgraded/` | Upgraded version of the 24 March 2023 admin panel |

Each folder is a separate Firebase project (`firebase.json`, site files in `public/`). Deploy from inside a folder with `firebase deploy`.

## Service-account keys

`admin-upgraded/functions/index.js` loads `serviceKey.json`, `hellokrushi-service.json` and `serviceKeyJain.json`. These are Firebase private keys and are kept out of git on purpose (see `.gitignore`). Put them back in `admin-upgraded/functions/` before deploying, and run `npm install` there first.
