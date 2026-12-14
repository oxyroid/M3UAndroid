package com.m3u.core.common

fun String.startsWithAny(
    vararg prefixes: String,
    ignoreCase: Boolean = false,
): Boolean = prefixes.any { prefix -> startsWith(prefix, ignoreCase = ignoreCase) }

inline fun <T> T.letIf(condition: Boolean, block: (T) -> T): T =
    if (condition) block(this) else this

inline fun <T> Iterable<T?>.forEachNotNull(action: (T) -> Unit) {
    for (element in this) {
        if (element != null) action(element)
    }
}
