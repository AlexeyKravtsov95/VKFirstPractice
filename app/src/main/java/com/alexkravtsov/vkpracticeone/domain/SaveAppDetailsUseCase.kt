package com.alexkravtsov.vkpracticeone.domain

import javax.inject.Inject

class SaveAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository
) {
    suspend operator fun invoke(app: AppModel) {
        repository.saveAppDetails(app)
    }
}
