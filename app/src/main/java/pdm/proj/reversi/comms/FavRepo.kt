package pdm.proj.reversi.comms

import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.user.User

interface FavRepo {
    suspend fun getFavorites(userId: String): List<FavoriteGame>
    suspend fun addFavorite(
        user: User,
        moves: List<Map<Position, Player>>,
        matchId: String,
        game: Game,
        otherPlayer: String,
        createdAt: String
    )

    suspend fun removeFavorite(userId: String, gameId: String)
    suspend fun getFavorite(userId: String, gameId: String): FavoriteGame?
}