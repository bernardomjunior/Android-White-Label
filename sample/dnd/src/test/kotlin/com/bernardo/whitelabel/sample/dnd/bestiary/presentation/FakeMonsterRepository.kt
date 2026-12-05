package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Records calls and answers with the next queued result (or the last one, once the queue is down to it). */
internal class FakeMonsterRepository(
    listResults: List<DataResult<List<MonsterSummary>, DataError>> = listOf(DataResult.Success(PreviewMonsters.summaries)),
    detailResults: List<DataResult<Monster, DataError>> = listOf(DataResult.Success(PreviewMonsters.goblin)),
) : MonsterRepository {

    val listCalls = mutableListOf<Pair<String, Double?>>()
    val detailCalls = mutableListOf<String>()

    private val listQueue = ArrayDeque(listResults)
    private val detailQueue = ArrayDeque(detailResults)

    override suspend fun monsters(query: String, challengeRating: Double?): DataResult<List<MonsterSummary>, DataError> {
        listCalls += query to challengeRating
        return if (listQueue.size > 1) listQueue.removeFirst() else listQueue.first()
    }

    override suspend fun monster(index: String): DataResult<Monster, DataError> {
        detailCalls += index
        return if (detailQueue.size > 1) detailQueue.removeFirst() else detailQueue.first()
    }
}
