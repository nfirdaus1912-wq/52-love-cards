# What you still need to provide

The apps embed no keys. They only GET a public JSON file from Netlify. Fill `shared/parameters.env` (copy from `parameters.env.example`). Gradle and Xcode inject those values at build time.

## Blocking

| Parameter | What to put |
|---|---|
| `PACKS_URL` | Public HTTPS URL of `packs.json` on Netlify |

The apps have no bundled cards. Without a working `PACKS_URL`, a fresh install shows "Couldn't load the cards" with a Try again button.

## Store (needed before real charges)

| Item | Notes |
|---|---|
| Apple Developer + App Store Connect app | Bundle ID `app.lovecards.fiftytwo` |
| Google Play Console app | Application ID `app.lovecards.fiftytwo` |
| Subscription group | Three products: 7-day, monthly, yearly |
| `IAP_PRODUCT_*` | Must match console product IDs exactly |
| `TERMS_URL` / `PRIVACY_URL` | Hosted pages Apple/Google require on the paywall |
| Paid Apps / IAP contracts | Bank, tax, store agreements |

## Optional

- Sandbox testers (Apple) and license testers (Play)

## Do not put in the app

Access keys, secret keys or passwords of any kind. `packs.json` must be readable over plain HTTPS.
