package com.example.a0178_wardrobee.ui.auth

import android.widget.Toast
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.ErrorBanner
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.PrimaryButton
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Validation

// Layar Register (REQ-AUTH-01). Setelah berhasil, kembali ke Login.
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, "Registration successful. Please log in", Toast.LENGTH_SHORT).show()
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
    ) {
        AuthHeader(title = "Create Account", subtitle = "Register to start using Wardrobee")

        WhiteCard(
            modifier = Modifier
                .padding(horizontal = Dimens.ScreenPadding)
                .offset(y = (-32).dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.FieldSpacing)) {
                FormTextField(
                    value = state.nama,
                    onValueChange = viewModel::onNamaChange,
                    label = "Name",
                    placeholder = "Your full name",
                    error = state.namaError,
                    capitalization = KeyboardCapitalization.Words,
                    maxLength = Validation.PERSON_NAME_MAX,
                    enabled = !state.isLoading
                )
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
                Column {
                    FormTextField(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = "Password",
                        placeholder = "At least 6 characters",
                        error = state.passwordError,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        isPassword = true,
                        maxLength = Validation.PASSWORD_MAX,
                        enabled = !state.isLoading
                    )
                    // Petunjuk aturan password, hanya tampil kalau belum ada error
                    if (state.passwordError == null) {
                        Text(
                            text = "Use letters and numbers, without spaces",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
                }

                // Pesan dari server, contoh: "Email is already registered"
                state.errorMessage?.let { ErrorBanner(message = it) }

                Spacer(modifier = Modifier.height(4.dp))
                PrimaryButton(
                    text = "Register",
                    onClick = viewModel::register,
                    isLoading = state.isLoading
                )
                AuthSwitchText(
                    text = "Already have an account?",
                    actionText = "Login",
                    onClick = onLoginClick
                )
            }
        }
    }
}