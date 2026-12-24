package com.example.sistempelaporankeracunanmbg.ui.admin_area.reports

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.ui.admin_area.components.AdminScaffold
import com.example.sistempelaporankeracunanmbg.ui.admin_area.components.AdminTab
import com.example.sistempelaporankeracunanmbg.ui.components.AdminDisclaimerBanner
import com.example.sistempelaporankeracunanmbg.ui.components.EmptyStateCard
import com.example.sistempelaporankeracunanmbg.ui.components.ErrorFeedbackBanner
import com.example.sistempelaporankeracunanmbg.ui.components.MbgIcons
import com.example.sistempelaporankeracunanmbg.ui.components.ReportStatusBadge
import com.example.sistempelaporankeracunanmbg.ui.motion.AdminSkeletonList
import com.example.sistempelaporankeracunanmbg.ui.motion.AnimatedSubtleCounter
import com.example.sistempelaporankeracunanmbg.ui.motion.MotionTokens
import com.example.sistempelaporankeracunanmbg.ui.motion.rememberReducedMotionEnabled
import com.example.sistempelaporankeracunanmbg.ui.theme.MbgTheme
import com.example.sistempelaporankeracunanmbg.util.IsoTimestampParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Protected Admin Report Management screen (FR-MGMT-01..12, SRS 5.2.3..4).
 * - Displays all stored reports including "Selesai" (FR-MGMT-12).
 * - Renders all 7 mandatory fields + updated_at on every card (FR-MGMT-03, FR-MGMT-08).
 * - Permits ONLY administrative status updates to "Diproses" or "Selesai" (no edit/delete).
 * - "Selesai" is final: its card shows a locked label instead of status controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsScreen(
    viewModel: AdminReportsViewModel,
    onSelectMonitoringTab: () -> Unit,
    onLogoutComplete: () -> Unit,
    onSessionExpired: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reducedMotion = rememberReducedMotionEnabled()

    LaunchedEffect(Unit) {
        viewModel.loadReports()
    }

    LaunchedEffect(viewModel) {
        withContext(Dispatchers.Main.immediate) {
            viewModel.events.collect { event ->
                when (event) {
                    AdminReportsEvent.LoggedOut -> onLogoutComplete()
                    is AdminReportsEvent.SessionInvalidated -> onSessionExpired(event.reason)
                }
            }
        }
    }

    AdminScaffold(
        currentTab = AdminTab.REPORTS,
        adminUsername = uiState.adminUsername,
        isRefreshing = uiState.isRefreshing,
        isLoggingOut = uiState.isLoggingOut,
        onRefresh = { viewModel.loadReports(isManualRefresh = true) },
        onLogout = viewModel::logout,
        onSelectTab = { tab ->
            if (tab == AdminTab.MONITORING) {
                onSelectMonitoringTab()
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadReports(isManualRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Summary metrics strip
                    item(key = "summary_header") {
                        ReportsSummaryRow(
                            total = uiState.totalCount,
                            newCount = uiState.newCount,
                            inProgressCount = uiState.inProgressCount,
                            completedCount = uiState.completedCount,
                        )
                    }

                    // Administrative validation disclaimer (SRS 5.2.3..4)
                    item(key = "admin_disclaimer") {
                        AdminDisclaimerBanner(
                            title = "Catatan Validasi Administratif",
                            message = "Perubahan status mencerminkan tindak lanjut administratif oleh petugas. Status \"Selesai\" bukan bukti bahwa kejadian keracunan telah terkonfirmasi secara medis. Seluruh laporan tetap ditampilkan pada daftar ini.",
                        )
                    }

                    // Success update feedback banner
                    item(key = "success_banner") {
                        AnimatedVisibility(
                            visible = uiState.statusSuccessMessage != null,
                            enter = if (reducedMotion) {
                                fadeIn(tween(0))
                            } else {
                                fadeIn(tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut)) +
                                    expandVertically(tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut))
                            },
                            exit = if (reducedMotion) {
                                fadeOut(tween(0))
                            } else {
                                fadeOut(tween(MotionTokens.DURATION_QUICK_MS)) +
                                    shrinkVertically(tween(MotionTokens.DURATION_QUICK_MS))
                            },
                        ) {
                            val extended = MbgTheme.extendedColors
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                                shape = MaterialTheme.shapes.medium,
                                color = extended.successContainer,
                                border = BorderStroke(1.dp, extended.statusCompletedBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = MbgIcons.CheckCircle,
                                        contentDescription = null,
                                        tint = extended.onSuccessContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = uiState.statusSuccessMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.onSuccessContainer,
                                    )
                                }
                            }
                        }
                    }

                    // Error banner (FR-MGMT-11)
                    item(key = "error_banner") {
                        ErrorFeedbackBanner(
                            visible = uiState.errorMessage != null,
                            title = "Gagal Memuat atau Memperbarui Laporan",
                            message = uiState.errorMessage.orEmpty(),
                            onRetry = { viewModel.loadReports(isManualRefresh = true) },
                            retryLabel = "Muat Ulang",
                        )
                    }

                    // Content states: Skeleton Loading | Empty State | Structured Cards
                    when {
                        uiState.isInitialLoading && uiState.reports.isEmpty() -> {
                            item(key = "skeleton_loader") {
                                AdminSkeletonList(itemCount = 3)
                            }
                        }

                        !uiState.isInitialLoading && uiState.reports.isEmpty() && uiState.errorMessage == null -> {
                            item(key = "empty_reports") {
                                EmptyStateCard(
                                    icon = MbgIcons.EmptyInbox,
                                    title = "Belum Ada Laporan Masuk",
                                    description = "Saat ini belum ada laporan dugaan keracunan MBG yang tersimpan pada basis data.",
                                    actionLabel = "Muat Ulang Daftar",
                                    onAction = { viewModel.loadReports(isManualRefresh = true) },
                                )
                            }
                        }

                        else -> {
                            items(
                                items = uiState.reports,
                                key = { report -> report.idLaporan },
                            ) { report ->
                                AdminReportCard(
                                    report = report,
                                    isUpdating = uiState.updatingReportId == report.idLaporan,
                                    isAnyUpdateInProgress = uiState.updatingReportId != null,
                                    onMarkInProgress = {
                                        viewModel.updateStatus(report.idLaporan, ReportStatus.DIPROSES)
                                    },
                                    onMarkCompleted = {
                                        viewModel.updateStatus(report.idLaporan, ReportStatus.SELESAI)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportsSummaryRow(
    total: Int,
    newCount: Int,
    inProgressCount: Int,
    completedCount: Int,
) {
    val extended = MbgTheme.extendedColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SummaryStatChip(
            label = "Total",
            count = total,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.weight(1f),
        )
        SummaryStatChip(
            label = "Baru",
            count = newCount,
            containerColor = extended.statusNewContainer,
            contentColor = extended.onStatusNewContainer,
            borderColor = extended.statusNewBorder,
            modifier = Modifier.weight(1f),
        )
        SummaryStatChip(
            label = ReportStatus.DIPROSES.apiValue,
            count = inProgressCount,
            containerColor = extended.statusInProgressContainer,
            contentColor = extended.onStatusInProgressContainer,
            borderColor = extended.statusInProgressBorder,
            modifier = Modifier.weight(1f),
        )
        SummaryStatChip(
            label = ReportStatus.SELESAI.apiValue,
            count = completedCount,
            containerColor = extended.statusCompletedContainer,
            contentColor = extended.onStatusCompletedContainer,
            borderColor = extended.statusCompletedBorder,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AnimatedSubtleCounter(
                count = count,
                style = MaterialTheme.typography.titleLarge,
                color = contentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun AdminReportCard(
    report: AdminReport,
    isUpdating: Boolean,
    isAnyUpdateInProgress: Boolean,
    onMarkInProgress: () -> Unit,
    onMarkCompleted: () -> Unit,
) {
    val incidentDisplay = remember(report.waktuKejadianEpochMillis) {
        IsoTimestampParser.formatDisplayId(report.waktuKejadianEpochMillis)
    }
    val receivedDisplay = remember(report.waktuDiterimaEpochMillis) {
        IsoTimestampParser.formatDisplayId(report.waktuDiterimaEpochMillis)
    }
    val updatedDisplay = remember(report.updatedAtEpochMillis) {
        report.updatedAtEpochMillis?.let { IsoTimestampParser.formatDisplayId(it) }
    }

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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header: 1. ID Laporan & 7. Status Badge (FR-MGMT-03)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = MbgIcons.ReportId,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ID Laporan #${report.idLaporan}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                ReportStatusBadge(status = report.status)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Mandatory fields 2..6 (FR-MGMT-03)
            ReportInfoRow(
                icon = MbgIcons.School,
                label = "Nama Sekolah",
                value = report.namaSekolah,
            )
            ReportInfoRow(
                icon = MbgIcons.City,
                label = "Kota",
                value = report.kota,
            )
            ReportInfoRow(
                icon = MbgIcons.Phone,
                label = "No. Telepon Pelapor",
                value = report.nomorTelepon,
            )
            ReportInfoRow(
                icon = MbgIcons.Calendar,
                label = "Waktu Kejadian",
                value = incidentDisplay,
            )
            ReportInfoRow(
                icon = MbgIcons.Clock,
                label = "Waktu Diterima",
                value = receivedDisplay,
            )
            ReportInfoRow(
                icon = MbgIcons.Info,
                label = "Terakhir Diperbarui",
                value = updatedDisplay ?: "Belum diperbarui admin",
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Status transition controls ONLY ("Diproses" / "Selesai" — no delete or edit)
            if (report.status.isFinal) {
                FinalStatusLockedNotice()
            } else if (isUpdating) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Menyimpan perubahan status...",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val canMarkDiproses =
                        report.status.canTransitionTo(ReportStatus.DIPROSES) && !isAnyUpdateInProgress
                    val canMarkSelesai =
                        report.status.canTransitionTo(ReportStatus.SELESAI) && !isAnyUpdateInProgress

                    OutlinedButton(
                        onClick = onMarkInProgress,
                        enabled = canMarkDiproses,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = MbgIcons.StatusProcessing,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = ReportStatus.DIPROSES.apiValue,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = onMarkCompleted,
                        enabled = canMarkSelesai,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MbgTheme.extendedColors.success,
                            contentColor = MbgTheme.extendedColors.onSuccess,
                        ),
                    ) {
                        Icon(
                            imageVector = MbgIcons.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = ReportStatus.SELESAI.apiValue,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinalStatusLockedNotice() {
    val extended = MbgTheme.extendedColors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        color = extended.statusCompletedContainer,
        border = BorderStroke(1.dp, extended.statusCompletedBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MbgIcons.Lock,
                contentDescription = null,
                tint = extended.onStatusCompletedContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = ReportStatus.finalStatusLockedMessage,
                style = MaterialTheme.typography.labelLarge,
                color = extended.onStatusCompletedContainer,
            )
        }
    }
}

@Composable
private fun ReportInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f),
        )
    }
}
