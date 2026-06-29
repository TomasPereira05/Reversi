package pdm.proj.reversi.comms

import android.util.Log
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pdm.proj.reversi.TAG
import pdm.proj.reversi.domain.game.lobby.Duel
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.domain.user.UserInfo

class LobbyFirebase(private val db: FirebaseFirestore) : Lobby {

    private var state: LobbyState = LobbyState.Idle

    override suspend fun enter(localPlayer: User): Flow<LobbyEvent> {
        check(state is LobbyState.Idle) { "The local player is already inside the lobby" }
        state = LobbyState.Entering

        return callbackFlow {
            val localPlayerDocRef = getPlayerDocRef(localPlayer)
            state = LobbyState.InsideLobby(localPlayer, localPlayerDocRef, this)
            val rosterUpdatedSubscription = subscribeRosterUpdated(this)
            val challengeReceivedSubscription = subscribeChallengeReceived(localPlayerDocRef, this)

            localPlayerDocRef.set(localPlayer.toDocumentContent()).await()

            awaitClose {
                launch {
                    rosterUpdatedSubscription.remove()
                    challengeReceivedSubscription.remove()
                    localPlayerDocRef.delete().await()
                    state = LobbyState.Idle
                }
            }
        }
    }

    override suspend fun issueChallenge(to: User): Duel {
        state.let {
            check(it is LobbyState.InsideLobby) { "The local player is not inside the lobby" }
            db.collection(LOBBY)
                .document(to.info.email)
                .update(CHALLENGER_FIELD, it.localPlayer.toDocumentContent())
                .await()
            return Duel(it.localPlayer, to)
        }
    }

    override suspend fun leave() {
        state.let {
            check(it is LobbyState.InsideLobby) { "The local player is not inside the lobby" }
            it.localPlayerDocRef.delete().await()
            it.producer.close()
        }
    }

    private fun subscribeRosterUpdated(flow: ProducerScope<LobbyEvent>) =
        db.collection(LOBBY).addSnapshotListener { snapshot, error ->
            when {
                error != null -> {
                    Log.e(TAG, "Error in roster update subscription: ${error.message}", error)
                    flow.close(error)
                }

                snapshot != null -> {
                    val players = snapshot.toUserList()
                    Log.d(TAG, "Roster updated: ${players.joinToString { it.info.username }}")
                    flow.trySend(LobbyEvent.RosterUpdated(players))
                }
            }
        }

    private fun subscribeChallengeReceived(
        localPlayerDocRef: DocumentReference,
        flow: ProducerScope<LobbyEvent>
    ) = localPlayerDocRef.addSnapshotListener { snapshot, error ->
        when {
            error != null -> flow.close(error)
            snapshot != null -> snapshot.toChallengeOrNull()?.let {
                flow.trySend(LobbyEvent.ChallengeReceived(it))
            }
        }
    }

    private fun getPlayerDocRef(localPlayer: User) =
        db.collection(LOBBY).document(localPlayer.info.email)
}

private sealed interface LobbyState {
    data object Idle : LobbyState
    data object Entering : LobbyState
    data class InsideLobby(
        val localPlayer: User,
        val localPlayerDocRef: DocumentReference,
        val producer: ProducerScope<LobbyEvent>
    ) : LobbyState
}

const val LOBBY = "lobby"
const val ID_FIELD = "id"
const val USERNAME_FIELD = "nick"
const val EMAIL_FIELD = "email"
const val AVATAR_FIELD = "avatar"
const val CHALLENGER_FIELD = "challenger"
const val CHALLENGER_ID_FIELD = "id"

fun QueryDocumentSnapshot.toUser() = User(
    id = data[ID_FIELD] as? String ?: "",
    info = UserInfo(
        username = data[USERNAME_FIELD] as? String ?: "",
        email = data[EMAIL_FIELD] as? String ?: "",
        avatar = data[AVATAR_FIELD] as? Int ?: 0
    )
)

fun User.toDocumentContent() = mapOf(
    ID_FIELD to id,
    USERNAME_FIELD to info.username,
    EMAIL_FIELD to info.email,
    AVATAR_FIELD to info.avatar
)

@Suppress("UNCHECKED_CAST")
fun DocumentSnapshot.toChallengeOrNull(): Duel? {
    val docData = data
    if (docData != null) {
        val challenger = docData[CHALLENGER_FIELD] as? Map<String, Any>
        if (challenger != null) {
            return Duel(
                player1 = playerInfoFromDocContent(challenger),
                player2 = this.toUser()
            )
        }
    }
    return null
}

fun DocumentSnapshot.toUser() = User(
    id = data?.get(ID_FIELD) as? String ?: "",
    info = UserInfo(
        username = data?.get(USERNAME_FIELD) as? String ?: "",
        email = data?.get(EMAIL_FIELD) as? String ?: "",
        avatar = data?.get(AVATAR_FIELD) as? Int ?: 0
    )
)

fun playerInfoFromDocContent(properties: Map<String, Any>) = User(
    id = properties[CHALLENGER_ID_FIELD] as? String ?: "",
    info = UserInfo(
        username = properties[USERNAME_FIELD] as? String ?: "",
        email = properties[EMAIL_FIELD] as? String ?: "",
        avatar = properties[AVATAR_FIELD] as? Int ?: 0
    )
)

fun QuerySnapshot.toUserList() = map { it.toUser() }

fun UserInfo.toDocumentContent() = mapOf(
    USERNAME_FIELD to username,
    EMAIL_FIELD to email,
    AVATAR_FIELD to avatar
)