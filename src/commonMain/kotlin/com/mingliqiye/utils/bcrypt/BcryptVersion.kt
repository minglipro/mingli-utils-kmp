package com.mingliqiye.utils.bcrypt

/**
 * Bcrypt 哈希算法的版本变体枚举。
 *
 * 每个变体对应哈希字符串中的版本前缀，各变体的差异如下：
 * - [V2]：OpenBSD 3.1 引入的原始格式，密码字节按有符号方式装载（符号扩展 bug），
 *   且密钥字节流末尾不追加 0x00 终止字节（与 jBCrypt 的 "$2$" 别名语义一致）。
 * - [V2A]：修复了符号扩展 bug 的版本，历史上使用最广泛；为防历史 buggy 哈希的
 *   "一对多"碰撞，装载密钥时额外执行安全偏离（safety flip）。
 * - [V2B]：在 [V2A] 基础上修复了超长密码（256 字节）处理 bug 的版本，目前推荐使用。
 * - [V2X]：为兼容遗留系统而保留原始符号扩展 bug 行为的变体，语义与 [V2] 相同。
 * - [V2Y]：OpenBSD 为兼容 php 生态引入的别名，语义与 [V2B] 完全相同。
 *
 * @param prefix 哈希字符串中的版本前缀，例如 "$2a$"
 * @param signExtensionBug 是否为保留符号扩展 bug 的变体
 * @param appendTerminator 密钥字节流末尾是否追加 0x00 终止字节
 * @param safetyFlip 装载密钥时是否执行 $2a$ 的安全偏离
 */
enum class BcryptVersion(
    val prefix: String,
    internal val signExtensionBug: Boolean,
    internal val appendTerminator: Boolean,
    internal val safetyFlip: Boolean,
) {
    /** 原始变体，保留符号扩展 bug，不追加终止字节。 */
    V2("$2$", true, false, false),

    /** 修复符号扩展 bug 的变体，执行安全偏离。 */
    V2A("$2a$", false, true, true),

    /** 当前推荐的变体，修复超长密码处理 bug。 */
    V2B("$2b$", false, true, false),

    /** 保留符号扩展 bug 的兼容变体，语义与 [V2] 相同。 */
    V2X("$2x$", true, true, false),

    /** [V2B] 的别名，语义完全相同。 */
    V2Y("$2y$", false, true, false),
    ;

    companion object {

        /**
         * 根据哈希字符串的版本前缀解析出对应的变体，支持全部变体前缀。
         *
         * @param hashOrSalt 完整的 bcrypt 哈希或 gensalt 字符串
         * @return 匹配的变体，无法识别时返回 null
         */
        fun parse(hashOrSalt: String): BcryptVersion? = when {
            hashOrSalt.startsWith(V2A.prefix) -> V2A
            hashOrSalt.startsWith(V2B.prefix) -> V2B
            hashOrSalt.startsWith(V2X.prefix) -> V2X
            hashOrSalt.startsWith(V2Y.prefix) -> V2Y
            hashOrSalt.startsWith(V2.prefix) -> V2
            else -> null
        }
    }
}
