package com.example.sistempelaporankeracunanmbg.ui.public_area

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt
import com.example.sistempelaporankeracunanmbg.ui.components.ErrorFeedbackBanner
import com.example.sistempelaporankeracunanmbg.ui.components.MbgIcons
import com.example.sistempelaporankeracunanmbg.ui.components.PrimaryLoadingButton
import com.example.sistempelaporankeracunanmbg.ui.components.SafetyDisclaimerCard
import com.example.sistempelaporankeracunanmbg.ui.components.ValidationSummaryBanner
import com.example.sistempelaporankeracunanmbg.ui.motion.AnimatedSuccessCheck
import com.example.sistempelaporankeracunanmbg.ui.motion.MotionTokens
import com.example.sistempelaporankeracunanmbg.ui.motion.errorStateShake
import com.example.sistempelaporankeracunanmbg.ui.motion.rememberReducedMotionEnabled
import com.example.sistempelaporankeracunanmbg.ui.theme.MbgTheme
import com.example.sistempelaporankeracunanmbg.util.IsoTimestampParser
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Public Report Submission screen strictly implementing the 4 mandatory inputs of FR-REPORT-01..15.
 * No extra fields (no gejala, catatan, or image upload) are permitted per FR-REPORT-06.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicReportScreen(
    viewModel: PublicReportViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reducedMotion = rememberReducedMotionEnabled()

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingPickedDate by remember { mutableStateOf<LocalDate?>(null) }

    val zoneId = remember { ZoneId.systemDefault() }
    val currentPickedZoned = remember(uiState.waktuKejadianEpochMillis, zoneId) {
        uiState.waktuKejadianEpochMillis?.let {
            Instant.ofEpochMilli(it).atZone(zoneId)
        }
    }

    if (showDatePicker) {
        IncidentDatePickerModal(
            initialSelectedDate = pendingPickedDate ?: currentPickedZoned?.toLocalDate(),
            onDateSelected = { pickedDate ->
                pendingPickedDate = pickedDate
                showDatePicker = false
                showTimePicker = true
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (showTimePicker) {
        val dateForTime = pendingPickedDate ?: currentPickedZoned?.toLocalDate() ?: LocalDate.now(zoneId)
        val initialTime = currentPickedZoned?.toLocalTime() ?: LocalTime.now(zoneId)
        IncidentTimePickerModal(
            selectedDate = dateForTime,
            initialTime = initialTime,
            onTimeConfirmed = { combinedEpochMillis ->
                showTimePicker = false
                viewModel.onWaktuKejadianSelected(combinedEpochMillis)
            },
            onBackToDate = {
                showTimePicker = false
                showDatePicker = true
            },
            onDismiss = { showTimePicker = false },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.submittedReceipt != null) {
                            "Konfirmasi Laporan"
                        } else {
                            "Buat Laporan Dugaan Keracunan"
                        },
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
            AnimatedContent(
                targetState = uiState.submittedReceipt,
                transitionSpec = {
                    val dur = if (reducedMotion) 0 else MotionTokens.DURATION_FAST_MS
                    fadeIn(tween(dur, easing = MotionTokens.EaseSmoothOut)) togetherWith
                        fadeOut(tween(if (reducedMotion) 0 else MotionTokens.DURATION_QUICK_MS))
                },
                label = "report_form_or_receipt",
            ) { receipt ->
                if (receipt != null) {
                    VerifiedReceiptContent(
                        receipt = receipt,
                        onCreateAnother = viewModel::resetForNewReport,
                        onNavigateHome = onNavigateBack,
                    )
                } else {
                    PublicReportFormContent(
                        uiState = uiState,
                        reducedMotion = reducedMotion,
                        onNomorTeleponChanged = viewModel::onNomorTeleponChanged,
                        onNomorTeleponBlur = viewModel::onNomorTeleponBlur,
                        onNamaSekolahChanged = viewModel::onNamaSekolahChanged,
                        onNamaSekolahBlur = viewModel::onNamaSekolahBlur,
                        onKotaChanged = viewModel::onKotaChanged,
                        onKotaBlur = viewModel::onKotaBlur,
                        onOpenDateTimePicker = { showDatePicker = true },
                        onSubmit = viewModel::submitReport,
                        onRetry = viewModel::retrySubmit,
                    )
                }
            }
        }
    }
}

@Composable
private fun PublicReportFormContent(
    uiState: PublicReportUiState,
    reducedMotion: Boolean,
    onNomorTeleponChanged: (String) -> Unit,
    onNomorTeleponBlur: () -> Unit,
    onNamaSekolahChanged: (String) -> Unit,
    onNamaSekolahBlur: () -> Unit,
    onKotaChanged: (String) -> Unit,
    onKotaBlur: () -> Unit,
    onOpenDateTimePicker: () -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var phoneWasFocused by remember { mutableStateOf(false) }
    var schoolWasFocused by remember { mutableStateOf(false) }
    var cityWasFocused by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SafetyDisclaimerCard(compact = true)

        // Network / Server Failure Banner with explicit Retry (FR-REPORT-15)
        ErrorFeedbackBanner(
            visible = uiState.submitErrorMessage != null,
            title = "Pengiriman Laporan Belum Berhasil",
            message = uiState.submitErrorMessage.orEmpty(),
            onRetry = if (!uiState.isSubmitting) onRetry else null,
            retryLabel = "Coba Kirim Lagi",
        )

        // Client Validation Summary (complements per-field inline errors)
        ValidationSummaryBanner(errors = uiState.validationSummary)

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
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Data Kejadian (4 Kolom Wajib)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = "Lengkapi keempat informasi berikut sesuai kejadian dugaan keracunan MBG yang diketahui.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // 1. Nomor Telepon Pelapor (FR-REPORT-02, FR-REPORT-08)
                OutlinedTextField(
                    value = uiState.nomorTelepon,
                    onValueChange = onNomorTeleponChanged,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Nomor Telepon Pelapor *") },
                    placeholder = { Text("Contoh: 081234567890") },
                    leadingIcon = {
                        Icon(
                            imageVector = MbgIcons.Phone,
                            contentDescription = null,
                        )
                    },
                    isError = uiState.nomorTeleponError != null,
                    supportingText = {
                        Text(
                            text = uiState.nomorTeleponError
                                ?: "Format Indonesia (08..., 62..., atau +62...). Hanya dapat dilihat oleh admin.",
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                phoneWasFocused = true
                            } else if (phoneWasFocused) {
                                onNomorTeleponBlur()
                            }
                        }
                        .errorStateShake(
                            trigger = if (uiState.nomorTeleponError != null) uiState.shakeTrigger else 0,
                            reducedMotion = reducedMotion,
                        ),
                )

                // 2. Nama Sekolah (FR-REPORT-03)
                OutlinedTextField(
                    value = uiState.namaSekolah,
                    onValueChange = onNamaSekolahChanged,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Nama Sekolah *") },
                    placeholder = { Text("Contoh: SDN 1 Yogyakarta") },
                    leadingIcon = {
                        Icon(
                            imageVector = MbgIcons.School,
                            contentDescription = null,
                        )
                    },
                    isError = uiState.namaSekolahError != null,
                    supportingText = {
                        Text(
                            text = uiState.namaSekolahError
                                ?: "Masukkan nama sekolah lokasi kejadian dugaan keracunan.",
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                schoolWasFocused = true
                            } else if (schoolWasFocused) {
                                onNamaSekolahBlur()
                            }
                        }
                        .errorStateShake(
                            trigger = if (uiState.namaSekolahError != null) uiState.shakeTrigger else 0,
                            reducedMotion = reducedMotion,
                        ),
                )

                // 3. Kota (FR-REPORT-04)
                OutlinedTextField(
                    value = uiState.kota,
                    onValueChange = onKotaChanged,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Kota / Kabupaten *") },
                    placeholder = { Text("Contoh: Yogyakarta") },
                    leadingIcon = {
                        Icon(
                            imageVector = MbgIcons.City,
                            contentDescription = null,
                        )
                    },
                    isError = uiState.kotaError != null,
                    supportingText = {
                        Text(
                            text = uiState.kotaError
                                ?: "Digunakan petugas untuk pemantauan rekap laporan per wilayah.",
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() },
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                cityWasFocused = true
                            } else if (cityWasFocused) {
                                onKotaBlur()
                            }
                        }
                        .errorStateShake(
                            trigger = if (uiState.kotaError != null) uiState.shakeTrigger else 0,
                            reducedMotion = reducedMotion,
                        ),
                )

                // 4. Tanggal & Waktu Kejadian (FR-REPORT-05, FR-REPORT-09)
                IncidentDateTimeSelector(
                    selectedEpochMillis = uiState.waktuKejadianEpochMillis,
                    errorText = uiState.waktuKejadianError,
                    enabled = !uiState.isSubmitting,
                    shakeTrigger = if (uiState.waktuKejadianError != null) uiState.shakeTrigger else 0,
                    reducedMotion = reducedMotion,
                    onClick = {
                        focusManager.clearFocus()
                        onOpenDateTimePicker()
                    },
                )

                Spacer(modifier = Modifier.height(4.dp))

                PrimaryLoadingButton(
                    text = "Kirim Laporan",
                    loadingText = "Mengirim Laporan...",
                    isLoading = uiState.isSubmitting,
                    leadingIcon = MbgIcons.Send,
                    onClick = {
                        focusManager.clearFocus()
                        onSubmit()
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun IncidentDateTimeSelector(
    selectedEpochMillis: Long?,
    errorText: String?,
    enabled: Boolean,
    shakeTrigger: Int,
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val formattedValue = remember(selectedEpochMillis) {
        selectedEpochMillis?.let { IsoTimestampParser.formatDisplayId(it) }
    }
    val hasError = errorText != null
    val borderColor = when {
        hasError -> MaterialTheme.colorScheme.error
        formattedValue != null -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .errorStateShake(trigger = shakeTrigger, reducedMotion = reducedMotion),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Tanggal & Waktu Kejadian *",
            style = MaterialTheme.typography.labelLarge,
            color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics {
                    contentDescription = if (formattedValue != null) {
                        "Tanggal dan waktu kejadian terpilih: $formattedValue. Ketuk untuk mengubah."
                    } else {
                        "Pilih tanggal dan waktu kejadian dugaan keracunan."
                    }
                },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(if (hasError) 1.5.dp else 1.dp, borderColor),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = MbgIcons.Calendar,
                        contentDescription = null,
                        tint = if (hasError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = formattedValue ?: "Ketuk untuk memilih tanggal & jam",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (formattedValue != null) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                Icon(
                    imageVector = MbgIcons.Clock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Text(
            text = errorText
                ?: "Waktu kejadian tidak boleh melebihi tanggal dan jam saat ini.",
            style = MaterialTheme.typography.bodySmall,
            color = if (hasError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

/**
 * Rendered ONLY after backend persists report and returns 201 Created (FR-REPORT-14, SRS 5.1.7).
 */
@Composable
private fun VerifiedReceiptContent(
    receipt: PublicReportReceipt,
    onCreateAnother: () -> Unit,
    onNavigateHome: () -> Unit,
) {
    val extended = MbgTheme.extendedColors
    val incidentDisplay = remember(receipt.waktuKejadianEpochMillis) {
        IsoTimestampParser.formatDisplayId(receipt.waktuKejadianEpochMillis)
    }
    val receivedDisplay = remember(receipt.waktuDiterimaEpochMillis) {
        IsoTimestampParser.formatDisplayId(receipt.waktuDiterimaEpochMillis)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            border = BorderStroke(1.dp, extended.success.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnimatedSuccessCheck(size = 72.dp)

                Text(
                    text = "Laporan Berhasil Diterima",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )

                Text(
                    text = "Laporan dugaan keracunan telah tersimpan di server pusat dan siap ditinjau oleh petugas admin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    color = extended.successContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = "Status Awal: ${receipt.status.apiValue}",
                        style = MaterialTheme.typography.labelLarge,
                        color = extended.onSuccessContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                ReceiptRow(label = "ID Laporan", value = "#${receipt.idLaporan}")
                ReceiptRow(label = "Nama Sekolah", value = receipt.namaSekolah)
                ReceiptRow(label = "Kota", value = receipt.kota)
                ReceiptRow(label = "Waktu Kejadian", value = incidentDisplay)
                ReceiptRow(label = "Waktu Diterima", value = receivedDisplay)
            }
        }

        SafetyDisclaimerCard(compact = true)

        Button(
            onClick = onNavigateHome,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Kembali ke Beranda",
                style = MaterialTheme.typography.labelLarge,
            )
        }

        OutlinedButton(
            onClick = onCreateAnother,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Buat Laporan Lain",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f),
        )
    }
}
