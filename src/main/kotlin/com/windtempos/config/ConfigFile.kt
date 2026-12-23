package com.windtempos.config

import kotlinx.serialization.Serializable

@Serializable
data class ConfigFile(
    val debug: Boolean = false,

    val enableWebhook: Boolean = false,
    val webhookUrl: String = "",

    val enableCensor: Boolean = false,
    val filterBypassPermissionLevel: Int = 4,

    val logActions: List<String> = listOf("(\\A|\\s)[c(€][h#][i1!|l]nk(\\z|\\s)"),
    val blockActions: List<String> = listOf("(\\A|\\s)k[i1!|l][l1!|i]{2,}\\s*[y¥][o0][uv]r[s5$§][e3£][l1!|i][fƒ£](\\z|\\s)"),
    val kickActions: List<String> = listOf("(\\A|\\s)[fƒ£][a4@∆Д][g9]{2,}[o0][t7](\\z|\\s)"),
    val banActions: List<String> = listOf("(\\A|\\s)n[i1!|l][g9]{2,}[e3£]r(\\z|\\s)"),

    val enableApi: Boolean = false,
    val apiPort: Int = 12022
) {
}