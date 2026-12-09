package com.ringlebell.signkorean.feature.collection

import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.graphics.Bitmap
import androidx.exifinterface.media.ExifInterface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.domain.CollectedSign

@Composable
fun CollectionScreen(
    capturedPhoto: Uri?,
    items: List<CollectedSign>,
    gridColumns: Int,
    onGridColumnsChange: (Int) -> Unit,
    isCaptureMode: Boolean,
    onCapture: () -> Unit,
    onSave: (Uri) -> Unit,
    onUpdateNote: (CollectedSign, String) -> Unit,
    onRemove: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var deleteCandidate by remember { mutableStateOf<String?>(null) }
    var noteCandidate by remember { mutableStateOf<CollectedSign?>(null) }
    var noteDraft by remember(noteCandidate?.id) { mutableStateOf(noteCandidate?.note.orEmpty()) }
    // Dialog creates a separate Android window whose default context can differ from the
    // app's selected language. Resolve all displayed strings in this composition first.
    val deleteTitle = stringResource(R.string.collection_delete_title)
    val deleteBody = stringResource(R.string.collection_delete_body)
    val deleteLabel = stringResource(R.string.collection_delete)
    val cancelLabel = stringResource(R.string.collection_cancel)
    val noteEyebrow = stringResource(R.string.collection_note_eyebrow)
    val noteTitle = stringResource(R.string.collection_note_title)
    val notePlaceholder = stringResource(R.string.collection_note_placeholder)
    val saveNoteLabel = stringResource(R.string.collection_note_save)
    val selectedColumns = gridColumns.coerceIn(2, 3)
    val showEmptyState = !isCaptureMode && capturedPhoto == null && items.isEmpty()
    deleteCandidate?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text(deleteTitle) },
            text = { Text(deleteBody) },
            confirmButton = { TextButton(onClick = { onRemove(id); deleteCandidate = null }) { Text(deleteLabel) } },
            dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text(cancelLabel) } },
        )
    }
    noteCandidate?.let { sign ->
        Dialog(
            onDismissRequest = { noteCandidate = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                shape = RoundedCornerShape(24.dp),
                color = SignKoreanColors.Paper,
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        noteEyebrow,
                        color = androidx.compose.ui.graphics.Color(0xFFE34B43),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                    )
                    Text(
                        noteTitle,
                        modifier = Modifier.padding(top = 6.dp),
                        color = SignKoreanColors.Ink,
                        fontSize = 25.sp,
                        lineHeight = 27.sp,
                        letterSpacing = (-1.2).sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.size(16.dp))
                    BasicTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = SignKoreanColors.Ink, fontSize = 16.sp),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(20.dp))
                                    .background(SignKoreanColors.Paper)
                                    .border(2.dp, SignKoreanColors.Ink, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                contentAlignment = Alignment.TopStart,
                            ) {
                                if (noteDraft.isBlank()) {
                                    Text(notePlaceholder, color = SignKoreanColors.Muted, fontSize = 15.sp)
                                }
                                innerTextField()
                            }
                        },
                    )
                    Spacer(Modifier.size(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.height(48.dp).clip(CircleShape).border(1.dp, SignKoreanColors.Line, CircleShape)
                                .clickable { noteCandidate = null }.padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(cancelLabel, color = SignKoreanColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold) }
                        Box(
                            Modifier.weight(1f).height(48.dp).clip(CircleShape).background(SignKoreanColors.Ink)
                                .clickable { onUpdateNote(sign, noteDraft); noteCandidate = null },
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(saveNoteLabel, color = SignKoreanColors.Paper, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Box(Modifier.size(36.dp).clip(CircleShape).background(SignKoreanColors.Lime), contentAlignment = Alignment.Center) {
                                    Text("✓", color = SignKoreanColors.OnLime, fontSize = 21.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(if (isCaptureMode) R.string.collection_capture_title else R.string.collection_title), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Box(
                Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Text("×", color = SignKoreanColors.Ink, fontSize = 25.sp) }
        }
        Column(
            Modifier.fillMaxWidth().padding(top = if (showEmptyState) 112.dp else 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (showEmptyState) {
                Box(Modifier.size(76.dp).clip(CircleShape).background(SignKoreanColors.Lime), contentAlignment = Alignment.Center) {
                    Text("▣", color = SignKoreanColors.OnLime, fontSize = 34.sp)
                }
                Text(stringResource(R.string.collection_empty_title), color = SignKoreanColors.Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.collection_empty_body), Modifier.padding(horizontal = 28.dp), color = SignKoreanColors.Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
            } else if (capturedPhoto != null) {
                CapturedPhoto(capturedPhoto)
                Text(stringResource(R.string.collection_photo_ready), color = SignKoreanColors.Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Box(Modifier.clip(CircleShape).background(SignKoreanColors.Lime).clickable { onSave(capturedPhoto) }.padding(horizontal = 20.dp, vertical = 12.dp)) { Text(stringResource(R.string.collection_save), color = SignKoreanColors.OnLime, fontWeight = FontWeight.ExtraBold) }
            } else if (isCaptureMode) {
                Box(Modifier.size(76.dp).clip(CircleShape).background(SignKoreanColors.Lime), contentAlignment = Alignment.Center) {
                    Text("＋", color = SignKoreanColors.OnLime, fontSize = 34.sp)
                }
                Text(stringResource(R.string.collection_capture_heading), color = SignKoreanColors.Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.collection_capture_body), Modifier.padding(horizontal = 28.dp), color = SignKoreanColors.Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
            if (isCaptureMode) Column(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.clip(CircleShape).background(SignKoreanColors.Ink)
                        .clickable(onClick = onCapture).padding(horizontal = 24.dp, vertical = 14.dp)
                        .testTag("collection-capture"),
                ) { Text(stringResource(if (capturedPhoto == null) R.string.collection_capture else R.string.collection_retake), color = SignKoreanColors.Paper, fontWeight = FontWeight.ExtraBold) }
            }
            if (!isCaptureMode && items.isNotEmpty()) {
                Box(Modifier.fillMaxWidth()) {
                    CollectionGridPicker(selectedColumns, onGridColumnsChange, Modifier.align(Alignment.CenterEnd))
                }
                CollectionGrid(items, selectedColumns, onOpenNote = { noteCandidate = it }, onRemove = { deleteCandidate = it })
            }
        }
    }
}

@Composable
private fun CollectionGridPicker(selectedColumns: Int, onGridColumnsChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
            .background(SignKoreanColors.Surface),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        GridColumnChoice(2, selectedColumns, onGridColumnsChange)
        GridColumnChoice(3, selectedColumns, onGridColumnsChange)
    }
}

@Composable
private fun GridColumnChoice(columns: Int, selectedColumns: Int, onGridColumnsChange: (Int) -> Unit) {
    val selected = columns == selectedColumns
    Box(
        modifier = Modifier.size(38.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(if (selected) SignKoreanColors.Lime else SignKoreanColors.Surface)
            .clickable(onClickLabel = stringResource(R.string.collection_grid_columns, columns), onClick = { onGridColumnsChange(columns) })
            .testTag("collection-grid-$columns"),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(columns) {
                Box(
                    Modifier.size(width = 5.dp, height = 16.dp).background(
                        if (selected) SignKoreanColors.OnLime else SignKoreanColors.Ink,
                        androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
                    ),
                )
            }
        }
    }
}

@Composable
private fun CollectionGrid(items: List<CollectedSign>, columns: Int, onOpenNote: (CollectedSign) -> Unit, onRemove: (String) -> Unit) {
    val spacing = 8.dp
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                rowItems.forEach { item ->
                    Box(Modifier.weight(1f).aspectRatio(1f).clickable { onOpenNote(item) }) {
                        CapturedPhoto(Uri.parse(item.imagePath), Modifier.fillMaxSize())
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(5.dp).size(24.dp).clip(CircleShape)
                                .background(SignKoreanColors.Surface).clickable { onRemove(item.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "−",
                                modifier = Modifier.offset(y = (-1).dp),
                                color = androidx.compose.ui.graphics.Color(0xFFE34B43),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun CapturedPhoto(uri: Uri, modifier: Modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
    val context = LocalContext.current
    val bitmap = produceState<android.graphics.Bitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching { loadUprightBitmap(context, uri) }.getOrNull()
        }
    }.value
    if (bitmap != null) Image(
        bitmap.asImageBitmap(),
        contentDescription = stringResource(R.string.collection_photo_description),
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp)),
    )
}

private fun loadUprightBitmap(context: android.content.Context, uri: Uri): android.graphics.Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 1_600)
    val bitmap = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return null
    val orientation = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        ?: ExifInterface.ORIENTATION_NORMAL
    val rotation = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    return if (rotation == 0f) bitmap else android.graphics.Bitmap.createBitmap(
        bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(rotation) }, true,
    )
}
