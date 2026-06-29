package pdm.proj.reversi.ui.menu

import android.util.Log
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import pdm.proj.reversi.comms.UserRepo
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.utils.MockMainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class MenuScreenViewModelTest {

    @get:Rule
    val dispatcherRule = MockMainDispatcherRule()

    private val mockUserRepo: UserRepo = mockk()

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.v(any(), any()) } returns 0
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
        every { Log.i(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
    }

    @Test
    fun `init sets state to LoggedIn when user is logged in`() = runTest {
        val user = User("testUser")
        coEvery { mockUserRepo.getUserInfo() } returns user

        val viewModel = MenuScreenViewModel(mockUserRepo)
        dispatcherRule.advanceUntilIdle()

        assertEquals(MenuScreenState.LoggedIn(user), viewModel.state.value)
    }

    @Test
    fun `init sets state to LoggedOut when user is not logged in`() = runTest {
        coEvery { mockUserRepo.getUserInfo() } returns null

        val viewModel = MenuScreenViewModel(mockUserRepo)
        dispatcherRule.advanceUntilIdle()

        assertEquals(MenuScreenState.LoggedOut, viewModel.state.value)
    }

    @Test
    fun `logout sets state to LoggedOut`() = runTest {
        coEvery { mockUserRepo.logoutUser() } returns true
        coEvery { mockUserRepo.getUserInfo() } returns null
        val viewModel = MenuScreenViewModel(mockUserRepo)

        viewModel.logout()
        dispatcherRule.advanceUntilIdle()

        assertEquals(MenuScreenState.LoggedOut, viewModel.state.value)
    }

    @Test
    fun `toggleMoreOptions toggles showMore`() {
        val viewModel = MenuScreenViewModel(mockUserRepo)

        assertFalse(viewModel.showMore)
        viewModel.toggleMoreOptions()
        assertTrue(viewModel.showMore)
        viewModel.toggleMoreOptions()
        assertFalse(viewModel.showMore)
    }
}