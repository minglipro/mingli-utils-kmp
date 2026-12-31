package com.mingliqiye.utils.uuid

fun UUID.toJavaUUID() = java.util.UUID(
    mostSigBits,
    leastSigBits,
)

fun java.util.UUID.toKotlinUUID() = UUID.fromSigBits(
    this.mostSignificantBits,
    this.leastSignificantBits,
)
