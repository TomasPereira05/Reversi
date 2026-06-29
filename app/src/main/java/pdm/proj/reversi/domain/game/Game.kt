package pdm.proj.reversi.domain.game

sealed class Game {

    data class Ongoing(
        val firstPlayer: Player = Player.calculateFirstPlayer(),
        val board: BoardRun = Board(firstPlayer),
        val score: Score = Score() // TODO: Only Game.Over should have score
    ) : Game() {

        fun play(pos: Position): Game {
            val newBoard = board.play(pos)
            val score = countScore(newBoard.moves)
            return when (newBoard) {
                is BoardRun -> Ongoing(firstPlayer, newBoard, score)
                is BoardEnd -> Over(newBoard, score)
            }
        }

        fun forfeit(): Game {
            val finalBoard = BoardEnd(board.moves)
            return Over(finalBoard, score, firstPlayer.other)
        }
    }

    data class Over(
        val board: BoardEnd,
        val finalScore: Score,
        val winner: Player? = finalScore.getWinner()     // Null if draw
    ) : Game() {

        fun finalScoreToStringMap(): Map<String, Int> {
            return finalScore.mapKeys { it.key.name }
        }
    }
}
