package com.alexkravtsov.vkpracticeone.di

import android.content.Context
import androidx.room.Room
import com.alexkravtsov.vkpracticeone.data.AppDetailsDao
import com.alexkravtsov.vkpracticeone.data.AppDetailsDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDetailsDatabase(@ApplicationContext context: Context): AppDetailsDatabase =
        Room.databaseBuilder(context, AppDetailsDatabase::class.java, "app_details.db").build()

    @Provides
    @Singleton
    fun provideAppDetailsDao(database: AppDetailsDatabase): AppDetailsDao =
        database.appDetailsDao()
}
