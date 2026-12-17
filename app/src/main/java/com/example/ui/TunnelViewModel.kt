package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultTunnelData
import com.example.data.DnsPreset
import com.example.data.RuleAction
import com.example.data.RoutingMode
import com.example.data.SelectionMode
import com.example.data.ServerFilter
import com.example.data.ServerNode
import com.example.data.TunnelDestination
import com.example.data.TunnelRepository
import com.example.data.TunnelRule
import com.example.data.TunnelSettings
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
import kotlin.math.roundToInt
import kotlin.random.Random

data class TunnelUiState(
    val currentTab: TunnelDestination = TunnelDestination.HOME,
    val isConnected: Boolean = true,
    val elapsedSeconds: Long = 42 * 60 + 17L,
    val downloadSpeedMBps: Double = 12.4,
    val uploadSpeedMBps: Double = 1.2,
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
                ServerFilter.FAST -> node.isFast || (node.pingMs != null && node.pingMs <= 80)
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
        get() = if (isConnected) {
            String.format(Locale.US, "%.1f MB/s", downloadSpeedMBps)
        } else {
            "0.0 MB/s"
        }

    val formattedUpload: String
        get() = if (isConnected) {
            String.format(Locale.US, "%.1f MB/s", uploadSpeedMBps)
        } else {
            "0.0 MB/s"
        }

    val formattedAvgPing: String
        get() = if (isConnected) {
            selectedServer.pingMs?.let { "$it ms" } ?: "timeout"
        } else {
            "--"
        }
}

class TunnelViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TunnelRepository(application.applicationContext)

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
        startStatsTicker()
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
                        val nextDownload = (state.downloadSpeedMBps + Random.nextDouble(-0.9, 0.9))
                            .coerceIn(8.2, 18.6)
                        val nextUpload = (state.uploadSpeedMBps + Random.nextDouble(-0.2, 0.2))
                            .coerceIn(0.6, 2.8)
                        state.copy(
                            elapsedSeconds = state.elapsedSeconds + 1L,
                            downloadSpeedMBps = (nextDownload * 10).roundToInt() / 10.0,
                            uploadSpeedMBps = (nextUpload * 10).roundToInt() / 10.0,
                        )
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
                elapsedSeconds = if (nextConnected) 0L else 0L,
                downloadSpeedMBps = if (nextConnected) 12.4 else 0.0,
                uploadSpeedMBps = if (nextConnected) 1.2 else 0.0,
            )
        }
    }

    fun cycleSelectionMode() {
        val current = _uiState.value.selectionMode
        val next = if (current == SelectionMode.AUTO) SelectionMode.MANUAL else SelectionMode.AUTO
        val fastestId = if (next == SelectionMode.AUTO) {
            _uiState.value.servers
                .filter { it.pingMs != null }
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
            val currentServers = _uiState.value.servers
            delay(650L)
            val updated = currentServers.map { node ->
                async {
                    val latency = repository.measureServerLatency(node)
                    node.copy(pingMs = latency)
                }
            }.awaitAll()
            val fastestId = if (_uiState.value.selectionMode == SelectionMode.AUTO) {
                updated
                    .filter { it.pingMs != null }
                    .minByOrNull { it.pingMs ?: Int.MAX_VALUE }
                    ?.id
            } else null
            _uiState.update { state ->
                state.copy(
                    servers = updated,
                    selectedServerId = fastestId ?: state.selectedServerId,
                    isTestingPing = false,
                )
            }
            repository.saveServers(updated)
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
        port: Int,
    ) {
        val cleanCode = code.trim().uppercase(Locale.US).take(3).ifBlank { "NV" }
        val cleanName = name.trim().ifBlank { return }
        val cleanProto = protocol.trim().ifBlank { "VLESS · Reality" }
        val newServer = ServerNode(
            id = "custom-${System.currentTimeMillis()}",
            code = cleanCode,
            name = cleanName,
            protocol = cleanProto,
            subDetail = if (host.isNotBlank()) "${host.trim()}:$port" else "กำหนดเอง",
            host = host.trim(),
            port = port,
            pingMs = if (host.isBlank()) 54 else null,
            isFast = host.isBlank(),
            isReality = cleanProto.contains("Reality", ignoreCase = true),
            isCustom = true,
        )
        val updated = _uiState.value.servers + newServer
        _uiState.update {
            it.copy(
                servers = updated,
                selectedServerId = newServer.id,
            )
        }
        viewModelScope.launch {
            repository.saveServers(updated)
            repository.setSelectedServerId(newServer.id)
            if (newServer.host.isNotBlank()) {
                val latency = repository.measureServerLatency(newServer)
                val withPing = updated.map { if (it.id == newServer.id) it.copy(pingMs = latency) else it }
                _uiState.update { it.copy(servers = withPing) }
                repository.saveServers(withPing)
            }
        }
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

    fun addCustomRule(pattern: String, action: RuleAction) {
        val cleanPattern = pattern.trim()
        if (cleanPattern.isBlank()) return
        val badge = when {
            cleanPattern.any { it.isDigit() } && cleanPattern.contains(".") -> "IP"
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
            id = "custom-rule-${System.currentTimeMillis()}",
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
