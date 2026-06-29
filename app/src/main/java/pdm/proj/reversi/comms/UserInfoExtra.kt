package pdm.proj.reversi.comms

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.domain.user.UserInfo

/**
 * Represents the data to be passed as an extra in the intents used to navigate to activities
 * that require the user information. We use this class because the [UserInfo] class is not
 * parcelable and we do not want to make it parcelable because it's a domain class.
 */
@Parcelize
data class UserInfoExtra(val id: String, val username: String, val email: String, val avatar: Int) :
    Parcelable {
    constructor(user: User) : this(user.id, user.info.username, user.info.email, user.info.avatar)
}

/**
 * Converts this [UserInfoExtra] to a [UserInfo].
 */
fun UserInfoExtra.toUserInfo() = User(id, UserInfo(username, email, avatar))