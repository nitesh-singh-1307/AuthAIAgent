// app/src/main/java/com/bugfixagent/di/AppModule.kt
package com.bugfixagent.di

import android.content.Context
import androidx.room.Room
import com.bugfixagent.BuildConfig
import com.bugfixagent.data.local.SessionDatabase
import com.bugfixagent.data.local.SessionDao
import com.bugfixagent.network.BackendApi
import com.bugfixagent.network.RetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ── Room ──────────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideSessionDatabase(@ApplicationContext ctx: Context): SessionDatabase =
        Room.databaseBuilder(ctx, SessionDatabase::class.java, "bugfix_sessions.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideSessionDao(db: SessionDatabase): SessionDao = db.sessionDao()

    // ── Retrofit ──────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideBackendApi(@ApplicationContext ctx: Context): BackendApi {
        return RetrofitClient.create(BuildConfig.BACKEND_BASE_URL)

    }
}
