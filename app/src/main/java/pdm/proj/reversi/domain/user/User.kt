package pdm.proj.reversi.domain.user

data class User(
    val id: String = "",
    val info: UserInfo = UserInfo()
) {
    constructor() : this("", UserInfo())
}