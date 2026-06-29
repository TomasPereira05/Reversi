package pdm.proj.reversi.domain.game.lobby

import android.os.Parcel
import android.os.Parcelable
import pdm.proj.reversi.domain.user.ParcelableUser

data class ParcelableDuel(val duel: Duel) : Parcelable {
    constructor(parcel: Parcel) : this(
        Duel(
            player1 = parcel.readParcelable<ParcelableUser>(ParcelableUser::class.java.classLoader)!!.user,
            player2 = parcel.readParcelable<ParcelableUser>(ParcelableUser::class.java.classLoader)!!.user
        )
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeParcelable(ParcelableUser(duel.player1), flags)
        parcel.writeParcelable(ParcelableUser(duel.player2), flags)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<ParcelableDuel> {
        override fun createFromParcel(parcel: Parcel): ParcelableDuel = ParcelableDuel(parcel)
        override fun newArray(size: Int): Array<ParcelableDuel?> = arrayOfNulls(size)
    }
}