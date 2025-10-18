package ie.mallon.echo

import ie.mallon.echo.service.EchoRepository
import ie.mallon.echo.ui.echo.EchoEvent
import ie.mallon.echo.ui.echo.EchoViewModel
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.junit4.MockKRule
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class EchoViewModelTests : TestWatcher() {

    private lateinit var viewModel: EchoViewModel

    private val echoRepository: EchoRepository = mockk<EchoRepository>()

    @get:Rule
    val mockkRule = MockKRule(this)

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    override fun starting(description: Description?) {
        super.starting(description)
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description?) {
        super.finished(description)
        Dispatchers.resetMain()
    }

    @Before
    fun setup() {
        viewModel = EchoViewModel(echoRepository)
    }

    @After
    fun after() {
        clearAllMocks()
    }

    @Test
    fun `Test successful user input`() {
        runTest {
            coEvery { echoRepository.validate("Test Input") } returns true
            val echoEvent = EchoEvent.OnSubmit("Test Input")
            viewModel.handleEvent(echoEvent)
            advanceUntilIdle()

            val viewState = viewModel.viewState.first()
            assertEquals("Test Input", viewState.displayMessage)
            assertEquals(false, viewState.isError)
        }
    }


    @Test
    fun `Test incorrect user input`() {
        runTest {
            coEvery { echoRepository.validate("Ireland") } returns false
            val echoEvent = EchoEvent.OnSubmit("Ireland")
            viewModel.handleEvent(echoEvent)
            advanceUntilIdle()

            val viewState = viewModel.viewState.first()
            assertEquals("", viewState.displayMessage)
            assertEquals(true, viewState.isError)
        }
    }

    @Test
    fun `Test empty user input`() {
        runTest {
            val echoEvent = EchoEvent.OnSubmit("")
            viewModel.handleEvent(echoEvent)
            advanceUntilIdle()

            val viewState = viewModel.viewState.first()
            assertEquals("Input Required", viewState.errorMessage)
            assertEquals(true, viewState.isError)
        }
    }

    @Test
    fun `Verify that echoRepository validate is called when OnSubmit is triggered`() {
        runTest {
            coEvery { echoRepository.validate("test") } returns false
            val echoEvent = EchoEvent.OnSubmit("test")
            viewModel.handleEvent(echoEvent)
            advanceUntilIdle()

            coVerify { echoRepository.validate("test") }
        }
    }
}