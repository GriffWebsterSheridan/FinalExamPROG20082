package sheridan.webstgri.finalexam

import android.app.Notification

data class UserSettings (
    val userName: String = "",
    val refreshInterval: Int = 15,
    val displayNotifications: Boolean = false
)