package pdm.proj.reversi.comms

import kotlinx.coroutines.flow.Flow
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.user.User

sealed interface MatchEvent {
    val match: MatchData<*>

    data class Started(override val match: MatchData<Game.Ongoing>) : MatchEvent
    data class MovePlayed(override val match: MatchData<Game.Ongoing>) : MatchEvent
    data class Ended(override val match: MatchData<Game.Over>) : MatchEvent
}

/**
 * Interface that defines the methods that a match should have.
 */
interface MatchRepo {

    val localPlayer: User

    fun start(localPlayer: User, duel: Duel): Flow<MatchEvent>

    suspend fun play(pos: Position, duel: Duel)

    suspend fun forfeit()

    suspend fun close()
}