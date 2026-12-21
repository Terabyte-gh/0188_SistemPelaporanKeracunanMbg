package com.example.sistempelaporankeracunanmbg.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Clinical Cyan Primary — WCAG AA >= 4.5:1 against White (#0E7490 -> 5.36:1)
val ClinicalCyanLight = Color(0xFF0E7490)
val OnClinicalCyanLight = Color(0xFFFFFFFF)
val ClinicalCyanContainerLight = Color(0xFFCFFAFE)
val OnClinicalCyanContainerLight = Color(0xFF083344)

// Health Emerald Secondary / Confirmation — WCAG AA >= 4.5:1 against White (#047857 -> 5.48:1)
val HealthEmeraldLight = Color(0xFF047857)
val OnHealthEmeraldLight = Color(0xFFFFFFFF)
val HealthEmeraldContainerLight = Color(0xFFD1FAE5)
val OnHealthEmeraldContainerLight = Color(0xFF064E3B)

// Accent Slate-Teal Tertiary
val ClinicalTealLight = Color(0xFF155E75)
val OnClinicalTealLight = Color(0xFFFFFFFF)
val ClinicalTealContainerLight = Color(0xFFE0F2FE)
val OnClinicalTealContainerLight = Color(0xFF0C4A6E)

// Surfaces & Neutrals (Light)
val ClinicalBackgroundLight = Color(0xFFF4FAFC)
val ClinicalSurfaceLight = Color(0xFFFFFFFF)
val ClinicalSurfaceVariantLight = Color(0xFFE8F1F6)
val ClinicalOnSurfaceLight = Color(0xFF0F172A)
val ClinicalOnSurfaceVariantLight = Color(0xFF334155)
val ClinicalOutlineLight = Color(0xFF64748B)
val ClinicalOutlineVariantLight = Color(0xFFCBD5E1)

// Error / Destructive (Light — #B91C1C on White -> 6.47:1)
val ClinicalErrorLight = Color(0xFFB91C1C)
val OnClinicalErrorLight = Color(0xFFFFFFFF)
val ClinicalErrorContainerLight = Color(0xFFFEE2E2)
val OnClinicalErrorContainerLight = Color(0xFF7F1D1D)

// Clinical Warning / Medical Safety Disclaimer (Light — #78350F on #FFFBEB -> 9.6:1)
val ClinicalWarningLight = Color(0xFFB45309)
val ClinicalWarningContainerLight = Color(0xFFFFFBEB)
val OnClinicalWarningContainerLight = Color(0xFF78350F)
val ClinicalWarningBorderLight = Color(0xFFD97706)

// Dark Mode Tokens (independently verified >= 4.5:1 contrast)
val ClinicalCyanDark = Color(0xFF22D3EE)
val OnClinicalCyanDark = Color(0xFF082F49)
val ClinicalCyanContainerDark = Color(0xFF155E75)
val OnClinicalCyanContainerDark = Color(0xFFECFEFF)

val HealthEmeraldDark = Color(0xFF34D399)
val OnHealthEmeraldDark = Color(0xFF022C22)
val HealthEmeraldContainerDark = Color(0xFF065F46)
val OnHealthEmeraldContainerDark = Color(0xFFECFDF5)

val ClinicalTealDark = Color(0xFF7DD3FC)
val OnClinicalTealDark = Color(0xFF082F49)
val ClinicalTealContainerDark = Color(0xFF0C4A6E)
val OnClinicalTealContainerDark = Color(0xFFE0F2FE)

val ClinicalBackgroundDark = Color(0xFF08141C)
val ClinicalSurfaceDark = Color(0xFF0F222E)
val ClinicalSurfaceVariantDark = Color(0xFF163040)
val ClinicalOnSurfaceDark = Color(0xFFF1F5F9)
val ClinicalOnSurfaceVariantDark = Color(0xFFCBD5E1)
val ClinicalOutlineDark = Color(0xFF64748B)
val ClinicalOutlineVariantDark = Color(0xFF284354)

val ClinicalErrorDark = Color(0xFFFCA5A5)
val OnClinicalErrorDark = Color(0xFF450A0A)
val ClinicalErrorContainerDark = Color(0xFF7F1D1D)
val OnClinicalErrorContainerDark = Color(0xFFFEE2E2)

val ClinicalWarningDark = Color(0xFFFBBF24)
val ClinicalWarningContainerDark = Color(0xFF291A04)
val OnClinicalWarningContainerDark = Color(0xFFFEF3C7)
val ClinicalWarningBorderDark = Color(0xFFF59E0B)

// Administrative Report Status Semantic Tokens (Light & Dark >= 4.5:1 contrast)
val StatusNewContainerLight = Color(0xFFE0F2FE)
val OnStatusNewContainerLight = Color(0xFF075985)
val StatusNewBorderLight = Color(0xFF0284C7)

val StatusNewContainerDark = Color(0xFF0C4A6E)
val OnStatusNewContainerDark = Color(0xFFE0F2FE)
val StatusNewBorderDark = Color(0xFF38BDF8)

val StatusInProgressContainerLight = Color(0xFFFEF3C7)
val OnStatusInProgressContainerLight = Color(0xFF78350F)
val StatusInProgressBorderLight = Color(0xFFD97706)

val StatusInProgressContainerDark = Color(0xFF3B2306)
val OnStatusInProgressContainerDark = Color(0xFFFEF3C7)
val StatusInProgressBorderDark = Color(0xFFF59E0B)

val StatusCompletedContainerLight = Color(0xFFD1FAE5)
val OnStatusCompletedContainerLight = Color(0xFF064E3B)
val StatusCompletedBorderLight = Color(0xFF059669)

val StatusCompletedContainerDark = Color(0xFF064E3B)
val OnStatusCompletedContainerDark = Color(0xFFECFDF5)
val StatusCompletedBorderDark = Color(0xFF34D399)

@Immutable
data class ExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val warningBorder: Color,
    val statusNewContainer: Color,
    val onStatusNewContainer: Color,
    val statusNewBorder: Color,
    val statusInProgressContainer: Color,
    val onStatusInProgressContainer: Color,
    val statusInProgressBorder: Color,
    val statusCompletedContainer: Color,
    val onStatusCompletedContainer: Color,
    val statusCompletedBorder: Color,
)

val LightExtendedColors = ExtendedColors(
    success = HealthEmeraldLight,
    onSuccess = OnHealthEmeraldLight,
    successContainer = HealthEmeraldContainerLight,
    onSuccessContainer = OnHealthEmeraldContainerLight,
    warning = ClinicalWarningLight,
    warningContainer = ClinicalWarningContainerLight,
    onWarningContainer = OnClinicalWarningContainerLight,
    warningBorder = ClinicalWarningBorderLight,
    statusNewContainer = StatusNewContainerLight,
    onStatusNewContainer = OnStatusNewContainerLight,
    statusNewBorder = StatusNewBorderLight,
    statusInProgressContainer = StatusInProgressContainerLight,
    onStatusInProgressContainer = OnStatusInProgressContainerLight,
    statusInProgressBorder = StatusInProgressBorderLight,
    statusCompletedContainer = StatusCompletedContainerLight,
    onStatusCompletedContainer = OnStatusCompletedContainerLight,
    statusCompletedBorder = StatusCompletedBorderLight,
)

val DarkExtendedColors = ExtendedColors(
    success = HealthEmeraldDark,
    onSuccess = OnHealthEmeraldDark,
    successContainer = HealthEmeraldContainerDark,
    onSuccessContainer = OnHealthEmeraldContainerDark,
    warning = ClinicalWarningDark,
    warningContainer = ClinicalWarningContainerDark,
    onWarningContainer = OnClinicalWarningContainerDark,
    warningBorder = ClinicalWarningBorderDark,
    statusNewContainer = StatusNewContainerDark,
    onStatusNewContainer = OnStatusNewContainerDark,
    statusNewBorder = StatusNewBorderDark,
    statusInProgressContainer = StatusInProgressContainerDark,
    onStatusInProgressContainer = OnStatusInProgressContainerDark,
    statusInProgressBorder = StatusInProgressBorderDark,
    statusCompletedContainer = StatusCompletedContainerDark,
    onStatusCompletedContainer = OnStatusCompletedContainerDark,
    statusCompletedBorder = StatusCompletedBorderDark,
)
