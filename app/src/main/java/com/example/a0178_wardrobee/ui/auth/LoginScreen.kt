package com.example.a0178_wardrobee.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.ErrorBanner
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.PrimaryButton
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.util.Validation

// Layar Login (REQ-AUTH-04)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState

    // Pindah ke Home setelah login berhasil
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onLoginSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
    ) {
        AuthHeader(title = "Welcome Back", subtitle = "Log in to manage your wardrobe")

        // Kartu form sedikit naik menutupi header supaya terlihat menyatu
        WhiteCard(
            modifier = Modifier
                .padding(horizontal = Dimens.ScreenPadding)
                .offset(y = (-32).dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.FieldSpacing)) {
                FormTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email",
                    placeholder = "name@email.com",
                    error = state.emailError,
                    keyboardType = KeyboardType.Email,
                    maxLength = Validation.EMAIL_MAX,
                    enabled = !state.isLoading
                )
                FormTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Password",
                    placeholder = "Enter your password",
                    error = state.passwordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = true,
                    maxLength = Validation.PASSWORD_MAX,
                    enabled = !state.isLoading
                )

                // Pesan dari server, contoh: "Incorrect email or password"
                state.errorMessage?.let { ErrorBanner(message = it) }

                Spacer(modifier = Modifier.height(4.dp))
                PrimaryButton(
                    text = "Login",
                    onClick = viewModel::login,
                    isLoading = state.isLoading
                )
                AuthSwitchText(
                    text = "Don't have an account?",
                    actionText = "Register",
                    onClick = onRegisterClick
                )
            }
        }
    }
}