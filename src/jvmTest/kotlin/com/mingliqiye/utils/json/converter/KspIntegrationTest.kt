package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.converter.generated.GeneratedJsonMetadata
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@JsonProperty(name = "user")
data class KspUser(@JsonProperty(name = "user_name") val userName: String, val age: Int)

/**
 * KSP 端到端验证：本文件与 [KspUser] 同属 jvmTest 源集，
 * 由 kspJvmTest 配置的处理器扫描并生成查找表（源集内的 GeneratedJsonMetadata
 * 遮蔽 commonMain 版本，直接引用即为 jvmTest 生成物）。
 */
class KspIntegrationTest {

    @Test
    fun kspGeneratesMetadataFromAnnotatedClass() {
        val meta = GeneratedJsonMetadata.classMeta("com.mingliqiye.utils.json.converter.KspUser")

        assertNotNull(meta)
        assertEquals("com.mingliqiye.utils.json.converter.KspUser", meta!!.className)
        assertEquals("user", meta.jsonName)
    }

    @Test
    fun kspGeneratesPropertyMapping() {
        val meta = GeneratedJsonMetadata.classMeta("com.mingliqiye.utils.json.converter.KspUser")

        assertNotNull(meta)
        assertEquals("user_name", meta!!.properties["userName"])
        assertNull(meta.properties["age"], "未标注 name 的属性不应进入映射表")
    }
}
