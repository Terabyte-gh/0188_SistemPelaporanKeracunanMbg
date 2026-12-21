package com.example.sistempelaporankeracunanmbg.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.sistempelaporankeracunanmbg.ui.theme.MbgTheme

/**
 * Mandatory medical & emergency safety disclaimer card (SRS 5.2.1, 5.2.2, 5.2.5).
 */
@Composable
fun SafetyDisclaimerCard(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val extended = MbgTheme.extendedColors

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = extended.warningContainer,
            contentColor = extended.onWarningContainer,
        ),
        border = BorderStroke(1.dp, extended.warningBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 14.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = MbgIcons.Warning,
                    contentDescription = null,
                    tint = extended.warning,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Informasi Keselamatan & Batasan Layanan",
                    style = MaterialTheme.typography.titleSmall,
                    color = extended.onWarningContainer,
                )
            }

            if (compact) {
                Text(
                    text = "Aplikasi ini hanya untuk pencatatan laporan dugaan keracunan MBG, bukan alat diagnosis medis dan tidak menggantikan penanganan medis darurat. Segera cari pertolongan fasilitas kesehatan bila terjadi kondisi darurat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.onWarningContainer,
                )
            } else {
                Text(
                    text = "Aplikasi ini digunakan sebagai sarana pencatatan laporan dugaan keracunan Makan Bergizi Gratis (MBG), bukan sebagai alat diagnosis medis dan tidak menyatakan suatu kejadian sebagai kasus keracunan terkonfirmasi secara medis.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onWarningContainer,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Pelaporan melalui aplikasi tidak menggantikan kebutuhan penanganan medis. Apabila terdapat gejala berat atau kondisi gawat darurat, segera hubungi layanan kesehatan atau UGD terdekat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onWarningContainer,
                )
            }
        }
    }
}
