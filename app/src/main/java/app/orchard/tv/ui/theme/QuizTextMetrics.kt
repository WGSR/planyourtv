package app.orchard.tv.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.planyourtv.policy.quiz.QuizConfig
import kotlin.math.sqrt

/**
 * The live quiz text sizes. The rest of the launcher keeps [Type] untouched;
 * only the question card and answer rows read this local.
 */
data class QuizTextMetrics(
    val prompt: TextStyle,
    val option: TextStyle,
    val review: TextStyle,
    val timer: TextStyle,
    val kicker: TextStyle,
    val progress: TextStyle,
    val caption: TextStyle,
    val banner: TextStyle,
    val hint: TextStyle,
    val button: TextStyle,
    val section: TextStyle,
    val feedbackTitle: TextStyle,
    val feedbackBody: TextStyle,
    val optionMinHeight: Dp,
    val markerSize: Dp,
)

/** 42-inch 1080p reference: 38sp prompt and 32sp answers at 3.5m. */
private const val REFERENCE_TV_INCH = 42f
private const val REFERENCE_PROMPT_PX = 76f
private const val REFERENCE_OPTION_PX = 64f

internal fun quizTextMetrics(
    config: QuizConfig?,
    screenHeightPx: Int,
    density: Float,
): QuizTextMetrics {
    val cfg = config ?: QuizConfig()
    val height = screenHeightPx.takeIf { it > 0 } ?: 1080
    val densitySafe = density.takeIf { it > 0f } ?: 2f
    // A 4K panel normally raises the Compose density to 4, so this ratio keeps
    // the physical size steady while still honouring unusual TV densities.
    val resolutionScale = (height / 1080f).coerceIn(0.5f, 4f)
    val tvInch = cfg.quizTvSizeInch.takeIf { it in 24..100 } ?: 42
    // At a roughly fixed living-room distance a larger panel needs a smaller
    // relative font. The square root keeps the correction gentle.
    val sizeScale = if (cfg.quizTextAuto) {
        sqrt(REFERENCE_TV_INCH / tvInch).coerceIn(0.70f, 1.35f)
    } else {
        1f
    }
    val manualScale = (cfg.quizTextScalePct.coerceIn(60, 240) / 100f)
    val scale = if (cfg.quizTextAuto) 1f else manualScale

    val promptSp = (REFERENCE_PROMPT_PX * resolutionScale * sizeScale * scale / densitySafe)
        .coerceIn(20f, 72f)
    val optionSp = (REFERENCE_OPTION_PX * resolutionScale * sizeScale * scale / densitySafe)
        .coerceIn(18f, 60f)
    // Review/explanation text is read at the same distance but can be long; keep it
    // slightly below the answer size so a long solution still fits the card.
    val reviewSp = (optionSp * 0.9f).coerceIn(16f, 56f)
    // The countdown is read from across the room; keep it clearly larger than an answer.
    val timerSp = (optionSp * 1.25f).coerceIn(24f, 64f)
    // Chrome has to read as one family with the prompt and answers. These ratios
    // keep the same hierarchy on a 720p TV and on a phone debug screen instead
    // of leaving 11sp labels next to 32sp answers.
    val kickerSp = (optionSp * 0.50f).coerceIn(14f, 20f)
    val progressSp = (optionSp * 0.70f).coerceIn(18f, 28f)
    val captionSp = (optionSp * 0.45f).coerceIn(13f, 18f)
    val bannerSp = (optionSp * 0.50f).coerceIn(14f, 20f)
    val hintSp = (optionSp * 0.52f).coerceIn(14f, 22f)
    val buttonSp = (optionSp * 0.64f).coerceIn(16f, 26f)
    val sectionSp = (optionSp * 0.52f).coerceIn(14f, 20f)
    val feedbackTitleSp = (optionSp * 0.80f).coerceIn(18f, 34f)
    val feedbackBodySp = (optionSp * 0.58f).coerceIn(14f, 24f)

    return QuizTextMetrics(
        prompt = Type.Title.copy(
            fontSize = promptSp.sp,
            lineHeight = (promptSp * 1.21f).sp,
        ),
        option = Type.Body.copy(
            fontSize = optionSp.sp,
            lineHeight = (optionSp * 1.25f).sp,
        ),
        review = Type.Body.copy(
            fontSize = reviewSp.sp,
            lineHeight = (reviewSp * 1.35f).sp,
        ),
        timer = Type.Title.copy(
            fontSize = timerSp.sp,
            lineHeight = (timerSp * 1.1f).sp,
        ),
        kicker = Type.Caption.copy(
            fontSize = kickerSp.sp,
            lineHeight = (kickerSp * 1.25f).sp,
        ),
        progress = Type.Headline.copy(
            fontSize = progressSp.sp,
            lineHeight = (progressSp * 1.2f).sp,
        ),
        caption = Type.Caption.copy(
            fontSize = captionSp.sp,
            lineHeight = (captionSp * 1.25f).sp,
        ),
        banner = Type.Caption.copy(
            fontSize = bannerSp.sp,
            lineHeight = (bannerSp * 1.2f).sp,
        ),
        hint = Type.Caption.copy(
            fontSize = hintSp.sp,
            lineHeight = (hintSp * 1.25f).sp,
        ),
        button = Type.Headline.copy(
            fontSize = buttonSp.sp,
            lineHeight = (buttonSp * 1.2f).sp,
        ),
        section = Type.Caption.copy(
            fontSize = sectionSp.sp,
            lineHeight = (sectionSp * 1.2f).sp,
        ),
        feedbackTitle = Type.Title.copy(
            fontSize = feedbackTitleSp.sp,
            lineHeight = (feedbackTitleSp * 1.2f).sp,
        ),
        feedbackBody = Type.Caption.copy(
            fontSize = feedbackBodySp.sp,
            lineHeight = (feedbackBodySp * 1.25f).sp,
        ),
        optionMinHeight = (optionSp * 2.4f).dp,
        markerSize = (optionSp * 0.875f).dp,
    )
}

val LocalQuizTextMetrics = staticCompositionLocalOf {
    quizTextMetrics(QuizConfig(), screenHeightPx = 1080, density = 2f)
}
