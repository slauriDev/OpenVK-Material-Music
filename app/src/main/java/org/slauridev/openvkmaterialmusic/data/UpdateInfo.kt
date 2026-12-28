package org.slauridev.openvkmaterialmusic.data

data class UpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val commitSha: String,
    val changelog: String,
    val apkUrl: String,
    val releaseUrl: String
)
