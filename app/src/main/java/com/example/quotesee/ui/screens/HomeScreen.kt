package com.example.quotesee.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quotesee.R
import com.example.quotesee.di.AppDatabase
import com.example.quotesee.viewmodel.QuoteViewModel
import com.example.quotesee.viewmodel.UserRoomViewModel
import com.example.quotesee.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val quoteViewModel = hiltViewModel<QuoteViewModel>()
    val allQuotes by quoteViewModel.allQuotes.collectAsState()

    val userDao = remember { AppDatabase.getDatabase(context).userDao() }

    var currentUserId by remember { mutableStateOf("") }

    LaunchedEffect(currentUserId) {
        val currentUser = userDao.getLoggedUser()
        currentUserId = currentUser?.id ?: ""
    }

    LaunchedEffect(Unit) {
        quoteViewModel.observeAllQuotes()
    }

    var selectedCategory by remember { mutableStateOf("All") }

    val listState = rememberLazyListState()
    val pullRefreshState = rememberPullToRefreshState()

    val pageSize = 10
    var visibleItemCount by remember { mutableIntStateOf(pageSize) }
    var isRefreshing by remember { mutableStateOf(false) }

    val sortedFilteredQuotes by remember(allQuotes, selectedCategory) {
        derivedStateOf {
            val filtered = if (selectedCategory == "All") {
                allQuotes
            } else {
                allQuotes.filter { it.category == selectedCategory }
            }

            filtered.sortedByDescending { it.likes }
        }
    }

    val visibleQuotes by remember(sortedFilteredQuotes, visibleItemCount) {
        derivedStateOf {
            sortedFilteredQuotes.take(visibleItemCount)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastIndex ->
            if (lastIndex != null && lastIndex >= visibleQuotes.size - 3) {
                visibleItemCount =
                    (visibleItemCount + pageSize).coerceAtMost(sortedFilteredQuotes.size)
            }
        }
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            quoteViewModel.observeAllQuotes()
            visibleItemCount = pageSize
            isRefreshing = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        Header(onLogout)

        FilterBar(
            selectedCategory = selectedCategory,
            onCategorySelected = {
                selectedCategory = it
                visibleItemCount = pageSize
            }
        )

        PullToRefreshBox(
            state = pullRefreshState,
            isRefreshing = isRefreshing,
            onRefresh = { isRefreshing = true }
        ) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                items(
                    items = visibleQuotes,
                    key = { it.id }
                ) { quote ->
                    QuoteAnimatedItem {
                        QuoteCard(
                            quote = quote,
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

                if (visibleItemCount < sortedFilteredQuotes.size) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Header(onLogout: () -> Unit) {
    val userViewModel = hiltViewModel<UserViewModel>()
    val userRoomViewModel = hiltViewModel<UserRoomViewModel>()
    val currentUser by userViewModel.currentUser.collectAsState()

    LaunchedEffect(Unit) {
        userViewModel.observeCurrentUser()
    }

    val scrollState = rememberScrollState()
    val alpha = (1f - (scrollState.value / 400f)).coerceIn(0f, 1f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(36.dp)
                    .padding(end = 8.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = "QuoteSee",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )
        }

        Image(
            painter = painterResource(R.drawable.logout),
            contentDescription = "Logout",
            modifier = Modifier
                .size(32.dp)
                .clickable {
                    userViewModel.logout()
                    userRoomViewModel.clearUser(currentUser?.id ?: "")

                    onLogout()
                },
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun QuoteAnimatedItem(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.animateContentSize()
    ) {
        content()
    }
}

@Composable
fun FilterBar(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    val categories = listOf("All", "Love", "Sad", "Happy", "Angry", "Motivated")

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        items(categories) { category ->
            val isSelected = category == selectedCategory
            Text(
                text = category,
                textAlign = TextAlign.Center,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clickable { onCategorySelected(category) }
                    .background(
                        color = if (isSelected) Color.White.copy(alpha = 0.2f)
                        else Color.Transparent,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}