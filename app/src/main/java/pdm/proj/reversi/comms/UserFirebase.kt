package pdm.proj.reversi.comms

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.domain.user.UserInfo
import pdm.proj.reversi.ui.auth.TAG_Loggin

class UserFirebase(
    firestore: FirebaseFirestore,
    val auth: FirebaseAuth,
) : UserRepo {

    private val usersCollection = firestore.collection("users")

    override suspend fun getUserInfo(): User? {
        return try {
            val user = auth.currentUser
            Log.v(TAG_Loggin, "Getting user info for: $user")
            val userInfo = user?.let {
                usersCollection.document(it.uid).get().await().toObject(UserInfo::class.java)
            }
            if (user != null) {
                Log.v(TAG_Loggin, "succesfull getting info for: ${user.email}")
            }
            return userInfo?.let { User(user.uid, it) }
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error getting user info: ${e.message}")
            null
        }
    }

    override suspend fun updateUserInfo(user: User): Boolean {
        return try {
            val currentUser = getUserById(user.id)
            if (currentUser != null) {
                val updatedUser = currentUser.copy(
                    info = currentUser.info.copy(
                        username = user.info.username,
                        email = currentUser.info.email,  // Retain the current email
                        avatar = currentUser.info.avatar // Retain the current avatar
                    )
                )
                usersCollection.document(user.id).set(updatedUser.info).await()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error updating user info: ${e.message}")
            false
        }
    }

    override suspend fun createUser(user: User): Boolean {
        return try {
            usersCollection.document(user.id).set(user.info).await()
            true
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error creating in: ${e.message}")
            false
        }
    }

    override suspend fun deleteUser(id: String): Boolean {
        return try {
            usersCollection.document(id).delete().await()
            true
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error deleting in: ${e.message}")
            false
        }
    }

    override suspend fun registerUser(email: String, password: String, username: String): Boolean {
        return try {
            Log.v(TAG_Loggin, "Attempting to register user: $email")
            auth.createUserWithEmailAndPassword(email, password).await()
            val userdb = waitForUser()?.uid
            val user = User(userdb ?: "", UserInfo(username, email))
            if (userdb != null) {
                Log.v(TAG_Loggin, "Register success: $email")
                createUser(user)
                true
            } else {
                Log.v(TAG_Loggin, "Register failed: FirebaseUser is null")
                false
            }
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error registering user: ${e.message}")
            false
        }
    }

    override suspend fun loginUser(email: String, password: String): Boolean {
        return try {
            Log.v(TAG_Loggin, "Attempting to login user: $email")
            auth.signInWithEmailAndPassword(email, password).await()
            val user = waitForUser()
            if (user != null) {
                Log.v(TAG_Loggin, "Login success: ${user.email}")
                true
            } else {
                Log.v(TAG_Loggin, "Login failed: FirebaseUser is null")
                false
            }
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error logging in: ${e.message}")
            false
        }
    }


    private suspend fun waitForUser(): FirebaseUser? {
        repeat(5) {  // Retry 5 times
            val user = auth.currentUser
            if (user != null) return user
            delay(500)  // Wait for 500ms before retrying
        }
        return null
    }


    override suspend fun logoutUser(): Boolean {
        return try {
            Log.v(TAG_Loggin, "Attempting to logout user")
            auth.signOut()
            true
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error logging out: ${e.message}")
            false
        }
    }

    override suspend fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    override suspend fun getUserById(userId: String): User? {
        return try {
            val doc = usersCollection.document(userId).get().await()
            val userInfo = doc.toObject(UserInfo::class.java)
            userInfo?.let {
                User(
                    id = userId,
                    info = it
                )
            }
        } catch (e: Exception) {
            Log.v(TAG_Loggin, "Error getting user by ID: ${e.message}")
            null
        }
    }

    override suspend fun getUserId(): String? {
        return auth.currentUser?.uid
    }
}