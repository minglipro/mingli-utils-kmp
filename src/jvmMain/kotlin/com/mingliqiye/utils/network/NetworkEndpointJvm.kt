package com.mingliqiye.utils.network

import java.net.InetSocketAddress

/**
 * JVM 平台：由 Java 的 [InetSocketAddress] 构造网络端点。
 */
fun NetworkEndpoint.Companion.of(address: InetSocketAddress): NetworkEndpoint =
    NetworkEndpoint(NetworkAddress.of(address.hostString), NetworkPort(address.port))
