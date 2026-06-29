package pdm.proj.reversi.domain.user

import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position

data class FavoriteGame(
    val gameId: String,
    val game: Game,
    val moves: List<Map<Position, Player>>,
    val otherUser: User,
    val user: User,
    val createdAt: String
)