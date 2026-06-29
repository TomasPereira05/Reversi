package pdm.proj.reversi.domain.game.lobby

import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.user.User

/**
 * Data type that characterizes challenges.
 * @property challenger     The challenger information
 * @property challenged     The information of the challenged player
 */
data class Duel(val player1: User, val player2: User) {
    val getfirstToMove: Player = Player.calculateFirstPlayer()
}

/**
 * The player information of the first player to move for this challenge.
 */
val Duel.firstToMove: User
    get() = player1

val Duel.secondToMove: User
    get() = player2

/**
 * Function used to computes the player marker for the given challenge.
 * @param player The player information
 * @return the player marker
 * @throws IllegalArgumentException if the player is not part of the challenge
 */
fun Duel.getMarkerFor(player: User): Player =
    when (player) {
        firstToMove -> getfirstToMove
        secondToMove -> getfirstToMove.other
        else -> throw IllegalArgumentException("Player is not part of the challenge")
    }
