package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.type.JsonTypeReference
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * KotlinxJsonApi 的文件路径解析/写入用例。
 *
 * JS 平台相对路径解析与 JVM 不一致，文件系统用例仅放 jvmTest。
 */
class KotlinxJsonApiJvmTest {

    @Serializable
    data class User(val name: String, val age: Int)

    private val api = KotlinxJsonApi()

    @Test
    fun parseFromPath() {
        val path = Path("build/tmp/kotlinx-parse.json")
        SystemFileSystem.sink(path).buffered().use { it.write("""{"name":"p","age":8}""".encodeToByteArray()) }

        assertEquals(User("p", 0x8), api.parse(path, JsonTypeReference.of<User>()))
    }

    @Test
    fun formatWriteToFile() {
        val path = Path("build/tmp/kotlinx-write.json")

        api.formatWrite(User("f", 0xA), path)

        assertEquals(
            """{"name":"f","age":10}""",
            SystemFileSystem.source(path).buffered().readByteArray().decodeToString(),
        )
    }
}
