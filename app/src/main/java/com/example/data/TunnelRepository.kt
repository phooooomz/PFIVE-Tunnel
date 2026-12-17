package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt

private val Context.tunnelDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pfive_tunnel_prefs"
)

data class PersistedTunnelState(
    val selectedServerId: String = "hk-01",
    val selectionMode: SelectionMode = SelectionMode.AUTO,
    val routingMode: RoutingMode = RoutingMode.RULE,
    val servers: List<ServerNode> = DefaultTunnelData.servers,
    val rules: List<TunnelRule> = DefaultTunnelData.rules,
    val settings: TunnelSettings = TunnelSettings(),
)

interface TunnelStore {
    val stateFlow: Flow<PersistedTunnelState>
    suspend fun setSelectedServerId(id: String)
    suspend fun setSelectionMode(mode: SelectionMode)
    suspend fun setRoutingMode(mode: RoutingMode)
    suspend fun saveServers(servers: List<ServerNode>)
    suspend fun saveRules(rules: List<TunnelRule>)
    suspend fun saveSettings(settings: TunnelSettings)
    suspend fun resetAll()
    suspend fun measureServerLatency(node: ServerNode): Int?
}

class TunnelRepository(private val context: Context) : TunnelStore {
    private val moshi = Moshi.Builder().build()
    private val serverListType = Types.newParameterizedType(List::class.java, ServerNode::class.java)
    private val serverListAdapter = moshi.adapter<List<ServerNode>>(serverListType)
    private val ruleListType = Types.newParameterizedType(List::class.java, TunnelRule::class.java)
    private val ruleListAdapter = moshi.adapter<List<TunnelRule>>(ruleListType)
    private val settingsAdapter = moshi.adapter(TunnelSettings::class.java)

    private object Keys {
        val SELECTED_SERVER_ID = stringPreferencesKey("selected_server_id")
        val SELECTION_MODE = stringPreferencesKey("selection_mode")
        val ROUTING_MODE = stringPreferencesKey("routing_mode")
        val SERVERS_JSON = stringPreferencesKey("servers_json")
        val RULES_JSON = stringPreferencesKey("rules_json")
        val SETTINGS_JSON = stringPreferencesKey("settings_json")
    }

    override val stateFlow: Flow<PersistedTunnelState> = context.tunnelDataStore.data.map { prefs ->
        val servers = prefs[Keys.SERVERS_JSON]?.let { json ->
            runCatching { serverListAdapter.fromJson(json) }.getOrNull()
        }?.takeIf { it.isNotEmpty() } ?: DefaultTunnelData.servers

        val rules = prefs[Keys.RULES_JSON]?.let { json ->
            runCatching { ruleListAdapter.fromJson(json) }.getOrNull()
        }?.takeIf { it.isNotEmpty() } ?: DefaultTunnelData.rules

        val settings = prefs[Keys.SETTINGS_JSON]?.let { json ->
            runCatching { settingsAdapter.fromJson(json) }.getOrNull()
        } ?: TunnelSettings()

        val selectedId = prefs[Keys.SELECTED_SERVER_ID]
            ?.takeIf { id -> servers.any { it.id == id } }
            ?: servers.first().id

        val selectionMode = prefs[Keys.SELECTION_MODE]
            ?.let { name -> runCatching { SelectionMode.valueOf(name) }.getOrNull() }
            ?: SelectionMode.AUTO

        val routingMode = prefs[Keys.ROUTING_MODE]
            ?.let { name -> runCatching { RoutingMode.valueOf(name) }.getOrNull() }
            ?: RoutingMode.RULE

        PersistedTunnelState(
            selectedServerId = selectedId,
            selectionMode = selectionMode,
            routingMode = routingMode,
            servers = servers,
            rules = rules,
            settings = settings,
        )
    }

    override suspend fun setSelectedServerId(id: String) {
        context.tunnelDataStore.edit { it[Keys.SELECTED_SERVER_ID] = id }
    }

    override suspend fun setSelectionMode(mode: SelectionMode) {
        context.tunnelDataStore.edit { it[Keys.SELECTION_MODE] = mode.name }
    }

    override suspend fun setRoutingMode(mode: RoutingMode) {
        context.tunnelDataStore.edit { it[Keys.ROUTING_MODE] = mode.name }
    }

    override suspend fun saveServers(servers: List<ServerNode>) {
        val json = serverListAdapter.toJson(servers)
        context.tunnelDataStore.edit { it[Keys.SERVERS_JSON] = json }
    }

    override suspend fun saveRules(rules: List<TunnelRule>) {
        val json = ruleListAdapter.toJson(rules)
        context.tunnelDataStore.edit { it[Keys.RULES_JSON] = json }
    }

    override suspend fun saveSettings(settings: TunnelSettings) {
        val json = settingsAdapter.toJson(settings)
        context.tunnelDataStore.edit { it[Keys.SETTINGS_JSON] = json }
    }

    override suspend fun resetAll() {
        context.tunnelDataStore.edit { it.clear() }
    }

    override suspend fun measureServerLatency(node: ServerNode): Int? = withContext(Dispatchers.IO) {
        if (node.host.isBlank()) {
            return@withContext null
        }
        runCatching {
            val start = System.nanoTime()
            Socket().use { socket ->
                socket.connect(InetSocketAddress(node.host, node.port), 1500)
            }
            val elapsedMs = ((System.nanoTime() - start) / 1_000_000.0).roundToInt()
            elapsedMs.coerceAtLeast(1)
        }.getOrNull()
    }
}
