package pdm.proj.reversi.ui.auth

import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import pdm.proj.reversi.ReversiApplication
import pdm.proj.reversi.comms.UserRepo
import pdm.proj.reversi.utils.MockMainDispatcherRule
import pdm.proj.reversi.domain.user.User

@ExperimentalCoroutinesApi
class LoginScreenViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MockMainDispatcherRule()

    private lateinit var userRepo: UserRepo
    private lateinit var loginSuccessObserver: Observer<Boolean>
    private lateinit var viewModel: LoginScreenViewModel

    @Before
    fun setUp() {
        userRepo = mockk(relaxed = true)
        val app = mockk<ReversiApplication>(relaxed = true) {
            every { userRepo } returns this@LoginScreenViewModelTest.userRepo
        }
        loginSuccessObserver = mockk(relaxed = true)

        viewModel = LoginScreenViewModel(userRepo, app)
        viewModel.loginSuccess.observeForever(loginSuccessObserver)

        mockkStatic(Log::class)
        every { Log.v(any(), any()) } returns 0
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
    }

    @Test
    fun testLogInSuccess() = runTest {
        coEvery { userRepo.loginUser("test@example.com", "password") } returns true
        coEvery { userRepo.getUserInfo() } returns User("1")

        viewModel.logIn("test@example.com", "password")
        mainDispatcherRule.advanceUntilIdle()

        verify { loginSuccessObserver.onChanged(true) }
        assert(viewModel.state.value is LoginScreenState.Login)
    }

    @Test
    fun testSignUpSuccess() = runTest {
        coEvery { userRepo.registerUser("test@example.com", "password", "username") } returns true
        coEvery { userRepo.getUserInfo() } returns User("1")

        viewModel.signUp("test@example.com", "password", "username")
        mainDispatcherRule.advanceUntilIdle()

        verify { loginSuccessObserver.onChanged(true) }
        assert(viewModel.state.value is LoginScreenState.Login)
    }
}