package tachiyomi.presentation.core.components

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.miuix.AppGlassMotion
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ExpandList

@Composable
fun CollapsibleBox(
    heading: String,
    content: @Composable () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = GlassMotion.default(),
        label = "collapsibleChevron",
    )

    Column {
        BasicComponent(
            title = heading,
            role = Role.Button,
            onClick = { expanded = !expanded },
            insideMargin = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            endActions = {
                Icon(
                    imageVector = MiuixIcons.Glass.ExpandList,
                    contentDescription = null,
                    modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
                )
            },
        )

        CapturedAnimatedVisibility(
            visible = expanded,
            enter = AppGlassMotion.expandVerticallyTransition(),
            exit = AppGlassMotion.shrinkVerticallyTransition(),
        ) {
            content()
        }
    }
}
