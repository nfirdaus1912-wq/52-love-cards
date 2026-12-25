import Foundation

enum LegalCopy {
    static let privacy = """
52 Love Cards is a pass-the-phone game for two people. This policy explains what the app stores and what it does not.

Who we are
52 Love Cards. Privacy questions: \(AppConfig.supportEmail)

What stays on your device
Names you enter, cards you create, game scores, favourites, and whether you have seen onboarding are stored only on that phone. We do not operate an account system.

What we fetch
The app downloads a public question catalog so packs can be updated without a store release. That request is a normal HTTPS download. We do not use it to identify you.

Payments
If you subscribe or unlock Lifetime, Apple's App Store processes the payment. We do not receive your card number. Manage or cancel a subscription in your Apple ID settings.

What we do not collect
We do not sell personal data. We do not ask for your location, contacts, or photos. Custom questions you write are not uploaded by the app.

Store ratings and email
If you rate the app, you use the App Store under Apple's policies. If you report a bug by email, you send whatever you include in that message to us.

Children
The app is meant for adults using it together. Do not use it to collect information from children.

Last updated 25 December 2026.
"""

    static let terms = """
By using 52 Love Cards you agree to these terms. If you do not agree, do not use the app.

The game
52 Love Cards is entertainment for two people who choose to play together. Prompts are conversation starters. You are responsible for how you use them and for the well-being of anyone you play with.

Your content
Cards you create stay on your device unless you share them yourself. Do not add content that is illegal or that exploits anyone. You can delete names and cards you wrote from Settings.

Subscriptions and purchases
Paid plans, when offered, are weekly, monthly, or yearly auto-renewing subscriptions or a one-time Lifetime unlock sold through the App Store. The App Store shows the price, billing period, and any trial before you confirm. Subscriptions renew automatically until cancelled at least 24 hours before the end of the current period. Manage or cancel anytime in App Store Account Settings. Deleting the app does not cancel a subscription.

Availability
Packs may be updated over the internet. The app may also work from a copy stored on the device if the network is unavailable. We do not guarantee that every pack or prompt will remain unchanged.

Disclaimer
The app is provided as is. We are not liable for disagreements, missed connections, or any outcome of a conversation the prompts start.

Contact
\(AppConfig.supportEmail)

Last updated 25 December 2026.
"""
}
