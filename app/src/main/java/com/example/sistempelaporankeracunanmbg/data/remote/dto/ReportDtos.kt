package com.example.sistempelaporankeracunanmbg.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreateReportRequestDto(
    @SerializedName("nomor_telepon") val nomorTelepon: String,
    @SerializedName("nama_sekolah") val namaSekolah: String,
    @SerializedName("kota") val kota: String,
    @SerializedName("waktu_kejadian") val waktuKejadian: String,
)

data class PublicReportReceiptDto(
    @SerializedName("id_laporan") val idLaporan: Long,
    @SerializedName("nama_sekolah") val namaSekolah: String,
    @SerializedName("kota") val kota: String,
    @SerializedName("waktu_kejadian") val waktuKejadian: String,
    @SerializedName("waktu_diterima") val waktuDiterima: String,
    @SerializedName("status") val status: String,
)

data class AdminReportDto(
    @SerializedName("id_laporan") val idLaporan: Long,
    @SerializedName("nomor_telepon") val nomorTelepon: String,
    @SerializedName("nama_sekolah") val namaSekolah: String,
    @SerializedName("kota") val kota: String,
    @SerializedName("waktu_kejadian") val waktuKejadian: String,
    @SerializedName("waktu_diterima") val waktuDiterima: String,
    @SerializedName("status") val status: String,
    @SerializedName("updated_by_admin_id") val updatedByAdminId: Long? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
)

data class UpdateReportStatusRequestDto(
    @SerializedName("status") val status: String,
)
