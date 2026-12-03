package com.alexkravtsov.vkpracticeone.data

import com.alexkravtsov.vkpracticeone.domain.AppModel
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
class AppDetailsRepositoryImplTest {

    private val mapper = AppModelMapper()
    private val dao = FakeAppDetailsDao()
    private val repository = AppDetailsRepositoryImpl(dao, mapper)
    private val app = AppModel(
        id = "1",
        name = "First",
        description = "First app",
        category = "Tools",
        iconUrl = "https://example.com/1.png"
    )

    @Test
    fun `saveAppDetails inserts app with default wishlist status`() = runTest {
        repository.saveAppDetails(app)

        assertEquals(app, repository.observeAppDetails(app.id).first())
    }

    @Test
    fun `saveAppDetails keeps wishlist status of existing app`() = runTest {
        repository.saveAppDetails(app)
        repository.toggleWishlist(app.id)

        repository.saveAppDetails(app)

        assertTrue(repository.observeAppDetails(app.id).first().isInWishlist)
    }

    @Test
    fun `toggleWishlist adds app to wishlist`() = runTest {
        repository.saveAppDetails(app)

        repository.toggleWishlist(app.id)

        assertTrue(repository.observeAppDetails(app.id).first().isInWishlist)
    }

    @Test
    fun `toggleWishlist removes app from wishlist on second call`() = runTest {
        repository.saveAppDetails(app)

        repository.toggleWishlist(app.id)
        repository.toggleWishlist(app.id)

        assertFalse(repository.observeAppDetails(app.id).first().isInWishlist)
    }

    @Test
    fun `toggleWishlist does not create missing app`() = runTest {
        repository.toggleWishlist("missing")

        assertTrue(dao.rows.isEmpty())
    }

    @Test
    fun `observeAppDetails emits nothing until app is saved`() = runTest {
        val emissions = mutableListOf<AppModel>()
        val job = launch { repository.observeAppDetails(app.id).collect { emissions.add(it) } }
        runCurrent()

        assertTrue(emissions.isEmpty())

        repository.saveAppDetails(app)
        runCurrent()

        assertEquals(listOf(app), emissions)
        job.cancel()
    }

    @Test
    fun `observeAppDetails emits every wishlist change`() = runTest {
        repository.saveAppDetails(app)
        val emissions = mutableListOf<Boolean>()
        val job = launch {
            repository.observeAppDetails(app.id).collect { emissions.add(it.isInWishlist) }
        }
        runCurrent()

        repository.toggleWishlist(app.id)
        runCurrent()
        repository.toggleWishlist(app.id)
        runCurrent()

        assertEquals(listOf(false, true, false), emissions)
        job.cancel()
    }
}
