package com.example.myhalaldetector.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myhalaldetector.ui.AppViewModelProvider
import com.example.myhalaldetector.ui.components.AppTextField
import com.example.myhalaldetector.ui.components.LoadingButton
import com.example.myhalaldetector.ui.components.PasswordTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Registrasi berhasil -> kembali ke Login
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onRegisterSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Akun") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Text(
                "Daftar untuk menyimpan riwayat scan dan daftar bahan yang kamu hindari.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            state.errorMessage?.let {
                InfoBanner(it, isError = true)
                Spacer(Modifier.height(16.dp))
            }

            AppTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = "Nama lengkap",
                error = state.nameError,
                leadingIcon = Icons.Filled.Person,
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(8.dp))
            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                error = state.emailError,
                leadingIcon = Icons.Filled.Email,
                keyboardType = KeyboardType.Email,
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(8.dp))
            PasswordTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Password (min. 8 karakter)",
                error = state.passwordError,
                leadingIcon = Icons.Filled.Lock,
                imeAction = ImeAction.Next,
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(8.dp))
            PasswordTextField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = "Ulangi password",
                error = state.confirmPasswordError,
                leadingIcon = Icons.Filled.Lock,
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(24.dp))
            LoadingButton(text = "Daftar", isLoading = state.isLoading, onClick = viewModel::register)
            Spacer(Modifier.height(24.dp))
        }
    }
}