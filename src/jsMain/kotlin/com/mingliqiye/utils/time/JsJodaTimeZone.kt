@file:OptIn(ExperimentalJsExport::class)

package com.mingliqiye.utils.time

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.js.JsModule
import kotlin.js.JsNonModule

@JsModule("@js-joda/timezone")
@JsNonModule
external object JsJodaTimeZoneModule

@JsExport
val jsJodaTz = JsJodaTimeZoneModule
