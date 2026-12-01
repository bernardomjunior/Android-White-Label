package com.bernardo.whitelabel.sample.dnd.reference.domain

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

interface ReferenceRepository {

    /** Every entry of [kind], by name. The lists are short, so they are searched on the device. */
    suspend fun entries(kind: ReferenceKind): DataResult<List<ReferenceEntry>, DataError>

    suspend fun document(kind: ReferenceKind, index: String): DataResult<ReferenceDocument, DataError>
}
