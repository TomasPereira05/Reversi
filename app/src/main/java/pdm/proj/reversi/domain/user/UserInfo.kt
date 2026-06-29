package pdm.proj.reversi.domain.user

import pdm.proj.reversi.R

data class UserInfo(
    val username: String = "",
    val email: String = "",
    val avatar: Int = R.drawable.new_user
)