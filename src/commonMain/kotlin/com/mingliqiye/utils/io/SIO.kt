package com.mingliqiye.utils.io

object SIO {

    fun ByteArray.println(): ByteArray {
        this.toHexString().chunked(2).println()
        return this
    }

    fun <T> List<T>.println(sp: String = " "): List<T> {
        SIO.println("{" + joinToString(",$sp") + "}")
        return this
    }

    fun <T> Array<T>.println(sp: String = " "): Array<T> {
        SIO.println("{" + joinToString(",$sp") + "}")
        return this
    }

    fun <T> T.println(): T {
        println(this)
        return this
    }

    fun print(vararg args: Any?) {
        printA(" ", *args)
    }

    fun println(vararg args: Any?) {
        printlnA(" ", *args)
    }

    fun printlnA(sp: String, vararg args: Any?) {
        printA(sp, *args)
        kotlin.io.println()
    }

    fun printA(sp: String = "", vararg args: Any?) {
        val sb = StringBuilder()
        for (i in args.indices) {
            sb.append(args[i])
            if (i < args.size - 1) sb.append(sp)
        }
        kotlin.io.print(sb)
    }
}
