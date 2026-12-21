package com.example.sistempelaporankeracunanmbg.ui.admin_area.login

import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.RegionalMonitoringSummary
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminLoginViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeAdminAuthRepository(
        initialSession: AdminSession? = null,
        var loginResult: AppResult<AdminSession> = AppResult.Error(AppError.InvalidCredentials()),
    ) : AdminRepository {
        val sessionState = MutableStateFlow(initialSession)
        var loginCallCount = 0
        override val sessionFlow: Flow<AdminSession?> = sessionState

        override suspend fun login(username: String, password: String): AppResult<AdminSession> {
            loginCallCount++
            if (loginResult is AppResult.Success) {
                sessionState.value = (loginResult as AppResult.Success).data
            }
            return loginResult
        }

        override suspend fun logout(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun getReports(): AppResult<List<AdminReport>> = AppResult.Success(emptyList())
        override suspend fun updateReportStatus(reportId: Long, targetStatus: ReportStatus): AppResult<AdminReport> =
            AppResult.Error(AppError.NotFound())
        override suspend fun getRegionalMonitoring(): AppResult<RegionalMonitoringSummary> =
            AppResult.Success(RegionalMonitoringSummary("", emptyList()))
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `blank credentials trigger inline errors and shake without hitting repository`() = runTest {
        val repo = FakeAdminAuthRepository()
        val vm = AdminLoginViewModel(repo)

        vm.onUsernameChanged("   ")
        vm.onPasswordChanged("")
        vm.submitLogin()

        val state = vm.uiState.value
        assertEquals(0, repo.loginCallCount)
        assertNotNull(state.usernameError)
        assertNotNull(state.passwordError)
        assertTrue(state.shakeTrigger >= 1)
    }

    @Test
    fun `invalid credentials surface uniform Indonesian error and do not emit navigation`() = runTest {
        val repo = FakeAdminAuthRepository(
            loginResult = AppResult.Error(AppError.InvalidCredentials("Username atau kata sandi salah.")),
        )
        val vm = AdminLoginViewModel(repo)
        val receivedEvents = mutableListOf<AdminLoginEvent>()
        val collectJob = launch(testDispatcher) { vm.events.collect { receivedEvents.add(it) } }

        vm.onUsernameChanged("admin")
        vm.onPasswordChanged("salah")
        vm.submitLogin()

        val state = vm.uiState.value
        assertEquals(1, repo.loginCallCount)
        assertFalse(state.isSubmitting)
        assertEquals("Username atau kata sandi salah.", state.authErrorMessage)
        assertTrue(receivedEvents.isEmpty())
        collectJob.cancel()
    }

    @Test
    fun `valid login clears password in UI state and emits NavigateToAdminArea`() = runTest {
        val session = AdminSession(
            token = "jwt-123",
            adminId = 1L,
            username = "admin",
            expiresInSeconds = 28800L,
        )
        val repo = FakeAdminAuthRepository(loginResult = AppResult.Success(session))
        val vm = AdminLoginViewModel(repo)

        vm.onUsernameChanged("admin")
        vm.onPasswordChanged("AdminMBG2026!")
        vm.submitLogin()

        val event = vm.events.first()
        assertEquals(AdminLoginEvent.NavigateToAdminArea, event)
        assertEquals("", vm.uiState.value.password)
        assertNull(vm.uiState.value.authErrorMessage)
    }

    @Test
    fun `existing saved session immediately emits NavigateToAdminArea`() = runTest {
        val existing = AdminSession("jwt-existing", 1L, "admin", 28800L)
        val repo = FakeAdminAuthRepository(initialSession = existing)
        val vm = AdminLoginViewModel(repo)

        assertEquals(AdminLoginEvent.NavigateToAdminArea, vm.events.first())
    }
}
