package com.ourapp.unievents.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ourapp.unievents.ui.theme.categoryColor
import com.ourapp.unievents.util.ImageStorageHelper

@Composable
fun EventImage(
    imagePath: String?,
    categoryName: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val file = ImageStorageHelper.resolveImageFile(imagePath)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(categoryColor(categoryName).copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        if (file != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(file)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        } else {
            Icon(
                Icons.Default.Event,
                contentDescription = null,
                tint = categoryColor(categoryName),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun EventHeroImage(
    imagePath: String?,
    categoryName: String,
    modifier: Modifier = Modifier
) {
    val file = ImageStorageHelper.resolveImageFile(imagePath)
    Box(
        modifier = modifier.background(categoryColor(categoryName).copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center
    ) {
        if (file != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(file)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Default.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
        }
    }
}
