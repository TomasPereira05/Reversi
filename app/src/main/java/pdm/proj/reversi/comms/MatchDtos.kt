package pdm.proj.reversi.comms

import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.Score

typealias BoardData = Map<String, Any>

data class GameData(
    val board: BoardData, // Serialized Board object (?)
    val firstPlayer: String?, // Null for Game.Over
    val score: Score
)

data class MatchData<T : Game>(
    val id: String,
    val owner: String, // Player that created the match
    val sidePlayer: String, // Player that joined the match
    val game: T,
    val moves: List<Map<Position, Player>>,
    val createdAt: String
) {
    init {
        require(id.isNotBlank()) { "Match ID cannot be blank." }
        require(owner != sidePlayer) { "Owner and side player cannot be the same." }
    }
}