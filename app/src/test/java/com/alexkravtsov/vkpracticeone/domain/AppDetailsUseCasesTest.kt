package com.alexkravtsov.vkpracticeone.domain

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailsUseCasesTest {

    private val app = AppModel(
        id = "1",
        name = "First",
        description = "First app",
        category = "Tools",
        iconUrl = null
    )

    @Test
    fun `observeAppDetails returns app details from repository`() = runTest {
        val repository = FakeAppDetailsRepository()
        repository.saveAppDetails(app)
        val useCase = ObserveAppDetailsUseCase(repository)

        assertEquals(app, useCase(app.id).first())
    }

    @Test
    fun `observeAppDetails reflects repository changes`() = runTest {
        val repository = FakeAppDetailsRepository()
        val useCase = ObserveAppDetailsUseCase(repository)
        val emissions = mutableListOf<AppModel>()
        val job = launch { useCase(app.id).collect { emissions.add(it) } }
        runCurrent()

        repository.saveAppDetails(app)
        runCurrent()
        repository.toggleWishlist(app.id)
        runCurrent()

        assertEquals(listOf(false, true), emissions.map { it.isInWishlist })
        job.cancel()
    }

    @Test
    fun `toggleWishlist toggles status in repository once`() = runTest {
        val repository = FakeAppDetailsRepository()
        repository.saveAppDetails(app)
        val useCase = ToggleWishlistUseCase(repository)

        useCase(app.id)

        assertTrue(repository.observeAppDetails(app.id).first().isInWishlist)
        assertEquals(1, repository.toggleWishlistCallsCount)
    }

    @Test
    fun `toggleWishlist toggles status back on second call`() = runTest {
        val repository = FakeAppDetailsRepository()
        repository.saveAppDetails(app)
        val useCase = ToggleWishlistUseCase(repository)

        useCase(app.id)
        useCase(app.id)

        assertFalse(repository.observeAppDetails(app.id).first().isInWishlist)
    }

    @Test
    fun `saveAppDetails saves app in repository once`() = runTest {
        val repository = FakeAppDetailsRepository()
        val useCase = SaveAppDetailsUseCase(repository)

        useCase(app)

        assertEquals(1, repository.saveAppDetailsCallsCount)
        assertEquals(app, repository.observeAppDetails(app.id).first())
    }

    @Test
    fun `use cases propagate repository error`() = runTest {
        val repository = FakeAppDetailsRepository(error = IOException())

        val observeError = runCatching { ObserveAppDetailsUseCase(repository)(app.id).first() }.exceptionOrNull()
        val toggleError = runCatching { ToggleWishlistUseCase(repository)(app.id) }.exceptionOrNull()
        val saveError = runCatching { SaveAppDetailsUseCase(repository)(app) }.exceptionOrNull()

        assertTrue(observeError is IOException)
        assertTrue(toggleError is IOException)
        assertTrue(saveError is IOException)
    }
}
