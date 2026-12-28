package com.northfield.quillindex.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.quillDataStore: DataStore<Preferences> by preferencesDataStore(name = "quill_index_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferencesSnapshot(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreview: Boolean = false,
    val lastDocumentId: String = "doc-letter-1884",
    val lastDocumentTitle: String = "Alden-Whitaker Letter (1884)",
    val indexedSurnameCount: Int = 6,
    val latestSnippet: String = "Boston Harbour, 14 Oct 1884 — Clara Whitaker",
    val cloudSyncEnabled: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
)

class QuillIndexPreferences(private val context: Context) {
    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val lastDocId = stringPreferencesKey("last_doc_id")
        val lastDocTitle = stringPreferencesKey("last_doc_title")
        val indexedSurnames = intPreferencesKey("indexed_surnames")
        val latestSnippet = stringPreferencesKey("latest_snippet")
        val cloudSyncEnabled = booleanPreferencesKey("cloud_sync_enabled")
        val lastSyncEpochMs = longPreferencesKey("last_sync_epoch_ms")
    }

    val snapshotFlow: Flow<UserPreferencesSnapshot> = context.quillDataStore.data.map { prefs ->
        UserPreferencesSnapshot(
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.themeMode] }
                ?: ThemeMode.SYSTEM,
            dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
            debugProPreview = prefs[Keys.debugProPreview] ?: false,
            lastDocumentId = prefs[Keys.lastDocId] ?: "doc-letter-1884",
            lastDocumentTitle = prefs[Keys.lastDocTitle] ?: "Alden-Whitaker Letter (1884)",
            indexedSurnameCount = prefs[Keys.indexedSurnames] ?: 6,
            latestSnippet = prefs[Keys.latestSnippet]
                ?: "Boston Harbour, 14 Oct 1884 — Clara Whitaker",
            cloudSyncEnabled = prefs[Keys.cloudSyncEnabled] ?: false,
            lastSyncEpochMs = prefs[Keys.lastSyncEpochMs] ?: 0L,
        )
    }

    suspend fun readOnce(): UserPreferencesSnapshot = withContext(Dispatchers.IO) {
        snapshotFlow.first()
    }

    suspend fun setThemeMode(mode: ThemeMode) = withContext(Dispatchers.IO) {
        context.quillDataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quillDataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    suspend fun setDebugProPreview(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quillDataStore.edit { it[Keys.debugProPreview] = enabled }
    }

    suspend fun setWidgetSnapshot(
        docId: String,
        docTitle: String,
        surnameCount: Int,
        snippet: String,
    ) = withContext(Dispatchers.IO) {
        context.quillDataStore.edit { prefs ->
            prefs[Keys.lastDocId] = docId
            prefs[Keys.lastDocTitle] = docTitle
            prefs[Keys.indexedSurnames] = surnameCount
            prefs[Keys.latestSnippet] = snippet.take(90)
        }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quillDataStore.edit { it[Keys.cloudSyncEnabled] = enabled }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        context.quillDataStore.edit { it[Keys.lastSyncEpochMs] = epochMs }
    }
}
