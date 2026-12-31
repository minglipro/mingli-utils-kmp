package com.mingliqiye.utils.network

import java.net.InetSocketAddress
import java.net.SocketAddress

/**
 * JVM 平台：由 Java 的 [InetSocketAddress] 构造网络端点。
 */
fun NetworkEndpoint.Companion.of(address: InetSocketAddress): NetworkEndpoint =
    NetworkEndpoint(NetworkAddress.of(address.hostString), NetworkPort(address.port))

/**
 * JVM 平台：由 Java 的 [InetSocketAddress] 构造网络端点。
 */
fun NetworkEndpoint.Companion.of(address: SocketAddress): NetworkEndpoint =
    NetworkEndpoint.of(address as InetSocketAddress)
