package com.example.quotesee.ui.register

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.quotesee.ui.theme.OrangePrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ImageGallery(onSelectedImage: (Uri?, Boolean) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var selectedImage by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val permission = remember { getImagePermission() }
    val permissionLauncher = rememberPermissionLauncher(
        context = context,
        scope = scope,
        onImagesLoaded = { uris ->
            imageUris = uris
            isLoading = false
        },
        onDenied = { isLoading = false }
    )

    LaunchedEffect(Unit) {
        handlePermissionAndLoadImages(
            context = context,
            permission = permission,
            permissionLauncher = permissionLauncher,
            onImagesLoaded = {
                imageUris = it
                isLoading = false
            },
            onLoading = { isLoading = it }
        )
    }

    if (isLoading) {
        LoadingIndicator()
    } else {
        ImageGrid(
            imageUris = imageUris,
            selectedImage = selectedImage,
            onImageClick = { uri ->
                selectedImage = if (selectedImage == uri) null else uri
                onSelectedImage(selectedImage, true)
            }
        )
    }
}


@Composable
private fun LoadingIndicator() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer(alpha = 0.99f),
            strokeWidth = 4.dp
        )
    }
}

@Composable
private fun ImageGrid(
    imageUris: List<Uri>,
    selectedImage: Uri?,
    onImageClick: (Uri) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 100.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(color = OrangePrimary)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(imageUris) { uri ->
            val isSelected = uri == selectedImage
            ImageItem(uri, isSelected, onImageClick)
        }
    }
}

@Composable
private fun ImageItem(uri: Uri, isSelected: Boolean, onClick: (Uri) -> Unit) {
    Box {
        AsyncImage(
            model = uri,
            contentDescription = null,
            modifier = Modifier
                .aspectRatio(1f)
                .clickable { onClick(uri) },
            contentScale = ContentScale.Crop
        )

        if (isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )
            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(6.dp)
                    .size(32.dp)
                    .graphicsLayer(alpha = 0.99f)
            )
        }
    }
}


private fun getImagePermission(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        Manifest.permission.READ_MEDIA_IMAGES
    else
        Manifest.permission.READ_EXTERNAL_STORAGE
}

@Composable
private fun rememberPermissionLauncher(
    context: Context,
    scope: CoroutineScope,
    onImagesLoaded: (List<Uri>) -> Unit,
    onDenied: () -> Unit
): ManagedActivityResultLauncher<String, Boolean> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scope.launch {
                val images = loadDeviceImages(context)
                onImagesLoaded(images)
            }
        } else {
            Toast.makeText(context, "Permission denied", Toast.LENGTH_SHORT).show()
            onDenied()
        }
    }
}

suspend fun loadDeviceImages(context: Context): List<Uri> = withContext(Dispatchers.IO) {
    val imageUris = mutableListOf<Uri>()
    val projection = arrayOf(MediaStore.Images.Media._ID)
    val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

    context.contentResolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        projection,
        null,
        null,
        sortOrder
    )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
        while (cursor.moveToNext()) {
            val id = cursor.getLong(idColumn)
            val contentUri = ContentUris.withAppendedId(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                id
            )
            imageUris.add(contentUri)
        }
    }
    imageUris
}

private suspend fun handlePermissionAndLoadImages(
    context: Context,
    permission: String,
    permissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    onImagesLoaded: (List<Uri>) -> Unit,
    onLoading: (Boolean) -> Unit
) {
    val granted =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    if (granted) {
        onLoading(true)
        val images = loadDeviceImages(context)
        onImagesLoaded(images)
        onLoading(false)
    } else {
        permissionLauncher.launch(permission)
    }
}