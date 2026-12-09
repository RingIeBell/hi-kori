package com.ringlebell.signkorean.designsystem.component

import android.graphics.BitmapFactory
import java.io.IOException
import java.io.File
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CatalogAssetImage(
    path: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    focalX: Double = 0.5,
    focalY: Double = 0.5,
) {
    val context = LocalContext.current
    val image = produceState<ImageBitmap?>(initialValue = null, path) {
        val bitmap = withContext(Dispatchers.IO) {
            try {
                if (path.startsWith("offline/")) {
                    val relative = path.removePrefix("offline/")
                    if (relative.split('/').any { it.isBlank() || it == "." || it == ".." }) return@withContext null
                    val file = File(context.filesDir, "offline-packs/$relative").canonicalFile
                    val root = File(context.filesDir, "offline-packs").canonicalFile
                    if (!file.canonicalPath.startsWith(root.canonicalPath + File.separator)) return@withContext null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 1_600)
                    return@withContext BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                }
                val assetPath = "catalog/$path"
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, bounds) }
                val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 1_600)
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, options) }
            } catch (_: IOException) {
                null
            }
        }
        value = bitmap?.asImageBitmap()
    }.value
    if (image == null) {
        Box(
            modifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .semantics { this.contentDescription = contentDescription },
        )
    } else {
        val horizontalBias = (2 * focalX - 1).toFloat().coerceIn(-1f, 1f)
        val verticalBias = (2 * focalY - 1).toFloat().coerceIn(-1f, 1f)
        Image(
            bitmap = image,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias, verticalBias),
            modifier = modifier,
        )
    }
}
