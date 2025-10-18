package ie.mallon.echo.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ie.mallon.echo.service.EchoRepository
import ie.mallon.echo.service.EchoRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providesEchoRepository(): EchoRepository {
        return EchoRepositoryImpl()
    }
}