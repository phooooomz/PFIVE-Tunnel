package com.example

import com.example.data.DefaultTunnelData
import com.example.data.PersistedTunnelState
import com.example.data.RoutingMode
import com.example.data.RuleAction
import com.example.data.SelectionMode
import com.example.data.ServerFilter
import com.example.data.ServerNode
import com.example.data.ServerValidationResult
import com.example.data.TunnelRule
import com.example.data.TunnelSettings
import com.example.data.TunnelStore
import com.example.data.TunnelValidators
import com.example.data.ValidationResult
import com.example.ui.TunnelUiState
import com.example.ui.TunnelViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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

private class FakeTunnelStore(
    initialState: PersistedTunnelState = PersistedTunnelState(),
    private val probeHandler: suspend (ServerNode) -> Int? = { null },
) : TunnelStore {
    private val _stateFlow = MutableStateFlow(initialState)
    override val stateFlow: Flow<PersistedTunnelState> = _stateFlow.asStateFlow()

    override suspend fun setSelectedServerId(id: String) {
        _stateFlow.value = _stateFlow.value.copy(selectedServerId = id)
    }

    override suspend fun setSelectionMode(mode: SelectionMode) {
        _stateFlow.value = _stateFlow.value.copy(selectionMode = mode)
    }

    override suspend fun setRoutingMode(mode: RoutingMode) {
        _stateFlow.value = _stateFlow.value.copy(routingMode = mode)
    }

    override suspend fun saveServers(servers: List<ServerNode>) {
        _stateFlow.value = _stateFlow.value.copy(servers = servers)
    }

    override suspend fun saveRules(rules: List<TunnelRule>) {
        _stateFlow.value = _stateFlow.value.copy(rules = rules)
    }

    override suspend fun saveSettings(settings: TunnelSettings) {
        _stateFlow.value = _stateFlow.value.copy(settings = settings)
    }

    override suspend fun resetAll() {
        _stateFlow.value = PersistedTunnelState()
    }

    override suspend fun measureServerLatency(node: ServerNode): Int? {
        return probeHandler(node)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TunnelViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state starts disconnected with 00_00_00 and toggles cleanly`() = runTest(testDispatcher) {
        val viewModel = TunnelViewModel(FakeTunnelStore(), startTicker = false)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isConnected)
        assertEquals("00:00:00", viewModel.uiState.value.formattedTimer)
        assertEquals("--", viewModel.uiState.value.formattedAvgPing)

        viewModel.toggleConnection()
        assertTrue(viewModel.uiState.value.isConnected)
        assertEquals("ไม่ได้ตั้งค่า", viewModel.uiState.value.formattedAvgPing)

        viewModel.toggleConnection()
        assertFalse(viewModel.uiState.value.isConnected)
        assertEquals("00:00:00", viewModel.uiState.value.formattedTimer)
    }

    @Test
    fun `selectServer updates selectedServerId and switches mode to MANUAL`() = runTest(testDispatcher) {
        val viewModel = TunnelViewModel(FakeTunnelStore(), startTicker = false)
        advanceUntilIdle()

        assertEquals(SelectionMode.AUTO, viewModel.uiState.value.selectionMode)
        viewModel.selectServer("sg-02")
        advanceUntilIdle()

        assertEquals("sg-02", viewModel.uiState.value.selectedServerId)
        assertEquals(SelectionMode.MANUAL, viewModel.uiState.value.selectionMode)
    }

    @Test
    fun `cycleSelectionMode switches to AUTO and picks fastest reachable server`() = runTest(testDispatcher) {
        val customServers = listOf(
            ServerNode(id = "s1", code = "HK", name = "HK 1", protocol = "VLESS", host = "1.1.1.1", pingMs = 120),
            ServerNode(id = "s2", code = "SG", name = "SG 2", protocol = "Hysteria2", host = "8.8.8.8", pingMs = 35),
            ServerNode(id = "s3", code = "JP", name = "JP 3", protocol = "Trojan", host = "", pingMs = null),
        )
        val store = FakeTunnelStore(
            PersistedTunnelState(
                selectedServerId = "s1",
                selectionMode = SelectionMode.MANUAL,
                servers = customServers,
            ),
        )
        val viewModel = TunnelViewModel(store, startTicker = false)
        advanceUntilIdle()

        viewModel.cycleSelectionMode()
        advanceUntilIdle()

        assertEquals(SelectionMode.AUTO, viewModel.uiState.value.selectionMode)
        assertEquals("s2", viewModel.uiState.value.selectedServerId)

        viewModel.cycleSelectionMode()
        advanceUntilIdle()
        assertEquals(SelectionMode.MANUAL, viewModel.uiState.value.selectionMode)
    }

    @Test
    fun `testAllPings does not overwrite server added while ping test is running`() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        val initialServers = listOf(
            ServerNode(id = "s1", code = "HK", name = "HK 1", protocol = "VLESS", host = "1.1.1.1", port = 443),
            ServerNode(id = "s2", code = "US", name = "US 2", protocol = "Trojan", host = "203.0.113.1", port = 443),
            ServerNode(id = "s3", code = "JP", name = "JP 3", protocol = "Shadowsocks", host = ""),
        )
        val store = FakeTunnelStore(
            PersistedTunnelState(selectedServerId = "s1", servers = initialServers),
            probeHandler = { node ->
                if (node.id == "s1") {
                    gate.await()
                    42
                } else if (node.id == "s2") {
                    null
                } else if (node.host == "9.9.9.9") {
                    28
                } else {
                    null
                }
            },
        )
        val viewModel = TunnelViewModel(store, startTicker = false)
        advanceUntilIdle()

        viewModel.testAllPings()
        testScheduler.runCurrent()
        assertTrue(viewModel.uiState.value.isTestingPing)

        val addError = viewModel.addServer("TH", "Bangkok 01", "VLESS · Reality", "9.9.9.9", "443")
        assertNull(addError)

        gate.complete(Unit)
        advanceUntilIdle()

        val servers = viewModel.uiState.value.servers
        assertEquals(4, servers.size)
        assertTrue(servers.any { it.name == "Bangkok 01" && it.host == "9.9.9.9" })
        assertEquals("42 ms", servers.first { it.id == "s1" }.pingLabel)
        assertEquals("timeout", servers.first { it.id == "s2" }.pingLabel)
        assertEquals("ไม่ได้ตั้งค่า", servers.first { it.id == "s3" }.pingLabel)
        assertFalse(viewModel.uiState.value.isTestingPing)
    }

    @Test
    fun `filteredServers applies search query and protocol filters accurately`() {
        val state = TunnelUiState(servers = DefaultTunnelData.servers)

        assertEquals(4, state.filteredServers.size)

        val fastOnly = state.copy(serverFilter = ServerFilter.FAST).filteredServers
        assertEquals(listOf("hk-01", "sg-02"), fastOnly.map { it.id })

        val realityOnly = state.copy(serverFilter = ServerFilter.REALITY).filteredServers
        assertEquals(listOf("hk-01"), realityOnly.map { it.id })

        val searchByName = state.copy(searchQuery = "  tokyo ").filteredServers
        assertEquals(listOf("jp-03"), searchByName.map { it.id })

        val searchByCode = state.copy(searchQuery = "sg").filteredServers
        assertEquals(listOf("sg-02"), searchByCode.map { it.id })

        val combinedMismatch = state.copy(
            serverFilter = ServerFilter.REALITY,
            searchQuery = "Tokyo",
        ).filteredServers
        assertTrue(combinedMismatch.isEmpty())
    }

    @Test
    fun `rule pattern validation accepts valid domain and CIDR and rejects invalid input`() {
        assertTrue(TunnelValidators.validateRulePattern("example.com") is ValidationResult.Valid)
        assertTrue(TunnelValidators.validateRulePattern("sub.domain.co.th") is ValidationResult.Valid)
        assertTrue(TunnelValidators.validateRulePattern("*.example.com") is ValidationResult.Valid)
        assertTrue(TunnelValidators.validateRulePattern("10.0.0.0/8") is ValidationResult.Valid)
        assertTrue(TunnelValidators.validateRulePattern("192.168.1.0/24") is ValidationResult.Valid)
        assertTrue(TunnelValidators.validateRulePattern("fc00::/7") is ValidationResult.Valid)

        assertTrue(TunnelValidators.validateRulePattern("") is ValidationResult.Error)
        assertTrue(TunnelValidators.validateRulePattern("bad domain.com") is ValidationResult.Error)
        assertTrue(TunnelValidators.validateRulePattern("10.0.0.0/33") is ValidationResult.Error)
        assertTrue(TunnelValidators.validateRulePattern("999.1.1.1/24") is ValidationResult.Error)
        assertTrue(TunnelValidators.validateRulePattern("notadomain") is ValidationResult.Error)
    }

    @Test
    fun `addCustomRule returns Thai error on invalid input and persists valid rule`() = runTest(testDispatcher) {
        val viewModel = TunnelViewModel(FakeTunnelStore(), startTicker = false)
        advanceUntilIdle()

        val error = viewModel.addCustomRule("invalid_rule", RuleAction.BLOCK)
        assertNotNull(error)
        assertEquals(0, viewModel.uiState.value.customRules.size)

        val ok = viewModel.addCustomRule("10.0.0.0/8", RuleAction.DIRECT)
        assertNull(ok)
        assertEquals(1, viewModel.uiState.value.customRules.size)
        assertEquals("10.0.0.0/8", viewModel.uiState.value.customRules.first().title)
    }

    @Test
    fun `server input validation checks non-blank host and port range 1 to 65535`() = runTest(testDispatcher) {
        assertTrue(
            TunnelValidators.validateServerInput("TH", "Bangkok", "VLESS", "1.1.1.1", "443")
                is ServerValidationResult.Valid,
        )
        assertTrue(
            TunnelValidators.validateServerInput("TH", "Bangkok", "VLESS", "1.1.1.1", "1")
                is ServerValidationResult.Valid,
        )
        assertTrue(
            TunnelValidators.validateServerInput("TH", "Bangkok", "VLESS", "1.1.1.1", "65535")
                is ServerValidationResult.Valid,
        )

        assertTrue(
            TunnelValidators.validateServerInput("TH", "", "VLESS", "1.1.1.1", "443")
                is ServerValidationResult.Error,
        )
        assertTrue(
            TunnelValidators.validateServerInput("TH", "Bangkok", "VLESS", "", "443")
                is ServerValidationResult.Error,
        )
        assertTrue(
            TunnelValidators.validateServerInput("TH", "Bangkok", "VLESS", "1.1.1.1", "0")
                is ServerValidationResult.Error,
        )
        assertTrue(
            TunnelValidators.validateServerInput("TH", "Bangkok", "VLESS", "1.1.1.1", "65536")
                is ServerValidationResult.Error,
        )

        val viewModel = TunnelViewModel(FakeTunnelStore(), startTicker = false)
        advanceUntilIdle()
        assertNotNull(viewModel.addServer("TH", "Bangkok", "VLESS", "", "443"))
        assertNotNull(viewModel.addServer("TH", "Bangkok", "VLESS", "1.1.1.1", "70000"))
    }
}
