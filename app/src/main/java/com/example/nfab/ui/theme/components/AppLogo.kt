package com.example.nfab.ui.theme.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.nfab.R

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Int = 120 // Taille en dp
) {
    Image(
        painter = painterResource(id = R.drawable.app_logo),
        contentDescription = "Logo NFaB",
        modifier = modifier.size(size.dp)
    )
}