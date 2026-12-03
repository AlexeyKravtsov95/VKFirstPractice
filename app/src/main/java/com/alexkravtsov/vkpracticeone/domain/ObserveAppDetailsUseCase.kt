package com.alexkravtsov.vkpracticeone.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository
) {
    operator fun invoke(id: String): Flow<AppModel> {
        return repository.observeAppDetails(id)
    }
}
