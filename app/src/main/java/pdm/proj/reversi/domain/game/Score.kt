package pdm.proj.reversi.domain.game

typealias Score = Map<Player, Int>

fun countScore(moves: Moves): Score {
    val pointsX = moves.count { it.value == Player.X }
    val pointsO = moves.count { it.value == Player.O }
    return mapOf(Player.X to pointsX, Player.O to pointsO)
}

// Returns the winner of the game, or null if it's a tie
fun Score.getWinner(): Player? {
    val x = get(Player.X) ?: throw IllegalArgumentException("Player X not found")
    val o = get(Player.O) ?: throw IllegalArgumentException("Player O not found")
    return when {
        x > o -> Player.X
        x < o -> Player.O
        else -> null
    }
}

fun Score.getPlayerScore(player: Player): Int =
    get(player) ?: throw IllegalArgumentException("Player not found")

fun Score(): Score = mapOf(Player.X to 0, Player.O to 0)
