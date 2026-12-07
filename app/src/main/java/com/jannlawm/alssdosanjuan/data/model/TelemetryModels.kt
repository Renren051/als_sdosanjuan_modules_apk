package com.jannlawm.alssdosanjuan.data.model

data class SyncProgressRequest(
    val device_identifier: String,
    val items: List<TelemetryItem> = emptyList(),
    val removed_module_ids: List<Int>? = null,
    val downloaded_module_ids: List<Int>? = null
)

data class TelemetryItem(
    val module_id: Int,
    val completion_status: String, // "not_started" | "in_progress" | "completed"
    val last_page_read: Int,
    val total_pages: Int,
    val last_opened_at: String
)

data class SyncProgressResponse(
    val success: Boolean,
    val message: String?
)
