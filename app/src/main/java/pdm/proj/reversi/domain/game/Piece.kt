package pdm.proj.reversi.domain.game

enum class Piece {
    BLACK, WHITE;

    val player
        get() = when (this) {
            BLACK -> Player.X
            WHITE -> Player.O
        }
}