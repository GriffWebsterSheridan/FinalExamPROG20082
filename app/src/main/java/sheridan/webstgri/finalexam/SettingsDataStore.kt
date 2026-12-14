package sheridan.webstgri.finalexam

import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.edit

val Context.dataStore by preferencesDataStore(
    name = "user_settings"
)

class SettingsDataStore (private val context: Context){

    companion object{
        val USER_NAME = stringPreferencesKey("user_name")

        val REFRESH_INTERVAL = intPreferencesKey("refresh_interval")

        val DISPLAY_NOTIFICATIONS = booleanPreferencesKey("display_notifications")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map{
        preferences ->

        UserSettings(
            userName = preferences[USER_NAME] ?: "",
            refreshInterval = preferences[REFRESH_INTERVAL] ?: 15,
            displayNotifications = preferences[DISPLAY_NOTIFICATIONS] ?: false
        )
    }

    suspend fun saveUserName(userName: String)
    {
        context.dataStore.edit {
            preferences -> preferences[USER_NAME] = userName
        }
    }
    suspend fun saveRefreshInterval(interval: Int){

        context.dataStore.edit {
            preferences -> preferences[REFRESH_INTERVAL] = interval
        }
    }

    suspend fun saveDisplayNotifications(enabled: Boolean){
        context.dataStore.edit {
            preferences -> preferences[DISPLAY_NOTIFICATIONS] = enabled
        }
    }
}