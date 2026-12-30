package ir.negar.donyayeminoo_khordsalan.di

import ir.negar.donyayeminoo_khordsalan.data.audio.LocalAudioNarrationPlayer
import ir.negar.donyayeminoo_khordsalan.data.repository.AssetLessonRepository
import ir.negar.donyayeminoo_khordsalan.data.repository.FakeBillingRepository
import ir.negar.donyayeminoo_khordsalan.data.repository.RoomProgressRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.AudioNarrationPlayer
import ir.negar.donyayeminoo_khordsalan.domain.repository.BillingRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.LessonRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.ProgressRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLessonRepository(impl: AssetLessonRepository): LessonRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(impl: RoomProgressRepository): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindBillingRepository(impl: FakeBillingRepository): BillingRepository

    @Binds
    @Singleton
    abstract fun bindAudioNarrationPlayer(impl: LocalAudioNarrationPlayer): AudioNarrationPlayer
}
