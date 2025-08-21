package com.jetbrains.spacetutorial.sdk


interface Result
class SuccessResult<T> (val data: T): Result
class ErrorResult (val exception: Exception): Result

typealias OnCompletionListener = (Result) -> Unit