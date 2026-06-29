package pdm.proj.reversi.domain.user

import pdm.proj.reversi.comms.BoardData
import pdm.proj.reversi.comms.GameData
import pdm.proj.reversi.domain.game.Board
import pdm.proj.reversi.domain.game.BoardEnd
import pdm.proj.reversi.domain.game.BoardRun
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Moves
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Position
import pdm.proj.reversi.domain.game.Score

object GameDtoSerializer : DtoSerializer<Game, GameData> {
    override fun serialize(data: Game): GameData =
        when (data) {
            is Game.Ongoing -> GameData(
                board = BoardDtoSerializer.serialize(data.board),
                firstPlayer = data.firstPlayer.name,
                score = data.score
            )

            is Game.Over -> GameData(
                board = BoardDtoSerializer.serialize(data.board),
                firstPlayer = null,
                score = data.finalScore
            )
        }

    override fun deserialize(dto: GameData): Game =
        if (dto.firstPlayer != null) {
            val board = BoardDtoSerializer.deserialize(dto.board) as BoardRun
            Game.Ongoing(Player.valueOf(dto.firstPlayer), board, dto.score)

        } else {
            val board = BoardDtoSerializer.deserialize(dto.board) as BoardEnd
            Game.Over(board, dto.score)
        }
}

object BoardDtoSerializer : DtoSerializer<Board, BoardData> {
    override fun serialize(data: Board): BoardData =
        when (data) {
            is BoardRun -> mapOf(
                "type" to "BoardRun",
                "moves" to data.moves,          // Assuming Moves can be stored as-is or requires further conversion
                "turn" to data.turn.name
            )

            is BoardEnd -> mapOf(
                "type" to "BoardEnd",
                "moves" to data.moves
            )

            else -> throw IllegalArgumentException("Unknown board type")
        }

    override fun deserialize(dto: BoardData): Board =
        when (dto["type"]) {
            "BoardRun" -> {
                val moves = getMovesFromData(dto)
                val turn = Player.valueOf(dto["turn"] as String)
                BoardRun(moves, turn)
            }

            "BoardEnd" -> {
                val moves = getMovesFromData(dto)
                BoardEnd(moves)
            }

            else -> throw IllegalArgumentException("Unknown board type")
        }
}


fun getMovesFromData(data: Map<String, Any?>): Moves {
    val movesData = data["moves"]
    if (movesData is Map<*, *>) {
        return movesData.mapNotNull { (key, value) ->
            val position = key as? Position
            val player = value as? Player
            if (position != null && player != null) {
                position to player
            } else {
                null
            }
        }.toMap()
    } else {
        throw IllegalArgumentException("Invalid moves format")
    }
}

fun getScoreFromData(data: Map<String, Any?>): Score {
    val scoreData = data["score"]
    if (scoreData is Map<*, *>) {
        val playerScores = scoreData.mapNotNull { (key, value) ->
            val player = Player.valueOf(key as? String ?: return@mapNotNull null)
            val score = value as? Int ?: return@mapNotNull null
            player to score
        }.toMap()
        return playerScores
    } else {
        throw IllegalArgumentException("Invalid score format")
    }
}

