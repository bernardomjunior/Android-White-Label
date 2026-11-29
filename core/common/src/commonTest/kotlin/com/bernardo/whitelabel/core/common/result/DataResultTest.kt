package com.bernardo.whitelabel.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DataResultTest {

    private val success: DataResult<Int, String> = DataResult.Success(2)
    private val failure: DataResult<Int, String> = DataResult.Failure("boom")

    @Test
    fun successAndFailureFlags() {
        assertTrue(success.isSuccess)
        assertFalse(success.isFailure)
        assertTrue(failure.isFailure)
        assertFalse(failure.isSuccess)
    }

    @Test
    fun getOrNullAndErrorOrNull() {
        assertEquals(2, success.getOrNull())
        assertNull(success.errorOrNull())
        assertNull(failure.getOrNull())
        assertEquals("boom", failure.errorOrNull())
    }

    @Test
    fun getOrElseUsesFallbackOnlyOnFailure() {
        assertEquals(2, success.getOrElse { -1 })
        assertEquals(4, failure.getOrElse { it.length })
    }

    @Test
    fun mapTransformsOnlySuccess() {
        assertEquals(DataResult.Success(4), success.map { it * 2 })
        assertEquals(failure, failure.map { it * 2 })
    }

    @Test
    fun mapErrorTransformsOnlyFailure() {
        val mappedSuccess: DataResult<Int, Int> = success.mapError { it.length }
        val mappedFailure: DataResult<Int, Int> = failure.mapError { it.length }

        assertEquals(DataResult.Success(2), mappedSuccess)
        assertEquals(DataResult.Failure(4), mappedFailure)
    }

    @Test
    fun flatMapChainsAndShortCircuits() {
        val chained: DataResult<String, String> = success.flatMap { DataResult.Success(it.toString()) }
        val failedInChain: DataResult<String, String> = success.flatMap { DataResult.Failure("second") }
        val shortCircuited: DataResult<String, String> = failure.flatMap { DataResult.Success(it.toString()) }

        assertEquals(DataResult.Success("2"), chained)
        assertEquals(DataResult.Failure("second"), failedInChain)
        assertEquals(DataResult.Failure("boom"), shortCircuited)
    }

    @Test
    fun foldPicksTheRightBranch() {
        assertEquals("ok 2", success.fold(onSuccess = { "ok $it" }, onFailure = { "ko $it" }))
        assertEquals("ko boom", failure.fold(onSuccess = { "ok $it" }, onFailure = { "ko $it" }))
    }

    @Test
    fun onSuccessAndOnFailureRunOnlyForTheirCase() {
        val calls = mutableListOf<String>()

        success.onSuccess { calls += "success $it" }.onFailure { calls += "failure $it" }
        failure.onSuccess { calls += "success $it" }.onFailure { calls += "failure $it" }

        assertEquals(listOf("success 2", "failure boom"), calls)
    }
}
