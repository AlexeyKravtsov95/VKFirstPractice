package com.alexkravtsov.vkpracticeone.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeAppDetailsDao : AppDetailsDao {

    private val entities = MutableStateFlow<Map<String, AppDetailsEntity>>(emptyMap())
    val rows: Map<String, AppDetailsEntity> get() = entities.value

    override fun getAppDetails(id: String): Flow<AppDetailsEntity?> = entities.map { it[id] }

    override suspend fun insert(appDetails: AppDetailsEntity) {
        entities.update { current ->
            if (current.containsKey(appDetails.id)) current
            else current + (appDetails.id to appDetails)
        }
    }

    override suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean) {
        entities.update { current ->
            val entity = current[id] ?: return@update current
            current + (id to entity.copy(isInWishlist = isInWishlist))
        }
    }
}
