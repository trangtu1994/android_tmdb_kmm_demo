package com.jetbrains.spacetutorial.helper

import co.touchlab.kermit.Logger

object Log {


    fun iLog(tag: String, message: String) {
        Logger.i (tag) { message}
    }

    fun dLog(tag: String, message: String) {
    }

    fun eLog(tag: String, message: String) {
    }

}