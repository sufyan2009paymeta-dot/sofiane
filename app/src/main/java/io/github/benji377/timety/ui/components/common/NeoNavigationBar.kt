package io.github.benji377.timety.ui.components.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Floating rounded bottom bar, as in the Sofiane mockups. */
@Composable
fun NeoNavigationBar(content: @Composable RowScope.() -> Unit) {
    Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 4.dp)) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            tonalElevation = 0.dp,
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                content = content,
            )
        }
    }
}
