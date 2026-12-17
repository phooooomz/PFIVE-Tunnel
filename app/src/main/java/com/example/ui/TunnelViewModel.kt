package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultTunnelData
import com.example.data.DnsPreset
import com.example.data.RoutingMode
import com.example.data.RuleAction
import com.example.data.SelectionMode
import com.example.data.ServerFilter
import com.example.data.ServerNode
import com.example.data.ServerValidationResult
import com.example.data.TunnelDestination
import com.example.data.TunnelRule
import com.example.data.TunnelSettings
import com.example.data.TunnelStore
import com.example.data.TunnelValidators
import com.example.data.ValidationResult
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class TunnelUiState(
    val currentTab: TunnelDestination = TunnelDestination.HOME,
    val isConnected: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val downloadSpeedMBps: Double = 0.0,
    val uploadSpeedMBps: Double = 0.0,
    val isTestingPing: Boolean = false,
    val searchQuery: String = "",
    val serverFilter: ServerFilter = ServerFilter.ALL,
    val selectedServerId: String = "hk-01",
    val selectionMode: SelectionMode = SelectionMode.AUTO,
    val routingMode: RoutingMode = RoutingMode.RULE,
    val servers: List<ServerNode> = DefaultTunnelData.servers,
    val rules: List<TunnelRule> = DefaultTunnelData.rules,
    val settings: TunnelSettings = TunnelSettings(),
) {
    val selectedServer: ServerNode
        get() = servers.firstOrNull { it.id == selectedServerId } ?: servers.first()

    val homeServers: List<ServerNode>
        get() = servers.take(4)

    val filteredServers: List<ServerNode>
        get() = servers.filter { node ->
            val matchesFilter = when (serverFilter) {
                ServerFilter.ALL -> true
                ServerFilter.FAST -> node.isFast || (node.host.isNotBlank() && node.pingMs != null && node.pingMs <= 80)
                ServerFilter.REALITY -> node.isReality
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                node.name.contains(q, ignoreCase = true) ||
                node.code.contains(q, ignoreCase = true) ||
                node.protocol.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }

    val builtInRules: List<TunnelRule>
        get() = rules.filter { !it.isCustom }

    val customRules: List<TunnelRule>
        get() = rules.filter { it.isCustom }

    val formattedTimer: String
        get() {
            val h = elapsedSeconds / 3600
            val m = (elapsedSeconds % 3600) / 60
            val s = elapsedSeconds % 60
            return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        }

    val formattedDownload: String
        get() = String.format(Locale.US, "%.1f MB/s", if (isConnected) downloadSpeedMBps else 0.0)

    val formattedUpload: String
        get() = String.format(Locale.US, "%.1f MB/s", if (isConnected) uploadSpeedMBps else 0.0)

    val formattedAvgPing: String
        get() = when {
            !isConnected -> "--"
            selectedServer.host.isBlank() -> "ไม่ได้ตั้งค่า"
            selectedServer.pingMs != null -> "${selectedServer.pingMs} ms"
            selectedServer.lastProbeFailed -> "timeout"
            else -> "--"
        }
}

class TunnelViewModel(
    private val repository: TunnelStore,
    startTicker: Boolean = true,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TunnelUiState())
    val uiState: StateFlow<TunnelUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var initialAutoConnectApplied = false

    init {
        viewModelScope.launch {
            repository.stateFlow.collect { persisted ->
                _uiState.update { state ->
                    val shouldApplyAutoConnect = !initialAutoConnectApplied
                    initialAutoConnectApplied = true
                    state.copy(
                        selectedServerId = persisted.selectedServerId,
                        selectionMode = persisted.selectionMode,
                        routingMode = persisted.routingMode,
                        servers = persisted.servers,
                        rules = persisted.rules,
                        settings = persisted.settings,
                        isConnected = if (shouldApplyAutoConnect) persisted.settings.autoConnect else state.isConnected,
                    )
                }
            }
        }
        if (startTicker) {
            startStatsTicker()
        }
    }

    private fun startStatsTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.isConnected) {
                        state
                    } else {
                        state.copy(elapsedSeconds = state.elapsedSeconds + 1L)
                    }
                }
            }
        }
    }

    fun navigateTo(destination: TunnelDestination) {
        _uiState.update { it.copy(currentTab = destination) }
    }

    fun toggleConnection() {
        _uiState.update { state ->
            val nextConnected = !state.isConnected
            state.copy(
                isConnected = nextConnected,
                elapsedSeconds = 0L,
                downloadSpeedMBps = 0.0,
                uploadSpeedMBps = 0.0,
            )
        }
    }

    fun cycleSelectionMode() {
        val current = _uiState.value.selectionMode
        val next = if (current == SelectionMode.AUTO) SelectionMode.MANUAL else SelectionMode.AUTO
        val fastestId = if (next == SelectionMode.AUTO) {
            _uiState.value.servers
                .filter { it.host.isNotBlank() && it.pingMs != null }
                .minByOrNull { it.pingMs ?: Int.MAX_VALUE }
                ?.id
        } else null

        _uiState.update { state ->
            state.copy(
                selectionMode = next,
                selectedServerId = fastestId ?: state.selectedServerId,
            )
        }
        viewModelScope.launch {
            repository.setSelectionMode(next)
            if (fastestId != null) {
                repository.setSelectedServerId(fastestId)
            }
        }
    }

    fun selectServer(serverId: String) {
        _uiState.update {
            it.copy(
                selectedServerId = serverId,
                selectionMode = SelectionMode.MANUAL,
            )
        }
        viewModelScope.launch {
            repository.setSelectedServerId(serverId)
            repository.setSelectionMode(SelectionMode.MANUAL)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setServerFilter(filter: ServerFilter) {
        _uiState.update { it.copy(serverFilter = filter) }
    }

    fun testAllPings() {
        if (_uiState.value.isTestingPing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingPing = true) }
            val snapshot = _uiState.value.servers
            val probeResultsById = snapshot.map { node ->
                async {
                    node.id to repository.measureServerLatency(node)
                }
            }.awaitAll().toMap()

            var mergedServers: List<ServerNode> = emptyList()
            var fastestId: String? = null
            _uiState.update { state ->
                mergedServers = state.servers.map { latestNode ->
                    if (probeResultsById.containsKey(latestNode.id)) {
                        val latency = probeResultsById[latestNode.id]
                        latestNode.copy(
                            pingMs = latency,
                            lastProbeFailed = latestNode.host.isNotBlank() && latency == null,
                        )
                    } else {
                        latestNode
                    }
                }
                fastestId = if (state.selectionMode == SelectionMode.AUTO) {
                    mergedServers
                        .filter { it.host.isNotBlank() && it.pingMs != null }
                        .minByOrNull { it.pingMs ?: Int.MAX_VALUE }
                        ?.id
                } else null
                state.copy(
                    servers = mergedServers,
                    selectedServerId = fastestId ?: state.selectedServerId,
                    isTestingPing = false,
                )
            }
            repository.saveServers(mergedServers)
            if (fastestId != null) {
                repository.setSelectedServerId(fastestId)
            }
        }
    }

    fun addServer(
        code: String,
        name: String,
        protocol: String,
        host: String,
        portText: String,
    ): String? {
        val validated = when (
            val result = TunnelValidators.validateServerInput(code, name, protocol, host, portText)
        ) {
            is ServerValidationResult.Error -> return result.message
            is ServerValidationResult.Valid -> result.value
        }

        val newServer = ServerNode(
            id = "custom-${System.currentTimeMillis()}-${_uiState.value.servers.size}",
            code = validated.code,
            name = validated.name,
            protocol = validated.protocol,
            subDetail = "${validated.host}:${validated.port}",
            host = validated.host,
            port = validated.port,
            pingMs = null,
            lastProbeFailed = false,
            isFast = false,
            isReality = validated.protocol.contains("Reality", ignoreCase = true),
            isCustom = true,
        )
        var latestServers: List<ServerNode> = emptyList()
        _uiState.update { state ->
            latestServers = state.servers + newServer
            state.copy(
                servers = latestServers,
                selectedServerId = newServer.id,
                selectionMode = SelectionMode.MANUAL,
            )
        }
        viewModelScope.launch {
            repository.saveServers(latestServers)
            repository.setSelectedServerId(newServer.id)
            repository.setSelectionMode(SelectionMode.MANUAL)
            val latency = repository.measureServerLatency(newServer)
            var updatedAfterProbe: List<ServerNode> = emptyList()
            _uiState.update { state ->
                updatedAfterProbe = state.servers.map { node ->
                    if (node.id == newServer.id) {
                        node.copy(
                            pingMs = latency,
                            lastProbeFailed = latency == null,
                        )
                    } else {
                        node
                    }
                }
                state.copy(servers = updatedAfterProbe)
            }
            repository.saveServers(updatedAfterProbe)
        }
        return null
    }

    fun deleteServer(serverId: String) {
        val current = _uiState.value.servers
        if (current.size <= 1) return
        val updated = current.filterNot { it.id == serverId }
        val nextSelectedId = if (_uiState.value.selectedServerId == serverId) {
            updated.first().id
        } else {
            _uiState.value.selectedServerId
        }
        _uiState.update {
            it.copy(
                servers = updated,
                selectedServerId = nextSelectedId,
            )
        }
        viewModelScope.launch {
            repository.saveServers(updated)
            repository.setSelectedServerId(nextSelectedId)
        }
    }

    fun setRoutingMode(mode: RoutingMode) {
        _uiState.update { it.copy(routingMode = mode) }
        viewModelScope.launch {
            repository.setRoutingMode(mode)
        }
    }

    fun toggleRule(ruleId: String) {
        val updated = _uiState.value.rules.map { rule ->
            if (rule.id == ruleId) rule.copy(enabled = !rule.enabled) else rule
        }
        _uiState.update { it.copy(rules = updated) }
        viewModelScope.launch {
            repository.saveRules(updated)
        }
    }

    fun addCustomRule(pattern: String, action: RuleAction): String? {
        val cleanPattern = pattern.trim()
        when (val result = TunnelValidators.validateRulePattern(cleanPattern)) {
            is ValidationResult.Error -> return result.message
            ValidationResult.Valid -> Unit
        }
        val badge = when {
            cleanPattern.any { it.isDigit() } && (cleanPattern.contains('.') || cleanPattern.contains(':')) -> "IP"
            action == RuleAction.BLOCK -> "BK"
            action == RuleAction.DIRECT -> "D"
            else -> "PX"
        }
        val actionDesc = when (action) {
            RuleAction.DIRECT -> "ผ่านทางตรง"
            RuleAction.PROXY -> "ผ่านเซิร์ฟเวอร์ที่เลือก"
            RuleAction.BLOCK -> "ปฏิเสธการเชื่อมต่อ"
        }
        val newRule = TunnelRule(
            id = "custom-rule-${System.currentTimeMillis()}-${_uiState.value.rules.size}",
            badge = badge,
            title = cleanPattern,
            subtitle = "$cleanPattern · $actionDesc",
            action = action,
            enabled = true,
            isCustom = true,
        )
        val updated = _uiState.value.rules + newRule
        _uiState.update { it.copy(rules = updated) }
        viewModelScope.launch {
            repository.saveRules(updated)
        }
        return null
    }

    fun deleteRule(ruleId: String) {
        val updated = _uiState.value.rules.filterNot { it.id == ruleId }
        _uiState.update { it.copy(rules = updated) }
        viewModelScope.launch {
            repository.saveRules(updated)
        }
    }

    fun updateSettings(transform: (TunnelSettings) -> TunnelSettings) {
        val updated = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch {
            repository.saveSettings(updated)
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        updateSettings { it.copy(themePreference = preference) }
    }

    fun setDnsPreset(preset: DnsPreset) {
        updateSettings { it.copy(dnsPreset = preset) }
    }

    fun resetDefaults() {
        _uiState.update {
            it.copy(
                selectedServerId = "hk-01",
                selectionMode = SelectionMode.AUTO,
                routingMode = RoutingMode.RULE,
                servers = DefaultTunnelData.servers,
                rules = DefaultTunnelData.rules,
                settings = TunnelSettings(),
            )
        }
        viewModelScope.launch {
            repository.resetAll()
        }
    }
}
