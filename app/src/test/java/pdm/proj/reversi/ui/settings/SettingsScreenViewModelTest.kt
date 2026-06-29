package pdm.proj.reversi.ui.settings

import android.util.Log
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import pdm.proj.reversi.comms.UserRepo
import pdm.proj.reversi.domain.user.User
import pdm.proj.reversi.utils.MockMainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsScreenViewModelTest {

    @get:Rule
    val dispatcherRule = MockMainDispatcherRule()

    private lateinit var userRepo: UserRepo
    private lateinit var viewModel: SettingsScreenViewModel

    @Before
    fun setUp() {
        userRepo = mockk()
        viewModel = SettingsScreenViewModel(userRepo)

        // Mock the Log class
        mockkStatic(Log::class)
        every { Log.v(any(), any()) } returns 0
    }

    @Test
    fun `updateTheme updates the selected theme`() {
        viewModel.updateTheme("Dark")

        assertEquals("Dark", ThemeManager.selectedTheme)
    }

    @Test
    fun `updateUsername updates the username`() = runTest {
        val user = User("testUser")
        val userId = "testUserId"
        coEvery { userRepo.getUserId() } returns userId
        coEvery { userRepo.getUserById(userId) } returns user
        coEvery { userRepo.updateUserInfo(any()) } returns true

        viewModel.updateUsername("newUsername")
        dispatcherRule.advanceUntilIdle()

        coVerify { userRepo.updateUserInfo(user.copy(info = user.info.copy(username = "newUsername"))) }
    }

    @Test
    fun `updateUsername does nothing if user is null`() = runTest {
        val userId = "testUserId"
        coEvery { userRepo.getUserId() } returns userId
        coEvery { userRepo.getUserById(userId) } returns null

        viewModel.updateUsername("newUsername")
        dispatcherRule.advanceUntilIdle()

        coVerify(exactly = 0) { userRepo.updateUserInfo(any()) }
    }
}