package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageImageRepository
import com.khangtm.pokepoke.feature.inappmessage.impl.message
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrepareInAppMessageUseCaseTest {

    private var imageTakes = 100L
    private var imageResult: DataResult<Unit> = DataResult.Success(Unit)
    private var loads = 0
    private val images = InAppMessageImageRepository { loads++; delay(imageTakes); imageResult }

    private fun TestScope.prepare() = PrepareInAppMessageUseCaseImpl(
        images, Clock { Instant.parse("2027-01-01T00:00:00Z").toEpochMilli() + currentTime },
    )

    private suspend fun PrepareInAppMessageUseCaseImpl.of(imageUrl: String? = "https://img/a.png", expiresIn: Long = 60) =
        (invoke(message(imageUrl = imageUrl, expiresAt = Instant.parse("2027-01-01T00:00:00Z").plusSeconds(expiresIn)))
            as AppResult.Success).value

    @Test
    fun `the image is loaded before, without one there is nothing to load`() = runTest {
        assertEquals(true, prepare().of()!!.hasImage)
        assertEquals(false, prepare().of(imageUrl = null)!!.hasImage)
        assertEquals(1, loads)
    }

    @Test
    fun `a failed image and one slower than five seconds give the message without it`() = runTest {
        imageResult = DataResult.Failure(DataError.NotFound)
        assertEquals(false, prepare().of()!!.hasImage)

        imageResult = DataResult.Success(Unit)
        imageTakes = 60_000
        val started = currentTime
        assertEquals(false, prepare().of(expiresIn = 600)!!.hasImage)
        assertEquals(5_000, currentTime - started)
    }

    @Test
    fun `an expired message is not prepared, also when it expires while the image loads`() = runTest {
        assertNull(prepare().of(expiresIn = 0))
        assertEquals(0, loads)

        imageTakes = 3_000
        assertNull(prepare().of(expiresIn = 2))
    }
}
