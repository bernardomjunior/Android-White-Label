package com.bernardo.whitelabel.sample.dnd.common.data

import kotlinx.serialization.Serializable

/** `{ "count": n, "results": [...] }`, the shape of every list endpoint. */
@Serializable
internal data class ResourceListDto(
    val count: Int,
    val results: List<ResourceRefDto>,
)

/** A link to another resource: `{ "index", "name", "url" }`. */
@Serializable
internal data class ResourceRefDto(
    val index: String,
    val name: String,
    val url: String? = null,
    /** Only on spell list entries. */
    val level: Int? = null,
)
