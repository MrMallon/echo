package ie.mallon.echo.service

import kotlinx.coroutines.delay

interface EchoRepository {
    suspend fun validate(userInput: String): Boolean
}

class EchoRepositoryImpl : EchoRepository {
    private var callCount = 0
    override suspend fun validate(userInput: String): Boolean {
        delay(2000L)
        callCount++
        return callCount % 2 == 0
    }
}