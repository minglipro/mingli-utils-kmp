@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mingliqiye.utils.random

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.posix.EINTR
import platform.posix.O_CLOEXEC
import platform.posix.O_RDONLY
import platform.posix.close
import platform.posix.errno
import platform.posix.open
import platform.posix.read

private const val URANDOM_PATH = "/dev/urandom"

internal actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)

    val bytes = ByteArray(size)
    val fd = open(URANDOM_PATH, O_RDONLY or O_CLOEXEC)
    if (fd < 0x0) {
        throw IllegalStateException("无法打开 $URANDOM_PATH 作为安全随机源（errno=$errno）")
    }
    try {
        bytes.usePinned { pinned ->
            var offset = 0x0
            while (offset < size) {
                val count = read(fd, pinned.addressOf(offset), (size - offset).toULong())
                if (count < 0x0L) {
                    val err = errno
                    if (err == EINTR) {
                        continue
                    }
                    throw IllegalStateException("从 $URANDOM_PATH 读取安全随机字节失败（errno=$err）")
                }
                if (count == 0x0L) {
                    throw IllegalStateException("从 $URANDOM_PATH 读取安全随机字节时意外到达文件末尾")
                }
                offset += count.toInt()
            }
        }
    } finally {
        close(fd)
    }
    return bytes
}
