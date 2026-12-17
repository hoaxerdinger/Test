package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextMutedBlue

@Composable
fun StyleShowcaseDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        RetroWindow(
            title = "Sprite Style Examples",
            borderColor = RoyalGold,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.86f)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Compare these 4 RPG sprite styles and tell me which one you want across Crystal Saga:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextIvory
                )

                Text(
                    text = "1. 16-Bit Pixel Remaster  &  2. 32-Bit GBA Tactics",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrystalCyan
                )
                Image(
                    painter = painterResource(id = R.drawable.retro_sprite_styles_1797500012789),
                    contentDescription = "16-Bit Pixel Remaster and 32-Bit GBA Tactics sprite examples",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White)
                        .border(1.5.dp, CrystalCyan, RoundedCornerShape(6.dp))
                )

                Text(
                    text = "3. HD-2D Octopath  &  4. SNES Chrono Trigger",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalGold
                )
                Image(
                    painter = painterResource(id = R.drawable.modern_sprite_styles_1797500013411),
                    contentDescription = "HD-2D Octopath and SNES Chrono Trigger sprite examples",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White)
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(6.dp))
                )

                Text(
                    text = "Tap Close and reply in chat with your favorite style!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedBlue
                )
            }
            Spacer(Modifier.height(10.dp))
            RetroButton(
                text = "Close Gallery",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                borderColor = RoyalGold,
                testTagValue = "close_style_showcase"
            )
        }
    }
}
