package com.istre3.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: (role: String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var touched by remember { mutableStateOf(false) }

    // Navigate on successful login
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { onLoginSuccess(it) }
    }

    val phoneError = touched && state.phone.isNotEmpty() && state.phone.length != 10
    val passwordError = touched && state.password.isNotEmpty() && state.password.length < 4

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = MaxContentWidth)
                .padding(SpacingXXL),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Arc Reactor logo
            ArcReactorSpinner(size = 80.dp)

            Spacer(modifier = Modifier.height(SpacingXL))

            Text(
                text = "istrE3",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Gold,
            )
            Text(
                text = "POWERED BY APNA MART",
                fontSize = 11.sp,
                color = TextSecondary,
                letterSpacing = 2.sp,
            )

            Spacer(modifier = Modifier.height(SpacingXXXL))

            // Phone field
            IstrTextField(
                value = state.phone,
                onValueChange = {
                    if (it.length <= 10 && it.all { c -> c.isDigit() }) viewModel.onPhoneChange(it)
                },
                label = "Phone Number",
                keyboardType = KeyboardType.Phone,
                isError = phoneError,
                errorMessage = if (phoneError) "Enter valid 10-digit phone" else null,
                helperText = if (!phoneError) "${state.phone.length}/10 digits" else null,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(SpacingL))

            // Password field
            IstrTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Password",
                keyboardType = KeyboardType.Password,
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordError,
                errorMessage = if (passwordError) "Minimum 4 characters" else null,
                modifier = Modifier.fillMaxWidth(),
            )

            // Server error
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(SpacingM))
                ErrorCard(message = error, modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(SpacingXXL))

            // Login button
            if (state.isLoading) {
                ArcReactorSpinner(size = 40.dp)
                Spacer(modifier = Modifier.height(SpacingS))
                Text("JARVIS initializing...", color = ArcBlue, fontSize = 12.sp)
            } else {
                GoldButton(
                    text = "LOGIN",
                    onClick = {
                        touched = true
                        viewModel.login()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
