# Netlify for 52 Love Cards

The apps `GET` [packs.json](https://dashing-llama-bed5cc.netlify.app/packs.json) on every launch. This is the only source of cards: nothing is bundled in the apps. If the download fails, they use the last copy they saved; a fresh install with no internet shows a Try again button.

## What is in this folder

- `public/packs.json` — the card catalog (30 cards per pack, each with a `highlight`). Whatever is deployed here is what phones show; `version` is only displayed on the Home screen, so bump it to tell versions apart.
- `netlify.toml` — JSON headers

## First deploy

1. Create a free account at [netlify.com](https://www.netlify.com/).
2. From this `netlify` folder:

```bash
npm i -g netlify-cli
netlify login
netlify deploy --prod --dir=public
```

Or in the Netlify UI: **Add new site → Deploy manually →** drop the `netlify/public` folder.

3. Copy the site URL. Set in `shared/parameters.env`:

```
PACKS_URL=https://dashing-llama-bed5cc.netlify.app/packs.json
```

4. Rebuild the Android/iOS app so `BuildConfig` / Info.plist pick up the URL.

## Update cards later

Edit `netlify/public/packs.json` and deploy again. Phones fetch the new file on next launch (after cache, ~2 minutes).
