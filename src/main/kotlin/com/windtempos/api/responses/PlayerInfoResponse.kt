package com.windtempos.api.responses

data class PlayerInfoResponse(
    var name: String? = null,
    var online: Boolean = false,
    var seen: String? = null
)
