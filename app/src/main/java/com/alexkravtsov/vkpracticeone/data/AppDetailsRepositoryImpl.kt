package com.alexkravtsov.vkpracticeone.data

import com.alexkravtsov.vkpracticeone.domain.AppDetailsRepository
import com.alexkravtsov.vkpracticeone.domain.AppModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsDao: AppDetailsDao,
    private val mapper: AppModelMapper
) : AppDetailsRepository {

    override suspend fun saveAppDetails(app: AppModel) {
        appDetailsDao.insert(mapper.toEntity(app))
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }

    override fun observeAppDetails(id: String): Flow<AppModel> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { mapper.map(it) }
    }
}
