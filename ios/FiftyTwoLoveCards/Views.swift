import StoreKit
import SwiftUI
import UIKit

@main
struct FiftyTwoLoveCardsApp: App {
    @StateObject private var model = AppModel()
    @StateObject private var store = Store()

    init() {
        AppAnalytics.start()
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(model)
                .environmentObject(store)
                .preferredColorScheme(.dark)
                .task {
                    async let s: Void = store.start()
                    async let b: Void = model.bootstrap(subscribed: LocalStore.subscribed)
                    _ = await (s, b)
                }
                .onChange(of: store.subscribed) { active in
                    model.leavePaywallIfUnlocked(subscribed: active)
                }
                .onChange(of: store.notice) { notice in
                    if case .success = notice {
                        Task {
                            try? await Task.sleep(nanoseconds: 1_700_000_000)
                            if case .success = store.notice {
                                store.dismissNotice()
                                model.leavePaywallIfUnlocked(subscribed: store.subscribed)
                            }
                        }
                    }
                }
        }
    }
}

private extension Color {
    init(hex: UInt32) {
        self.init(red: Double((hex >> 16) & 0xFF) / 255, green: Double((hex >> 8) & 0xFF) / 255, blue: Double(hex & 0xFF) / 255)
    }
}

private let night = Color(hex: 0x070709)
private let tile = Color(hex: 0x121216)
private let tileTop = Color(hex: 0x1A1A20)
private let pink = Color(hex: 0xFF3D88)
private let pinkSoft = Color(hex: 0xFF5A97)
private let pinkDeep = Color(hex: 0xFF2E7A)
private let cream = Color(hex: 0xFFFDFC)
private let ink = Color(hex: 0x111114)
private let muted = Color(hex: 0x8B8B93)
private let darkBtn = Color(hex: 0x1A1A1F)
private let ghostCard = Color(hex: 0x2A2A30)
private let pinkFill = LinearGradient(colors: [pinkSoft, pinkDeep], startPoint: .leading, endPoint: .trailing)
private let cardRatio: CGFloat = 0.74

struct RootView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store

    var body: some View {
        ZStack {
            night.ignoresSafeArea()
            RadialGradient(colors: [pink.opacity(0.16), .clear], center: .topLeading, startRadius: 0, endRadius: 420)
                .ignoresSafeArea()
            if model.screen == .play && !model.deck.indices.contains(model.index) {
                HomeView()
            } else {
                switch model.screen {
                case .splash: SplashView()
                case .onboarding: OnboardingView()
                case .home: HomeView()
                case .settings: SettingsView()
                case .privacy: LegalView(title: "Privacy Policy", copy: LegalCopy.privacy, url: AppConfig.privacyURL)
                case .terms: LegalView(title: "Terms of Service", copy: LegalCopy.terms, url: AppConfig.termsURL)
                case .howTo: HowToView()
                case .packDetail: PackDetailView()
                case .create: CreateView()
                case .setup: SetupView()
                case .play: PlayView()
                case .recap: RecapView()
                case .paywall: PaywallView()
                }
            }
            if store.notice != .idle {
                PurchaseResultOverlay(notice: store.notice) {
                    let wasSuccess: Bool
                    if case .success = store.notice { wasSuccess = true } else { wasSuccess = false }
                    store.dismissNotice()
                    if wasSuccess {
                        model.leavePaywallIfUnlocked(subscribed: store.subscribed)
                    }
                }
            }
        }
        .roundedFont()
    }
}

private struct PurchaseResultOverlay: View {
    var notice: PurchaseNotice
    var onDismiss: () -> Void

    private var working: Bool {
        if case .working = notice { return true }
        return false
    }

    var body: some View {
        ZStack {
            Color.black.opacity(0.65)
                .ignoresSafeArea()
                .onTapGesture {
                    if !working { onDismiss() }
                }
            VStack(spacing: 14) {
                switch notice {
                case .working:
                    ProgressView()
                        .tint(pink)
                        .scaleEffect(1.4)
                        .frame(width: 48, height: 48)
                    Text("Checking with App Store")
                        .font(.headline.bold())
                        .foregroundStyle(.white)
                        .multilineTextAlignment(.center)
                    Text("This can take a moment.")
                        .font(.subheadline)
                        .foregroundStyle(muted)
                        .multilineTextAlignment(.center)
                case .success(let title, let message):
                    Image(systemName: "checkmark.circle.fill")
                        .font(.system(size: 48))
                        .foregroundStyle(pink)
                    Text(title)
                        .font(.title3.weight(.heavy))
                        .foregroundStyle(.white)
                        .multilineTextAlignment(.center)
                    Text(message)
                        .font(.subheadline)
                        .foregroundStyle(muted)
                        .multilineTextAlignment(.center)
                    Button("OK") { onDismiss() }
                        .buttonStyle(PrimaryButton())
                        .padding(.top, 4)
                case .failed(let title, let message):
                    Text("!")
                        .font(.system(size: 26, weight: .heavy))
                        .foregroundStyle(pink)
                        .frame(width: 50, height: 50)
                        .overlay(Circle().stroke(pink, lineWidth: 2))
                    Text(title)
                        .font(.title3.weight(.heavy))
                        .foregroundStyle(.white)
                        .multilineTextAlignment(.center)
                    Text(message)
                        .font(.subheadline)
                        .foregroundStyle(muted)
                        .multilineTextAlignment(.center)
                    Button("OK") { onDismiss() }
                        .buttonStyle(PrimaryButton())
                        .padding(.top, 4)
                case .idle:
                    EmptyView()
                }
            }
            .padding(.horizontal, 22)
            .padding(.vertical, 26)
            .frame(maxWidth: 380)
            .background(tileTop)
            .overlay(RoundedRectangle(cornerRadius: 28, style: .continuous).stroke(pink.opacity(0.45), lineWidth: 1.5))
            .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
            .padding(24)
        }
    }
}

extension View {
    @ViewBuilder func roundedFont() -> some View {
        if #available(iOS 16.1, *) {
            fontDesign(.rounded)
        } else {
            self
        }
    }
}

struct SplashView: View {
    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: "heart.fill").font(.largeTitle).foregroundStyle(pink)
            (Text("52 Love ").foregroundColor(.white) + Text("Cards").foregroundColor(pink))
                .font(.system(size: 30, weight: .heavy))
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

struct Interest {
    var emoji: String
    var label: String
    var packId: String
    var sample: String
    var highlight: String
}

private let interests = [
    Interest(emoji: "❤️", label: "Just us, having fun", packId: "couple", sample: "What is one thing they do that makes you feel chosen, not just included?", highlight: "feel chosen"),
    Interest(emoji: "🌙", label: "Lonely or disconnected", packId: "deep", sample: "What would you want them to know if you went quiet for a week?", highlight: "went quiet for a week"),
    Interest(emoji: "✈️", label: "Long distance", packId: "long_distance", sample: "What time of day is hardest when you are apart, and why?", highlight: "hardest when you are apart"),
    Interest(emoji: "♾️", label: "Deeply in love", packId: "soulmates", sample: "When do they feel most like home to you?", highlight: "most like home"),
    Interest(emoji: "🔥", label: "Spice things up", packId: "spicy", sample: "What kind of look from them still makes your stomach drop in a good way?", highlight: "stomach drop"),
    Interest(emoji: "🎲", label: "Silly and playful", packId: "wyr", sample: "Would they rather talk for hours or sit in easy quiet?", highlight: "talk for hours"),
]

private let onboardSteps = 5

private enum SoftMood {
    case fine, sad
}

struct OnboardingView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store
    @State private var picked: [String] = []
    @State private var revealed = false
    @State private var sampleIndex = 0
    @State private var mark = 0
    @State private var drag: CGFloat = 0
    @State private var busy = false
    @State private var mood: SoftMood = .fine
    @State private var exiting = false

    private var step: Int { min(model.onboardPage, onboardSteps - 1) }
    private var chosen: [Interest] { picked.compactMap { id in interests.first { $0.packId == id } } }
    private var deckOrder: [Interest] { chosen + interests.filter { !picked.contains($0.packId) } }
    private var sample: Interest { deckOrder[sampleIndex % deckOrder.count] }
    private var firstPack: String { chosen.first?.packId ?? "couple" }
    private var names: String {
        "\(model.nameA.isEmpty ? "You" : model.nameA)  ❤️  \(model.nameB.isEmpty ? "Them" : model.nameB)"
    }

    private var headline: (String, String) {
        switch step {
        case 0: return ("Get closer, one ", "card at a time")
        case 1: return ("What brings ", "you two here?")
        case 2: return ("Tap to ", "flip")
        case 3: return ("Now ", "score it")
        default: return ("Who's ", "playing?")
        }
    }

    private var subtitle: String {
        switch step {
        case 0: return "Swipe the card to begin."
        case 1: return "Pick one or more. We'll deal your first cards from them."
        case 2: return revealed ? "Read it out loud and answer honestly. Tap the card for another." : "Every card is a question for the two of you."
        case 3: return "Your partner just answered. Give their answer a mark from 1 to 10."
        default: return "Optional. Names show on each turn, and you can add them later."
        }
    }

    private var footerState: (String, Bool) {
        switch step {
        case 1: return (picked.isEmpty ? "Pick at least one" : "Continue", !picked.isEmpty)
        case 2: return (revealed ? "Next" : "Flip the card", true)
        case 3: return (mark == 0 ? "Pick a mark" : "Next", mark > 0)
        default: return ("Next", true)
        }
    }

    var body: some View {
        ZStack(alignment: .topTrailing) {
            VStack(alignment: .leading, spacing: 0) {
                HStack {
                    HStack(spacing: 6) {
                        ForEach(0..<onboardSteps, id: \.self) { n in
                            Capsule().fill(n <= step ? pink : Color.white.opacity(0.2)).frame(width: n == step ? 22 : 8, height: 8)
                        }
                    }
                    Spacer()
                    if step < onboardSteps - 1 {
                        Button("Skip") { leaveOnboard { model.skipOnboard(subscribed: store.subscribed) } }.foregroundStyle(muted)
                    }
                }
                .frame(height: 44)
                (Text(headline.0).foregroundColor(.white) + Text(headline.1).foregroundColor(pink))
                    .font(.system(size: 30, weight: .heavy))
                    .padding(.top, 8)
                Text(subtitle)
                    .font(.subheadline)
                    .foregroundStyle(muted)
                    .padding(.top, 8)
                content
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding(.vertical, 16)
                footer
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 12)

            SoftCompanion(mood: mood)
                .padding(.top, 52)
                .padding(.trailing, 8)
                .allowsHitTesting(false)
                .zIndex(20)
        }
    }

    @ViewBuilder private var content: some View {
        switch step {
        case 0: swipeIntro
        case 1: interestGrid
        case 2:
            FlipCard(revealed: revealed, text: sample.sample, badge: model.packName(sample.packId), packId: sample.packId, highlight: sample.highlight) {
                if revealed { withAnimation { sampleIndex += 1 } } else { revealed = true }
            }
        case 3: ScoreDemo(question: sample.sample, mark: $mark)
        default: namesStep
        }
    }

    @ViewBuilder private var footer: some View {
        if step == onboardSteps - 1 {
            let named = !model.nameA.trimmingCharacters(in: .whitespaces).isEmpty || !model.nameB.trimmingCharacters(in: .whitespaces).isEmpty
            Button { model.finishOnboard(pack: firstPack, subscribed: store.subscribed) } label: {
                Label("Continue", systemImage: "arrow.right").labelStyle(TrailingIcon())
            }
            .buttonStyle(PrimaryButton())
            .disabled(!named || exiting)
            .opacity(named ? 1 : 0.45)
            Button("Skip for now") { leaveOnboard { model.finishOnboard(pack: firstPack, keepNames: false, subscribed: store.subscribed) } }
                .foregroundStyle(muted)
                .frame(maxWidth: .infinity)
                .padding(.top, 12)
                .disabled(exiting)
        } else {
            let state = footerState
            Button { advance() } label: {
                Label(state.0, systemImage: "arrow.right").labelStyle(TrailingIcon())
            }
            .buttonStyle(PrimaryButton())
            .disabled(!state.1 || exiting)
            .opacity(state.1 ? 1 : 0.45)
        }
    }

    func leaveOnboard(_ action: @escaping () -> Void) {
        if exiting { return }
        exiting = true
        withAnimation(.easeInOut(duration: 0.25)) { mood = .sad }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.7) { action() }
    }

    private var swipeIntro: some View {
        VStack(spacing: 12) {
            SwipeCardStack(
                frontText: "Real questions for couples, written to get you talking. One phone, two people, no small talk.",
                frontBadge: "Welcome",
                frontPack: "couple",
                peekText: nil,
                peekBadge: "",
                peekPack: "couple",
                offset: drag,
                frontHeading: "52 Love Cards"
            )
            .gesture(
                DragGesture()
                    .onChanged { drag = $0.translation.width }
                    .onEnded { v in
                        if abs(v.translation.width) > 100 {
                            flyIntro(right: v.translation.width > 0)
                        } else {
                            withAnimation(.spring()) { drag = 0 }
                        }
                    }
            )
            Text("←  swipe  →").font(.footnote.bold()).foregroundStyle(muted)
        }
    }

    private var interestGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
            ForEach(interests, id: \.packId) { item in
                let on = picked.contains(item.packId)
                Button {
                    if on { picked.removeAll { $0 == item.packId } } else { picked.append(item.packId) }
                } label: {
                    ZStack(alignment: .topLeading) {
                        Text(item.emoji).font(.system(size: 28))
                        if on {
                            Image(systemName: "checkmark.circle.fill")
                                .foregroundStyle(.white)
                                .frame(maxWidth: .infinity, alignment: .topTrailing)
                        }
                        Text(item.label)
                            .font(.subheadline.bold())
                            .foregroundStyle(.white)
                            .multilineTextAlignment(.leading)
                            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomLeading)
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity, minHeight: 108, maxHeight: 108)
                    .background(on ? AnyShapeStyle(pinkFill) : AnyShapeStyle(LinearGradient(colors: [tileTop, tile], startPoint: .top, endPoint: .bottom)))
                    .overlay(RoundedRectangle(cornerRadius: 22).stroke(on ? Color.white.opacity(0.25) : pink.opacity(0.15)))
                    .clipShape(RoundedRectangle(cornerRadius: 22))
                }
                .buttonStyle(.plain)
            }
        }
    }

    private var namesStep: some View {
        VStack(spacing: 12) {
            field("Your name", $model.nameA)
            field("Your partner's name", $model.nameB)
            Text(names)
                .font(.system(size: 24, weight: .heavy))
                .foregroundStyle(.white)
                .multilineTextAlignment(.center)
                .padding(.top, 16)
        }
    }

    func advance() {
        if step == 2 && !revealed {
            revealed = true
            return
        }
        if step == 0 {
            flyIntro(right: true)
            return
        }
        model.nextOnboard()
    }

    func flyIntro(right: Bool) {
        if busy { return }
        busy = true
        withAnimation(.easeIn(duration: 0.28)) { drag = right ? 520 : -520 }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.28) {
            model.nextOnboard()
            drag = 0
            busy = false
        }
    }
}

private struct SoftCompanion: View {
    var mood: SoftMood = .fine
    @State private var bob = false

    var body: some View {
        ZStack(alignment: .bottom) {
            Ellipse()
                .fill(Color.black.opacity(0.28))
                .frame(width: 46, height: 12)
                .offset(y: 4)
            ZStack {
                SoftLimb().offset(x: -22, y: 34).rotationEffect(.degrees(mood == .sad ? 8 : 18))
                SoftLimb().offset(x: 22, y: 34).rotationEffect(.degrees(mood == .sad ? -8 : -18))
                SoftLimb().frame(width: 16, height: 24).offset(x: -10, y: 58)
                SoftLimb().frame(width: 16, height: 24).offset(x: 10, y: 58)
                Circle()
                    .fill(RadialGradient(colors: [pinkSoft, pink, pinkDeep], center: .topLeading, startRadius: 4, endRadius: 36))
                    .frame(width: 50, height: 46)
                    .overlay(
                        Image(systemName: "heart.fill")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(.white.opacity(0.92))
                    )
                    .offset(y: 28)
                SoftHead(mood: mood)
                    .offset(y: -18)
            }
            .rotation3DEffect(.degrees(mood == .sad ? -4 : 14), axis: (x: 0.15, y: 1, z: 0.05), perspective: 0.55)
            .offset(y: mood == .sad ? 6 : (bob ? -7 : 3))
            .animation(.easeInOut(duration: 0.28), value: mood)
        }
        .frame(width: 92, height: 122)
        .onAppear {
            withAnimation(.easeInOut(duration: 1.35).repeatForever(autoreverses: true)) { bob = true }
        }
        .accessibilityHidden(true)
    }
}

private struct SoftLimb: View {
    var body: some View {
        Capsule()
            .fill(RadialGradient(colors: [Color(hex: 0xFFC0DA), pink, pinkDeep], center: .top, startRadius: 2, endRadius: 18))
            .frame(width: 16, height: 30)
    }
}

private struct SoftHead: View {
    var mood: SoftMood

    var body: some View {
        ZStack {
            Circle()
                .fill(RadialGradient(colors: [Color(hex: 0xFFD0E4), pinkSoft, pinkDeep], center: .topLeading, startRadius: 6, endRadius: 40))
                .frame(width: 62, height: 60)
            Ellipse()
                .fill(RadialGradient(colors: [.white, Color(hex: 0xFFF1F6)], center: .top, startRadius: 2, endRadius: 28))
                .frame(width: 44, height: 34)
                .offset(y: 4)
            HStack(spacing: 14) {
                SoftEye(mood: mood)
                SoftEye(mood: mood)
            }
            .offset(y: 2)
            HStack(spacing: 22) {
                Capsule().fill(Color(hex: 0xFF9BC4)).frame(width: 7, height: 4)
                Capsule().fill(Color(hex: 0xFF9BC4)).frame(width: 7, height: 4)
            }
            .offset(y: 12)
            Capsule()
                .stroke(Color(hex: 0x2A2030), lineWidth: 2)
                .frame(width: mood == .sad ? 14 : 15, height: mood == .sad ? 10 : 8)
                .offset(y: mood == .sad ? 18 : 16)
                .rotationEffect(.degrees(mood == .sad ? 180 : 0))
            if mood == .sad {
                Capsule()
                    .fill(Color(hex: 0x7EC8FF))
                    .frame(width: 4, height: 8)
                    .offset(x: 12, y: 20)
            }
        }
        .frame(width: 62, height: 60)
    }
}

private struct SoftEye: View {
    var mood: SoftMood

    var body: some View {
        ZStack(alignment: .topLeading) {
            Capsule()
                .fill(Color(hex: 0x1C1422))
                .frame(width: 7, height: mood == .sad ? 4 : 8)
            Circle()
                .fill(Color.white)
                .frame(width: 2.5, height: 2.5)
                .offset(x: 1, y: 1)
                .opacity(mood == .sad ? 0 : 1)
        }
    }
}

struct FlipCard: View {
    var revealed: Bool
    var text: String
    var badge: String
    var packId: String
    var highlight: String?
    var onTap: () -> Void

    var body: some View {
        ZStack {
            CardBack().opacity(revealed ? 0 : 1)
            QuestionCard(text: text, badge: badge, packId: packId, highlight: highlight)
                .id(text)
                .transition(.opacity)
                .rotation3DEffect(.degrees(180), axis: (x: 0, y: 1, z: 0))
                .opacity(revealed ? 1 : 0)
        }
        .rotation3DEffect(.degrees(revealed ? 180 : 0), axis: (x: 0, y: 1, z: 0), perspective: 0.5)
        .animation(.easeInOut(duration: 0.5), value: revealed)
        .contentShape(Rectangle())
        .onTapGesture(perform: onTap)
    }
}

struct CardBack: View {
    @State private var beat = false

    var body: some View {
        RoundedRectangle(cornerRadius: 30, style: .continuous)
            .fill(LinearGradient(colors: [pinkSoft, pinkDeep], startPoint: .topLeading, endPoint: .bottomTrailing))
            .overlay(RoundedRectangle(cornerRadius: 30, style: .continuous).stroke(Color.white.opacity(0.18), lineWidth: 6))
            .overlay(
                VStack(spacing: 10) {
                    Image(systemName: "heart.fill")
                        .font(.system(size: 64))
                        .foregroundStyle(.white)
                        .scaleEffect(beat ? 1.12 : 1)
                    Text("52 Love Cards").font(.system(size: 26, weight: .heavy)).foregroundStyle(.white)
                    Text("Tap to flip").font(.subheadline.bold()).foregroundStyle(.white.opacity(0.85))
                }
            )
            .aspectRatio(cardRatio, contentMode: .fit)
            .shadow(color: .black.opacity(0.4), radius: 20, y: 12)
            .onAppear {
                withAnimation(.easeInOut(duration: 0.7).repeatForever(autoreverses: true)) { beat = true }
            }
    }
}

struct ScoreDemo: View {
    var question: String
    @Binding var mark: Int

    private var reaction: String {
        mark <= 3 ? "Tough crowd 😅" : (mark <= 7 ? "Solid answer 👍" : "That one landed 💘")
    }

    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 6) {
                Text("THE QUESTION").font(.caption2.bold()).kerning(1.5).foregroundStyle(pink)
                Text(question).font(.headline).foregroundStyle(.white)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(18)
            .background(tile)
            .overlay(RoundedRectangle(cornerRadius: 24).stroke(pink.opacity(0.15)))
            .clipShape(RoundedRectangle(cornerRadius: 24))
            ZStack {
                if mark > 0 {
                    VStack(spacing: 4) {
                        Text("+\(mark)").font(.system(size: 56, weight: .heavy)).foregroundStyle(pink)
                        Text(reaction).font(.headline).foregroundStyle(.white)
                    }
                    .id(mark)
                    .transition(.scale(scale: 0.5).combined(with: .opacity))
                } else {
                    Text("Tap a number below").foregroundStyle(muted)
                }
            }
            .frame(height: 130)
            .animation(.spring(response: 0.35, dampingFraction: 0.5), value: mark)
            VStack(spacing: 6) {
                HStack(spacing: 6) {
                    ForEach(1...5, id: \.self) { n in chip("\(n)", mark == n) { mark = n } }
                }
                HStack(spacing: 6) {
                    ForEach(6...10, id: \.self) { n in chip("\(n)", mark == n) { mark = n } }
                }
            }
        }
    }
}

struct HowToView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                header(title: "How to play", back: { model.backFromSettings() })
                section("🎯", "The goal", "Get to know each other a little better with every card. Highest total at the end wins, but you both do.")
                section("📱", "Set up", "Tap Start game, add both names, pick 4 to 12 cards, choose one pack or mix them all, then pick a mood.")
                section("💬", "Moods", "Romantic deals questions. Challenge deals things to do. Mix gives you both.")
                section("🔄", "Take turns", "The name on top shows whose turn it is. Read the card out loud, then answer it or do it.")
                section("⭐", "Scoring", "After each answer your partner picks a mark from 1 to 10. It goes to the player whose turn it was. Skip scores nothing.")
                section("🏆", "The end", "After the last card you see both totals. Play again or try another pack.")
                section("✏️", "Your own cards", "Tap Create your own to write a question. It goes into Our cards, a private pack that stays on this phone.")
                Text("The packs").font(.title3.bold()).foregroundStyle(.white).padding(.top, 8)
                ForEach(model.displayPacks()) { pack in
                    section(PackIcons.emoji(pack.id), pack.name, pack.blurb ?? "Cards you wrote together.")
                }
                Button("Start a game") { model.startGame() }
                    .buttonStyle(PrimaryButton())
                    .padding(.top, 8)
            }
            .padding(20)
        }
    }

    func section(_ emoji: String, _ title: String, _ text: String) -> some View {
        HStack(alignment: .top, spacing: 14) {
            Text(emoji)
                .font(.title3)
                .frame(width: 40, height: 40)
                .background(pink.opacity(0.12))
                .clipShape(Circle())
            VStack(alignment: .leading, spacing: 4) {
                Text(title).bold().foregroundStyle(.white)
                Text(text).font(.subheadline).foregroundStyle(muted)
            }
            Spacer(minLength: 0)
        }
        .padding(16)
        .background(tile)
        .overlay(RoundedRectangle(cornerRadius: 18).stroke(pink.opacity(0.12)))
        .clipShape(RoundedRectangle(cornerRadius: 18))
    }
}

struct TileWave: Shape {
    var lift: CGFloat

    func path(in r: CGRect) -> Path {
        let y = r.height * lift
        var p = Path()
        p.move(to: CGPoint(x: 0, y: y + r.height * 0.06))
        p.addCurve(
            to: CGPoint(x: r.width, y: y - r.height * 0.05),
            control1: CGPoint(x: r.width * 0.35, y: y - r.height * 0.14),
            control2: CGPoint(x: r.width * 0.62, y: y + r.height * 0.16)
        )
        p.addLine(to: CGPoint(x: r.width, y: r.height))
        p.addLine(to: CGPoint(x: 0, y: r.height))
        p.closeSubpath()
        return p
    }
}

struct PackTile: View {
    var name: String
    var badge: String? = nil
    var action: () -> Void

    var body: some View {
        Button(action: action) {
            ZStack {
                LinearGradient(colors: [tileTop, tile], startPoint: .top, endPoint: .bottom)
                TileWave(lift: 0.66).fill(LinearGradient(colors: [pink.opacity(0.22), pinkDeep.opacity(0.08)], startPoint: .leading, endPoint: .trailing))
                TileWave(lift: 0.76).fill(LinearGradient(colors: [pink.opacity(0.55), pinkDeep.opacity(0.2)], startPoint: .leading, endPoint: .trailing))
                VStack(alignment: .leading, spacing: 6) {
                    HStack(spacing: 5) {
                        Image(systemName: "heart.fill").font(.caption).foregroundStyle(pink)
                        Text("pack").font(.caption).foregroundStyle(muted)
                    }
                    Text(name)
                        .font(.system(size: 20, weight: .bold))
                        .foregroundStyle(.white)
                        .multilineTextAlignment(.leading)
                        .lineLimit(2)
                        .minimumScaleFactor(0.8)
                }
                .padding(.horizontal, 16)
                .padding(.top, 46)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
                if let badge {
                    Text(badge)
                        .font(.caption2.bold())
                        .foregroundStyle(.white)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(pinkFill)
                        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                        .padding(12)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topTrailing)
                } else {
                    Image(systemName: "heart")
                        .font(.footnote)
                        .foregroundStyle(pink.opacity(0.75))
                        .padding(14)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topTrailing)
                }
                Image(systemName: "chevron.right")
                    .font(.footnote.bold())
                    .foregroundStyle(.white)
                    .frame(width: 34, height: 34)
                    .background(pinkFill)
                    .clipShape(Circle())
                    .padding(12)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
            }
            .aspectRatio(0.95, contentMode: .fit)
            .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 24, style: .continuous)
                    .stroke(LinearGradient(colors: [pink.opacity(0.45), pink.opacity(0.08)], startPoint: .bottom, endPoint: .top), lineWidth: 1)
            )
            .shadow(color: pink.opacity(0.16), radius: 14)
        }
        .buttonStyle(.plain)
    }
}

func highlighted(_ text: String, _ phrase: String?, _ color: Color) -> Text {
    guard let phrase, !phrase.isEmpty, let r = text.range(of: phrase, options: .caseInsensitive) else {
        return Text(text).foregroundColor(ink)
    }
    return Text(text[..<r.lowerBound]).foregroundColor(ink)
        + Text(text[r]).foregroundColor(color)
        + Text(text[r.upperBound...]).foregroundColor(ink)
}

struct QuestionCard: View {
    var text: String
    var badge: String
    var packId: String
    var heading: String? = nil
    var highlight: String? = nil
    var options: [String]? = nil
    var picked: Int? = nil
    var onPick: ((Int) -> Void)? = nil

    var body: some View {
        GeometryReader { g in
            let artH = g.size.height * 0.46
            let hasOptions = !(options ?? []).isEmpty
            ZStack(alignment: .top) {
                cream
                VStack(spacing: 0) {
                    Spacer(minLength: 0)
                    Image(PackIcons.mascot(packId))
                        .resizable()
                        .scaledToFill()
                        .frame(width: g.size.width, height: artH)
                        .clipped()
                        .overlay(alignment: .top) {
                            LinearGradient(colors: [cream, cream.opacity(0)], startPoint: .top, endPoint: .bottom)
                                .frame(height: artH * 0.35)
                        }
                }
                VStack(spacing: 0) {
                    HStack {
                        Text("\(PackIcons.emoji(packId))  \(badge)")
                            .font(.caption.bold())
                            .foregroundStyle(pink)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(pink.opacity(0.1))
                            .clipShape(Capsule())
                        Spacer()
                    }
                    Spacer(minLength: 8)
                    ScrollView(showsIndicators: false) {
                        VStack(spacing: 10) {
                            if let heading {
                                Text(heading).font(.system(size: 22, weight: .heavy)).foregroundStyle(ink)
                                Text(text)
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundStyle(ink.opacity(0.75))
                                    .lineSpacing(6)
                                    .multilineTextAlignment(.leading)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                            } else if let options, !options.isEmpty {
                                highlighted(text, highlight, PackIcons.accent(packId))
                                    .font(.system(size: 16, weight: .heavy))
                                    .multilineTextAlignment(.center)
                                VStack(spacing: 5) {
                                    ForEach(Array(options.enumerated()), id: \.offset) { idx, option in
                                        let on = picked == idx
                                        Button {
                                            onPick?(idx)
                                        } label: {
                                            Text(option)
                                                .font(.system(size: 13, weight: .bold))
                                                .foregroundColor(on ? .white : ink)
                                                .multilineTextAlignment(.center)
                                                .frame(maxWidth: .infinity)
                                                .padding(.vertical, 7)
                                                .padding(.horizontal, 10)
                                                .background(on ? PackIcons.accent(packId) : Color.black.opacity(0.06))
                                                .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                                        }
                                        .buttonStyle(.plain)
                                    }
                                }
                                .padding(.top, 4)
                            } else {
                                highlighted(text, highlight, PackIcons.accent(packId))
                                    .font(.system(size: 24, weight: .heavy))
                                    .multilineTextAlignment(.center)
                                    .minimumScaleFactor(0.7)
                            }
                        }
                        .frame(maxWidth: .infinity)
                        .frame(minHeight: max(0, (g.size.height - artH) - (hasOptions ? 56 : 70)))
                    }
                    Spacer(minLength: 4)
                }
                .padding(20)
                .frame(height: g.size.height - artH + 24)
            }
        }
        .aspectRatio(cardRatio, contentMode: .fit)
        .clipShape(RoundedRectangle(cornerRadius: 30, style: .continuous))
        .shadow(color: .black.opacity(0.4), radius: 20, y: 12)
    }
}

func topTab(_ title: String, _ on: Bool, action: @escaping () -> Void) -> some View {
    Button(action: action) {
        VStack(spacing: 4) {
            Text(title).font(.subheadline.weight(.semibold)).foregroundStyle(on ? pink : muted)
            Capsule().fill(on ? pink : .clear).frame(width: 26, height: 3)
        }
    }
    .buttonStyle(.plain)
}

struct HomeView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store
    private let cols = [GridItem(.flexible(), spacing: 14), GridItem(.flexible(), spacing: 14)]

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .center, spacing: 12) {
                if store.subscribed {
                    Text("VIP ✓")
                        .font(.subheadline.weight(.heavy))
                        .foregroundStyle(pink)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 7)
                        .background(pink.opacity(0.16))
                        .overlay(Capsule().stroke(pink.opacity(0.55), lineWidth: 1))
                        .clipShape(Capsule())
                } else {
                    Button { model.openPaywall(hard: false, source: "home") } label: {
                        Text("Premium")
                            .font(.subheadline.bold())
                            .foregroundStyle(.white)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                            .background(pinkFill)
                            .clipShape(Capsule())
                    }
                    .buttonStyle(.plain)
                }
                Spacer()
                topTab("Create", false) { model.go(.create) }
                topTab("Game", true) {}
                Button { model.go(.settings) } label: {
                    Image(systemName: "gearshape.fill").foregroundStyle(muted).padding(4)
                }
            }
            .padding(.horizontal, 18)
            .padding(.top, 14)
            (Text("Select a ").foregroundColor(.white) + Text("Pack").foregroundColor(pink))
                .font(.system(size: 26, weight: .heavy))
                .padding(.horizontal, 18)
                .padding(.top, 10)
            Text("Catalog v\(model.catalog.version) • \(model.cards.count) Questions Loaded | \(model.loading ? "Checking" : (model.catalogLive ? "Live" : "Offline copy"))")
                .font(.caption)
                .foregroundStyle(muted)
                .padding(.horizontal, 18)
                .padding(.top, 4)
                .onTapGesture { Task { await model.refreshCatalog() } }
            if model.displayPacks().isEmpty {
                VStack(spacing: 20) {
                    Text(model.loading ? "Loading cards…" : "Couldn't load the cards. Check your internet connection.")
                        .font(.body)
                        .foregroundStyle(muted)
                        .multilineTextAlignment(.center)
                    if !model.loading {
                        Button { Task { await model.refreshCatalog(fromError: true) } } label: {
                            Label("Try again", systemImage: "arrow.clockwise")
                        }
                        .buttonStyle(PrimaryButton())
                        .frame(width: 200)
                    }
                }
                .padding(32)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                ScrollView {
                    LazyVGrid(columns: cols, spacing: 14) {
                        PackTile(name: "Favourites", badge: store.subscribed ? nil : "Premium") {
                            model.openPack("favourites", subscribed: store.subscribed)
                        }
                        ForEach(model.displayPacks()) { pack in
                            let open = model.isPackOpen(pack.id, subscribed: store.subscribed)
                            PackTile(name: pack.name, badge: open ? nil : "Pro") {
                                model.openPack(pack.id, subscribed: store.subscribed)
                            }
                        }
                    }
                    .padding(16)
                }
            }
            HStack(spacing: 12) {
                Button { model.go(.create) } label: {
                    Label("Create your own", systemImage: "plus")
                }
                .buttonStyle(GhostButton())
                Button("Start game") { model.startGame() }
                    .buttonStyle(PrimaryButton())
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 12)
        }
    }
}

struct SwipeCardStack: View {
    var frontText: String
    var frontBadge: String
    var frontPack: String
    var peekText: String?
    var peekBadge: String
    var peekPack: String
    var offset: CGFloat
    var frontHeading: String? = nil
    var peekHeading: String? = nil
    var frontHighlight: String? = nil
    var peekHighlight: String? = nil
    var frontOptions: [String]? = nil
    var picked: Int? = nil
    var onPick: ((Int) -> Void)? = nil

    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 30, style: .continuous)
                .fill(ghostCard)
                .aspectRatio(cardRatio, contentMode: .fit)
                .rotationEffect(.degrees(4))
                .scaleEffect(0.97)
            if let peekText {
                QuestionCard(text: peekText, badge: peekBadge, packId: peekPack, heading: peekHeading, highlight: peekHighlight)
                    .scaleEffect(0.94)
                    .opacity(0.9)
            }
            QuestionCard(
                text: frontText,
                badge: frontBadge,
                packId: frontPack,
                heading: frontHeading,
                highlight: frontHighlight,
                options: frontOptions,
                picked: picked,
                onPick: onPick
            )
            .offset(x: offset)
            .rotationEffect(.degrees(Double(offset / 28)))
            .opacity(Double(max(0.15, 1 - abs(offset) / 900)))
        }
    }
}

private struct BottomRoundedShape: Shape {
    var radius: CGFloat

    func path(in rect: CGRect) -> Path {
        let p = UIBezierPath(
            roundedRect: rect,
            byRoundingCorners: [.bottomLeft, .bottomRight],
            cornerRadii: CGSize(width: radius, height: radius)
        )
        return Path(p.cgPath)
    }
}

private struct TopRoundedShape: Shape {
    var radius: CGFloat

    func path(in rect: CGRect) -> Path {
        let p = UIBezierPath(
            roundedRect: rect,
            byRoundingCorners: [.topLeft, .topRight],
            cornerRadii: CGSize(width: radius, height: radius)
        )
        return Path(p.cgPath)
    }
}

struct PaywallView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store
    @State private var selectedId = ""

    private var items: [Store.Item] { store.items }
    private var weekly: Store.Item? { items.first { $0.id == AppConfig.weeklyId } }
    private var monthly: Store.Item? { items.first { $0.id == AppConfig.monthlyId } }
    private var yearly: Store.Item? { items.first { $0.id == AppConfig.yearlyId } }
    private var lifetime: Store.Item? { items.first { $0.id == AppConfig.lifetimeId } }

    private var selectedItem: Store.Item? {
        items.first { $0.id == selectedId }
            ?? monthly
            ?? yearly
            ?? lifetime
            ?? items.first
    }

    private var busy: Bool {
        if case .working = store.notice { return true }
        return false
    }

    private let heroGradient = LinearGradient(
        colors: [Color(hex: 0x4B164C), Color(hex: 0x8A2387), pinkDeep],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )
    private let ctaGradient = LinearGradient(
        colors: [Color(hex: 0x8A2387), Color(hex: 0xB034B2), pinkDeep],
        startPoint: .leading,
        endPoint: .trailing
    )
    private let selectedFill = Color(hex: 0x281224)
    private let greenSave = Color(hex: 0x34D399)

    private var features: [(String, String)] {
        [
            ("infinity", "All 840+ cards"),
            ("heart.fill", "Favourites"),
            ("pencil.line", "Our cards"),
            ("sparkles", "All moods"),
        ]
    }

    var body: some View {
        VStack(spacing: 0) {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 0) {
                    heroHeader
                    planBody
                }
            }
            stickyBottomBar
        }
        .onAppear {
            if selectedId.isEmpty {
                selectedId = monthly?.id ?? yearly?.id ?? lifetime?.id ?? items.first?.id ?? ""
            }
            if items.allSatisfy({ $0.product == nil }) {
                Task { await store.loadProducts() }
            }
        }
    }

    private var heroHeader: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text("52 Love Cards VIP")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 5)
                    .background(Color.white.opacity(0.16))
                    .clipShape(Capsule())
                Spacer()
                Button { model.closePaywall() } label: {
                    Text("✕")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(width: 34, height: 34)
                        .background(Color.white.opacity(0.18))
                        .clipShape(Circle())
                }
                .disabled(busy)
            }
            Text(model.paywallHard ? "Unlock Every Card.\nKeep Playing." : "Unlock Every Card.\nPlay Without Limits.")
                .font(.system(size: 24, weight: .heavy))
                .foregroundStyle(.white)
                .lineSpacing(3)
                .padding(.top, 14)
            Text(
                model.paywallHard
                    ? "Premium opens all 7+ packs, Favourites, and unlimited cards."
                    : "Couple & Soulmates stay free. Unlock all 840+ prompts & Favourites anytime."
            )
            .font(.system(size: 12))
            .foregroundStyle(Color.white.opacity(0.88))
            .padding(.top, 6)
            VStack(alignment: .leading, spacing: 5) {
                Text("✓  All 7+ packs & 840+ couples prompts")
                Text("✓  Favourites pack & heart-saving unlocked")
                Text("✓  Unlimited browsing, Our cards & future packs")
            }
            .font(.system(size: 12, weight: .medium))
            .foregroundStyle(.white)
            .padding(.top, 12)

            HStack(spacing: 8) {
                ForEach(features, id: \.1) { icon, label in
                    VStack(spacing: 5) {
                        Image(systemName: icon)
                            .font(.system(size: 15, weight: .bold))
                            .foregroundStyle(.white)
                            .frame(width: 32, height: 32)
                            .background(pink.opacity(0.28))
                            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                        Text(label)
                            .font(.system(size: 10, weight: .semibold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                            .minimumScaleFactor(0.8)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                    .padding(.horizontal, 4)
                    .background(Color.black.opacity(0.22))
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                }
            }
            .padding(.top, 14)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 16)
        .background(heroGradient)
        .clipShape(BottomRoundedShape(radius: 26))
    }

    private var planBody: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let plan = lifetime {
                let active = selectedItem?.id == plan.id
                ZStack(alignment: .topTrailing) {
                    Button { onPlanTap(plan) } label: {
                        HStack {
                            VStack(alignment: .leading, spacing: 3) {
                                Text("Lifetime Access")
                                    .font(.system(size: 15, weight: .heavy))
                                    .foregroundStyle(.white)
                                Text(plan.note)
                                    .font(.system(size: 11))
                                    .foregroundStyle(muted)
                            }
                            Spacer(minLength: 10)
                            VStack(alignment: .trailing, spacing: 2) {
                                Text(plan.price)
                                    .font(.system(size: 17, weight: .heavy))
                                    .foregroundStyle(pinkSoft)
                                if let badge = plan.badge {
                                    Text(badge)
                                        .font(.system(size: 10, weight: .bold))
                                        .foregroundStyle(greenSave)
                                }
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.top, 16)
                        .padding(.bottom, 14)
                        .background(active ? selectedFill : tileTop)
                        .overlay(
                            RoundedRectangle(cornerRadius: 16, style: .continuous)
                                .stroke(active ? pink : Color.white.opacity(0.12), lineWidth: active ? 2 : 1.5)
                        )
                        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                    }
                    .buttonStyle(.plain)

                    Text("BEST VALUE")
                        .font(.system(size: 10, weight: .heavy))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 3)
                        .background(pink)
                        .clipShape(Capsule())
                        .offset(x: -14, y: -10)
                }
                .padding(.top, 10)
                .padding(.bottom, 14)
            }

            Text("OR PICK A SUBSCRIPTION")
                .font(.system(size: 11, weight: .bold))
                .kerning(0.7)
                .foregroundStyle(muted)

            let gridPlans = [weekly, monthly, yearly].compactMap { $0 }
            if !gridPlans.isEmpty {
                HStack(spacing: 8) {
                    ForEach(gridPlans) { plan in
                        let active = selectedItem?.id == plan.id
                        let isPopular = plan.id == monthly?.id
                        let tag = plan.id == weekly?.id ? "Starter" : (plan.badge ?? "Save")
                        ZStack(alignment: .top) {
                            Button { onPlanTap(plan) } label: {
                                VStack(spacing: 0) {
                                    Text(tag)
                                        .font(.system(size: 10, weight: .bold))
                                        .foregroundStyle(greenSave)
                                        .lineLimit(1)
                                    Text(plan.label)
                                        .font(.system(size: 15, weight: .heavy))
                                        .foregroundStyle(.white)
                                        .lineLimit(1)
                                        .padding(.top, 5)
                                    Text(plan.period)
                                        .font(.system(size: 10))
                                        .foregroundStyle(muted)
                                        .padding(.top, 1)
                                    Rectangle()
                                        .fill(Color.white.opacity(0.08))
                                        .frame(height: 1)
                                        .padding(.vertical, 8)
                                    Text(plan.price)
                                        .font(.system(size: 14, weight: .heavy))
                                        .foregroundStyle(pinkSoft)
                                        .lineLimit(1)
                                        .minimumScaleFactor(0.75)
                                }
                                .frame(maxWidth: .infinity, minHeight: 116)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 12)
                                .background(active ? selectedFill : tileTop)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                                        .stroke(active ? pink : Color.white.opacity(0.12), lineWidth: active ? 2 : 1.5)
                                )
                                .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                            }
                            .buttonStyle(.plain)

                            if isPopular {
                                Text("POPULAR")
                                    .font(.system(size: 9, weight: .heavy))
                                    .foregroundStyle(.white)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 2)
                                    .background(Color(hex: 0x8A2387))
                                    .clipShape(Capsule())
                                    .offset(y: -9)
                            }
                        }
                    }
                }
                .padding(.top, 14)
            }

            if selectedItem?.id == weekly?.id, let weeklyNote = weekly?.note {
                Text(weeklyNote)
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(pinkSoft)
                    .frame(maxWidth: .infinity)
                    .padding(.top, 10)
            }

            if let error = model.error {
                Text(error)
                    .font(.footnote)
                    .foregroundStyle(pink)
                    .padding(.top, 8)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
    }

    private var stickyBottomBar: some View {
        let ctaText: String = {
            guard let s = selectedItem else { return "Continue" }
            if s.id == lifetime?.id { return "Unlock Lifetime — \(s.price)" }
            return "Continue — \(s.price)"
        }()
        return VStack(spacing: 8) {
            Button {
                if let item = selectedItem {
                    Task { await store.buy(item) }
                }
            } label: {
                Text(ctaText)
                    .font(.system(size: 15, weight: .heavy))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
                    .background(ctaGradient)
                    .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            }
            .buttonStyle(.plain)
            .disabled(selectedItem == nil || busy)

            HStack(spacing: 8) {
                Button {
                    Task { await store.restore(source: "paywall") }
                } label: {
                    Text("Restore purchases")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(pinkSoft)
                        .frame(maxWidth: .infinity)
                        .frame(height: 38)
                        .background(tileTop)
                        .overlay(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .stroke(pink.opacity(0.5), lineWidth: 1)
                        )
                        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                }
                .buttonStyle(.plain)
                .disabled(busy)

                Button {
                    model.closePaywall()
                } label: {
                    Text(model.paywallHard ? "Not now" : "Continue free →")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(muted)
                        .frame(height: 38)
                        .padding(.horizontal, 12)
                }
                .buttonStyle(.plain)
                .disabled(busy)
            }

            HStack(spacing: 0) {
                Text("App Store · Auto-renews until cancelled · ")
                    .foregroundStyle(muted)
                Button("Terms") { model.openLegal(.terms) }
                    .foregroundStyle(pinkSoft)
                    .fontWeight(.semibold)
                Text(" · ")
                    .foregroundStyle(muted)
                Button("Privacy") { model.openLegal(.privacy) }
                    .foregroundStyle(pinkSoft)
                    .fontWeight(.semibold)
            }
            .font(.system(size: 10))
            .frame(maxWidth: .infinity)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(tile)
        .overlay(TopRoundedShape(radius: 20).stroke(pink.opacity(0.16), lineWidth: 1))
        .clipShape(TopRoundedShape(radius: 20))
    }

    private func onPlanTap(_ item: Store.Item) {
        if selectedItem?.id == item.id {
            Task { await store.buy(item) }
        } else {
            selectedId = item.id
        }
    }
}

struct SettingsView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            header(title: "Settings", back: { model.goHome() })
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    row("How to play", "Rules, scoring and what each pack is for") { model.go(.howTo) }
                    row("Privacy Policy", "Read in the app or open the web page") { model.openLegal(.privacy) }
                    row("Terms of Service", "Read in the app or open the web page") { model.openLegal(.terms) }
                    if !store.subscribed {
                        row("Upgrade", "Unlock every pack, Favourites, and unlimited play") {
                            model.openPaywall(hard: false, source: "settings")
                        }
                    }
                    row("Restore purchases", "Already paid? Check the App Store") {
                        Task { await store.restore(source: "settings") }
                    }
                    row("Manage subscription", "Cancel or change a plan in the App Store") {
                        if let url = URL(string: "https://apps.apple.com/account/subscriptions") {
                            UIApplication.shared.open(url)
                        }
                    }
                    row("Rate our app", "Leave a rating on the App Store") {
                        if let url = URL(string: "https://apps.apple.com/search?term=52%20Love%20Cards") {
                            UIApplication.shared.open(url)
                        }
                    }
                    row("Report a bug", "Opens email to \(AppConfig.supportEmail)") {
                        let mail = "mailto:\(AppConfig.supportEmail)?subject=52%20Love%20Cards%20bug%20report"
                        if let url = URL(string: mail) { UIApplication.shared.open(url) }
                    }
                    row(
                        "Reset seen cards",
                        model.usedIds.isEmpty
                            ? "All cards are fresh right now."
                            : "\(model.usedIds.count) played on this device — tap to reshuffle fresh."
                    ) {
                        model.resetSeenCards()
                    }
                    row("Delete data on this device", "Removes names and cards you wrote. Does not cancel a subscription.") {
                        model.clearPersonalData()
                    }
                }
                .padding(.vertical, 12)
            }
        }
        .padding(.horizontal, 12)
    }

    func row(_ title: String, _ subtitle: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 4) {
                Text(title).foregroundStyle(.white).bold()
                Text(subtitle).font(.footnote).foregroundStyle(muted)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(18)
            .background(tile)
            .overlay(RoundedRectangle(cornerRadius: 18).stroke(pink.opacity(0.12)))
            .clipShape(RoundedRectangle(cornerRadius: 18))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 8)
    }
}

struct LegalView: View {
    @EnvironmentObject var model: AppModel
    var title: String
    var copy: String
    var url: String

    var body: some View {
        VStack(alignment: .leading) {
            header(title: title, back: { model.backFromSettings() })
            ScrollView {
                Text(copy).foregroundStyle(.white.opacity(0.9)).padding(20)
            }
            if let link = URL(string: url) {
                Link("Open on the web", destination: link)
                    .foregroundStyle(pink)
                    .padding()
                    .frame(maxWidth: .infinity)
            }
        }
    }
}

struct PackDetailView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store
    @State private var offset: CGFloat = 0
    @State private var busy = false

    var packCards: [Card] { model.orderedPackCards() }
    var name: String { model.packName(model.selectedPackId) }
    var packId: String { model.selectedPackId ?? "couple" }

    var body: some View {
        let card = packCards.indices.contains(model.packIndex) ? packCards[model.packIndex] : nil
        let peek = packCards.indices.contains(model.packIndex + 1) ? packCards[model.packIndex + 1] : nil
        VStack(spacing: 0) {
            header(title: name, emoji: PackIcons.emoji(packId), balance: 40, back: { model.goHome() }) {
                HStack(spacing: 8) {
                    if let card {
                        Button {
                            model.onHeart(card.id, subscribed: store.subscribed)
                        } label: {
                            Image(systemName: model.favorites.contains(card.id) ? "heart.fill" : "heart")
                                .foregroundStyle(pink)
                                .frame(width: 34, height: 34)
                        }
                        ShareLink(item: "\(name)\n\n\(card.text)") {
                            Image(systemName: "square.and.arrow.up")
                                .foregroundStyle(.white)
                                .frame(width: 34, height: 34)
                        }
                    }
                }
            }
            progress(model.packIndex + 1, max(packCards.count, 1))
            Spacer()
            if let card {
                SwipeCardStack(
                    frontText: card.text,
                    frontBadge: name,
                    frontPack: packId,
                    peekText: peek?.text,
                    peekBadge: name,
                    peekPack: packId,
                    offset: offset,
                    frontHighlight: card.highlight,
                    peekHighlight: peek?.highlight,
                    frontOptions: card.options,
                    picked: model.pickedOption,
                    onPick: { model.pickOption($0) }
                )
                .padding(.horizontal, 24)
                .gesture(
                    DragGesture(minimumDistance: 20)
                        .onChanged { v in
                            if abs(v.translation.width) > abs(v.translation.height) {
                                offset = v.translation.width
                            }
                        }
                        .onEnded { v in
                            if abs(v.translation.width) > abs(v.translation.height) {
                                if v.translation.width < -100 && model.packIndex < packCards.count - 1 {
                                    swipe(false) { model.nextPackCard(subscribed: store.subscribed) }
                                } else if v.translation.width > 100 && model.packIndex > 0 {
                                    swipe(true) { model.backFromPack() }
                                } else {
                                    withAnimation(.spring()) { offset = 0 }
                                }
                            } else {
                                withAnimation(.spring()) { offset = 0 }
                            }
                        }
                )
            } else {
                Text("No cards yet. Create one.").foregroundStyle(.white)
            }
            Spacer()
            HStack(spacing: 12) {
                Button { swipe(false) { model.backFromPack() } } label: {
                    Label("Back", systemImage: "arrow.left")
                }
                .buttonStyle(GhostButton())
                Button {
                    if model.packIndex < packCards.count - 1 {
                        swipe(true) { model.nextPackCard(subscribed: store.subscribed) }
                    }
                } label: {
                    Label("Next", systemImage: "arrow.right")
                }
                .buttonStyle(GhostButton())
            }
            .padding(.horizontal, 16)
            .padding(.top, 16)
            Button { model.startGame() } label: {
                Label("Play this pack", systemImage: "play.fill").labelStyle(TrailingIcon())
            }
            .buttonStyle(PrimaryButton())
            .padding(16)
        }
        .onChange(of: model.packIndex) { _ in
            offset = 0
            busy = false
        }
    }

    func swipe(_ right: Bool, then: @escaping () -> Void) {
        if busy { return }
        if right && model.packIndex >= packCards.count - 1 { return }
        busy = true
        withAnimation(.easeIn(duration: 0.28)) { offset = right ? 520 : -520 }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.28) {
            then()
            offset = 0
            busy = false
        }
    }
}

struct CreateView: View {
    @EnvironmentObject var model: AppModel
    @FocusState private var typing: Bool
    @State private var previewing = false

    private var hasText: Bool { !model.createText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            header(title: "Create", back: { model.goHome() })
            if !typing {
                HStack(spacing: 16) {
                    Spacer()
                    topTab("Create", true) {}
                    topTab("Game", false) { model.startGame() }
                }
                Text("New cards go into Our cards, a pack just for you two.").foregroundStyle(muted).font(.footnote)
            }
            questionBox
            if let error = model.error { Text(error).foregroundStyle(pink) }
            HStack {
                chip("Romantic", model.createMood == "romantic") { model.createMood = "romantic" }
                chip("Challenge", model.createMood == "challenge") { model.createMood = "challenge" }
            }
            HStack {
                chip("Know me", model.createRound == "know_me") { model.createRound = "know_me" }
                chip("Your turn", model.createRound == "your_turn") { model.createRound = "your_turn" }
            }
            Button("Save to Our cards") { model.saveCustom() }
                .buttonStyle(PrimaryButton())
                .disabled(!hasText)
                .opacity(hasText ? 1 : 0.45)
        }
        .padding(20)
        .overlay {
            if previewing { preview }
        }
    }

    private var questionBox: some View {
        VStack(alignment: .leading, spacing: 12) {
            ZStack(alignment: .topLeading) {
                if model.createText.isEmpty {
                    Text("Type your question here…")
                        .font(.system(size: 22, weight: .bold))
                        .foregroundStyle(muted)
                        .padding(.top, 8)
                        .padding(.leading, 5)
                }
                TextEditor(text: $model.createText)
                    .focused($typing)
                    .font(.system(size: 22, weight: .bold))
                    .foregroundStyle(.white)
                    .tint(pink)
                    .scrollContentBackground(.hidden)
                    .onChange(of: model.createText) { v in
                        if v.count > 200 { model.createText = String(v.prefix(200)) }
                    }
            }
            .frame(maxHeight: .infinity)
            HStack {
                Text("\(model.createText.count)/200").font(.footnote.weight(.semibold)).foregroundStyle(muted)
                Spacer()
                Button {
                    typing = false
                    previewing = true
                } label: {
                    Label("Preview", systemImage: "eye.fill")
                        .font(.subheadline.bold())
                        .foregroundStyle(hasText ? pink : muted)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(hasText ? pink.opacity(0.16) : Color.white.opacity(0.06))
                        .clipShape(Capsule())
                }
                .disabled(!hasText)
            }
        }
        .padding(16)
        .frame(maxHeight: .infinity)
        .background(LinearGradient(colors: [tileTop, tile], startPoint: .top, endPoint: .bottom))
        .overlay(RoundedRectangle(cornerRadius: 26).stroke(pink.opacity(hasText ? 0.5 : 0.15)))
        .clipShape(RoundedRectangle(cornerRadius: 26))
    }

    private var preview: some View {
        ZStack {
            Color.black.opacity(0.75).ignoresSafeArea().onTapGesture { previewing = false }
            VStack(spacing: 20) {
                QuestionCard(text: model.createText.trimmingCharacters(in: .whitespacesAndNewlines), badge: "Our cards", packId: "our_cards")
                Button("Back to editing") { previewing = false }.buttonStyle(GhostButton())
            }
            .padding(8)
        }
    }
}

struct SetupView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                header(title: "New game", back: { model.goHome() })
                Text("Names").foregroundStyle(.white).bold()
                field("Player A", $model.nameA)
                field("Player B", $model.nameB)
                Text("Number of cards").foregroundStyle(.white).bold()
                HStack {
                    ForEach([4, 6, 8, 10, 12], id: \.self) { n in
                        chip("\(n)", model.cardCount == n) { model.cardCount = n }
                    }
                }
                Text("Type of cards").foregroundStyle(.white).bold()
                chip("Mix all packs", model.selectedPackId == nil) { model.selectedPackId = nil }
                chip(store.subscribed ? "❤️  Favourites" : "❤️  Favourites · Pro", model.selectedPackId == "favourites") {
                    if store.subscribed {
                        model.selectedPackId = "favourites"
                    } else {
                        model.openPaywall(hard: true, source: "setup_favourites")
                    }
                }
                ForEach(model.displayPacks()) { pack in
                    let open = model.isPackOpen(pack.id, subscribed: store.subscribed)
                    let label = open ? "\(PackIcons.emoji(pack.id))  \(pack.name)" : "\(PackIcons.emoji(pack.id))  \(pack.name) · Pro"
                    chip(label, model.selectedPackId == pack.id) {
                        if open {
                            model.selectedPackId = pack.id
                        } else {
                            model.openPaywall(hard: true, source: "setup_pack")
                        }
                    }
                }
                Text("Mood").foregroundStyle(.white).bold()
                HStack {
                    ForEach(Mode.allCases) { mode in
                        chip(mode.rawValue, model.tab == mode) { model.setTab(mode) }
                    }
                }
                Text("You take turns. After each card, type a mark from 1 to 10. That mark is added to the player whose turn it is. Totals show at the end.")
                    .font(.footnote)
                    .foregroundStyle(muted)
                if let error = model.error { Text(error).foregroundStyle(pink) }
                Button("Begin Game") { model.beginSession(subscribed: store.subscribed) }.buttonStyle(PrimaryButton())
            }
            .padding(20)
        }
    }
}

struct PlayView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store
    @State private var offset: CGFloat = 0
    @State private var busy = false

    var body: some View {
        if model.deck.indices.contains(model.index) {
            let play = model.deck[model.index]
            let peek = model.deck.indices.contains(model.index + 1) ? model.deck[model.index + 1] : nil
            let holder = play.holderIsA ? model.nameA : model.nameB
            let who = holder.isEmpty ? (play.holderIsA ? "Player 1" : "Player 2") : holder
            let mcq = !(play.card.options ?? []).isEmpty
            VStack {
                header(title: play.card.packName, emoji: PackIcons.emoji(play.card.packId), balance: 76, back: { model.goHome() }) {
                    HStack(spacing: 6) {
                        Button { model.openPlayGuide() } label: {
                            Text("?")
                                .font(.system(size: 18, weight: .heavy))
                                .foregroundStyle(pink)
                                .frame(width: 34, height: 34)
                                .background(darkBtn)
                                .clipShape(Circle())
                        }
                        Button {
                            model.onHeart(play.card.id, subscribed: store.subscribed)
                        } label: {
                            Image(systemName: model.favorites.contains(play.card.id) ? "heart.fill" : "heart")
                                .foregroundStyle(pink)
                                .frame(width: 34, height: 34)
                        }
                        ShareLink(item: "\(play.card.packName)\n\n\(play.card.text)") {
                            Image(systemName: "square.and.arrow.up").foregroundStyle(.white)
                        }
                        .frame(width: 34, height: 34)
                    }
                }
                progress(model.index + 1, model.deck.count)
                HStack(spacing: 8) {
                    Text(who == "You" ? "Your Turn" : "\(who)'s Turn")
                        .foregroundStyle(.white).bold()
                    Text("\(model.scoreA)–\(model.scoreB)").foregroundStyle(pink).bold()
                }
                .padding(.bottom, 8)
                SwipeCardStack(
                    frontText: play.card.text,
                    frontBadge: play.card.packName,
                    frontPack: play.card.packId,
                    peekText: peek?.card.text,
                    peekBadge: peek?.card.packName ?? play.card.packName,
                    peekPack: peek?.card.packId ?? play.card.packId,
                    offset: offset,
                    frontHighlight: play.card.highlight,
                    peekHighlight: peek?.card.highlight,
                    frontOptions: play.card.options,
                    picked: model.pickedOption,
                    onPick: { model.pickOption($0) }
                )
                .padding(.horizontal, 22)
                Spacer()
                if !mcq {
                    VStack(spacing: 6) {
                        HStack(spacing: 6) {
                            ForEach(1...5, id: \.self) { n in
                                chip("\(n)", model.playAnswer == "\(n)") { model.setPlayAnswer("\(n)") }
                                    .frame(maxWidth: .infinity)
                            }
                        }
                        HStack(spacing: 6) {
                            ForEach(6...10, id: \.self) { n in
                                chip("\(n)", model.playAnswer == "\(n)") { model.setPlayAnswer("\(n)") }
                                    .frame(maxWidth: .infinity)
                            }
                        }
                    }
                    .padding(.horizontal, 16)
                }
                let ready = mcq ? model.pickedOption != nil : model.currentMark != nil
                HStack(spacing: 12) {
                    Button { swipe(false) { model.skipCard() } } label: {
                        Label("Skip", systemImage: "arrow.triangle.2.circlepath")
                    }
                    .buttonStyle(GhostButton())
                    Button {
                        if ready { swipe(true) { model.submitMark() } }
                    } label: {
                        Label("Next", systemImage: "arrow.right").labelStyle(TrailingIcon())
                    }
                    .buttonStyle(PrimaryButton())
                    .opacity(ready ? 1 : 0.45)
                }
                .padding(16)
            }
            .overlay {
                if model.showPlayGuide {
                    PlayGuide { model.closePlayGuide() }
                        .transition(.opacity)
                }
            }
            .animation(.easeOut(duration: 0.2), value: model.showPlayGuide)
            .onChange(of: model.index) { _ in
                offset = 0
                busy = false
            }
        }
    }

    func swipe(_ right: Bool, then: @escaping () -> Void) {
        if busy { return }
        let mcq = model.deck.indices.contains(model.index) && !(model.deck[model.index].card.options ?? []).isEmpty
        if right && (mcq ? model.pickedOption == nil : model.currentMark == nil) { return }
        busy = true
        withAnimation(.easeIn(duration: 0.28)) { offset = right ? 520 : -520 }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.28) {
            then()
            offset = 0
            busy = false
        }
    }
}

private let playGuide = [
    ("Read it out loud", "The name at the top shows whose turn it is. Read the card, then answer it or do it."),
    ("Your partner scores", "They tap a mark from 1 to 10 for your answer, then tap Next."),
    ("Skip if you need to", "Skip passes the card. Nobody scores for it."),
    ("Highest total wins", "After the last card you see both totals."),
]

struct PlayGuide: View {
    var onClose: () -> Void
    @State private var mood: SoftMood = .fine
    @State private var exiting = false

    var body: some View {
        ZStack {
            Color.black.opacity(0.7).ignoresSafeArea().onTapGesture { leaveGuide() }
            ZStack(alignment: .topTrailing) {
                VStack(alignment: .leading, spacing: 0) {
                    (Text("How to ").foregroundColor(.white) + Text("play").foregroundColor(pink))
                        .font(.system(size: 26, weight: .heavy))
                    Text("Four quick rules, then you're playing.")
                        .font(.subheadline)
                        .foregroundStyle(muted)
                        .padding(.top, 4)
                        .padding(.bottom, 8)
                    ForEach(Array(playGuide.enumerated()), id: \.offset) { i, item in
                        HStack(alignment: .top, spacing: 14) {
                            Text("\(i + 1)")
                                .font(.subheadline.weight(.heavy))
                                .foregroundStyle(.white)
                                .frame(width: 30, height: 30)
                                .background(pinkFill)
                                .clipShape(Circle())
                            VStack(alignment: .leading, spacing: 2) {
                                Text(item.0).bold().foregroundStyle(.white)
                                Text(item.1).font(.subheadline).foregroundStyle(muted)
                            }
                            Spacer(minLength: 0)
                        }
                        .padding(.vertical, 8)
                    }
                    Text("Tap ? at the top to see this again.")
                        .font(.footnote)
                        .foregroundStyle(muted)
                        .padding(.top, 8)
                        .padding(.bottom, 16)
                    Button("Got it, let's play") { leaveGuide() }
                        .buttonStyle(PrimaryButton())
                        .disabled(exiting)
                }
                .padding(22)
                .background(LinearGradient(colors: [tileTop, tile], startPoint: .top, endPoint: .bottom))
                .overlay(RoundedRectangle(cornerRadius: 28).stroke(pink.opacity(0.2)))
                .clipShape(RoundedRectangle(cornerRadius: 28))

                SoftCompanion(mood: mood)
                    .offset(x: 10, y: -54)
                    .allowsHitTesting(false)
                    .zIndex(20)
            }
            .padding(20)
        }
    }

    func leaveGuide() {
        if exiting { return }
        exiting = true
        withAnimation(.easeInOut(duration: 0.25)) { mood = .sad }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.7) { onClose() }
    }
}

struct RecapView: View {
    @EnvironmentObject var model: AppModel
    @EnvironmentObject var store: Store

    var body: some View {
        VStack(spacing: 16) {
            Text("Final marks").font(.largeTitle.bold()).foregroundStyle(.white)
            Text("\(model.deck.count) cards  ·  \(model.skips) skipped").foregroundStyle(muted)
            scoreRow(model.nameA, model.scoreA)
            scoreRow(model.nameB, model.scoreB)
            Text(model.scoreA == model.scoreB ? "It's a tie" : (model.scoreA > model.scoreB ? "\(model.nameA) leads" : "\(model.nameB) leads"))
                .foregroundStyle(pink).bold()
            Button("Play again") { model.beginSession(subscribed: store.subscribed) }.buttonStyle(PrimaryButton())
            Button("Home") { model.goHome() }.buttonStyle(GhostButton())
        }
        .padding(24)
        .task {
            guard model.shouldPromptReview else { return }
            model.consumeReviewPrompt()
            try? await Task.sleep(nanoseconds: 1_200_000_000)
            guard !Task.isCancelled else { return }
            guard let scene = UIApplication.shared.connectedScenes
                .compactMap({ $0 as? UIWindowScene })
                .first(where: { $0.activationState == .foregroundActive })
            else { return }
            SKStoreReviewController.requestReview(in: scene)
        }
    }

    func scoreRow(_ name: String, _ score: Int) -> some View {
        HStack {
            Text(name).foregroundStyle(.white).bold()
            Spacer()
            Text("\(score)").font(.title.bold()).foregroundStyle(pink)
        }
        .padding(18)
        .background(tile)
        .overlay(RoundedRectangle(cornerRadius: 18).stroke(pink.opacity(0.12)))
        .clipShape(RoundedRectangle(cornerRadius: 18))
    }
}

func header<Trailing: View>(title: String, emoji: String? = nil, balance: CGFloat = 0, back: @escaping () -> Void, @ViewBuilder trailing: () -> Trailing) -> some View {
    HStack(spacing: 0) {
        Button(action: back) {
            Image(systemName: "chevron.left")
                .foregroundStyle(.white)
                .frame(width: 40, height: 40)
                .background(darkBtn)
                .clipShape(Circle())
        }
        Color.clear.frame(width: balance, height: 1)
        Spacer()
        HStack(spacing: 6) {
            if let emoji { Text(emoji) }
            Text(title).foregroundStyle(emoji == nil ? Color.white : pink).bold()
        }
        Spacer()
        trailing().frame(minWidth: 40, minHeight: 40)
    }
    .padding(.horizontal, 12)
}

func header(title: String, emoji: String? = nil, back: @escaping () -> Void) -> some View {
    header(title: title, emoji: emoji, back: back) { Color.clear.frame(width: 40, height: 40) }
}

func progress(_ current: Int, _ total: Int) -> some View {
    HStack(spacing: 12) {
        GeometryReader { g in
            ZStack(alignment: .leading) {
                Capsule().fill(Color.white.opacity(0.08))
                Capsule().fill(pinkFill)
                    .frame(width: g.size.width * CGFloat(min(current, total)) / CGFloat(max(total, 1)))
            }
        }
        .frame(height: 6)
        Text("\(current)/\(total)").foregroundStyle(muted).font(.caption.bold())
    }
    .padding(.horizontal, 24)
    .padding(.vertical, 8)
}

func chip(_ title: String, _ on: Bool, action: @escaping () -> Void) -> some View {
    Button(action: action) {
        Text(title)
            .font(.subheadline.weight(.semibold))
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .frame(maxWidth: .infinity)
            .background(on ? AnyShapeStyle(pinkFill) : AnyShapeStyle(darkBtn))
            .foregroundStyle(.white)
            .clipShape(Capsule())
    }
    .buttonStyle(.plain)
}

func field(_ title: String, _ text: Binding<String>) -> some View {
    TextField("", text: Binding(
        get: { text.wrappedValue },
        set: { text.wrappedValue = String($0.replacingOccurrences(of: "\n", with: " ").prefix(24)) }
    ), prompt: Text(title).foregroundColor(muted))
        .foregroundStyle(.white)
        .tint(pink)
        .padding(.horizontal, 18)
        .padding(.vertical, 14)
        .background(darkBtn)
        .overlay(RoundedRectangle(cornerRadius: 18).stroke(Color.white.opacity(0.06)))
        .clipShape(RoundedRectangle(cornerRadius: 18))
}

struct TrailingIcon: LabelStyle {
    func makeBody(configuration: Configuration) -> some View {
        HStack(spacing: 8) {
            configuration.title
            configuration.icon
        }
    }
}

struct PrimaryButton: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.body.bold())
            .frame(maxWidth: .infinity)
            .padding(.vertical, 17)
            .background(pinkFill)
            .foregroundStyle(.white)
            .clipShape(Capsule())
            .shadow(color: pink.opacity(0.35), radius: 14, y: 6)
            .opacity(configuration.isPressed ? 0.85 : 1)
    }
}

struct GhostButton: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.body.bold())
            .lineLimit(1)
            .minimumScaleFactor(0.8)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 17)
            .background(darkBtn)
            .overlay(Capsule().stroke(Color.white.opacity(0.06)))
            .foregroundStyle(.white)
            .clipShape(Capsule())
            .opacity(configuration.isPressed ? 0.85 : 1)
    }
}
