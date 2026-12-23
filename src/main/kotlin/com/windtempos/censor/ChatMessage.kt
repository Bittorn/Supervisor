package com.windtempos.censor

import com.windtempos.SupervisorCommon
import com.windtempos.config.ConfigHandler
import java.util.regex.Matcher
import java.util.regex.Pattern

data class ChatMessage(
    var message: CharSequence
) {

    var censorAction: CensorHandler.CensorAction = CensorHandler.CensorAction.NONE
    var matches: MutableMap<String, CensorHandler.CensorAction> = mutableMapOf()

    init {
        ConfigHandler.config.banActions.forEach { matchRule(it, CensorHandler.CensorAction.BAN) }
        ConfigHandler.config.kickActions.forEach { matchRule(it, CensorHandler.CensorAction.KICK) }
        ConfigHandler.config.blockActions.forEach { matchRule(it, CensorHandler.CensorAction.BLOCK) }
        ConfigHandler.config.logActions.forEach { matchRule(it, CensorHandler.CensorAction.LOG) }
    }


    private fun matchRule(rule: String, censorAction: CensorHandler.CensorAction) {
        var matched = false
        try {
            val compiledPattern = Pattern.compile(rule, Pattern.CASE_INSENSITIVE)
            val matcher = compiledPattern.matcher(this.message)

            val sb = StringBuilder()
            while (matcher.find()) {
                val match: String = matcher.group(0)
                matcher.appendReplacement(sb, "§n" + Matcher.quoteReplacement(match) + "§r")
                this.matches[match] = censorAction
                matched = true
            }

            matcher.appendTail(sb)
            this.message = sb.toString()
        } catch (e: Exception) {
            SupervisorCommon.LOGGER.error("Error with rule: $rule - ${e.message}")
        }
        if (matched) this.censorAction = censorAction
    }
}