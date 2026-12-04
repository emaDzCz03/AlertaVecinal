package com.example.alertavecinal.domain.usecase

import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.UserPreferences
import com.example.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakePreferencesGateway : PreferencesRepository {
    var radius: Double? = null
    var categories: Set<Category>? = null
    var dark: Boolean? = null

    override fun observe(): Flow<UserPreferences> = flowOf(UserPreferences())
    override suspend fun setRadiusKm(km: Double) { radius = km }
    override suspend fun setVisibleCategories(categories: Set<Category>) { this.categories = categories }
    override suspend fun setDarkTheme(enabled: Boolean) { dark = enabled }
}

class UpdatePreferencesUseCaseTest {

    @Test
    fun `rechaza un radio menor a 1 km sin guardarlo`() = runTest {
        val repo = FakePreferencesGateway()
        val result = UpdatePreferencesUseCase(repo).setRadiusKm(0.5)
        assertTrue(result.isFailure)
        assertNull(repo.radius)
    }

    @Test
    fun `rechaza un radio mayor a 20 km sin guardarlo`() = runTest {
        val repo = FakePreferencesGateway()
        val result = UpdatePreferencesUseCase(repo).setRadiusKm(25.0)
        assertTrue(result.isFailure)
        assertNull(repo.radius)
    }

    @Test
    fun `guarda un radio válido`() = runTest {
        val repo = FakePreferencesGateway()
        val result = UpdatePreferencesUseCase(repo).setRadiusKm(5.0)
        assertTrue(result.isSuccess)
        assertEquals(5.0, repo.radius)
    }

    @Test
    fun `rechaza dejar cero categorías visibles`() = runTest {
        val repo = FakePreferencesGateway()
        val result = UpdatePreferencesUseCase(repo).setVisibleCategories(emptySet())
        assertTrue(result.isFailure)
        assertNull(repo.categories)
    }

    @Test
    fun `guarda las categorías y el tema`() = runTest {
        val repo = FakePreferencesGateway()
        val useCase = UpdatePreferencesUseCase(repo)
        assertTrue(useCase.setVisibleCategories(setOf(Category.BACHE)).isSuccess)
        useCase.setDarkTheme(true)
        assertEquals(setOf(Category.BACHE), repo.categories)
        assertEquals(true, repo.dark)
    }
}
