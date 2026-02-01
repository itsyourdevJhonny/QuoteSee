package com.example.quotesee.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.quotesee.R
import com.example.quotesee.di.AppDatabase
import com.example.quotesee.firebase.model.Quote
import com.example.quotesee.firebase.model.User
import com.example.quotesee.ui.theme.AngryColor
import com.example.quotesee.ui.theme.HappyColor
import com.example.quotesee.ui.theme.LoveColor
import com.example.quotesee.ui.theme.MotivatedColor
import com.example.quotesee.ui.theme.OrangePrimary
import com.example.quotesee.ui.theme.RedPrimary
import com.example.quotesee.ui.theme.SadColor
import com.example.quotesee.ui.theme.Typography
import com.example.quotesee.viewmodel.QuoteViewModel
import com.example.quotesee.viewmodel.UserViewModel
import kotlinx.coroutines.flow.first

@Composable
fun MyQuotesScreen() {
    val quoteViewModel = hiltViewModel<QuoteViewModel>()

    val context = LocalContext.current
    val userDao = remember { AppDatabase.getDatabase(context).userDao() }

    val myQuotes by quoteViewModel.userQuotes.collectAsState()

    var currentUserId by remember { mutableStateOf("") }

    LaunchedEffect(currentUserId) {
        val currentUser = userDao.getLoggedUser()
        currentUserId = currentUser?.id ?: ""
        quoteViewModel.observeQuotesByUser(currentUserId)
    }

    var showAddQuoteDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("My Quotes") }

    var quotes by remember { mutableStateOf(emptyList<Quote?>()) }

    LaunchedEffect(selectedTab) {
        when(selectedTab) {
            "My Quotes" -> quotes = myQuotes
            "Saved" -> quotes = quoteViewModel.getQuotesBy("saverIds", currentUserId).first()
            "Shared" -> quotes = quoteViewModel.getQuotesBy("sharerIds", currentUserId).first()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(RedPrimary, OrangePrimary)))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("My Quotes", "Saved", "Shared").forEach { text ->
                    val isSelected = selectedTab == text

                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { selectedTab = text }
                            .width(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = text,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            if (isSelected) {
                                HorizontalDivider(
                                    thickness = 2.dp,
                                    color = Color.White,
                                    modifier = Modifier.width(100.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = when(selectedTab) {
                    "Saved" -> "Save Quotes"
                    "Shared" -> "Shared Quotes"
                    else -> "My Quotes"
                },
                style = Typography.titleLarge,
                color = Color.White
            )

            Button(
                onClick = { showAddQuoteDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )

                Text(
                    modifier = Modifier.padding(start = 8.dp),
                    text = "Add Quote",
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(if (selectedTab == "My Quotes") myQuotes else quotes) { quote ->
                    QuoteCard(
                        quote = quote!!,
                        currentUserId = currentUserId,
                        onLike = {
                            quoteViewModel.updateQuote(
                                quote = quote.copy(
                                    likes = if (quote.likerIds.contains(currentUserId)) quote.likes - 1 else quote.likes + 1,
                                    likerIds = if (quote.likerIds.contains(currentUserId)) quote.likerIds - currentUserId else quote.likerIds + currentUserId
                                )
                            )

                            Toast.makeText(
                                context,
                                "You ${if (quote.likerIds.contains(currentUserId)) "unliked" else "liked"} a note",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onSave = {
                            quoteViewModel.updateQuote(
                                quote = quote.copy(
                                    saves = if (quote.saverIds.contains(currentUserId)) quote.saves - 1 else quote.saves + 1,
                                    saverIds = if (quote.saverIds.contains(currentUserId)) quote.saverIds - currentUserId else quote.saverIds + currentUserId
                                )
                            )

                            Toast.makeText(
                                context,
                                "You ${if (quote.saverIds.contains(currentUserId)) "unsaved" else "saved"} a note",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onShare = {
                            quoteViewModel.updateQuote(
                                quote = quote.copy(
                                    shares = if (quote.sharerIds.contains(currentUserId)) quote.shares - 1 else quote.shares + 1,
                                    sharerIds = if (quote.sharerIds.contains(currentUserId)) quote.sharerIds - currentUserId else quote.sharerIds + currentUserId
                                )
                            )

                            Toast.makeText(
                                context,
                                "You ${if (quote.likerIds.contains(currentUserId)) "unshared" else "shared"} a note",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        }

        if (showAddQuoteDialog) {
            AddQuoteDialog(onDismiss = { showAddQuoteDialog = false })
        }
    }
}

@Composable
fun QuoteCard(
    quote: Quote,
    currentUserId: String,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    val userViewModel = hiltViewModel<UserViewModel>()
    var user by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(quote.authorId) {
        user = userViewModel.getUser(quote.authorId)
    }

    var scale by remember { mutableFloatStateOf(1f) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AsyncImage(
            model = user?.profilePictureUri,
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(width = 1.dp, color = OrangePrimary, shape = CircleShape),
            contentScale = ContentScale.Crop
        )

        Column {
            Text(
                text = "Author",
                style = Typography.bodySmall
            )

            Text(
                text = user?.username ?: "",
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Spacer(Modifier.height(8.dp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = 1.5f
                        onLike()
                    }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = when (quote.category) {
                "Sad" -> SadColor
                "Happy" -> HappyColor
                "Angry" -> AngryColor
                "Motivated" -> MotivatedColor
                else -> LoveColor
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (quote.likes >= 100) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.trending),
                        contentDescription = "Trending",
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        "TRENDING",
                        color = Color.Yellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Text(
                text = "“${quote.text}”",
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "#${quote.category}",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(8.dp))

            AuthorRow(user)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (quote.likerIds.contains(currentUserId)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (quote.likerIds.contains(currentUserId)) OrangePrimary else Color.White,
                        modifier = Modifier
                            .scale(scale)
                            .clickable { onLike() }
                    )

                    Text("${quote.likes}", color = Color.White)
                }


                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(R.drawable.save),
                        contentDescription = "Save",
                        tint = if (quote.saverIds.contains(currentUserId)) Color.Black.copy(alpha = 0.6f) else Color.White,
                        modifier = Modifier
                            .size(18.dp)
                            .scale(scale)
                            .clickable { onSave() }
                    )

                    Text("${quote.saves}", color = Color.White)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(R.drawable.share),
                        contentDescription = "Save",
                        tint = if (quote.sharerIds.contains(currentUserId)) Color.Green.copy(alpha = 0.8f) else Color.White,
                        modifier = Modifier
                            .size(18.dp)
                            .scale(scale)
                            .clickable { onShare() }
                    )

                    Text("${quote.shares}", color = Color.White)
                }
            }
        }

        LaunchedEffect(scale) {
            if (scale > 1f) {
                scale = 1f
            }
        }
    }
}

@Composable
private fun AuthorRow(user: User?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = user?.profilePictureUri,
            contentDescription = null,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(1.dp, OrangePrimary, CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(8.dp))

        Column {
            Text("Author", style = Typography.bodySmall)
            Text(
                user?.username.orEmpty(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AddQuoteDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val quoteViewModel = hiltViewModel<QuoteViewModel>()

    val userDao = remember { AppDatabase.getDatabase(context).userDao() }
    var currentUserId by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val currentUser = userDao.getLoggedUser()
        currentUserId = currentUser?.id ?: ""
    }

    var value by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var showCategories by remember { mutableStateOf(false) }

    val categories = listOf("Love", "Sad", "Happy", "Angry", "Motivated")


    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier.background(
                OrangePrimary.copy(alpha = 0.6f),
                RoundedCornerShape(16.dp)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "Add Quote", style = Typography.titleLarge)

                TextField(
                    value = value,
                    onValueChange = { value = it },
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Black.copy(alpha = 0.5f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.5f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    placeholder = { Text(text = "Enter", color = Color.White) }
                )

                Box {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { showCategories = true }
                        ) {
                            Text(text = "Select Category")

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Arrow Down"
                            )
                        }

                        if (category.isNotBlank()) {
                            Text(
                                text = category,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    DropdownMenu(
                        onDismissRequest = { showCategories = false },
                        expanded = showCategories,
                        containerColor = OrangePrimary.copy(alpha = 0.9f)
                    ) {
                        categories.forEach {
                            DropdownMenuItem(
                                text = { Text(text = it, fontWeight = FontWeight.Black) },
                                onClick = {
                                    category = it
                                    showCategories = false
                                }
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (value.isBlank() || category.isBlank()) return@Button

                            quoteViewModel.insertQuote(
                                Quote(
                                    text = value,
                                    category = category,
                                    authorId = currentUserId
                                )
                            )

                            Toast.makeText(context, "Quote added", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangePrimary
                        )
                    ) {
                        Text(text = "Add", color = Color.Black, fontWeight = FontWeight.Black)
                    }

                    Button(
                        onClick = onDismiss, colors = ButtonDefaults.buttonColors(
                            containerColor = RedPrimary
                        )
                    ) {
                        Text(text = "Cancel", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}