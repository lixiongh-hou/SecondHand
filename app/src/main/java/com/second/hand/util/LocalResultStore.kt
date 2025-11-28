package com.second.hand.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable

object LocalResultStore {
    private val LocalResultStore: ProvidableCompositionLocal<ResultStore?> =
        compositionLocalOf { null }

    val current: ResultStore
        @Composable
        get() = LocalResultStore.current ?: error("No ResultStore has been provided")

    infix fun provides(store: ResultStore) = LocalResultStore.provides(store)
}

@Composable
fun rememberResultStore(): ResultStore =
    rememberSaveable(saver = ResultStoreSaver()) { ResultStore() }

class ResultStore {
    val resultMap: MutableMap<String, MutableState<Any?>> = mutableMapOf()

    inline fun <reified T> setResult(resultKey: String = T::class.toString(), result: T) {
        resultMap[resultKey] = mutableStateOf(result)
    }

    inline fun <reified T> getResultState(resultKey: String = T::class.toString()): T? =
        resultMap[resultKey]?.value as? T

    inline fun <reified T> removeResult(resultKey: String = T::class.toString()) {
        resultMap.remove(resultKey)
    }
}

private fun ResultStoreSaver(): Saver<ResultStore, *> = Saver(
    save = { it.resultMap },
    restore = { ResultStore().apply { it.forEach { (k, v) -> setResult(k, v.value!!) } } }
)
