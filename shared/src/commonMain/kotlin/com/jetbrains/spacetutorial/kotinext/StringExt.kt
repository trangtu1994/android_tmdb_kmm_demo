package com.jetbrains.spacetutorial.kotinext

fun String?.safe(default: String = ""): String {
    return this ?: default
}

fun String.replaceParam(value: String, key: String = "{@param}"): String {
    return this.replace(key, value)
}