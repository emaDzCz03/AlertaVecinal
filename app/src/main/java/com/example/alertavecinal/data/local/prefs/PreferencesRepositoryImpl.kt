package com.example.alertavecinal.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    private val store get() = context.settingsDataStore

    override fun observe(): Flow<UserPreferences> = store.data.map { prefs ->
        UserPreferences(
            radiusKm = prefs[RADIUS_KM] ?: DEFAULT_RADIUS_KM,
            visibleCategories = prefs[VISIBLE_CATEGORIES]
                ?.mapNotNull { name -> runCatching { Category.valueOf(name) }.getOrNull() }
                ?.toSet()
                ?: Category.entries.toSet(),
            darkTheme = prefs[DARK_THEME] ?: false
        )
    }

    override suspend fun setRadiusKm(km: Double) {
        store.edit { it[RADIUS_KM] = km }
    }

    override suspend fun setVisibleCategories(categories: Set<Category>) {
        store.edit { it[VISIBLE_CATEGORIES] = categories.map { category -> category.name }.toSet() }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        store.edit { it[DARK_THEME] = enabled }
    }

    private companion object {
        const val DEFAULT_RADIUS_KM = 5.0
        val RADIUS_KM = doublePreferencesKey("radius_km")
        val VISIBLE_CATEGORIES = stringSetPreferencesKey("visible_categories")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }
}
