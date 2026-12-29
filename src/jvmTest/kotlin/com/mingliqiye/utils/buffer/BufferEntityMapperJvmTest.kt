package com.mingliqiye.utils.buffer

import kotlin.test.Test
import kotlin.test.assertEquals

private data class ReflectedEntity(val id: Int, val label: String) : BufferEntity {
    companion object Mapper : BufferEntityMapper<ReflectedEntity>() {
        override fun write(data: ReflectedEntity, buffer: BaseByteBuffer<*>) {
            buffer.putInt(data.id)
            buffer.putString(data.label)
        }

        override fun read(buffer: BaseByteBuffer<*>): ReflectedEntity =
            ReflectedEntity(buffer.getInt(), buffer.getString())
    }
}

private data class NamedCompanionEntity(val id: Int) : BufferEntity {
    companion object CustomMapper : BufferEntityMapper<NamedCompanionEntity>() {
        override fun write(data: NamedCompanionEntity, buffer: BaseByteBuffer<*>) {
            buffer.putInt(data.id)
        }

        override fun read(buffer: BaseByteBuffer<*>): NamedCompanionEntity = NamedCompanionEntity(buffer.getInt())
    }
}

class BufferEntityMapperJvmTest {

    @Test
    fun reflectionFindsDefaultCompanionMapper() {
        val entity = ReflectedEntity(0x2A, "反射")
        assertEquals(entity, ReflectedEntity.Mapper.decode(entity.toByteArray()))
        assertEquals(entity, ReflectedEntity.Mapper.decodeWithSize(entity.toByteArrayWithSize()))
    }

    @Test
    fun reflectionFindsNamedCompanionMapper() {
        val entity = NamedCompanionEntity(0x7F)
        assertEquals(entity, NamedCompanionEntity.CustomMapper.decode(entity.toByteArray()))
    }
}
