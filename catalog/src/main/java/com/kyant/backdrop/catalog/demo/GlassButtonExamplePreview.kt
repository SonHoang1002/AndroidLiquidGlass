package com.kyant.backdrop.catalog.demo

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.kyant.backdrop.catalog.R
import com.kyant.backdrop.catalog.SingleGlassButton
import com.kyant.backdrop.catalog.layerBackdrop
import com.kyant.backdrop.catalog.rememberLayerBackdrop

/**
 * Preview hiển thị ĐÚNG 1 Glass Button trên nền Wallpaper.
 */
@Preview(name = "Glass Button Preview", showBackground = true)
@Composable
fun GlassButtonExamplePreview() {
    // 1. Tạo và ghi nhớ đối tượng LayerBackdrop để theo dõi và ghi lại texture hình ảnh lớp nền
    val backdrop = rememberLayerBackdrop()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.wallpaper_light),
            contentDescription = "Background Wallpaper",
            modifier = Modifier
                .layerBackdrop(backdrop)
                .fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        val context = LocalContext.current
        SingleGlassButton(
            onClick = {
                Toast.makeText(context, "Click !!", Toast.LENGTH_SHORT).show()
            },
            backdrop = backdrop,
            text = "Glass Button Example",
            tint = Color.Unspecified,
            surfaceColor = Color.Unspecified
        )
    }
}
