package com.windtempos.seen

import com.mojang.authlib.GameProfile
import com.windtempos.SupervisorCommon
import net.minecraft.network.chat.Component
import net.minecraft.world.scores.Objective
import net.minecraft.world.scores.ScoreHolder
import net.minecraft.world.scores.Scoreboard
import net.minecraft.world.scores.criteria.ObjectiveCriteria
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.*

object SeenHandler {

    @JvmStatic
    fun setPlayerLastSeen(gameProfile: GameProfile) {
        val scoreboard: Scoreboard = SupervisorCommon.SERVER.scoreboard
        val scoreHolder = ScoreHolder.fromGameProfile(gameProfile)
        val objective: Objective = getObjective(scoreboard)

        val now: Long = Instant.now().epochSecond

        SupervisorCommon.LOGGER.info("Setting last seen for ${gameProfile.name}: $now")
        scoreboard.getOrCreatePlayerScore(scoreHolder, objective)
            .set(longToInt(now))
    }

    private fun longToInt(long: Long): Int = long.minus(1000000000).toInt()

    private fun intToLong(int: Int): Long = int.toLong() + 1000000000

    private fun getObjective(scoreboard: Scoreboard): Objective {
        var objective: Objective? = scoreboard.getObjective("last_seen")

        if (objective == null) {
            SupervisorCommon.LOGGER.warn("No objective last_seen found, creating")
            objective = scoreboard.addObjective(
                "last_seen",
                ObjectiveCriteria.DUMMY,
                Component.translatable("supervisor.objectives.last_seen"),
                ObjectiveCriteria.RenderType.INTEGER,
                true,
                null
            )
        }

        return objective
    }

    @JvmStatic
    fun getPlayerLastSeen(gameProfile: GameProfile): Long {
        SupervisorCommon.LOGGER.info("Getting last seen for {}", gameProfile.name)

        if (SupervisorCommon.SERVER.playerList.getPlayer(gameProfile.id) != null) {
            SupervisorCommon.LOGGER.info("Player is currently online, setting to now")
            setPlayerLastSeen(gameProfile)
        }

        val scoreboard: Scoreboard = SupervisorCommon.SERVER.scoreboard
        val scoreHolder = ScoreHolder.fromGameProfile(gameProfile)

        val objective: Objective = getObjective(scoreboard)

        val scoreAccess = scoreboard.getOrCreatePlayerScore(scoreHolder, objective)

        val score = scoreAccess.get()
        if (score == 0) {
            SupervisorCommon.LOGGER.warn("No last seen found for {}", gameProfile.name)
        }

        return intToLong(score)
    }

    fun getFormattedPlayerSeen(gameProfile: GameProfile): String {
        val date = Date(getPlayerLastSeen(gameProfile))
        val df: DateFormat = SimpleDateFormat("dd MMM yyyy hh:mm:ss ZZ")
        df.timeZone = TimeZone.getTimeZone("Australia/Melbourne")

        return df.format(date)
    }

    fun hasBeenSeen(gameProfile: GameProfile): Boolean {
        val scoreboard: Scoreboard = SupervisorCommon.SERVER.scoreboard
        val scoreHolder = ScoreHolder.fromGameProfile(gameProfile)

        val objective: Objective = getObjective(scoreboard)

        val scoreAccess = scoreboard.getOrCreatePlayerScore(scoreHolder, objective)

        val score = scoreAccess.get()
        return score != 0
    }
}