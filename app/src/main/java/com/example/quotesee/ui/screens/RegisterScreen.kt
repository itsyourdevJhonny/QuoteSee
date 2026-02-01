package com.example.quotesee.ui.screens

import android.net.Uri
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quotesee.cloudinary.CloudinaryService
import com.example.quotesee.viewmodel.UserViewModel
import com.example.quotesee.ui.register.SetupAvatar
import com.example.quotesee.ui.theme.OrangePrimary
import com.example.quotesee.ui.theme.RedPrimary
import kotlinx.coroutines.launch

@Composable

fun RegisterScreen(onRegisterClick: () -> Unit, onLoginClick: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userViewModel = hiltViewModel<UserViewModel>()

    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var uploadedUri by remember { mutableStateOf<Uri?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Register",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                brush = Brush.linearGradient(
                    colors = listOf(RedPrimary, OrangePrimary)
                )
            ),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(30.dp))

        InputField(onTextChange = { email = it }, "email")

        Spacer(Modifier.height(10.dp))

        InputField(onTextChange = { username = it }, "username")

        Spacer(Modifier.height(10.dp))

        InputField(onTextChange = { password = it }, "password")

        Spacer(Modifier.height(16.dp))

        SetupAvatar(onUploadedUri = { uploadedUri = it })

        Spacer(Modifier.height(10.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    shape = RoundedCornerShape(30.dp),
                    brush = Brush.linearGradient(colors = listOf(RedPrimary, OrangePrimary))
                ),
            onClick = {
                if (email.isBlank()) {
                    Toast.makeText(context, "Email cannot be empty", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (username.isBlank()) {
                    Toast.makeText(context, "Username cannot be empty", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (password.isBlank()) {
                    Toast.makeText(context, "Password cannot be empty", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (uploadedUri == null) {
                    Toast.makeText(context, "Please upload an image", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                scope.launch {
                    try {
                        val uploadedUrl = CloudinaryService.uploadFile(context, uploadedUri)

                        userViewModel.registerUser(username, email, password, uploadedUrl ?: "") {
                            if (it.isSuccess) {
                                Toast.makeText(
                                    context,
                                    "Registration successful",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onRegisterClick()
                            } else {
                                Toast.makeText(
                                    context,
                                    it.exceptionOrNull()?.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
        ) {
            Text(
                text = "Register",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = "Login",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = OrangePrimary,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            ),
            modifier = Modifier.clickable { onLoginClick() }
        )
    }
}

@Composable
fun InputField(onTextChange: (String) -> Unit, label: String) {
    var value by remember { mutableStateOf("") }

    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = "Create your $label") },
        value = value,
        singleLine = true,
        onValueChange = {
            value = it
            onTextChange(value)
        },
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
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen({}, {})
}