# Hello Krushi

Hello Krushi is a farming platform. It has a farmer app, a customer shop on the web, and admin panels for the team. This repository holds the web parts. Each one is a static site on **Firebase Hosting** that talks directly to **Firebase** (Authentication, Firestore, Realtime Database, Storage). One project also has **Cloud Functions**.

There is no build step. Every site is plain HTML, CSS and JavaScript in a `public/` folder, and it loads the Firebase SDK from a CDN.

## Contents

- [Projects](#projects)
- [Firebase projects and hosting sites](#firebase-projects-and-hosting-sites)
- [Access](#access)
- [Running locally](#running-locally)
- [Deploying](#deploying)
- [Project details](#project-details)
- [Cloud Functions (`admin-upgraded/functions`)](#cloud-functions-admin-upgradedfunctions)
- [Secrets and keys](#secrets-and-keys)
- [Known issues](#known-issues)

## Projects

| Folder | What it is | Status |
|---|---|---|
| [`android-app/`](android-app) | Hello Krushi farmer Android app (Gradle project). Add `app/google-services.json` from the Firebase console and the signing key locally before building; neither is in the repo | Current |
| [`website-shop/`](website-shop) | Customer shop: browse products and shops, check out, view orders | Current |
| [`admin-store/`](admin-store) | Store admin: products, orders, banners for the shop | Current |
| [`admin-upgraded/`](admin-upgraded) | Main Hello Krushi admin panel, latest version, with Cloud Functions | Current (Sept 2025) |
| [`admin-panel-2023-03-24-upgraded/`](admin-panel-2023-03-24-upgraded) | 24 March 2023 admin panel with later fixes | Older |
| [`admin-panel-2023-03-24/`](admin-panel-2023-03-24) | Admin panel snapshot from 24 March 2023 | Archive |
| [`old-version/`](old-version) | Older admin panel: the 2023 panel plus `RawWork/`, `Region.json`, `TroubleShooting/` | Archive |

The admin panels are built on the **SB Admin 2** Bootstrap template. Several template demo pages (`buttons.html`, `cards.html`, `charts.html`, `utilities-*.html`, `blank.html`, `register.html`, `forgot-password.html`) are still in the folders but aren't part of the product.

## Firebase projects and hosting sites

All the sites read and write the data in the **`hello-krushi`** Firebase project. They're hosted from three different Firebase projects:

| Folder | Hosting project (`.firebaserc`) | Hosting site / target | Default URL |
|---|---|---|---|
| `website-shop` | `website-texted` | site `web-hello-krushi` (target `web-hello-krushi`) | https://web-hello-krushi.web.app |
| `admin-store` | `hkstore-admin` | site `admin-hellokrushistore` (target `admin`) | https://admin-hellokrushistore.web.app |
| `admin-upgraded` | `hello-krushi` | site `hello-krushi-reportdata` (target `tr`) | https://hello-krushi-reportdata.web.app |
| `admin-panel-2023-03-24`, `admin-panel-2023-03-24-upgraded`, `old-version` | `hello-krushi` | default site | https://hello-krushi.web.app |

The URLs above are Firebase's default addresses for each site. If a custom domain is connected, it's listed in the Firebase console under **Hosting**.

> The three older admin folders all deploy to the **same default site**. Deploying any of them replaces whatever is live there.

Shared data backend (`hello-krushi`):

| Service | Value |
|---|---|
| Auth domain | `hello-krushi.firebaseapp.com` |
| Realtime Database | `https://hello-krushi-default-rtdb.asia-southeast1.firebasedatabase.app` |
| Storage bucket | `hello-krushi.appspot.com` |

The web config (API key, app ID) is in each site's JavaScript (`website-shop/public/js/script.js`, `admin-store/public/js/database.js`, `admin-upgraded/public/js/DatabaseConnection/dbConnection.js`). Firebase web API keys aren't secret: they identify the project in the browser. What protects the data is Firestore and Database **security rules** plus Authentication.

## Access

### GitHub

This repository is **private**. To give someone access, go to **Settings → Collaborators → Add people** on GitHub.

### Firebase console

Go to https://console.firebase.google.com and open the projects `hello-krushi`, `hkstore-admin` and `website-texted`. To give a teammate access, open a project and go to **Project settings → Users and permissions → Add member**. Each project has its own member list.

### Admin panels (`admin-upgraded`, `admin-store`, older panels)

- Log in with **email and password** through Firebase Authentication in the `hello-krushi` project.
- To add an admin, go to **Firebase console → hello-krushi → Authentication → Users → Add user**.
- To reset a password, use the same screen: open the user's **⋮** menu → *Reset password*.
- No account details are stored in this repository.

> **Note:** the login pages only check that the email/password is a valid Firebase Auth user. They don't check for an admin role. Anyone with an account in `hello-krushi` Authentication can open the admin panels. See [Known issues](#known-issues).

### Customer shop (`website-shop`)

Customers sign in with **Google** (Firebase Auth `GoogleAuthProvider`, popup). For this to work, the domain the shop runs on must be listed under **Authentication → Settings → Authorized domains** in `hello-krushi`.

## Running locally

You need [Node.js](https://nodejs.org) and the Firebase CLI:

```bash
npm install -g firebase-tools
firebase login
```

Serve one site:

```bash
cd website-shop
firebase serve --only hosting
```

Then open http://localhost:5000. Any static file server pointed at `public/` also works. Local copies use the **live** Firebase data, so changes you make while testing are real.

Google sign-in on the shop works on `localhost`, because `localhost` is an authorized domain by default.

## Deploying

Run deploys from inside the project's folder. The `.firebaserc` there picks the right Firebase project and site.

| Folder | Command |
|---|---|
| `website-shop` | `firebase deploy --only hosting:web-hello-krushi` |
| `admin-store` | `firebase deploy --only hosting:admin` |
| `admin-upgraded` (site) | `firebase deploy --only hosting:tr` |
| `admin-upgraded` (functions) | `cd functions && npm install && cd .. && firebase deploy --only functions` |
| older admin panels | `firebase deploy --only hosting` (replaces the default `hello-krushi` site) |

Your Google account needs access to that Firebase project (see [Access](#access)).

`admin-upgraded/firebase.json` also lists `database.rules.json`, but that file isn't in the folder. Don't run a plain `firebase deploy` there: it will fail looking for the rules file. Use the `--only` commands above.

## Project details

### `website-shop`: customer shop

| Page | Purpose |
|---|---|
| `index.html` | Home and sign in |
| `products.html` | Product list |
| `product-info.html` | Product details |
| `shop-info.html` | Shop details |
| `checkout.html` | Checkout |
| `myorders.html` | Customer's orders |
| `profile.html` | Customer profile |
| `contact.html` | Contact page |

Code is in `public/js/` (one file per page, with shared setup in `script.js`). Firestore collections: `HKSProducts`, `HKSOrders`, `HKSBanners`, `EndUsersInfo`, `Shops`, `ECommerce`, `LeadUsers`, `CompanyPoliciesLinks`.

### `admin-store`: store admin

| Page | Purpose |
|---|---|
| `index.html` | Login |
| `dashboard.html` | Overview |
| `uploadProducts.html` | Add products |
| `viewProducts.html` | View and edit products |
| `orders.html` | Customer orders |
| `banners.html` | Shop banners |

> **Edit the plain file, then regenerate the obfuscated one.** The HTML pages load the `*.obfuscated.js` files (for example `orders.obfuscated.js`), not `orders.js`. After changing a `.js` file, regenerate its `.obfuscated.js` (for example with [`javascript-obfuscator`](https://www.npmjs.com/package/javascript-obfuscator)) or point the page at the plain file. Otherwise your change won't show up.

### `admin-upgraded`: main admin panel

Login is `index.html`, and the dashboard is `Dashboard.html`. Sections in the sidebar:

| Area | Pages |
|---|---|
| Dashboard | `Dashboard.html` |
| Users | `users/users.html`, `leadusers.html` (Lead Users), `userProfile.html`, `userPosts.html`, `userProducts.html` |
| Community | `posts/posts.html`, `reports/reportedPost.html` (Reported Posts), `reviews.html` |
| Farming content | `sheti/sheti.html` (Sheti), `crop.html` / `crops.html` (Crop Management), `pika/pika.html` (Pika), `view-pest.html`, `yojana/yojana.html` (government schemes), `video-library.html` |
| Marketplace | `products/products.html`, `shops.html`, `packages.html` (Shop Packages), `drones.html` |
| Coupons | `Coupons/addcoupon.html`, `Coupons/viewcoupon.html`, `Coupons/shop-agents.html` |
| App content | `Banner/addBanner.html`, `Banner/bannerContent.html`, `Banner/scrollBanner.html`, `Slider/slider.html`, `HotSearch/HotSearch.html` |

These pages load the plain `.js` files. The `*.obfuscated.js` copies next to them aren't used by any page. Shared Firebase setup: `public/js/DatabaseConnection/dbConnection.js`.

Main Firestore collections: `Userinfo`, `Sheti`, `SaatBara`, `ShetiPik`, `District`, `Talukas`, `Villages`, `ECommerce`, `postFeedData`, `Coupons`, `Shops`, `CropManagement`, `LeadUsers`, `BannerCategory`, `SubCat`, `Slider`, `Yojna`, `HotSearch`, `UsedFarms`.

### `admin-panel-2023-03-24` and `admin-panel-2023-03-24-upgraded`

These are the earlier admin panel with Dashboard, Users, Posts, Reported Posts, Products, Sheti, Pika, Yojana, Slider and Hot Search. The `-upgraded` copy changes about 20 files (dashboard, hot search, slider, user profile, styles) and adds a `DB/` folder.

### `old-version`

This is the 2023 admin panel plus working files: `RawWork/`, `Region.json` (region data) and `TroubleShooting/` (one 25 MB `OT.js`). It's kept for reference only.

## Cloud Functions (`admin-upgraded/functions`)

Node.js 18 functions using `firebase-admin` and `express`. They're deployed to the `hello-krushi` project in the default region, **us-central1**.

**`api`** is an HTTPS function, an Express app with CORS open to every origin. Base URL: `https://us-central1-hello-krushi.cloudfunctions.net/api`

| Method | Path | What it does |
|---|---|---|
| GET | `/counts` | Document counts for `Userinfo`, `postFeedData`, `ECommerce`, `Sheti`, plus reported posts |
| GET | `/shop_id?shop_id=…` | One document from `Shops` |
| GET | `/hierarchy` | All `HierarchyData` documents |
| GET | `/users` | All `UsersInfo` documents |
| GET | `/hierarchy-uid/:uid` | Hierarchy entry for one user |
| POST | `/hierarchy-update` | Updates the `HierarchyData` document with the JSON body |

**`scheduledFunction`** runs every 5 minutes. It fetches a period from an external lottery API (`gamewinlotteryapi.666club.in`) and saves it to the `WinLottieryData` collection.

The functions connect to **three** Firebase projects with service-account keys:

| Key file (not in git) | Firebase project | Used for |
|---|---|---|
| `serviceKey.json` | `winlottiery` | `scheduledFunction` (`WinLottieryData`) |
| `hellokrushi-service.json` | `hello-krushi` | `/counts`, `/shop_id` |
| `serviceKeyJain.json` | `jain-1a24d` | `/hierarchy`, `/users`, `/hierarchy-uid`, `/hierarchy-update` |

## Secrets and keys

The service-account key files above are **private keys with full admin access** to their Firebase projects. They're kept out of git on purpose (see [`.gitignore`](.gitignore)).

To deploy the functions on a new computer:

1. Get each key from its project: **Firebase console → Project settings → Service accounts → Generate new private key**.
2. Save the downloaded files in `admin-upgraded/functions/` with the names above.
3. Run `npm install` in `admin-upgraded/functions/`, then deploy.

Never commit these files or paste them into chat or email. If a key may have leaked, delete it in **Google Cloud console → IAM → Service accounts → Keys** and generate a new one.

## Known issues

- **Admin login has no role check.** Any Firebase Auth user in `hello-krushi` can open the admin panels. If customers or app users also have email/password accounts there, they can too. Fix this with an admin flag (a custom claim, or an `admins` collection) checked on login and in security rules.
- **The `api` function is public.** None of its endpoints check who is calling, and `/users` and `/hierarchy` return full collections. `POST /hierarchy-update` lets anyone change `HierarchyData`. Add Firebase Auth token checks (`admin.auth().verifyIdToken`) before relying on it.
- **Unrelated scheduled job.** `scheduledFunction` pulls data from an external lottery API every 5 minutes into the `winlottiery` project. It has nothing to do with Hello Krushi. Remove it if it's no longer needed.
- **Node.js 18 runtime.** Google has deprecated Node 18 for Cloud Functions. Update `"engines": {"node": "20"}` (or newer) in `functions/package.json` before the next deploy.
- **Missing files.** `database.rules.json` (referenced in `admin-upgraded/firebase.json`) and `NewWelcomePage.html` (opened right after login in `admin-upgraded` and `admin-panel-2023-03-24-upgraded`) aren't in the folders. After login, the panel's auth check redirects to `Dashboard.html` instead.
- **Shared default site.** The three older admin folders deploy to the same `hello-krushi` default site (see [Deploying](#deploying)).
