package com.mingliqiye.utils.network

import com.mingliqiye.utils.suspend.IO
import com.mingliqiye.utils.suspend.withContext
import io.ktor.network.sockets.InetSocketAddress
import io.ktor.network.sockets.Socket
import io.ktor.network.sockets.SocketAddress
import io.ktor.network.sockets.SocketOptions
import io.ktor.network.sockets.TcpSocketBuilder
import io.ktor.network.sockets.UDPSocketBuilder
import io.ktor.network.sockets.port
import kotlinx.coroutines.Dispatchers

/**
 * 使用 [NetworkEndpoint] 连接 TCP 服务端。
 *
 * 地址转换在 [Dispatchers.IO] 上执行，随后调用 Ktor 的
 * `connect` 并应用 [configure] 配置。
 *
 * @param networkEndpoint 目标端点
 * @param configure 客户端 Socket 选项配置块
 * @return 连接后的 TCP [Socket]
 */
suspend inline fun TcpSocketBuilder.connect(
    networkEndpoint: NetworkEndpoint,
    crossinline configure: SocketOptions.TCPClientSocketOptions.() -> Unit = {},
) = connect(
    Dispatchers.IO.withContext {
        InetSocketAddress(networkEndpoint.address.value, networkEndpoint.port.value)
    },
) {
    configure()
}

/**
 * 使用 [NetworkEndpoint] 绑定 TCP 监听端点。
 *
 * 地址转换在 [Dispatchers.IO] 上执行，随后调用 Ktor 的
 * `bind` 并应用 [configure] 配置。
 *
 * @param networkEndpoint 监听端点
 * @param configure 服务端 Socket 选项配置块
 * @return 绑定后的 TCP [io.ktor.network.sockets.ServerSocket]
 */
suspend inline fun TcpSocketBuilder.bind(
    networkEndpoint: NetworkEndpoint,
    crossinline configure: SocketOptions.AcceptorOptions.() -> Unit = {},
) = bind(
    Dispatchers.IO.withContext {
        InetSocketAddress(networkEndpoint.address.value, networkEndpoint.port.value)
    },
) {
    configure()
}

/**
 * 使用 [NetworkEndpoint] 建立 UDP 连接。
 *
 * 地址转换在 [Dispatchers.IO] 上执行，随后调用 Ktor 的
 * `connect` 并应用 [configure] 配置。
 *
 * @param networkEndpoint 目标端点
 * @param configure UDP Socket 选项配置块
 * @return 连接后的 UDP [io.ktor.network.sockets.ConnectedDatagramSocket]
 */
suspend inline fun UDPSocketBuilder.connect(
    networkEndpoint: NetworkEndpoint,
    crossinline configure: SocketOptions.UDPSocketOptions.() -> Unit = {},
) = connect(
    Dispatchers.IO.withContext {
        InetSocketAddress(networkEndpoint.address.value, networkEndpoint.port.value)
    },
) {
    configure()
}

/**
 * 使用 [NetworkEndpoint] 绑定 UDP 端点。
 *
 * 地址转换在 [Dispatchers.IO] 上执行，随后调用 Ktor 的
 * `bind` 并应用 [configure] 配置。
 *
 * @param networkEndpoint 绑定端点
 * @param configure UDP Socket 选项配置块
 * @return 绑定后的 UDP [io.ktor.network.sockets.BoundDatagramSocket]
 */
suspend inline fun UDPSocketBuilder.bind(
    networkEndpoint: NetworkEndpoint,
    crossinline configure: SocketOptions.UDPSocketOptions.() -> Unit = {},
) = bind(
    Dispatchers.IO.withContext {
        InetSocketAddress(networkEndpoint.address.value, networkEndpoint.port.value)
    },
) {
    configure()
}

fun InetSocketAddress.toNetworkEndpoint() = NetworkEndpoint.of(this.hostname, this.port)
fun SocketAddress.toNetworkEndpoint() = (this as InetSocketAddress).toNetworkEndpoint()
