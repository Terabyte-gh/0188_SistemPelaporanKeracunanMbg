package com.example.sistempelaporankeracunanmbg.data.local.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.adminSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mbg_admin_session",
)

class DataStoreAdminSessionStore(
    private val dataStore: DataStore<Preferences>,
) : AdminSessionStore {

    override val sessionFlow: Flow<AdminSession?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val token = prefs[KEY_TOKEN]?.takeIf { it.isNotBlank() } ?: return@map null
            val adminId = prefs[KEY_ADMIN_ID] ?: return@map null
            val username = prefs[KEY_USERNAME]?.takeIf { it.isNotBlank() } ?: return@map null
            val expiresIn = prefs[KEY_EXPIRES_IN] ?: 0L
            AdminSession(
                token = token,
                adminId = adminId,
                username = username,
                expiresInSeconds = expiresIn,
            )
        }

    override suspend fun getSession(): AdminSession? = sessionFlow.first()

    override suspend fun getToken(): String? = getSession()?.token

    override suspend fun saveSession(session: AdminSession) {
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = session.token
            prefs[KEY_ADMIN_ID] = session.adminId
            prefs[KEY_USERNAME] = session.username
            prefs[KEY_EXPIRES_IN] = session.expiresInSeconds
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("admin_token")
        private val KEY_ADMIN_ID = longPreferencesKey("admin_id")
        private val KEY_USERNAME = stringPreferencesKey("admin_username")
        private val KEY_EXPIRES_IN = longPreferencesKey("admin_expires_in_seconds")

        fun create(context: Context): DataStoreAdminSessionStore =
            DataStoreAdminSessionStore(context.applicationContext.adminSessionDataStore)
    }
}
