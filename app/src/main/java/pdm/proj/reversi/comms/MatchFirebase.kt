package pdm.proj.reversi.comms

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import pdm.proj.reversi.TAG
import pdm.proj.reversi.domain.game.BoardEnd
import pdm.proj.reversi.domain.game.BoardRun
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.countScore
import pdm.proj.reversi.domain.game.getValidMoves
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.game.lobby.getMarkerFor
import pdm.proj.reversi.domain.user.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MatchFirebase(private val db: FirebaseFirestore) : MatchRepo {

    private lateinit var matchState: MatchState

    override val localPlayer: User
        get() = matchState.localPlayer

    override fun start(localPlayer: User, duel: Duel): Flow<MatchEvent> {
        check(!::matchState.isInitialized) { "A match instance cannot be reused" }

        if (localPlayer != duel.player1 && localPlayer != duel.player2) {
            throw IllegalArgumentException("Player is not part of the duel")
        }

        val otherPlayer: User = if (duel.player1 == localPlayer) duel.player2 else duel.player1

        return callbackFlow {
            var gameStateSubscription: ListenerRegistration? = null
            try {
                if (localPlayer == duel.player1) {
                    val gameId = publishGame(Game.Ongoing(), localPlayer, otherPlayer)
                    matchState = MatchState(
                        gameId = gameId,
                        localPlayer = localPlayer,
                        otherPlayer = otherPlayer,
                        game = Game.Ongoing(),
                        moves = mutableListOf(),
                        createdAt = SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.getDefault()
                        ).format(Date())
                    )
                } else {
                    val gameId = retrieveGameId(duel.player1, duel.player2)
                    matchState = MatchState(
                        gameId = gameId,
                        localPlayer = localPlayer,
                        otherPlayer = otherPlayer,
                        game = Game.Ongoing(),
                        moves = mutableListOf(),
                        createdAt = SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.getDefault()
                        ).format(Date())
                    )
                }

                trySend(
                    MatchEvent.Started(
                        MatchData(
                            id = matchState.gameId,
                            owner = matchState.localPlayer.id,
                            sidePlayer = matchState.otherPlayer.id,
                            game = matchState.game as Game.Ongoing,
                            moves = matchState.moves,
                            createdAt = matchState.createdAt
                        )
                    )
                )

                gameStateSubscription = subscribeGameStateUpdated(
                    gameId = matchState.gameId,
                    flow = this
                )
            } catch (e: Throwable) {
                close(e)
            }

            awaitClose {
                gameStateSubscription?.remove()
            }
        }
    }

    override suspend fun play(pos: Position, duel: Duel) {
        check(::matchState.isInitialized) { "The match has not been started" }
        check(matchState.game is Game.Ongoing) { "The game is not ongoing" }

        val ongoingGame = matchState.game as Game.Ongoing

        if (ongoingGame.board.turn != duel.getMarkerFor(localPlayer)) {
            throw IllegalStateException("It's not your turn")
        }

        if (!pos.isValidMove(ongoingGame.board.moves, ongoingGame.board.turn)) {
            throw IllegalArgumentException("Invalid move")
        }

        val updatedGame = ongoingGame.play(pos)
        val updatedGameOnGoing = updatedGame as Game.Ongoing
        matchState.moves.add(updatedGameOnGoing.board.moves.toMap())

        val nextTurn = updatedGameOnGoing.board.turn
        if (updatedGameOnGoing.board.getValidMoves(nextTurn).isEmpty()) {
            val winner = updatedGameOnGoing.board.winner
            val endedGame = Game.Over(
                BoardEnd(updatedGameOnGoing.board.moves),
                updatedGameOnGoing.board.score,
                winner
            )
            updateGame(endedGame, matchState.gameId)
        } else {
            updateGame(updatedGame, matchState.gameId)
        }
    }

    override suspend fun forfeit() {
        withContext(NonCancellable) {
            check(::matchState.isInitialized) { "The match has not been started" }
            check(matchState.game is Game.Ongoing) { "The game is not ongoing" }
            val ongoingGame = matchState.game as Game.Ongoing
            val winner = ongoingGame.board.turn.other
            val forfeitedGame =
                Game.Over(
                    BoardEnd(ongoingGame.board.moves),
                    countScore(ongoingGame.board.moves),
                    winner.other
                )
            updateGame(forfeitedGame, matchState.gameId)
        }
    }

    override suspend fun close() {
        if (::matchState.isInitialized) {
            if (matchState.game is Game.Ongoing) forfeit()

            db.collection(ONGOING)
                .document(matchState.gameId)
                .delete()
                .await()
        }
    }

    private fun subscribeGameStateUpdated(
        gameId: String,
        flow: ProducerScope<MatchEvent>
    ): ListenerRegistration {
        return db.collection(ONGOING)
            .document(gameId)
            .addSnapshotListener { snapshot, error ->
                when {
                    error != null -> {
                        Log.e(TAG, "Error in subscribeGameStateUpdated: ${error.message}", error)
                        flow.close(error)
                    }

                    snapshot != null -> {
                        try {
                            Log.d(TAG, "DocumentSnapshot data: ${snapshot.data}")
                            val updatedGame = snapshot.toGameOrNull()
                            if (updatedGame == null) {
                                Log.e(TAG, "Game not found in document: ${snapshot.id}")
                                flow.close(IllegalStateException("Game not found"))
                            } else {
                                matchState = matchState.copy(game = updatedGame.game)
                                matchState.moves.clear()
                                matchState.moves.addAll(updatedGame.moves)
                                when (updatedGame.game) {
                                    is Game.Ongoing -> flow.trySend(
                                        MatchEvent.MovePlayed(
                                            updatedGame as MatchData<Game.Ongoing>
                                        )
                                    )

                                    is Game.Over -> {
                                        val finalScore = updatedGame.game.finalScore
                                        Log.d(TAG, "Final score: $finalScore")
                                        flow.trySend(MatchEvent.Ended(updatedGame as MatchData<Game.Over>))
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error processing snapshot: ${e.message}", e)
                            flow.close(e)
                        }
                    }

                    else -> flow.close()
                }
            }
    }

    private suspend fun publishGame(game: Game, playerX: User, playerO: User): String {
        val gameId = UUID.randomUUID().toString()
        val initialBoardState = (game as? Game.Ongoing)?.board?.moves ?: emptyMap()
        val initialMoves = listOf(initialBoardState)
        val createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        db.collection(ONGOING)
            .document(gameId)
            .set(game.toDocumentContent(playerX, playerO, initialMoves, createdAt))
            .await()
        return gameId
    }

    private suspend fun updateGame(game: Game, gameId: String) {
        db.collection(ONGOING)
            .document(gameId)
            .set(
                game.toDocumentContent(
                    matchState.localPlayer,
                    matchState.otherPlayer,
                    matchState.moves,
                    matchState.createdAt
                )
            )
            .await()
    }

    private suspend fun retrieveGameId(playerX: User, playerO: User): String {
        val querySnapshot = db.collection(ONGOING)
            .whereEqualTo(PLAYERX_FIELD, playerX.id)
            .whereEqualTo(PLAYERO_FIELD, playerO.id)
            .get()
            .await()

        if (querySnapshot.documents.isEmpty()) {
            throw IllegalStateException("Game not found")
        }

        return querySnapshot.documents.first().id
    }
}

data class MatchState(
    val gameId: String,
    val game: Game,
    val localPlayer: User,
    val otherPlayer: User,
    val moves: MutableList<Map<Position, Player>> = mutableListOf(),
    val createdAt: String
)

private const val ONGOING = "ongoing"
private const val TURN_FIELD = "turn"
private const val BOARD_FIELD = "board"
private const val FORFEIT_FIELD = "forfeit"
private const val PLAYERX_FIELD = "playerX"
private const val PLAYERO_FIELD = "playerO"
private const val MOVES_FIELD = "moves"
private const val DATE_FIELDS = "createdAt"

private fun Game.toDocumentContent(
    playerx: User,
    playero: User,
    moves: List<Map<Position, Player>>,
    createdAt: String
): Map<String, Any> = mapOf(
    PLAYERX_FIELD to playerx.id,
    PLAYERO_FIELD to playero.id,
    BOARD_FIELD to (this as? Game.Ongoing)?.board?.moves?.map { it.key.toString() to it.value.name }
        ?.toMap().orEmpty(),
    TURN_FIELD to (this as? Game.Ongoing)?.board?.turn?.name.orEmpty(),
    FORFEIT_FIELD to (this as? Game.Over)?.winner?.name.orEmpty(),
    MOVES_FIELD to moves.map { move ->
        move.mapKeys { it.key.toString() }.mapValues { it.value.name }
    },
    DATE_FIELDS to createdAt
)

private fun DocumentSnapshot.toGameOrNull(): MatchData<Game>? {
    val boardData = get(BOARD_FIELD) as? Map<String, String> ?: return null
    val forfeitData = getString(FORFEIT_FIELD)?.takeIf { it.isNotEmpty() }
    val playerX = getString(PLAYERX_FIELD) ?: return null
    val playerO = getString(PLAYERO_FIELD) ?: return null
    val createdAt = getString(DATE_FIELDS) ?: return null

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

    val boardMoves = boardData.mapKeys { Position.fromString(it.key) }.mapValues {
        try {
            Player.valueOf(it.value)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Invalid player value: ${it.value}", e)
            return null
        }
    }

    val game = when {
        forfeitData != null -> {
            val forfeit = try {
                Player.valueOf(forfeitData)
            } catch (e: IllegalArgumentException) {
                Log.e(TAG, "Invalid forfeit value: $forfeitData", e)
                return null
            }
            Game.Over(BoardEnd(boardMoves), countScore(boardMoves), forfeit.other)
        }

        else -> {
            val turnData = getString(TURN_FIELD) ?: return null
            val turn = try {
                Player.valueOf(turnData)
            } catch (e: IllegalArgumentException) {
                Log.e(TAG, "Invalid turn value: $turnData", e)
                return null
            }
            Game.Ongoing(turn, BoardRun(boardMoves, turn))
        }
    }

    return MatchData(
        id = id,
        owner = playerX,
        sidePlayer = playerO,
        game = game,
        moves = moves,
        createdAt = createdAt
    )
}