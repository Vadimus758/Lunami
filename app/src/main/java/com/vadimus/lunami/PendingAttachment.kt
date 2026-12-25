package com.vadimus.lunami

import android.net.Uri

data class PendingAttachment(
    val uri: Uri,
    val type: String,
    val name: String,
    val size: Long
)