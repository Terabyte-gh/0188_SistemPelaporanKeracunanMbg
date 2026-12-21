package com.example.sistempelaporankeracunanmbg.ui.admin_area.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sistempelaporankeracunanmbg.ui.components.MbgIcons

enum class AdminTab(val title: String, val navLabel: String) {
    REPORTS(title = "Daftar Laporan", navLabel = "Daftar Laporan"),
    MONITORING(title = "Monitoring per Kota", navLabel = "Monitoring"),
}

/**
 * Shared protected admin shell with Daftar Laporan & Monitoring navbar (FR-MON-01)
 * and Logout trigger (FR-AUTH-06..07).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    currentTab: AdminTab,
    adminUsername: String,
    isRefreshing: Boolean,
    isLoggingOut: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentTab.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (adminUsername.isNotBlank()) {
                            Text(
                                text = "Petugas: $adminUsername",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing && !isLoggingOut,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = MbgIcons.Refresh,
                            contentDescription = "Muat ulang data",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }

                    TextButton(
                        onClick = onLogout,
                        enabled = !isLoggingOut,
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Icon(
                            imageVector = MbgIcons.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isLoggingOut) "Keluar..." else "Logout",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                NavigationBarItem(
                    selected = currentTab == AdminTab.REPORTS,
                    onClick = {
                        if (currentTab != AdminTab.REPORTS && !isLoggingOut) {
                            onSelectTab(AdminTab.REPORTS)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = MbgIcons.ReportsList,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = AdminTab.REPORTS.navLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                NavigationBarItem(
                    selected = currentTab == AdminTab.MONITORING,
                    onClick = {
                        if (currentTab != AdminTab.MONITORING && !isLoggingOut) {
                            onSelectTab(AdminTab.MONITORING)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = MbgIcons.MonitoringChart,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = AdminTab.MONITORING.navLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        },
        content = content,
    )
}
