# Run 52 Love Cards on your iPhone

GitHub Actions cannot install this app on an iPhone. The workflow only compiles a simulator build, and iOS will not install that file from the Actions page.

Installing on your phone still needs a Mac with Xcode, or TestFlight. The steps below are the Xcode path. Skip them if you are not using a Mac.

This installs a debug build straight from your Mac onto the phone. It does not use TestFlight or the App Store.

You need a Mac with Xcode. A Windows PC cannot install an app on an iPhone.

## 1. One-time Mac setup

1. Install Xcode from the Mac App Store and open it once so it finishes installing the iOS tools.
2. Install XcodeGen, which creates the Xcode project from `ios/project.yml`:

```bash
brew install xcodegen
```

3. In the repo, generate the project:

```bash
cd ios
xcodegen generate
open FiftyTwoLoveCards.xcodeproj
```

4. In Xcode, open **Settings → Accounts** and sign in with your Apple ID. A free Apple ID is enough for a personal debug install. Xcode creates a free development certificate that lasts about 7 days; after it expires, press Run again and Xcode renews it.

## 2. Prepare the iPhone

1. Connect the iPhone with a cable. Tap **Trust** on the phone and enter the passcode.
2. On iOS 16 or later, turn on **Settings → Privacy & Security → Developer Mode**, then restart the phone when asked.
3. Unlock the phone and leave it unlocked the first time Xcode installs the app.

## 3. Install from Xcode

1. At the top of Xcode, set the run destination to your iPhone, not a simulator.
2. Select the **FiftyTwoLoveCards** target → **Signing & Capabilities**.
3. Check **Automatically manage signing**.
4. Choose your Personal Team. The bundle id is `app.lovecards.fiftytwo`. If Apple says that id is already taken, change it to something unique, such as `app.lovecards.fiftytwo.yourname`, in both this screen and `ios/project.yml` (`PRODUCT_BUNDLE_IDENTIFIER`), then run `xcodegen generate` again.
5. Press **Run** (the play button), or **Product → Run**.

The first install can take a minute. If the phone says the developer is not trusted, open **Settings → General → VPN & Device Management**, tap your Apple ID, and tap **Trust**. Then open **52 Love Cards** on the home screen.

## 4. Run again from Cursor on the Mac

Cursor does not replace Xcode for signing or device install. After the project is generated, open the `ios` folder in Cursor to edit Swift files, then use Xcode’s Run button to put the new build on the phone.

From the Mac terminal, with the phone plugged in, this builds for that device using Xcode’s automatic signing:

```bash
cd ios
xcodegen generate
xcrun xcodebuild \
  -project FiftyTwoLoveCards.xcodeproj \
  -scheme FiftyTwoLoveCards \
  -configuration Debug \
  -destination "platform=iOS,name=YOUR IPHONE NAME" \
  -allowProvisioningUpdates \
  build
```

Replace `YOUR IPHONE NAME` with the name shown in Xcode’s destination menu. Installing the built app onto the phone is still **Product → Run** in Xcode. That is the fastest path.

## What this does not do

The GitHub Action in `.github/workflows/ios_compile.yml` only checks that the code compiles on a simulator. It does not sign the app, and it cannot install anything on your phone.
