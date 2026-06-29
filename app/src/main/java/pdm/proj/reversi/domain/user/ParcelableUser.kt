package pdm.proj.reversi.domain.user

import android.os.Parcel
import android.os.Parcelable

data class ParcelableUser(val user: User) : Parcelable {
    constructor(parcel: Parcel) : this(
        User(
            id = parcel.readString()!!,
            info = UserInfo(parcel.readString()!!)
        )
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(user.id)
        parcel.writeString(user.info.username)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<ParcelableUser> {
        override fun createFromParcel(parcel: Parcel): ParcelableUser = ParcelableUser(parcel)
        override fun newArray(size: Int): Array<ParcelableUser?> = arrayOfNulls(size)
    }
}