package pdm.proj.reversi.comms

import pdm.proj.reversi.domain.user.User

interface UserRepo {
    suspend fun getUserInfo(): User?
    suspend fun updateUserInfo(user: User): Boolean
    suspend fun createUser(user: User): Boolean
    suspend fun deleteUser(id: String): Boolean
    suspend fun registerUser(email: String, password: String, username: String): Boolean
    suspend fun loginUser(email: String, password: String): Boolean
    suspend fun logoutUser(): Boolean
    suspend fun isUserLoggedIn(): Boolean
    suspend fun getUserById(userId: String): User?
    suspend fun getUserId(): String?
}