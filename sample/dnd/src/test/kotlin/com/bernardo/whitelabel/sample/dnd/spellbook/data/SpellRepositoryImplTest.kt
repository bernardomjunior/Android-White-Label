package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.data.FakeNetworkClient
import com.bernardo.whitelabel.sample.dnd.common.data.FakeResponse
import com.bernardo.whitelabel.sample.dnd.common.data.testSrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class SpellRepositoryImplTest {

    @Test
    fun listIsMappedAndFiltersAreSentAsQueryParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }

        val result = SpellRepositoryImpl(testSrdApi(client)).spells(query = " fire ", level = 3, school = SpellSchool.Evocation)

        assertEquals(
            listOf(SpellSummary("fire-bolt", "Fire Bolt", 0), SpellSummary("fireball", "Fireball", 3)),
            assertIs<DataResult.Success<List<SpellSummary>>>(result).value,
        )
        val request = client.requests.single()
        assertEquals("/spells", request.path)
        assertEquals(mapOf("name" to "fire", "level" to "3", "school" to "evocation"), request.queryParams)
    }

    @Test
    fun levelZeroIsAFilterAndNoFiltersSendNoParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }
        val repository = SpellRepositoryImpl(testSrdApi(client))

        repository.spells(query = "", level = 0, school = null)
        repository.spells(query = "", level = null, school = null)

        assertEquals(mapOf("level" to "0"), client.requests[0].queryParams)
        assertEquals(emptyMap(), client.requests[1].queryParams)
    }

    @Test
    fun detailIsMapped() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(DETAIL_JSON) }

        val result = SpellRepositoryImpl(testSrdApi(client)).spell("fireball")

        val spell: Spell = assertIs<DataResult.Success<Spell>>(result).value
        assertEquals("/spells/fireball", client.requests.single().path)
        assertEquals("Fireball", spell.name)
        assertEquals(3, spell.level)
        assertEquals("Evocation", spell.school)
        assertEquals("1 action", spell.castingTime)
        assertEquals(listOf("V", "S", "M"), spell.components)
        assertEquals("A tiny ball of bat guano and sulfur.", spell.material)
        assertEquals(2, spell.description.size)
        assertEquals(1, spell.higherLevel.size)
        assertEquals(listOf("Sorcerer", "Wizard"), spell.classes)
    }

    @Test
    fun cantripWithoutMaterialOrHigherLevel() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(CANTRIP_JSON) }

        val spell = assertIs<DataResult.Success<Spell>>(SpellRepositoryImpl(testSrdApi(client)).spell("fire-bolt")).value

        assertEquals(0, spell.level)
        assertNull(spell.material)
        assertEquals(emptyList(), spell.higherLevel)
    }

    @Test
    fun failuresAreMappedToDataErrors() = runTest {
        val notFound = SpellRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(404) }))
        val timeout = SpellRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Timeout }))

        assertEquals(DataError.NotFound, assertIs<DataResult.Failure<DataError>>(notFound.spell("x")).error)
        assertEquals(DataError.Network, assertIs<DataResult.Failure<DataError>>(timeout.spells("", null, null)).error)
    }

    private companion object {
        val LIST_JSON = """
            {"count":2,"results":[
              {"index":"fire-bolt","name":"Fire Bolt","level":0,"url":"/api/2014/spells/fire-bolt"},
              {"index":"fireball","name":"Fireball","level":3,"url":"/api/2014/spells/fireball"}
            ]}
        """.trimIndent()

        val DETAIL_JSON = """
            {"index":"fireball","name":"Fireball",
             "desc":["First paragraph.","Second paragraph."],
             "higher_level":["More damage."],
             "range":"150 feet","components":["V","S","M"],"material":"A tiny ball of bat guano and sulfur.",
             "ritual":false,"duration":"Instantaneous","concentration":false,"casting_time":"1 action","level":3,
             "damage":{"damage_type":{"index":"fire","name":"Fire"}},
             "school":{"index":"evocation","name":"Evocation","url":"/api/2014/magic-schools/evocation"},
             "classes":[{"index":"sorcerer","name":"Sorcerer"},{"index":"wizard","name":"Wizard"}]}
        """.trimIndent()

        val CANTRIP_JSON = """
            {"higher_level":[],"index":"fire-bolt","name":"Fire Bolt","desc":["Hurl fire."],
             "range":"120 feet","components":["V","S"],"ritual":false,"duration":"Instantaneous",
             "concentration":false,"casting_time":"1 action","level":0,
             "school":{"index":"evocation","name":"Evocation"},"classes":[]}
        """.trimIndent()
    }
}
