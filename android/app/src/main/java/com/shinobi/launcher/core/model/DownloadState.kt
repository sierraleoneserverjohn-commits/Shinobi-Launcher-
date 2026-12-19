package com.shinobi.launcher.core.model

/**
 * Models real theme pack download states.
 * Never used to simulate fake progress or fabricate completed downloads.
 */
enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class DownloadRecord(
    val themeId: String,
    val title: String,
    val subtitle: String,
    val status: DownloadStatus,
    val progressFraction: Float = 0f,
    val sizeLabel: String = "0 MB",
    val errorMessage: String? = null
)
