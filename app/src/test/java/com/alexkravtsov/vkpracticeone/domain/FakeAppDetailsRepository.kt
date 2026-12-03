package com.alexkravtsov.vkpracticeone.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeAppDetailsRepository(
    private val error: Exception? = null,
) : AppDetailsRepository {
    private val apps = MutableStateFlow<Map<String, AppModel>>(emptyMap())

    var saveAppDetailsCallsCount = 0
        private set
    var toggleWishlistCallsCount = 0
        private set

    override suspend fun saveAppDetails(app: AppModel) {
        saveAppDetailsCallsCount++
        error?.let { throw it }
        apps.update { current ->
            if (current.containsKey(app.id)) current
            else current + (app.id to app)
        }
    }

    override suspend fun toggleWishlist(id: String) {
        toggleWishlistCallsCount++
        error?.let { throw it }
        apps.update { current ->
            val app = current[id] ?: return@update current
            current + (id to app.copy(isInWishlist = !app.isInWishlist))
        }
    }

    override fun observeAppDetails(id: String): Flow<AppModel> = flow {
        error?.let { throw it }
        emitAll(apps.map { it[id] }.filterNotNull())
    }
}
