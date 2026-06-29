package pdm.proj.reversi.domain.user

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import pdm.proj.reversi.R
import pdm.proj.reversi.comms.Lobby
import pdm.proj.reversi.comms.LobbyEvent
import pdm.proj.reversi.domain.game.BoardRun
import pdm.proj.reversi.domain.game.Game
import pdm.proj.reversi.domain.game.Player
import pdm.proj.reversi.domain.game.Score
import pdm.proj.reversi.domain.game.lobby.Duel

class UserTests {

    @Test
    fun testUserInfoDefaultValues() {
        val userInfo = UserInfo()
        assertEquals("", userInfo.username)
        assertEquals("", userInfo.email)
        assertEquals(R.drawable.new_user, userInfo.avatar)
    }

    @Test
    fun testUserInfoCustomValues() {
        val userInfo = UserInfo(username = "testUser", email = "test@example.com", avatar = R.drawable.new_user)
        assertEquals("testUser", userInfo.username)
        assertEquals("test@example.com", userInfo.email)
        assertEquals(R.drawable.new_user, userInfo.avatar)
    }

    @Test
    fun testUser() {
        val userInfo = UserInfo(username = "testUser", email = "test@example.com")
        val user = User(id = "123", info = userInfo)
        assertEquals("123", user.id)
        assertEquals(userInfo, user.info)
    }

    @Test
    fun testDuel() {
        val user1 = User(id = "1", info = UserInfo(username = "user1"))
        val user2 = User(id = "2", info = UserInfo(username = "user2"))
        val duel = Duel(player1 = user1, player2 = user2)
        assertEquals(user1, duel.player1)
        assertEquals(user2, duel.player2)
    }

    @Test
    fun testGameDtoSerializer() {
        val boardRun = BoardRun(moves = emptyMap(), turn = Player.X)
        val gameOngoing = Game.Ongoing(firstPlayer = Player.X, board = boardRun, score = Score())
        val gameData = GameDtoSerializer.serialize(gameOngoing)
        val deserializedGame = GameDtoSerializer.deserialize(gameData) as Game.Ongoing
        assertEquals(gameOngoing.firstPlayer, deserializedGame.firstPlayer)
        assertEquals(gameOngoing.board.moves, deserializedGame.board.moves)
        assertEquals(gameOngoing.board.turn, deserializedGame.board.turn)
        assertEquals(gameOngoing.score, deserializedGame.score)
    }

    @Test
    fun testBoardDtoSerializer() {
        val boardRun = BoardRun(moves = emptyMap(), turn = Player.X)
        val boardData = BoardDtoSerializer.serialize(boardRun)
        val deserializedBoard = BoardDtoSerializer.deserialize(boardData) as BoardRun
        assertEquals(boardRun.moves, deserializedBoard.moves)
        assertEquals(boardRun.turn, deserializedBoard.turn)
    }

    @Test
    fun testEnterLobby() = runBlocking {
        val user = User(id = "1", info = UserInfo(username = "user1"))
        val lobby = object : Lobby {
            override suspend fun enter(localPlayer: User) = flowOf(LobbyEvent.RosterUpdated(listOf(localPlayer, User(id = "2", info = UserInfo(username = "user2")))))
            override suspend fun issueChallenge(to: User) = Duel(user, to)
            override suspend fun leave() {}
        }

        val events = mutableListOf<LobbyEvent>()
        lobby.enter(user).collect { events.add(it) }
        assertEquals(1, events.size)
        assertEquals("user1", (events[0] as LobbyEvent.RosterUpdated).players.first().info.username)
    }
}