package pdm.proj.reversi

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.firestore
import com.google.firebase.initialize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import pdm.proj.reversi.comms.FavFirebase
import pdm.proj.reversi.comms.FavRepo
import pdm.proj.reversi.comms.Lobby
import pdm.proj.reversi.comms.LobbyFirebase
import pdm.proj.reversi.comms.MatchRepo
import pdm.proj.reversi.comms.MatchFirebase
import pdm.proj.reversi.comms.UserRepo
import pdm.proj.reversi.comms.UserFirebase
import pdm.proj.reversi.domain.user.User

const val TAG = "ReversiApp"

interface DependenciesContainer {
    val matchFactory: () -> MatchRepo
    val lobby: Lobby
    val userRepo: UserRepo
    val favRepo: FavRepo
}

class ReversiApplication : Application(), DependenciesContainer {

    private val _currentUserFlow = MutableStateFlow<User?>(null)
    val currentUserFlow: StateFlow<User?> get() = _currentUserFlow

    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(this)
        FirebaseFirestore.setLoggingEnabled(true)
    }

    val emulatedDb: FirebaseFirestore by lazy { // Initialize Firestore with connection to the emulator
        Firebase.firestore.also {
            it.useEmulator("10.0.2.2", 8080)
            it.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                .build()
        }
    }

    private val realDB: FirebaseFirestore by lazy {
        Firebase.firestore // Initialize Firestore with connection to the cloud
    }

    private val auth by lazy {
        Firebase.auth // Initialize Firebase Auth
    }


    override val matchFactory: () -> MatchRepo
        get() = { MatchFirebase(realDB) }

    override val lobby: Lobby
        get() = LobbyFirebase(realDB)

    override val userRepo: UserRepo by lazy {
        UserFirebase(realDB, auth)
    }

    override val favRepo: FavRepo
        get() = FavFirebase(realDB, auth)

    var currentUser: User?
        get() = currentUserFlow.value
        set(value) {
            _currentUserFlow.value = value
        }
}
