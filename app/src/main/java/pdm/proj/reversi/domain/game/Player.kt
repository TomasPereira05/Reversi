package pdm.proj.reversi.domain.game

import kotlin.random.Random

enum class Player {
    X,
    O;

    val piece get() = if (this == X) Piece.BLACK else Piece.WHITE
    val other get() = if (this == X) O else X

    companion object {
        fun calculateFirstPlayer(): Player = if (Random.nextBoolean()) X else O
    }
}