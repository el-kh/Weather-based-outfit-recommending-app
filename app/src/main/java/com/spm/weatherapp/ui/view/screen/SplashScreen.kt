package com.spm.weatherapp.ui.view.screen

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import com.spm.weatherapp.R


@Composable
fun SplashScreen() {

    val scala = remember {
        Animatable(0.3f)
    }

    LaunchedEffect(key1 = true) {
        scala.animateTo(2f, animationSpec = tween(durationMillis = 1000, easing = {
            OvershootInterpolator(2f).getInterpolation(it)
        }))
    }

    Box(
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "",
            modifier = Modifier.scale(scale = scala.value)
        )
    }
}