package com.zaid.albayan.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaid.albayan.R
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald900
import com.zaid.albayan.ui.theme.Gold400
import com.zaid.albayan.ui.theme.Teal700

/** Branded start screen shown for a moment on launch, then faded out. */
@Composable
fun AlBayanStartSplash(visible: Boolean) {
    AnimatedVisibility(visible = visible, exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Emerald900, Teal700)))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .testTag("start_splash"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.img_launcher_icon_1794166749482),
                    contentDescription = null,
                    modifier = Modifier.size(104.dp).clip(CircleShape)
                )
                Spacer(Modifier.height(20.dp))
                Text("البَيان", color = Color.White, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 44.sp)
                Spacer(Modifier.height(6.dp))
                Text("القرآن • الأذكار • مواقيت الصلاة", color = Gold400, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 24.dp))
            }
        }
    }
}
