package com.example.quotesee.navigation

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.quotesee.R

data class TopNavItem(
    val route: String,
    val label: String,
    @DrawableRes val iconId: Int
)

val topNavItems = listOf(
    TopNavItem("home_tab", "Home", R.drawable.home),
    TopNavItem("my_quotes_tab", "My Quotes", R.drawable.my_quotes),
    TopNavItem("profile_tab", "Profile", R.drawable.my_profile),
)