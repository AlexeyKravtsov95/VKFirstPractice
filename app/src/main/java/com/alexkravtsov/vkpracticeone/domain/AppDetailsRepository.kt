package com.alexkravtsov.vkpracticeone.domain

import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    suspend fun saveAppDetails(app: AppModel)
    suspend fun toggleWishlist(id: String)
    fun observeAppDetails(id: String): Flow<AppModel>
}
