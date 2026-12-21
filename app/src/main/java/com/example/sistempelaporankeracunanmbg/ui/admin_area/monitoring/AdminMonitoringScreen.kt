package com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sistempelaporankeracunanmbg.domain.model.CityMonitoringItem
import com.example.sistempelaporankeracunanmbg.ui.admin_area.components.AdminScaffold
import com.example.sistempelaporankeracunanmbg.ui.admin_area.components.AdminTab
import com.example.sistempelaporankeracunanmbg.ui.components.AdminDisclaimerBanner
import com.example.sistempelaporankeracunanmbg.ui.components.EmptyStateCard
import com.example.sistempelaporankeracunanmbg.ui.components.ErrorFeedbackBanner
import com.example.sistempelaporankeracunanmbg.ui.components.MbgIcons
import com.example.sistempelaporankeracunanmbg.ui.motion.AdminSkeletonList
import com.example.sistempelaporankeracunanmbg.ui.motion.AnimatedSubtleCounter
import com.example.sistempelaporankeracunanmbg.ui.theme.MbgTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Regional Monitoring screen grouping active reports ("Laporan Baru" + "Diproses") by city (FR-MON-01..08).
 * - Excludes "Selesai" reports from monitoring counts (FR-MON-05).
 * - Always displays mandatory disclaimer label (FR-MON-08).
 * - Auto-refreshes when opened and supports manual pull-to-refresh (FR-MON-06).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMonitoringScreen(
    viewModel: AdminMonitoringViewModel,
    onSelectReportsTab: () -> Unit,
    onLogoutComplete: () -> Unit,
    onSessionExpired: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // FR-MON-06: Automatically refresh data whenever Monitoring page is opened.
    LaunchedEffect(Unit) {
        viewModel.loadMonitoring()
    }

    LaunchedEffect(viewModel) {
        withContext(Dispatchers.Main.immediate) {
            viewModel.events.collect { event ->
                when (event) {
                    AdminMonitoringEvent.LoggedOut -> onLogoutComplete()
                    is AdminMonitoringEvent.SessionInvalidated -> onSessionExpired(event.reason)
                }
            }
        }
    }

    AdminScaffold(
        currentTab = AdminTab.MONITORING,
        adminUsername = uiState.adminUsername,
        isRefreshing = uiState.isRefreshing,
        isLoggingOut = uiState.isLoggingOut,
        onRefresh = { viewModel.loadMonitoring(isManualRefresh = true) },
        onLogout = viewModel::logout,
        onSelectTab = { tab ->
            if (tab == AdminTab.REPORTS) {
                onSelectReportsTab()
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadMonitoring(isManualRefresh = true) },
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
                    // Mandatory FR-MON-08 disclaimer label (always visible)
                    item(key = "monitoring_disclaimer") {
                        AdminDisclaimerBanner(
                            title = "Keterangan Angka Monitoring (Wajib Dibaca)",
                            message = uiState.disclaimer,
                        )
                    }

                    // Aggregate active counters
                    item(key = "monitoring_totals") {
                        MonitoringTotalsCard(
                            totalActiveReports = uiState.totalActiveReports,
                            totalCities = uiState.totalCitiesWithActiveReports,
                        )
                    }

                    // Error banner
                    item(key = "monitoring_error") {
                        ErrorFeedbackBanner(
                            visible = uiState.errorMessage != null,
                            title = "Gagal Memuat Data Monitoring",
                            message = uiState.errorMessage.orEmpty(),
                            onRetry = { viewModel.loadMonitoring(isManualRefresh = true) },
                            retryLabel = "Coba Muat Ulang",
                        )
                    }

                    when {
                        uiState.isInitialLoading && uiState.cityItems.isEmpty() -> {
                            item(key = "monitoring_skeleton") {
                                AdminSkeletonList(itemCount = 3)
                            }
                        }

                        !uiState.isInitialLoading && uiState.cityItems.isEmpty() && uiState.errorMessage == null -> {
                            // FR-MON-07: Empty state when no "Laporan Baru" or "Diproses" exist
                            item(key = "monitoring_empty") {
                                EmptyStateCard(
                                    icon = MbgIcons.CheckCircle,
                                    title = "Tidak Ada Laporan Aktif",
                                    description = "Saat ini tidak terdapat laporan berstatus \"Laporan Baru\" atau \"Diproses\". Seluruh laporan yang telah berstatus \"Selesai\" tetap tersimpan dan dapat ditinjau pada menu Daftar Laporan.",
                                    actionLabel = "Muat Ulang Monitoring",
                                    onAction = { viewModel.loadMonitoring(isManualRefresh = true) },
                                )
                            }
                        }

                        else -> {
                            items(
                                items = uiState.cityItems,
                                key = { item -> item.kota },
                            ) { cityItem ->
                                CityMonitoringCard(
                                    item = cityItem,
                                    maxCount = uiState.maxCityCount,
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
private fun MonitoringTotalsCard(
    totalActiveReports: Int,
    totalCities: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TotalMetricCard(
            title = "Total Laporan Aktif",
            subtitle = "Laporan Baru + Diproses",
            count = totalActiveReports,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        TotalMetricCard(
            title = "Wilayah Terdampak",
            subtitle = "Kota dengan laporan aktif",
            count = totalCities,
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TotalMetricCard(
    title: String,
    subtitle: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedSubtleCounter(
                count = count,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CityMonitoringCard(
    item: CityMonitoringItem,
    maxCount: Int,
) {
    val extended = MbgTheme.extendedColors
    val barFraction = if (maxCount > 0) {
        (item.jumlahLaporan.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f)
    } else {
        0.08f
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = MbgIcons.City,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.kota,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    AnimatedSubtleCounter(
                        count = item.jumlahLaporan,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "laporan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
            }

            // Proportional visual indicator bar (paired with exact counts & labels)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .fillMaxHeight()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CountBreakdownBadge(
                    label = "Laporan Baru: ${item.jumlahLaporanBaru}",
                    containerColor = extended.statusNewContainer,
                    contentColor = extended.onStatusNewContainer,
                    borderColor = extended.statusNewBorder,
                )
                CountBreakdownBadge(
                    label = "Diproses: ${item.jumlahDiproses}",
                    containerColor = extended.statusInProgressContainer,
                    contentColor = extended.onStatusInProgressContainer,
                    borderColor = extended.statusInProgressBorder,
                )
            }
        }
    }
}

@Composable
private fun CountBreakdownBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}
