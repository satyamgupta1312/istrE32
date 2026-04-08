package com.istre3.app.data.remote

import com.istre3.app.data.repository.TokenStore
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class SocketEvent(val event: String, val data: JSONObject)

@Singleton
class SocketManager @Inject constructor(
    private val tokenStore: TokenStore,
) {
    private var socket: Socket? = null

    private val _events = MutableSharedFlow<SocketEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    fun connect(baseUrl: String) {
        if (socket?.connected() == true) return
        val token = tokenStore.accessToken ?: return

        val opts = IO.Options().apply {
            auth = mapOf("token" to token)
            reconnection = true
            reconnectionAttempts = 10
            reconnectionDelay = 2000
        }

        socket = IO.socket(baseUrl, opts).apply {
            on("rider:new_task") { args -> emit("rider:new_task", args) }
            on("order:status_updated") { args -> emit("order:status_updated", args) }
            on("hub:new_order") { args -> emit("hub:new_order", args) }
            on("hub:order_ready") { args -> emit("hub:order_ready", args) }
            connect()
        }
    }

    fun disconnect() {
        socket?.disconnect()
        socket = null
    }

    fun emitLocation(lat: Double, lng: Double, accuracy: Float?, speed: Float?, heading: Float?) {
        val data = JSONObject().apply {
            put("lat", lat)
            put("lng", lng)
            accuracy?.let { put("accuracy", it) }
            speed?.let { put("speed", it) }
            heading?.let { put("heading", it) }
        }
        socket?.emit("rider:location_update", data)
    }

    private fun emit(event: String, args: Array<Any>) {
        val data = if (args.isNotEmpty() && args[0] is JSONObject) {
            args[0] as JSONObject
        } else {
            JSONObject()
        }
        _events.tryEmit(SocketEvent(event, data))
    }
}
