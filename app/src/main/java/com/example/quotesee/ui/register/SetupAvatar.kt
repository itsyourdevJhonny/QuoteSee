package com.example.quotesee.ui.register

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.quotesee.R
import com.example.quotesee.ui.theme.OrangePrimary

@Composable
fun SetupAvatar(onUploadedUri: (Uri?) -> Unit) {
    var isShowDialog by remember { mutableStateOf(false) }
    var isUploaded by remember { mutableStateOf(false) }
    var isSelected by remember { mutableStateOf(false) }
    var fileUri by remember { mutableStateOf<Uri?>(null) }

    if (isUploaded && fileUri != null) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = fileUri,
                contentDescription = "Image",
                modifier = Modifier
                    .width(100.dp)
                    .height(100.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            IconButton(
                onClick = { fileUri = null },
                modifier = Modifier.align(Alignment.TopCenter).padding(start = 88.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.Red,
                )
            }
        }
    } else {
        Button(
            onClick = { isShowDialog = true },
            modifier = Modifier
                .padding(bottom = 4.dp)
                .background(color = OrangePrimary, shape = CircleShape),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            content = {
                Icon(
                    painter = painterResource(R.drawable.upload_image),
                    contentDescription = "Image",
                    modifier = Modifier.size(32.dp),
                    tint = Color.White
                )
                Text(
                    modifier = Modifier.padding(start = 8.dp),
                    text = "Upload Image",
                    color = Color.White
                )
            }
        )
    }

    if (isShowDialog) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 22.dp)
                    .background(Color.Black),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = {
                        if (isSelected) isSelected = false
                        isShowDialog = false
                    },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back Icon",
                        tint = Color.White
                    )
                }

                AsyncImage(
                    model = fileUri,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                if (isSelected && fileUri != null) {
                    TextButton(
                        onClick = {
                            isUploaded = true
                            isShowDialog = false
                        },
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .background(OrangePrimary, RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.upload_image),
                            contentDescription = "Upload",
                            tint = Color.White,
                            modifier = Modifier.padding(end = 8.dp).size(32.dp)
                        )

                        Text(
                            text = "Confirm",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.Black)
                        )
                    }
                } else {
                    Text(
                        modifier = Modifier.padding(bottom = 4.dp),
                        text = "Choose image as your avatar",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.Gray
                        )
                    )
                }

                ImageGallery(
                    onSelectedImage = { uri, uploaded ->
                        fileUri = uri
                        isSelected = uploaded
                    }
                )
            }
        }
    }

    if (isUploaded) {
        onUploadedUri(fileUri)
    }
}