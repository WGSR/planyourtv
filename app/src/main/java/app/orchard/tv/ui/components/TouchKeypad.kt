package app.orchard.tv.ui.components

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.orchard.tv.BuildConfig
import app.orchard.tv.ui.theme.Palette
import app.orchard.tv.ui.theme.Type

/**
 * Debug-only on-screen remote for touch devices. The TV build is designed for a D-pad;
 * this lets a phone drive the same focus tree without changing any TV screen.
 *
 * The keys are dispatched through MainActivity.dispatchKeyEvent, exactly like a real
 * remote, and no keypad button takes focus, so the app keeps its current focus.
 */
@Composable
fun TouchKeypad(
    onKey: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!BuildConfig.DEBUG) return
    val touch = LocalConfiguration.current.touchscreen !=
        android.content.res.Configuration.TOUCHSCREEN_NOTOUCH
    if (!touch) return

    var open by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                // Keep the open pad above the answer/exit row so it cannot cover
                // the page buttons on a phone.
                bottom = if (open) 88.dp else 16.dp,
            ),
        ) {
            TouchKey(
                if (open) "收起" else "遥控",
                { open = !open },
                width = 64.dp,
                height = 34.dp,
            )
            if (open) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xE61C1C1E))
                        .padding(10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row {
                            Spacer(Modifier.width(48.dp))
                            TouchKey("↑", { onKey(KeyEvent.KEYCODE_DPAD_UP) })
                            Spacer(Modifier.width(48.dp))
                        }
                        Row {
                            TouchKey("←", { onKey(KeyEvent.KEYCODE_DPAD_LEFT) })
                            TouchKey("OK", { onKey(KeyEvent.KEYCODE_DPAD_CENTER) })
                            TouchKey("→", { onKey(KeyEvent.KEYCODE_DPAD_RIGHT) })
                        }
                        Row {
                            Spacer(Modifier.width(48.dp))
                            TouchKey("↓", { onKey(KeyEvent.KEYCODE_DPAD_DOWN) })
                            Spacer(Modifier.width(48.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        TouchKey("返回", { onKey(KeyEvent.KEYCODE_BACK) }, width = 144.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TouchKey(
    label: String,
    onActivate: () -> Unit,
    width: Dp = 44.dp,
    height: Dp = 42.dp,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed) Palette.Focus else Palette.FillStrong)
            .pointerInput(onActivate) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onActivate() },
                )
            }
            .semantics {
                role = Role.Button
                contentDescription = label
                onClick {
                    onActivate()
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            label,
            style = Type.Title.copy(
                fontSize = if (width >= 100.dp) 14.sp else 18.sp,
                fontWeight = FontWeight.W600,
                color = Palette.Label,
            ),
        )
    }
}
