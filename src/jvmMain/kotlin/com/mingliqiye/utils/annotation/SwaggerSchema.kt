package com.mingliqiye.utils.annotation

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.core.annotation.AliasFor

@Schema
actual annotation class SwaggerSchema(
    @get:AliasFor(annotation = Schema::class, attribute = "name")
    actual val name: String = "",
    @get:AliasFor(annotation = Schema::class, attribute = "description")
    actual val description: String = "",
    @get:AliasFor(annotation = Schema::class, attribute = "type")
    actual val type: String = "",
    @get:AliasFor(annotation = Schema::class, attribute = "format")
    actual val format: String = "",
)
