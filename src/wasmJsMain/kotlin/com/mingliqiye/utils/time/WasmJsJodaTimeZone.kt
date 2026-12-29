@file:OptIn(ExperimentalWasmJsInterop::class)

package com.mingliqiye.utils.time

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsModule

@JsModule("@js-joda/timezone")
external object JsJodaTimeZoneModule

val jsJodaTz = JsJodaTimeZoneModule
