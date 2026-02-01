package com.example.quotesee.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quotesee.room.UserRoom
import com.example.quotesee.viewmodel.UserViewModel
import com.example.quotesee.ui.theme.OrangePrimary
import com.example.quotesee.ui.theme.RedPrimary
import com.example.quotesee.viewmodel.UserRoomViewModel
import kotlinx.coroutines.launch

@Composable

fun LoginScreen(onLoginClick: () -> Unit, onRegisterClick: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userViewModel = hiltViewModel<UserViewModel>()
    val userRoomViewModel = hiltViewModel<UserRoomViewModel>()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome To QuoteSee",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                brush = Brush.linearGradient(
                    colors = listOf(RedPrimary, OrangePrimary)
                )
            ),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(30.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Email") },
            value = email,
            singleLine = true,
            onValueChange = { email = it },
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = OrangePrimary,
                unfocusedBorderColor = RedPrimary,
                focusedLabelColor = Color.White,
                focusedTextColor = Color.White
            )
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Password") },
            value = password,
            singleLine = true,
            onValueChange = { password = it },
            shape = RoundedCornerShape(30.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = OrangePrimary,
                unfocusedBorderColor = RedPrimary,
                focusedLabelColor = Color.White,
                focusedTextColor = Color.White
            )
        )

        Spacer(Modifier.height(30.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    shape = RoundedCornerShape(30.dp),
                    brush = Brush.linearGradient(
                        colors = listOf(RedPrimary, OrangePrimary)
                    )
                ),
            onClick = {
                if (email.isBlank()) {
                    Toast.makeText(context, "Email cannot be empty", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (password.isBlank()) {
                    Toast.makeText(context, "Password cannot be empty", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                scope.launch {
                    userViewModel.loginUser(email, password) {
                        if (it.isSuccess) {
                            val user = it.getOrNull()
                            if (user != null) {
                                userRoomViewModel.insertUser(
                                    UserRoom(
                                        id = user.id,
                                        username = user.username,
                                        email = user.email,
                                        password = user.password,
                                        avatarUrl = user.profilePictureUri
                                    )
                                )
                            }

                            Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                            onLoginClick()
                        } else {
                            Toast.makeText(
                                context,
                                it.exceptionOrNull()?.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
        ) {
            Text(
                text = "Login",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = "Register",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = OrangePrimary,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            ),
            modifier = Modifier.clickable { onRegisterClick() }
        )
    }
}