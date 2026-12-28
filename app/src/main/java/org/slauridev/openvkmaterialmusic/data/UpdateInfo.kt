package org.slauridev.openvkmaterialmusic.data

data class UpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val commitSha: String,
    val changelog: String,
    val apkUrl: String,
    val releaseUrl: String
)

object UpdateSources {
    const val TELEGRAM = "https://t.me/OpenVKMusic"
    const val FOUR_PDA = "https://4pda.to/forum/index.php?showtopic=1132062"
    const val APPTEKA = "https://appteka.store/app/dddr351167"
}
