package com.example.quotesee.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.quotesee.R
import com.example.quotesee.cloudinary.CloudinaryService
import com.example.quotesee.firebase.model.User
import com.example.quotesee.ui.register.ImageGallery
import com.example.quotesee.ui.theme.OrangePrimary
import com.example.quotesee.ui.theme.RedPrimary
import com.example.quotesee.viewmodel.QuoteViewModel
import com.example.quotesee.viewmodel.UserViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    val scope = rememberCoroutineScope()
    val userViewModel = hiltViewModel<UserViewModel>()
    val quoteViewModel = hiltViewModel<QuoteViewModel>()

    val user by userViewModel.currentUser.collectAsState()

    LaunchedEffect(Unit) {
        userViewModel.observeCurrentUser()
    }

    val userId = user?.id ?: ""

    val saves by remember(userId) {
        quoteViewModel.getQuotesBy("saverIds", userId)
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    }.collectAsState(initial = emptyList())

    val shares by remember(userId) {
        quoteViewModel.getQuotesBy("sharerIds", userId)
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    }.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopBar() },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RedPrimary, OrangePrimary)
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                user?.let {
                    UserInformation(it)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProfileStatCard("Saved", saves.size)
                    ProfileStatCard("Shared", shares.size)
                }

                Spacer(modifier = Modifier.height(32.dp))

                AboutCard()
            }
        }
    }
}

@Composable
fun UserInformation(user: User) {
    val context = LocalContext.current

    val userViewModel = hiltViewModel<UserViewModel>()

    var isShowDialog by remember { mutableStateOf(false) }
    var isUploaded by remember { mutableStateOf(false) }
    var isSelected by remember { mutableStateOf(false) }
    var fileUri by remember { mutableStateOf<Uri?>(null) }

    Box {
        AsyncImage(
            model = user.profilePictureUri,
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.3f))
                .border(
                    width = 3.dp,
                    color = OrangePrimary,
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.BottomEnd)
                .background(Color.White, CircleShape)
                .border(
                    width = 2.dp,
                    color = RedPrimary,
                    shape = CircleShape
                )
                .clickable { isShowDialog = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit",
                tint = Color.Black
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = user.username,
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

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
                    .background(Color.White),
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

                fileUri?.let { it1 ->
                    uriToBitmap(context, it1)?.asImageBitmap()?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(200.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                if (isSelected && fileUri != null) {
                    TextButton(
                        onClick = {
                            isUploaded = true
                            isShowDialog = false
                        },
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .background(RedPrimary, RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.upload_image),
                            contentDescription = "Upload",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(32.dp)
                        )

                        Text(
                            text = "Confirm",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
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
        LaunchedEffect(Unit) {
            Toast.makeText(context, "Updating profile...", Toast.LENGTH_SHORT).show()

            val publicId = CloudinaryService.getPublicIdFromUrl(user.profilePictureUri)
            val newUrl = CloudinaryService.updateFile(context, publicId, fileUri!!)

            userViewModel.updateUser(user.copy(profilePictureUri = newUrl!!))
            Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
        }
    }
}

fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        BitmapFactory.decodeStream(inputStream).also {
            inputStream?.close()
        }
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    TopAppBar(
        title = {
            Text(
                text = "Profile",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = RedPrimary
        )
    )
}

@Composable
fun AboutCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "About",
                color = RedPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Lover of meaningful words. Sharing emotions, one quote at a time.",
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                color = Color.Black
            )
        }
    }
}

@Composable
fun ProfileStatCard(title: String, size: Int) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.size(100.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$size",
                color = RedPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                color = Color.Black,
                fontSize = 14.sp
            )
        }
    }
}