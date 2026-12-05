package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository

/**
 * Records calls. List results come from [lists] by kind (a queue per kind, the last one repeats);
 * kinds without an entry answer with [PreviewReference.classes].
 */
internal class FakeReferenceRepository(
    private val lists: Map<ReferenceKind, List<DataResult<List<ReferenceEntry>, DataError>>> = emptyMap(),
    detailResults: List<DataResult<ReferenceDocument, DataError>> = listOf(DataResult.Success(PreviewReference.wizard)),
) : ReferenceRepository {

    val listCalls = mutableListOf<ReferenceKind>()
    val detailCalls = mutableListOf<Pair<ReferenceKind, String>>()

    private val listQueues = lists.mapValues { ArrayDeque(it.value) }
    private val detailQueue = ArrayDeque(detailResults)

    override suspend fun entries(kind: ReferenceKind): DataResult<List<ReferenceEntry>, DataError> {
        listCalls += kind
        val queue = listQueues[kind] ?: return DataResult.Success(PreviewReference.classes)
        return if (queue.size > 1) queue.removeFirst() else queue.first()
    }

    override suspend fun document(kind: ReferenceKind, index: String): DataResult<ReferenceDocument, DataError> {
        detailCalls += kind to index
        return if (detailQueue.size > 1) detailQueue.removeFirst() else detailQueue.first()
    }
}
