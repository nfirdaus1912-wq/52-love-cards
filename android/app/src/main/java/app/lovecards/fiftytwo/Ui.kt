package app.lovecards.fiftytwo

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.google.android.play.core.review.ReviewManagerFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Typography
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Bg = Color(0xFF070709)
private val Tile = Color(0xFF121216)
private val TileTop = Color(0xFF1A1A20)
private val CardFill = Color(0xFFFFFDFC)
private val Pink = Color(0xFFFF3D88)
private val PinkSoft = Color(0xFFFF5A97)
private val PinkDeep = Color(0xFFFF2E7A)
private val DarkBtn = Color(0xFF1A1A1F)
private val GhostCard = Color(0xFF2A2A30)
private val Ink = Color(0xFF111114)
private val Muted = Color(0xFF8B8B93)
private val Title = Color(0xFFFFFFFF)
private val PinkFill = Brush.horizontalGradient(listOf(PinkSoft, PinkDeep))
private const val CardRatio = 0.74f

private val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

private val RoundedType = Typography().let { t ->
    fun TextStyle.soft() = copy(fontFamily = Nunito)
    Typography(
        displayLarge = t.displayLarge.soft(), displayMedium = t.displayMedium.soft(), displaySmall = t.displaySmall.soft(),
        headlineLarge = t.headlineLarge.soft(), headlineMedium = t.headlineMedium.soft(), headlineSmall = t.headlineSmall.soft(),
        titleLarge = t.titleLarge.soft(), titleMedium = t.titleMedium.soft(), titleSmall = t.titleSmall.soft(),
        bodyLarge = t.bodyLarge.soft(), bodyMedium = t.bodyMedium.soft(), bodySmall = t.bodySmall.soft(),
        labelLarge = t.labelLarge.soft(), labelMedium = t.labelMedium.soft(), labelSmall = t.labelSmall.soft(),
    )
}

@Composable
fun AppRoot(vm: GameViewModel, state: UiState) {
    MaterialTheme(typography = RoundedType) {
        CompositionLocalProvider(LocalTextStyle provides TextStyle(fontFamily = Nunito)) {
            AppScreens(vm, state)
        }
    }
}

@Composable
private fun AppScreens(vm: GameViewModel, state: UiState) {
    val showHome = state.screen == Screen.Home ||
        (state.screen == Screen.Play && state.deck.getOrNull(state.index) == null) ||
        (state.screen == Screen.PackDetail && state.selectedPackId == null)
    val activity = LocalContext.current as Activity
    when {
        state.showExitDialog -> BackHandler { vm.dismissExitDialog() }
        state.screen == Screen.Splash -> {}
        showHome || state.screen == Screen.Home -> BackHandler { vm.openExitDialog() }
        state.screen == Screen.Onboarding -> BackHandler(enabled = state.onboardPage > 0) { vm.prevOnboard() }
        state.screen == Screen.Privacy || state.screen == Screen.Terms || state.screen == Screen.HowTo ->
            BackHandler { vm.backFromSettings() }
        state.screen == Screen.Paywall -> BackHandler { vm.closePaywall(activity) }
        else -> BackHandler { vm.goHome() }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .background(Brush.radialGradient(listOf(Pink.copy(alpha = 0.16f), Color.Transparent), center = Offset.Zero, radius = 1100f))
            .systemBarsPadding(),
    ) {
        when {
            state.screen == Screen.Splash -> SplashScreen()
            showHome -> HomeScreen(vm, state)
            state.screen == Screen.Onboarding -> OnboardingScreen(vm, state)
            state.screen == Screen.Settings -> SettingsScreen(vm, state)
            state.screen == Screen.HowTo -> HowToScreen(vm)
            state.screen == Screen.Privacy -> LegalScreen("Privacy Policy", LegalCopy.privacy, AppConfig.privacyUrl) { vm.backFromSettings() }
            state.screen == Screen.Terms -> LegalScreen("Terms of Service", LegalCopy.terms, AppConfig.termsUrl) { vm.backFromSettings() }
            state.screen == Screen.PackDetail -> PackDetailScreen(vm, state)
            state.screen == Screen.Create -> CreateScreen(vm, state)
            state.screen == Screen.Setup -> SetupScreen(vm, state)
            state.screen == Screen.Play -> PlayScreen(vm, state)
            state.screen == Screen.Recap -> RecapScreen(vm, state)
            state.screen == Screen.Paywall -> PaywallScreen(vm, state)
            else -> HomeScreen(vm, state)
        }
        state.unlockPrompt?.let { packId ->
            UnlockDialog(vm, state, packId)
        }
        state.adNote?.let { note ->
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PinkFill)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .zIndex(2f),
            ) {
                Text(note, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    ExitAppDialog(
        visible = state.showExitDialog,
        gender = museGenderOf(state.museGender),
        noAds = state.noAds,
        onStay = { vm.dismissExitDialog() },
        onLeave = { vm.confirmExitApp(activity) },
    )
    val notice = state.purchaseNotice
    if (notice !is PurchaseNotice.Idle) {
        PurchaseResultDialog(notice) { vm.dismissPurchaseNotice() }
    }
}

private fun accented(lead: String, accent: String) = buildAnnotatedString {
    append(lead)
    withStyle(SpanStyle(color = Pink)) { append(accent) }
}

@Composable
private fun PurchaseResultDialog(notice: PurchaseNotice, onDismiss: () -> Unit) {
    val working = notice is PurchaseNotice.Working
    Dialog(
        onDismissRequest = { if (!working) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !working,
            dismissOnClickOutside = false,
        ),
    ) {
        val shape = RoundedCornerShape(28.dp)
        Column(
            Modifier
                .padding(24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(TileTop)
                .border(1.5.dp, Pink.copy(alpha = 0.45f), shape)
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (notice) {
                PurchaseNotice.Working -> {
                    CircularProgressIndicator(color = Pink, strokeWidth = 3.dp, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(18.dp))
                    Text("Checking with Google Play", color = Title, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text("This can take a moment.", color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
                is PurchaseNotice.Success -> {
                    Icon(Icons.Filled.CheckCircle, null, tint = Pink, modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(notice.title, color = Title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(notice.message, color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 21.sp)
                    Spacer(Modifier.height(18.dp))
                    PinkPill("OK", Modifier.fillMaxWidth()) { onDismiss() }
                }
                is PurchaseNotice.Failed -> {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape).border(2.dp, Pink, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("!", color = Pink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(notice.title, color = Title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(notice.message, color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 21.sp)
                    Spacer(Modifier.height(18.dp))
                    PinkPill("OK", Modifier.fillMaxWidth()) { onDismiss() }
                }
                PurchaseNotice.Idle -> Unit
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Favorite, null, tint = Pink, modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(16.dp))
            Text(accented("52 Love ", "Cards"), color = Title, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

private data class Interest(val emoji: String, val label: String, val packId: String, val sample: String, val highlight: String)

private val interests = listOf(
    Interest("❤️", "Just us, having fun", "couple", "What is one thing they do that makes you feel chosen, not just included?", "feel chosen"),
    Interest("🌙", "Lonely or disconnected", "deep", "What would you want them to know if you went quiet for a week?", "went quiet for a week"),
    Interest("✈️", "Long distance", "long_distance", "What time of day is hardest when you are apart, and why?", "hardest when you are apart"),
    Interest("♾️", "Deeply in love", "soulmates", "When do they feel most like home to you?", "most like home"),
    Interest("🔥", "Spice things up", "spicy", "What kind of look from them still makes your stomach drop in a good way?", "stomach drop"),
    Interest("🎲", "Silly and playful", "wyr", "Would they rather talk for hours or sit in easy quiet?", "talk for hours"),
)

private const val OnboardSteps = 5

@Composable
private fun OnboardingScreen(vm: GameViewModel, state: UiState) {
    val step = state.onboardPage.coerceIn(0, OnboardSteps - 1)
    var picked by remember { mutableStateOf(listOf<String>()) }
    var revealed by remember { mutableStateOf(false) }
    var sampleIndex by remember { mutableIntStateOf(0) }
    var mark by remember { mutableIntStateOf(0) }
    val chosen = picked.mapNotNull { id -> interests.find { it.packId == id } }
    val deckOrder = chosen + interests.filterNot { it in chosen }
    val sample = deckOrder[sampleIndex % deckOrder.size]
    val firstPack = chosen.firstOrNull()?.packId ?: "couple"
    val drag = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var museEmotion by remember { mutableStateOf(MuseEmotion.IDLE) }
    var exiting by remember { mutableStateOf(false) }

    fun leaveOnboard(action: () -> Unit) {
        if (exiting) return
        exiting = true
        museEmotion = MuseEmotion.SAD
        scope.launch {
            delay(900)
            action()
        }
    }

    fun next() {
        if (busy || exiting) return
        if (step == 0) {
            busy = true
            scope.launch {
                flyCard(drag, drag.value >= 0f, 980f)
                vm.nextOnboard()
                drag.snapTo(0f)
                busy = false
            }
        } else {
            vm.nextOnboard()
        }
    }

    val headline = when (step) {
        0 -> "Get closer, one " to "card at a time"
        1 -> "What brings " to "you two here?"
        2 -> "Tap to " to "flip"
        3 -> "Now " to "score it"
        else -> "Who's " to "playing?"
    }
    val subtitle = when (step) {
        0 -> "Swipe the card to begin."
        1 -> "Pick one or more. We'll deal your first cards from them."
        2 -> if (revealed) "Read it out loud and answer honestly. Tap the card for another." else "Every card is a question for the two of you."
        3 -> "Your partner just answered. Give their answer a mark from 1 to 10."
        else -> "Optional. Names show on each turn, and you can add them later."
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f)) {
                repeat(OnboardSteps) { n ->
                    Box(
                        Modifier
                            .padding(end = 6.dp)
                            .width(if (n == step) 22.dp else 8.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(if (n <= step) Pink else Color.White.copy(alpha = 0.2f)),
                    )
                }
            }
            if (step < OnboardSteps - 1) {
                TextButton(onClick = { leaveOnboard { vm.skipOnboard() } }, enabled = !exiting) {
                    Text("Skip", color = Muted)
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            // Invisible top-end slot below Skip so headline/subtitle never sit under the muse.
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 96.dp, height = 112.dp)
                    .zIndex(0f),
                contentAlignment = Alignment.TopEnd,
            ) {
                InteractiveMuseCharacter(
                    gender = museGenderOf(state.museGender),
                    emotion = museEmotion,
                    size = 104.dp,
                )
            }
            Column(Modifier.fillMaxSize().zIndex(1f)) {
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            accented(headline.first, headline.second),
                            color = Title,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 36.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(subtitle, color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
                    }
                    // Matches the invisible muse corner so copy wraps clear of the character.
                    Spacer(Modifier.width(88.dp))
                }
                Box(
                    Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when (step) {
                        0 -> SwipeIntro(drag) { next() }
                        1 -> InterestGrid(picked) { id -> picked = if (id in picked) picked - id else picked + id }
                        2 -> FlipCard(revealed, sample.sample, vm.packName(sample.packId), sample.packId, sample.highlight) {
                            if (revealed) sampleIndex++ else revealed = true
                        }
                        3 -> ScoreDemo(sample.sample, mark) { mark = it }
                        else -> NamesStep(state, vm)
                    }
                }
            }
        }
        if (step == OnboardSteps - 1) {
            val named = state.nameA.isNotBlank() || state.nameB.isNotBlank()
            PinkPill("Continue", trailingIcon = Icons.AutoMirrored.Filled.ArrowForward, enabled = named && !exiting) {
                vm.finishOnboard(firstPack)
            }
            TextButton(
                onClick = { leaveOnboard { vm.finishOnboard(firstPack, keepNames = false) } },
                enabled = !exiting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Skip for now", color = Muted)
            }
        } else {
            val (label, enabled) = when (step) {
                1 -> (if (picked.isEmpty()) "Pick at least one" else "Continue") to picked.isNotEmpty()
                2 -> (if (revealed) "Next" else "Flip the card") to true
                3 -> (if (mark == 0) "Pick a mark" else "Next") to (mark > 0)
                else -> "Next" to true
            }
            PinkPill(label, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward, enabled = enabled && !exiting) {
                if (step == 2 && !revealed) revealed = true else next()
            }
        }
    }
}

@Composable
private fun ExitAppDialog(
    visible: Boolean,
    gender: MuseGender,
    noAds: Boolean,
    onStay: () -> Unit,
    onLeave: () -> Unit,
) {
    if (!visible) return
    Dialog(
        onDismissRequest = onStay,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true, dismissOnClickOutside = true),
    ) {
        val shape = RoundedCornerShape(28.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(top = 92.dp, bottom = 12.dp),
        ) {
            InteractiveMuseCharacter(
                gender = gender,
                emotion = MuseEmotion.SAD,
                size = 148.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 10.dp, y = (-82).dp)
                    .zIndex(0f),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(TileTop, Tile)))
                    .border(1.dp, Pink.copy(alpha = 0.28f), shape)
                    .padding(22.dp)
                    .zIndex(1f),
            ) {
                Text(accented("Leaving ", "already?"), color = Title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "One more card could change the whole night.",
                    color = Muted,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                )
                if (!noAds) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Pink.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PinkFill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Ad", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("A short ad plays if you exit", color = Title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Premium skips this forever.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DarkPill("Stay", Modifier.weight(1f), onClick = onStay)
                    PinkPill("Exit", Modifier.weight(1f), onClick = onLeave)
                }
            }
        }
    }
}

@Composable
private fun SwipeIntro(drag: Animatable<Float, AnimationVector1D>, onSwiped: () -> Unit) {
    val scope = rememberCoroutineScope()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .weight(1f, fill = false)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(drag.value) > 200f) onSwiped() else scope.launch { drag.animateTo(0f) }
                        },
                        onDragCancel = { scope.launch { drag.animateTo(0f) } },
                    ) { change, amount ->
                        change.consume()
                        scope.launch { drag.snapTo(drag.value + amount) }
                    }
                },
        ) {
            SwipeCardStack(
                frontText = "Real questions for couples, written to get you talking. One phone, two people, no small talk.",
                frontBadge = "Welcome",
                frontPack = "couple",
                peekText = null,
                peekBadge = "",
                peekPack = "couple",
                offsetPx = drag.value,
                frontHeading = "52 Love Cards",
            )
        }
        Spacer(Modifier.height(12.dp))
        Text("←  swipe  →", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InterestGrid(picked: List<String>, onToggle: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val gap = 12.dp
        val tileH = ((maxHeight - gap * 2) / 3).coerceIn(72.dp, 124.dp)
        val pad = if (tileH < 96.dp) 10.dp else 14.dp
        Column(
            Modifier.fillMaxWidth().align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            interests.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { item ->
                        val on = item.packId in picked
                        val shape = RoundedCornerShape(22.dp)
                        Box(
                            Modifier
                                .weight(1f)
                                .height(tileH)
                                .clip(shape)
                                .background(if (on) PinkFill else Brush.verticalGradient(listOf(TileTop, Tile)))
                                .border(1.dp, if (on) Color.White.copy(alpha = 0.25f) else Pink.copy(alpha = 0.15f), shape)
                                .clickable { onToggle(item.packId) }
                                .padding(pad),
                        ) {
                            Text(item.emoji, fontSize = if (tileH < 96.dp) 22.sp else 28.sp)
                            if (on) {
                                Icon(Icons.Filled.CheckCircle, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).size(20.dp))
                            }
                            Text(
                                item.label,
                                color = Title,
                                fontSize = if (tileH < 96.dp) 13.sp else 15.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 18.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.BottomStart),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipCard(revealed: Boolean, text: String, badge: String, packId: String, highlight: String?, onTap: () -> Unit) {
    val rotation by animateFloatAsState(if (revealed) 180f else 0f, tween(500), label = "flip")
    val density = LocalDensity.current.density
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(CardRatio)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        if (rotation <= 90f) {
            CardBack()
        } else {
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                Crossfade(targetState = listOf(text, badge, packId, highlight.orEmpty()), label = "sample") { (t, b, p, h) ->
                    QuestionCard(t, b, p, highlight = h)
                }
            }
        }
    }
}

@Composable
private fun CardBack() {
    val shape = RoundedCornerShape(30.dp)
    val beat by rememberInfiniteTransition(label = "beat").animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "heart",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(CardRatio)
            .shadow(20.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(PinkSoft, PinkDeep)))
            .border(6.dp, Color.White.copy(alpha = 0.18f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Favorite, null, tint = Color.White, modifier = Modifier.size(72.dp).scale(beat))
            Spacer(Modifier.height(14.dp))
            Text("52 Love Cards", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text("Tap to flip", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ScoreDemo(question: String, mark: Int, onMark: (Int) -> Unit) {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(mark) {
        if (mark > 0) {
            pop.snapTo(0.5f)
            pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 300f))
        }
    }
    val shape = RoundedCornerShape(24.dp)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier.fillMaxWidth().clip(shape).background(Tile).border(1.dp, Pink.copy(alpha = 0.15f), shape).padding(18.dp),
        ) {
            Text("THE QUESTION", color = Pink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(6.dp))
            Text(question, color = Title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
        }
        Box(Modifier.fillMaxWidth().height(130.dp), contentAlignment = Alignment.Center) {
            if (mark > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(pop.value)) {
                    Text("+$mark", color = Pink, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        when {
                            mark <= 3 -> "Tough crowd 😅"
                            mark <= 7 -> "Solid answer 👍"
                            else -> "That one landed 💘"
                        },
                        color = Title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Text("Tap a number below", color = Muted, fontSize = 15.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..5).forEach { n -> Chip("$n", mark == n, Modifier.weight(1f)) { onMark(n) } }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (6..10).forEach { n -> Chip("$n", mark == n, Modifier.weight(1f)) { onMark(n) } }
        }
    }
}

@Composable
private fun NamesStep(state: UiState, vm: GameViewModel) {
    Column(Modifier.fillMaxWidth()) {
        Field(state.nameA, "Your name") { vm.setNameA(it) }
        Spacer(Modifier.height(12.dp))
        Field(state.nameB, "Your partner's name") { vm.setNameB(it) }
        Spacer(Modifier.height(18.dp))
        Text("Your muse", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        MuseGenderPicker(state.museGender) { vm.setMuseGender(it) }
        Spacer(Modifier.height(24.dp))
        Text(
            "${state.nameA.ifBlank { "You" }}  ❤️  ${state.nameB.ifBlank { "Them" }}",
            color = Title,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MuseGenderPicker(selected: String, onPick: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("female" to "Her", "male" to "Him").forEach { (id, label) ->
            val on = selected.equals(id, true)
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (on) PinkFill else Brush.verticalGradient(listOf(TileTop, Tile)))
                    .border(1.dp, if (on) Color.White.copy(alpha = 0.25f) else Pink.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                    .clickable { onPick(id) }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = Title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

private val playGuide = listOf(
    "Read it out loud" to "The name at the top shows whose turn it is. Read the card, then answer it or do it.",
    "Your partner scores" to "They tap a mark from 1 to 10 for your answer, then tap Next.",
    "Skip if you need to" to "Skip passes the card. Nobody scores for it.",
    "Highest total wins" to "After the last card you see both totals.",
)

@Composable
private fun PlayGuideDialog(gender: MuseGender, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var emotion by remember { mutableStateOf(MuseEmotion.IDLE) }
    var exiting by remember { mutableStateOf(false) }
    fun leaveGuide() {
        if (exiting) return
        exiting = true
        emotion = MuseEmotion.SAD
        scope.launch {
            delay(900)
            onClose()
        }
    }
    Dialog(onDismissRequest = { leaveGuide() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val shape = RoundedCornerShape(28.dp)
        val maxH = LocalConfiguration.current.screenHeightDp.dp * 0.82f
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp).padding(top = 84.dp)) {
            InteractiveMuseCharacter(
                gender = gender,
                emotion = emotion,
                size = 150.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-92).dp)
                    .zIndex(0f),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxH)
                    .verticalScroll(rememberScrollState())
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(TileTop, Tile)))
                    .border(1.dp, Pink.copy(alpha = 0.2f), shape)
                    .padding(22.dp)
                    .zIndex(1f),
            ) {
                Text(accented("How to ", "play"), color = Title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text("Four quick rules, then you're playing.", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                playGuide.forEachIndexed { i, (title, body) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(PinkFill), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, color = Title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(body, color = Muted, fontSize = 14.sp, lineHeight = 19.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Tap ? at the top to see this again.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                PinkPill("Got it, let's play", enabled = !exiting) { leaveGuide() }
            }
        }
    }
}

@Composable
private fun HowToScreen(vm: GameViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        HeaderBar(title = "How to play", onBack = { vm.backFromSettings() })
        Spacer(Modifier.height(12.dp))
        HowToSection("🎯", "The goal", "Get to know each other a little better with every card. Highest total at the end wins, but you both do.")
        HowToSection("📱", "Set up", "Tap Start game, add both names, pick 4 to 12 cards, choose one pack or mix them all, then pick a mood.")
        HowToSection("💬", "Moods", "Romantic deals questions. Challenge deals things to do. Mix gives you both.")
        HowToSection("🔄", "Take turns", "The name on top shows whose turn it is. Read the card out loud, then answer it or do it.")
        HowToSection("⭐", "Scoring", "After each answer your partner picks a mark from 1 to 10. It goes to the player whose turn it was. Skip scores nothing.")
        HowToSection("🏆", "The end", "After the last card you see both totals. Play again or try another pack.")
        HowToSection("✏️", "Your own cards", "Tap Create your own to write a question. It goes into Our cards, a private pack that stays on this phone.")
        Spacer(Modifier.height(12.dp))
        Text("The packs", color = Title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        vm.displayPacks().forEach { pack ->
            HowToSection(PackIcons.emoji(pack.id), pack.name, pack.blurb.ifBlank { "Cards you wrote together." })
        }
        Spacer(Modifier.height(16.dp))
        PinkPill("Start a game") { vm.startGame() }
    }
}

@Composable
private fun HowToSection(emoji: String, title: String, body: String) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(shape)
            .background(Tile)
            .border(1.dp, Pink.copy(alpha = 0.12f), shape)
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Pink.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(body, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun TopTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = if (selected) Pink else Muted, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .width(26.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) Pink else Color.Transparent),
        )
    }
}

@Composable
private fun UnlockDialog(vm: GameViewModel, state: UiState, packId: String) {
    val activity = LocalContext.current as Activity
    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = { vm.dismissUnlock() }) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(TileTop)
                .border(1.dp, Pink.copy(alpha = 0.28f), shape)
                .padding(22.dp),
        ) {
            Text(vm.packName(packId), color = Title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text("Watch an ad to open this pack for 30 minutes. Premium keeps it open.", color = Muted, fontSize = 14.sp)
            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Pink, fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
            PinkPill("Watch ad") { vm.confirmUnlock(activity) }
            TextButton(onClick = {
                vm.dismissUnlock()
                vm.openPaywall(false, "unlock")
            }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Premium", color = Pink)
            }
            TextButton(onClick = { vm.dismissUnlock() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Not now", color = Muted)
            }
        }
    }
}

@Composable
private fun HomeScreen(vm: GameViewModel, state: UiState) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.premium) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Pink.copy(alpha = 0.16f))
                        .border(1.dp, Pink.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text("VIP ✓", color = Pink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PinkFill)
                        .clickable { vm.openPaywall(false, "home") }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(if (state.adsRemoved) "Go Premium" else "Premium", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.weight(1f))
            TopTab("Create", false) { vm.go(Screen.Create) }
            TopTab("Game", true) {}
            Icon(
                Icons.Filled.Settings,
                "Settings",
                tint = Muted,
                modifier = Modifier.clickable { vm.go(Screen.Settings) }.padding(8.dp).size(22.dp),
            )
        }
        Text(
            buildString {
                append("Catalog v${state.catalog.version} • ${state.cards.size} Questions Loaded | ")
                append(
                    when {
                        state.loading -> "Checking"
                        state.catalogLive -> "Live"
                        else -> "Offline copy"
                    },
                )
            },
            color = Muted,
            fontSize = 12.sp,
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 4.dp)
                .clickable { vm.refreshCatalog() },
        )
        if (vm.displayPacks().isEmpty()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (state.loading) "Loading cards…" else "Couldn't load the cards. Check your internet connection.",
                    color = Muted,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
                if (!state.loading) {
                    Spacer(Modifier.height(20.dp))
                    PinkPill("Try again", Modifier.width(200.dp), Icons.Filled.Refresh) { vm.refreshCatalog(fromError = true) }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "favourites") {
                    PackTile("Favourites", badge = if (state.premium) null else "Premium") { vm.openPack("favourites") }
                }
                items(vm.displayPacks(), key = { it.id }) { pack ->
                    val needsAd = pack.id !in AppConfig.openPacks && !vm.isPackOpen(pack.id)
                    PackTile(pack.name, badge = if (needsAd) "Ad" else null) { vm.openPack(pack.id) }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DarkPill("Create your own", Modifier.weight(1.3f), Icons.Filled.Add) { vm.go(Screen.Create) }
            PinkPill("Start game", Modifier.weight(1f)) { vm.startGame() }
        }
    }
}

private fun wavePath(size: Size, lift: Float) = Path().apply {
    val w = size.width
    val h = size.height
    val y = h * lift
    moveTo(0f, y + h * 0.06f)
    cubicTo(w * 0.35f, y - h * 0.14f, w * 0.62f, y + h * 0.16f, w, y - h * 0.05f)
    lineTo(w, h)
    lineTo(0f, h)
    close()
}

@Composable
private fun PackTile(name: String, badge: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier
            .aspectRatio(0.95f)
            .shadow(14.dp, shape, ambientColor = Pink.copy(alpha = 0.3f), spotColor = Pink.copy(alpha = 0.35f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(TileTop, Tile)))
            .border(1.dp, Brush.verticalGradient(listOf(Pink.copy(alpha = 0.08f), Pink.copy(alpha = 0.45f))), shape)
            .clickable(onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawPath(wavePath(size, 0.66f), Brush.horizontalGradient(listOf(Pink.copy(alpha = 0.22f), PinkDeep.copy(alpha = 0.08f))))
            drawPath(wavePath(size, 0.76f), Brush.horizontalGradient(listOf(Pink.copy(alpha = 0.55f), PinkDeep.copy(alpha = 0.2f))))
        }
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 46.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Favorite, null, tint = Pink, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(5.dp))
                Text("pack", color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(name, color = Title, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 2, lineHeight = 24.sp)
        }
        if (badge != null) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PinkFill)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(badge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Icon(
                Icons.Filled.FavoriteBorder,
                null,
                tint = Pink.copy(alpha = 0.75f),
                modifier = Modifier.align(Alignment.TopEnd).padding(14.dp).size(16.dp),
            )
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(12.dp).size(34.dp).clip(CircleShape).background(PinkFill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun highlighted(text: String, phrase: String?, color: Color): AnnotatedString {
    if (phrase.isNullOrBlank()) return AnnotatedString(text)
    val start = text.indexOf(phrase, ignoreCase = true)
    if (start < 0) return AnnotatedString(text)
    val end = start + phrase.length
    return buildAnnotatedString {
        append(text.substring(0, start))
        withStyle(SpanStyle(color = color)) { append(text.substring(start, end)) }
        append(text.substring(end))
    }
}

@Composable
private fun QuestionCard(
    text: String,
    badge: String,
    packId: String,
    heading: String? = null,
    highlight: String? = null,
    options: List<String>? = null,
    picked: Int? = null,
    onPick: ((Int) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(30.dp)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .aspectRatio(CardRatio)
            .shadow(20.dp, shape)
            .clip(shape)
            .background(CardFill),
    ) {
        val artH = maxHeight * 0.46f
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(artH)) {
            Image(
                painter = painterResource(PackIcons.mascot(packId)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(artH * 0.35f)
                    .background(Brush.verticalGradient(listOf(CardFill, CardFill.copy(alpha = 0f)))),
            )
        }
        Column(Modifier.fillMaxWidth().height(maxHeight - artH + 24.dp).padding(20.dp)) {
            Box(
                Modifier.clip(RoundedCornerShape(20.dp)).background(Pink.copy(alpha = 0.1f)).padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text("${PackIcons.emoji(packId)}  $badge", color = Pink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = maxHeight)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (!heading.isNullOrBlank()) {
                        Text(heading, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Text(text, color = Ink.copy(alpha = 0.75f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp, modifier = Modifier.fillMaxWidth())
                    } else {
                        val textSp = when {
                            text.length > 110 -> 18
                            text.length > 70 -> 21
                            else -> 24
                        }
                        Text(
                            highlighted(text, highlight, PackIcons.accent(packId)),
                            color = Ink,
                            fontSize = if (options.isNullOrEmpty()) textSp.sp else 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = (if (options.isNullOrEmpty()) textSp + 6 else 20).sp,
                        )
                        if (!options.isNullOrEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            options.forEachIndexed { i, option ->
                                val on = picked == i
                                Text(
                                    option,
                                    color = if (on) Color.White else Ink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (on) PackIcons.accent(packId) else Color.Black.copy(alpha = 0.06f))
                                        .clickable { onPick?.invoke(i) }
                                        .padding(vertical = 6.dp, horizontal = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FittedCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val cardWidth = if (!maxHeight.value.isFinite()) maxWidth else minOf(maxWidth, maxHeight * CardRatio)
        Box(Modifier.width(cardWidth.coerceAtLeast(1.dp))) { content() }
    }
}

@Composable
private fun SwipeCardStack(
    frontText: String,
    frontBadge: String,
    frontPack: String,
    peekText: String?,
    peekBadge: String,
    peekPack: String,
    offsetPx: Float,
    frontHeading: String? = null,
    peekHeading: String? = null,
    frontHighlight: String? = null,
    peekHighlight: String? = null,
    frontOptions: List<String>? = null,
    picked: Int? = null,
    onPick: ((Int) -> Unit)? = null,
) {
    val rot = (offsetPx / 28f).coerceIn(-16f, 16f)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(CardRatio)
                .scale(0.97f)
                .rotate(4f)
                .clip(RoundedCornerShape(30.dp))
                .background(GhostCard),
        )
        if (peekText != null) {
            Box(Modifier.scale(0.94f).alpha(0.9f)) {
                QuestionCard(peekText, peekBadge, peekPack, peekHeading, peekHighlight)
            }
        }
        Box(
            Modifier
                .offset { IntOffset(offsetPx.roundToInt(), 0) }
                .rotate(rot)
                .alpha((1f - abs(offsetPx) / 900f).coerceIn(0.15f, 1f)),
        ) {
            QuestionCard(frontText, frontBadge, frontPack, frontHeading, frontHighlight, frontOptions, picked, onPick)
        }
    }
}

private suspend fun flyCard(offset: Animatable<Float, AnimationVector1D>, toRight: Boolean, width: Float) {
    val target = (if (toRight) 1f else -1f) * (width + 160f)
    offset.animateTo(target, tween(durationMillis = 280, easing = FastOutLinearInEasing))
}

@Composable
private fun PaywallScreen(vm: GameViewModel, state: UiState) {
    val activity = LocalContext.current as Activity
    val plans = state.products.ifEmpty {
        AppConfig.plans.map { StoreProduct(it.id, it.label, it.price, it.note, it.badge, it.oneTime, it.adsOnly, null) }
    }
    val weekly = plans.find { it.id == BuildConfig.IAP_PRODUCT_7DAY }
    val monthly = plans.find { it.id == BuildConfig.IAP_PRODUCT_MONTHLY }
    val yearly = plans.find { it.id == BuildConfig.IAP_PRODUCT_YEARLY }
    val lifetime = plans.find { it.id == BuildConfig.IAP_PRODUCT_LIFETIME }
    val removeAds = plans.find { it.id == BuildConfig.IAP_PRODUCT_REMOVE_ADS }

    val available = plans.filter { !state.paywallHard || !it.adsOnly }
    val defaultId = monthly?.id ?: yearly?.id ?: lifetime?.id ?: available.firstOrNull()?.id.orEmpty()
    var selectedId by remember(state.paywallHard) { mutableStateOf(defaultId) }
    val selected = available.find { it.id == selectedId } ?: available.firstOrNull()

    fun onPlanClick(plan: StoreProduct) {
        if (plan.adsOnly && state.adsRemoved) return
        if (selected?.id == plan.id) {
            vm.buy(activity, plan)
        } else {
            selectedId = plan.id
        }
    }

    val features = listOf(
        R.drawable.paywall_no_ads to "No ads",
        R.drawable.paywall_unlock to "All 840+ cards",
        R.drawable.paywall_favourite to "Favourites",
        R.drawable.paywall_create to "Our cards",
    )
    val heroGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF4B164C), Color(0xFF8A2387), PinkDeep),
        start = Offset.Zero,
        end = Offset(900f, 700f),
    )
    val ctaGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8A2387), Color(0xFFB034B2), PinkDeep),
    )
    val selectedFill = Color(0xFF281224)
    val removePrice = removeAds?.price ?: "₹50"
    val busy = state.adNote != null || state.purchaseNotice is PurchaseNotice.Working

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
        ) {
            // Chatbud-style Hero Header
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(heroGradient)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "52 Love Cards VIP",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .clickable(enabled = !busy) { vm.closePaywall(activity) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    if (state.paywallHard) "Unlock Every Card.\nKeep Playing." else "Unlock Every Card.\nZero Ads.",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 30.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (state.paywallHard) "Premium opens every pack, Favourites, and unlimited custom cards."
                    else "Couple & Soulmates stay free. Go ad-free from $removePrice or unlock the whole game.",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("✓  All 7+ packs & 840+ couples prompts", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(
                        if (state.adsRemoved) "✓  Ad-free active — upgrade to unlock every pack"
                        else "✓  No popup, countdown, or rewarded ads",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text("✓  Favourites, unlimited browsing & Our cards", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    features.forEach { (art, label) ->
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.22f))
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painterResource(art),
                                null,
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                label,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Plan Selection Body
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                // Featured Top Card (Lifetime - BEST VALUE)
                lifetime?.let { plan ->
                    val active = selected?.id == plan.id
                    val shape = RoundedCornerShape(16.dp)
                    Box(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (active) selectedFill else TileTop)
                                .border(if (active) 2.dp else 1.5.dp, if (active) Pink else Color.White.copy(alpha = 0.12f), shape)
                                .clickable { onPlanClick(plan) }
                                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Lifetime Access", color = Title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(3.dp))
                                Text(plan.note, color = Muted, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 10.dp)) {
                                Text(plan.price, color = PinkSoft, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                plan.badge?.let {
                                    Text(it, color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-14).dp, y = (-10).dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Pink)
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            Text("BEST VALUE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                Text(
                    "OR PICK A SUBSCRIPTION",
                    color = Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                )
                Spacer(Modifier.height(6.dp))

                // Curated 3-Column Plan Row (Weekly / Monthly POPULAR / Yearly)
                val gridPlans = listOfNotNull(weekly, monthly, yearly)
                if (gridPlans.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        gridPlans.forEach { plan ->
                            val active = selected?.id == plan.id
                            val isPopular = plan.id == monthly?.id
                            val cadence = when (plan.id) {
                                weekly?.id -> "/ week"
                                monthly?.id -> "/ month"
                                else -> "/ year"
                            }
                            val tag = when (plan.id) {
                                weekly?.id -> "Starter"
                                else -> plan.badge ?: "Save"
                            }
                            val shape = RoundedCornerShape(16.dp)
                            Box(Modifier.weight(1f)) {
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 122.dp)
                                        .clip(shape)
                                        .background(if (active) selectedFill else TileTop)
                                        .border(
                                            if (active) 2.dp else 1.5.dp,
                                            if (active) Pink else Color.White.copy(alpha = 0.12f),
                                            shape,
                                        )
                                        .clickable { onPlanClick(plan) }
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        tag,
                                        color = Color(0xFF34D399),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        plan.label,
                                        color = Title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                    Text(cadence, color = Muted, fontSize = 10.sp)
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                            .height(1.dp)
                                            .background(Color.White.copy(alpha = 0.08f)),
                                    )
                                    Text(
                                        plan.price,
                                        color = PinkSoft,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                }
                                if (isPopular) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopCenter)
                                            .offset(y = (-9).dp)
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(Color(0xFF8A2387))
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text("POPULAR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Weekly trial helper note when weekly is selected
                if (selected?.id == weekly?.id) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        weekly?.note ?: "",
                        color = PinkSoft,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Remove Ads Compact Card (soft paywall only)
                if (!state.paywallHard && removeAds != null) {
                    Spacer(Modifier.height(10.dp))
                    val active = selected?.id == removeAds.id
                    val shape = RoundedCornerShape(16.dp)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(if (active && !state.adsRemoved) selectedFill else Tile)
                            .border(
                                if (active && !state.adsRemoved) 2.dp else 1.5.dp,
                                if (active && !state.adsRemoved) Pink else Color.White.copy(alpha = 0.12f),
                                shape,
                            )
                            .clickable(enabled = !state.adsRemoved) { onPlanClick(removeAds) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Remove Ads Only", color = Title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (state.adsRemoved) "Already active on this device." else removeAds.note,
                                color = Muted,
                                fontSize = 11.sp,
                            )
                        }
                        if (state.adsRemoved) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color(0xFF34D399).copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("ACTIVE", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 10.dp)) {
                                Text(removeAds.price, color = PinkSoft, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Text("One-time", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }

                state.error?.let {
                    Text(it, color = Pink, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        // Sticky Bottom Action Bar (Chatbud style)
        Column(
            Modifier
                .fillMaxWidth()
                .background(Tile)
                .border(1.dp, Pink.copy(alpha = 0.16f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            val ctaText = when {
                selected == null -> "Continue"
                selected.id == lifetime?.id -> "Unlock Lifetime — ${selected.price}"
                selected.adsOnly -> "Remove Ads — ${selected.price}"
                else -> "Continue — ${selected.price}"
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ctaGradient)
                    .clickable(enabled = selected != null && !busy) { selected?.let { vm.buy(activity, it) } },
                contentAlignment = Alignment.Center,
            ) {
                Text(ctaText, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TileTop)
                        .border(1.dp, Pink.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable(enabled = !busy) { vm.restorePurchases() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Restore purchases", color = PinkSoft, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !busy) { vm.closePaywall(activity) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (state.paywallHard) "Not now" else "Continue free →",
                        color = Muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Google Play Billing · Cancel anytime · ", color = Muted, fontSize = 10.sp)
                Text(
                    "Terms",
                    color = PinkSoft,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { vm.openLegal(Screen.Terms) },
                )
                Text(" · ", color = Muted, fontSize = 10.sp)
                Text(
                    "Privacy",
                    color = PinkSoft,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { vm.openLegal(Screen.Privacy) },
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(vm: GameViewModel, state: UiState) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        HeaderBar(title = "Settings", onBack = { vm.goHome() })
        Spacer(Modifier.height(12.dp))
        Text("Your muse", color = Title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        MuseGenderPicker(state.museGender) { vm.setMuseGender(it) }
        Spacer(Modifier.height(8.dp))
        SettingsRow("How to play", "Rules, scoring and what each pack is for") { vm.go(Screen.HowTo) }
        SettingsRow("Privacy Policy", "Read in the app or open the web page") { vm.openLegal(Screen.Privacy) }
        SettingsRow("Terms of Service", "Read in the app or open the web page") { vm.openLegal(Screen.Terms) }
        SettingsRow("Upgrade", "Remove ads, or unlock every card") { vm.openPaywall(false, "settings") }
        SettingsRow("Restore purchases", "Already paid? Check Google Play") { vm.restorePurchases() }
        SettingsRow("Manage subscription", "Cancel or change a plan in Google Play") {
            val pkg = ctx.packageName
            val uri = Uri.parse("https://play.google.com/store/account/subscriptions?package=$pkg")
            ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
        SettingsRow("Rate our app", "Leave a rating on the Play Store") {
            val pkg = ctx.packageName
            val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
            val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
            try {
                ctx.startActivity(market)
            } catch (_: Exception) {
                ctx.startActivity(web)
            }
        }
        SettingsRow("Report a bug", "Opens email to ${AppConfig.supportEmail}") {
            val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${AppConfig.supportEmail}")).apply {
                putExtra(Intent.EXTRA_SUBJECT, "52 Love Cards — bug report")
                putExtra(Intent.EXTRA_TEXT, "What happened:\n\nWhat you expected:\n")
            }
            ctx.startActivity(Intent.createChooser(mail, "Send bug report"))
        }
        SettingsRow(
            "Reset seen cards",
            if (state.usedIds.isEmpty()) "All cards are fresh right now."
            else "${state.usedIds.size} seen cards stored on this phone · Tap to reshuffle fresh",
        ) {
            vm.resetSeenCards()
            Toast.makeText(ctx, "All cards reset to fresh", Toast.LENGTH_SHORT).show()
        }
        SettingsRow("Delete data on this device", "Removes names and cards you wrote. Does not cancel a subscription.") {
            vm.clearPersonalData()
        }
    }
}

@Composable
private fun SettingsRow(title: String, subtitle: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(shape)
            .background(Tile)
            .border(1.dp, Pink.copy(alpha = 0.12f), shape)
            .clickable(onClick = onClick)
            .padding(18.dp),
    ) {
        Text(title, color = Title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun LegalScreen(title: String, body: String, url: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        HeaderBar(title = title, onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text(body, color = Title.copy(alpha = 0.9f), fontSize = 15.sp, lineHeight = 24.sp)
        }
        TextButton(
            onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        ) { Text("Open on the web", color = Pink) }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PackDetailScreen(vm: GameViewModel, state: UiState) {
    val ctx = LocalContext.current
    val activity = ctx as Activity
    val packCards = vm.orderedPackCards()
    val card = packCards.getOrNull(state.packIndex)
    val peek = packCards.getOrNull(state.packIndex + 1)
    val name = vm.packName(state.selectedPackId)
    val packId = state.selectedPackId ?: "couple"
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(state.packIndex, state.selectedPackId) {
        offset.snapTo(0f)
        busy = false
    }
    fun swipe(toRight: Boolean, action: () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            flyCard(offset, toRight, 980f)
            action()
            offset.snapTo(0f)
            busy = false
        }
    }
    Column(Modifier.fillMaxSize()) {
        HeaderBar(
            title = name,
            emoji = PackIcons.emoji(packId),
            onBack = { vm.goHome() },
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (card != null && card.id in state.favorites) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        "Favourite",
                        tint = Pink,
                        modifier = Modifier.clickable { card?.let { vm.onHeart(it.id) } }.padding(8.dp),
                    )
                    Icon(
                        Icons.Filled.Share,
                        "Share",
                        tint = Title,
                        modifier = Modifier.clickable {
                            if (card != null) {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "$name\n\n${card.text}")
                                }
                                ctx.startActivity(Intent.createChooser(send, "Share card"))
                            }
                        }.padding(8.dp),
                    )
                }
            },
        )
        ProgressRow(state.packIndex + 1, packCards.size.coerceAtLeast(1))
        FittedCard(Modifier.weight(1f).padding(horizontal = 24.dp)) {
            if (card != null) {
                SwipeCardStack(
                    card.text, name, packId, peek?.text, name, packId, offset.value,
                    frontHighlight = card.highlight,
                    peekHighlight = peek?.highlight,
                    frontOptions = card.options,
                    picked = state.pickedOption,
                    onPick = { vm.pickOption(it) },
                )
            } else {
                Text("No cards yet. Create one.", color = Title, textAlign = TextAlign.Center)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DarkPill("Back", Modifier.weight(1f), Icons.AutoMirrored.Filled.ArrowBack) {
                swipe(false) { vm.backFromPack() }
            }
            DarkPill("Next", Modifier.weight(1f), Icons.AutoMirrored.Filled.ArrowForward) {
                if (state.adNote == null && state.packIndex < packCards.lastIndex) swipe(true) { vm.advancePack(activity) }
            }
        }
        PinkPill(
            "Play this pack",
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            Icons.Filled.PlayArrow,
        ) { vm.startGame() }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateScreen(vm: GameViewModel, state: UiState) {
    val activity = LocalContext.current as Activity
    var previewing by remember { mutableStateOf(false) }
    val hasText = state.createText.isNotBlank()
    val boxShape = RoundedCornerShape(26.dp)
    val typing = WindowInsets.isImeVisible
    Column(Modifier.fillMaxSize().imePadding().padding(20.dp)) {
        HeaderBar(title = "Create", onBack = { vm.goHome() })
        if (!typing) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TopTab("Create", true) {}
                TopTab("Game", false) { vm.startGame() }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (state.noAds) "New cards go into Our cards, a pack just for you two."
                else "One ad saves one card. Premium saves without ads.",
                color = Muted,
                fontSize = 14.sp,
            )
        }
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(boxShape)
                .background(Brush.verticalGradient(listOf(TileTop, Tile)))
                .border(1.dp, if (hasText) Pink.copy(alpha = 0.5f) else Pink.copy(alpha = 0.15f), boxShape)
                .padding(20.dp),
        ) {
            BasicTextField(
                value = state.createText,
                onValueChange = { vm.setCreateText(it) },
                textStyle = TextStyle(fontFamily = Nunito, color = Title, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp),
                cursorBrush = SolidColor(Pink),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                decorationBox = { inner ->
                    Box {
                        if (state.createText.isEmpty()) {
                            Text(
                                "Type your question here…",
                                color = Muted,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 30.sp,
                            )
                        }
                        inner()
                    }
                },
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${state.createText.length}/200", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (hasText) Pink.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
                        .clickable(enabled = hasText) { previewing = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(R.drawable.ic_preview), null, tint = if (hasText) Pink else Muted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Preview", color = if (hasText) Pink else Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        state.error?.let { Text(it, color = Pink, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Romantic", state.createMood == "romantic", Modifier.weight(1f)) { vm.setCreateMood("romantic") }
            Chip("Challenge", state.createMood == "challenge", Modifier.weight(1f)) { vm.setCreateMood("challenge") }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Know me", state.createRound == "know_me", Modifier.weight(1f)) { vm.setCreateRound("know_me") }
            Chip("Your turn", state.createRound == "your_turn", Modifier.weight(1f)) { vm.setCreateRound("your_turn") }
        }
        Spacer(Modifier.height(16.dp))
        PinkPill(if (state.noAds) "Save to Our cards" else "Watch ad to save", enabled = hasText) { vm.saveCustom(activity) }
    }
    if (previewing) {
        Dialog(onDismissRequest = { previewing = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                QuestionCard(state.createText.trim(), "Our cards", "our_cards")
                Spacer(Modifier.height(20.dp))
                DarkPill("Back to editing", Modifier.fillMaxWidth()) { previewing = false }
            }
        }
    }
}

@Composable
private fun PlayingMenu(vm: GameViewModel, state: UiState) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Tile)
                .border(1.dp, Pink.copy(alpha = 0.2f), shape)
                .clickable { open = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(vm.packName(state.selectedPackId), color = Title, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Text("▾", color = Pink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(18.dp),
            containerColor = TileTop,
            tonalElevation = 0.dp,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, Pink.copy(alpha = 0.28f)),
        ) {
            PlayingChoice("All packs", state.selectedPackId == null) {
                vm.pickPackType(null)
                open = false
            }
            vm.displayPacks().forEach { pack ->
                PlayingChoice("${PackIcons.emoji(pack.id)}  ${pack.name}", state.selectedPackId == pack.id) {
                    vm.pickPackType(pack.id)
                    open = false
                }
            }
        }
    }
}

@Composable
private fun PlayingChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Text(label, color = if (selected) Pink else Title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        },
        onClick = onClick,
        colors = MenuDefaults.itemColors(textColor = Title),
    )
}

@Composable
private fun SetupScreen(vm: GameViewModel, state: UiState) {
    val activity = LocalContext.current as Activity
    Box(Modifier.fillMaxSize().imePadding()) {
        InteractiveMuseCharacter(
            gender = museGenderOf(state.museGender),
            emotion = state.museEmotion,
            size = 120.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 88.dp)
                .zIndex(0f),
        )
        Column(Modifier.fillMaxSize().padding(20.dp).zIndex(1f)) {
            HeaderBar(title = "New game", onBack = { vm.goHome() })
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(state.nameA, "You", Modifier.weight(1f)) { vm.setNameA(it) }
                    Field(state.nameB, "Them", Modifier.weight(1f)) { vm.setNameB(it) }
                }
                Spacer(Modifier.height(16.dp))
                Text("Playing", color = Title, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                PlayingMenu(vm, state)
                Spacer(Modifier.height(16.dp))
                Text("Cards", color = Title, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(4, 8, 12, 16, 20).forEach { n ->
                        Chip("$n", state.cardCount == n, Modifier.weight(1f)) { vm.setCardCount(n) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Mood", color = Title, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Mode.entries.forEach { mode ->
                        Chip(mode.name, state.tab == mode, Modifier.weight(1f)) { vm.setTab(mode) }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            Text(
                if (state.noAds) "No ads on this game."
                else "One ad starts every game. Another plays when it ends. Nothing in between.",
                color = Muted,
                fontSize = 13.sp,
            )
            state.error?.let { Text(it, color = Pink, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp)) }
            Spacer(Modifier.height(12.dp))
            PinkPill(if (state.noAds) "Begin Game" else "Watch ad to begin") { vm.beginSession(activity) }
        }
    }
}

@Composable
private fun PlayScreen(vm: GameViewModel, state: UiState) {
    val ctx = LocalContext.current
    val activity = ctx as Activity
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(state.index) {
        offset.snapTo(0f)
        busy = false
    }
    val play = state.deck.getOrNull(state.index) ?: return
    val peek = state.deck.getOrNull(state.index + 1)
    val holder = if (play.holderIsA) state.nameA else state.nameB
    fun swipeThen(toRight: Boolean, action: () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            flyCard(offset, toRight, 980f)
            action()
            offset.snapTo(0f)
            busy = false
        }
    }
    val museGender = museGenderOf(state.museGender)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().zIndex(1f)) {
            HeaderBar(
                title = play.card.packName,
                emoji = PackIcons.emoji(play.card.packId),
                onBack = { vm.goHome() },
                extra = {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(DarkBtn).clickable { vm.openPlayGuide() },
                        contentAlignment = Alignment.Center,
                    ) { Text("?", color = Pink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
                },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (play.card.id in state.favorites) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            "Like",
                            tint = Pink,
                            modifier = Modifier.clickable { vm.onHeart(play.card.id) }.padding(8.dp),
                        )
                        Icon(
                            Icons.Filled.Share,
                            "Share",
                            tint = Title,
                            modifier = Modifier.clickable {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${play.card.packName}\n\n${play.card.text}")
                                }
                                ctx.startActivity(Intent.createChooser(send, "Share card"))
                            }.padding(8.dp),
                        )
                    }
                },
            )
            if (state.showPlayGuide) {
                PlayGuideDialog(museGender) { vm.closePlayGuide() }
            }
            ProgressRow(state.index + 1, state.deck.size)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 4.dp, top = 2.dp)
                        .size(width = 92.dp, height = 108.dp)
                        .zIndex(0f),
                    contentAlignment = Alignment.TopEnd,
                ) {
                    InteractiveMuseCharacter(
                        gender = museGender,
                        emotion = state.museEmotion,
                        size = 100.dp,
                    )
                }
                Column(Modifier.fillMaxSize().zIndex(1f)) {
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 8.dp).padding(end = 88.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val who = holder.ifBlank { if (play.holderIsA) "Player 1" else "Player 2" }
                        Text(
                            if (who == "You") "Your Turn" else "$who's Turn",
                            color = Title,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${state.scoreA}–${state.scoreB}", color = Pink, fontWeight = FontWeight.SemiBold)
                    }
                    FittedCard(Modifier.weight(1f).padding(horizontal = 22.dp)) {
                        SwipeCardStack(
                            play.card.text,
                            play.card.packName,
                            play.card.packId,
                            peek?.card?.text,
                            peek?.card?.packName ?: play.card.packName,
                            peek?.card?.packId ?: play.card.packId,
                            offset.value,
                            frontHighlight = play.card.highlight,
                            peekHighlight = peek?.card?.highlight,
                            frontOptions = play.card.options,
                            picked = state.pickedOption,
                            onPick = { vm.pickOption(it) },
                        )
                    }
                }
            }
            val mcq = !play.card.options.isNullOrEmpty()
            if (!mcq) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { n ->
                            Chip("$n", state.playAnswer == "$n", Modifier.weight(1f)) { vm.setPlayAnswer("$n") }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (6..10).forEach { n ->
                            Chip("$n", state.playAnswer == "$n", Modifier.weight(1f)) { vm.setPlayAnswer("$n") }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DarkPill("Skip", Modifier.weight(1f), Icons.Filled.Refresh) {
                    swipeThen(false) { vm.skipCard(activity) }
                }
                PinkPill("Next", Modifier.weight(1f), Icons.AutoMirrored.Filled.ArrowForward) {
                    val ready = if (mcq) state.pickedOption != null else vm.currentMark() != null
                    if (ready) swipeThen(true) { vm.submitMark(activity) }
                }
            }
        }
    }
}

@Composable
private fun RecapScreen(vm: GameViewModel, state: UiState) {
    val activity = LocalContext.current as Activity
    LaunchedEffect(state.shouldPromptReview) {
        if (!state.shouldPromptReview) return@LaunchedEffect
        delay(1200)
        vm.consumeReviewPrompt()
        try {
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    manager.launchReviewFlow(activity, task.result)
                }
            }
        } catch (_: Exception) {
        }
    }
    Box(Modifier.fillMaxSize()) {
        InteractiveMuseCharacter(
            gender = museGenderOf(state.museGender),
            emotion = state.museEmotion,
            size = 140.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 16.dp)
                .zIndex(0f),
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp)
                .zIndex(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Final marks", color = Title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("${state.deck.size} cards  ·  ${state.skips} skipped", color = Muted)
            Spacer(Modifier.height(28.dp))
            ScoreRow(state.nameA, state.scoreA)
            Spacer(Modifier.height(12.dp))
            ScoreRow(state.nameB, state.scoreB)
            Spacer(Modifier.height(12.dp))
            val winner = when {
                state.scoreA > state.scoreB -> "${state.nameA} leads"
                state.scoreB > state.scoreA -> "${state.nameB} leads"
                else -> "It's a tie"
            }
            Text(winner, color = Pink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(32.dp))
            PinkPill(if (state.noAds) "Play again" else "Watch ad to play again") { vm.playAgain(activity) }
            Spacer(Modifier.height(10.dp))
            DarkPill("Home") { vm.goHome() }
        }
    }
}

@Composable
private fun ScoreRow(name: String, score: Int) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(Tile).border(1.dp, Pink.copy(alpha = 0.12f), shape).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, color = Title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text("$score", color = Pink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HeaderBar(
    title: String,
    onBack: () -> Unit,
    emoji: String? = null,
    extra: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(DarkBtn).clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Title, modifier = Modifier.size(18.dp)) }
        if (extra != null) Spacer(Modifier.width(48.dp))
        Text(
            if (emoji == null) AnnotatedString(title) else accented("$emoji ", title),
            color = Title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )
        if (extra != null) {
            extra()
            Spacer(Modifier.width(8.dp))
        }
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { trailing() }
    }
}

@Composable
private fun ProgressRow(current: Int, total: Int) {
    val fraction = if (total == 0) 0f else (current.toFloat() / total).coerceIn(0f, 1f)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.08f)),
        ) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(PinkFill))
        }
        Spacer(Modifier.width(12.dp))
        Text("$current/$total", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PinkPill(
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minHeight = 54.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(if (enabled) 14.dp else 0.dp, shape, ambientColor = Pink, spotColor = Pink),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.White,
        ),
        contentPadding = PaddingValues(),
        shape = shape,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
                .background(PinkFill, shape)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(trailingIcon, null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun DarkPill(
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 54.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DarkBtn, contentColor = Title),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Field(value: String, label: String, modifier: Modifier = Modifier.fillMaxWidth(), onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = fieldColors(),
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Title,
    unfocusedTextColor = Title,
    focusedBorderColor = Pink,
    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
    focusedLabelColor = Pink,
    unfocusedLabelColor = Muted,
    cursorColor = Pink,
    focusedContainerColor = DarkBtn,
    unfocusedContainerColor = DarkBtn,
)

@Composable
private fun Chip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) PinkFill else SolidColor(DarkBtn))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}
