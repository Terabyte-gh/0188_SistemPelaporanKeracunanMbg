package com.example.sistempelaporankeracunanmbg.ui.admin_area.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sistempelaporankeracunanmbg.ui.components.ErrorFeedbackBanner
import com.example.sistempelaporankeracunanmbg.ui.components.MbgIcons
import com.example.sistempelaporankeracunanmbg.ui.components.PrimaryLoadingButton
import com.example.sistempelaporankeracunanmbg.ui.motion.StaggeredReveal
import com.example.sistempelaporankeracunanmbg.ui.motion.errorStateShake
import com.example.sistempelaporankeracunanmbg.ui.motion.rememberReducedMotionEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Admin Authentication screen (FR-AUTH-01..04).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(
    viewModel: AdminLoginViewModel,
    onNavigateBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reducedMotion = rememberReducedMotionEnabled()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(viewModel) {
        withContext(Dispatchers.Main.immediate) {
            viewModel.events.collect { event ->
                when (event) {
                    AdminLoginEvent.NavigateToAdminArea -> onLoginSuccess()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Login Admin",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = MbgIcons.Back,
                            contentDescription = "Kembali ke Beranda",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StaggeredReveal(index = 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = MbgIcons.AdminAccess,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp),
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Autentikasi Petugas Admin",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.semantics { heading() },
                                )
                                Text(
                                    text = "Masuk menggunakan akun admin yang diberikan pengelola sistem untuk meninjau laporan dan membuka monitoring per kota.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }

                            ErrorFeedbackBanner(
                                visible = uiState.authErrorMessage != null,
                                title = "Autentikasi Gagal",
                                message = uiState.authErrorMessage.orEmpty(),
                            )

                            // Username (FR-AUTH-02, paste allowed for password managers)
                            OutlinedTextField(
                                value = uiState.username,
                                onValueChange = viewModel::onUsernameChanged,
                                enabled = !uiState.isSubmitting,
                                label = { Text("Username Admin") },
                                placeholder = { Text("Masukkan username") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = MbgIcons.Person,
                                        contentDescription = null,
                                    )
                                },
                                isError = uiState.usernameError != null,
                                supportingText = uiState.usernameError?.let { err ->
                                    { Text(err) }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next,
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .errorStateShake(
                                        trigger = if (uiState.usernameError != null || uiState.authErrorMessage != null) {
                                            uiState.shakeTrigger
                                        } else {
                                            0
                                        },
                                        reducedMotion = reducedMotion,
                                    ),
                            )

                            // Kata Sandi (FR-AUTH-02, accessible toggle >= 48dp)
                            OutlinedTextField(
                                value = uiState.password,
                                onValueChange = viewModel::onPasswordChanged,
                                enabled = !uiState.isSubmitting,
                                label = { Text("Kata Sandi") },
                                placeholder = { Text("Masukkan kata sandi") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = MbgIcons.Lock,
                                        contentDescription = null,
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = viewModel::onTogglePasswordVisibility,
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.isPasswordVisible) {
                                                MbgIcons.VisibilityOff
                                            } else {
                                                MbgIcons.Visibility
                                            },
                                            contentDescription = if (uiState.isPasswordVisible) {
                                                "Sembunyikan kata sandi"
                                            } else {
                                                "Tampilkan kata sandi"
                                            },
                                        )
                                    }
                                },
                                visualTransformation = if (uiState.isPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                isError = uiState.passwordError != null,
                                supportingText = uiState.passwordError?.let { err ->
                                    { Text(err) }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        viewModel.submitLogin()
                                    },
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .errorStateShake(
                                        trigger = if (uiState.passwordError != null || uiState.authErrorMessage != null) {
                                            uiState.shakeTrigger
                                        } else {
                                            0
                                        },
                                        reducedMotion = reducedMotion,
                                    ),
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            PrimaryLoadingButton(
                                text = "Masuk ke Area Admin",
                                loadingText = "Memverifikasi Kredensial...",
                                isLoading = uiState.isSubmitting,
                                leadingIcon = MbgIcons.Lock,
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.submitLogin()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
