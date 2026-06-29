package pdm.proj.reversi.comms

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import pdm.proj.reversi.TAG
import pdm.proj.reversi.domain.user.FavoriteGame
import pdm.proj.reversi.domain.game.BoardEnd
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Moves
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.user.User

class FavFirebase(private val db: FirebaseFirestore, private val auth: FirebaseAuth) : FavRepo {

    override suspend fun getFavorites(userId: String): List<FavoriteGame> {
        Log.v(TAG, "getFavorites: $userId")
        val snapshot = db.collection(userId).get().await()
        return snapshot.documents.mapNotNull { it.toFavorite(db, auth) }
    }

    override suspend fun addFavorite(
        user: User,
        moves: List<Map<Position, Player>>,
        matchId: String,
        game: Game,
        otherPlayer: String,
        createdAt: String
    ) {
        Log.v(TAG, "addFavorite: $user, $moves, $matchId, $game, $otherPlayer")
        val other = UserFirebase(db, auth).getUserById(otherPlayer)
            ?: throw IllegalArgumentException("User $otherPlayer not found")
        db.collection(user.id)
            .document(matchId)
            .set(
                FavoriteGame(
                    gameId = matchId,
                    game = game,
                    moves = moves,
                    otherUser = other,
                    user = user,
                    createdAt = createdAt
                ).toDocumentContent()
            )
            .await()
        Log.v(TAG, "added favorite")
    }

    override suspend fun removeFavorite(userId: String, gameId: String) {
        db.collection(userId)
            .document(gameId)
            .delete()
            .await()
    }

    override suspend fun getFavorite(userId: String, gameId: String): FavoriteGame? {
        val doc = db.collection(userId)
            .document(gameId)
            .get()
            .await()
        return doc.toFavorite(db, auth)
    }
}

private const val MOVES_FIELD = "moves"
private const val BOARD_FIELD = "board"
private const val USER_FIELD = "user"
private const val OTHERPLAYER_FIELD = "otherplayer"
private const val FINAL_SCORE_FIELD = "finalScore"
private const val WINNER_FIELD = "winner"
private const val GAME_FIELD = "game"
private const val MATCH_ID_FIELD = "gameId"
private const val CreatedAt_FIELD = "createdAt"

private fun Game.toDocumentContent(): Map<String, Any> = mapOf(
    WINNER_FIELD to (this as? Game.Over)?.winner?.name.orEmpty(),
    FINAL_SCORE_FIELD to (this as? Game.Over)?.finalScoreToStringMap().orEmpty(),
    BOARD_FIELD to (this as? Game.Over)?.board?.moves?.map { it.key.toString() to it.value.name }
        ?.toMap().orEmpty(),
)

private fun FavoriteGame.toDocumentContent(): Map<String, Any> = mapOf(
    MOVES_FIELD to moves.map { it.map { it.key.toString() to it.value.name }.toMap() },
    GAME_FIELD to game.toDocumentContent(),
    USER_FIELD to user.id,
    OTHERPLAYER_FIELD to otherUser.id,
    MATCH_ID_FIELD to gameId,
    CreatedAt_FIELD to createdAt
)

private suspend fun DocumentSnapshot.toFavorite(db: FirebaseFirestore, auth: FirebaseAuth): FavoriteGame? {
    val moves = (get(MOVES_FIELD) as? List<Map<String, String>>)?.map { move ->
        move.mapKeys { Position.fromString(it.key) }.mapValues {
            try {
                Player.valueOf(it.value)
            } catch (e: IllegalArgumentException) {
                Log.e(TAG, "Invalid player value: ${it.value}", e)
                return null
            }
        }
    } ?: return null

    val gameId = getString(MATCH_ID_FIELD) ?: return null

    val gameData = get(GAME_FIELD) as? Map<String, Any> ?: return null
    val game = gameData.toGame() ?: return null

    val userId = getString(USER_FIELD) ?: return null
    val otherPlayerId = getString(OTHERPLAYER_FIELD) ?: return null

    val user = UserFirebase(db, auth).getUserById(userId) ?: return null
    val otherPlayer = UserFirebase(db, auth).getUserById(otherPlayerId) ?: return null

    val createdAt = getString(CreatedAt_FIELD) ?: return null

    return FavoriteGame(
        gameId = gameId,
        game = game,
        moves = moves,
        otherUser = otherPlayer,
        user = user,
        createdAt = createdAt
    )
}

private fun Map<String, Any>.toGame(): Game? {
    val finalScore = (this[FINAL_SCORE_FIELD] as? Map<String, Int>)?.mapKeys {
        try {
            Player.valueOf(it.key)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Invalid player value: ${it.key}", e)
            return null
        }
    } ?: return null

    val boardMoves =
        (this["board"] as? Map<String, String>)?.mapKeys { Position.fromString(it.key) }
            ?.mapValues {
                try {
                    Player.valueOf(it.value)
                } catch (e: IllegalArgumentException) {
                    Log.e(TAG, "Invalid player value: ${it.value}", e)
                    return@mapValues null
                }
            } ?: return null

    val winner = (this[WINNER_FIELD] as? String)?.let {
        try {
            Player.valueOf(it)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Invalid winner value: $it", e)
            return null
        }
    }

    return Game.Over(
        finalScore = finalScore,
        winner = winner,
        board = BoardEnd(boardMoves as Moves)
    )
}
