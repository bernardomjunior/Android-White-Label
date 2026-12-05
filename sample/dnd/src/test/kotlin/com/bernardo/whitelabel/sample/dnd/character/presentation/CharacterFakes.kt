package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOption
import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOption
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOption
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory [CharacterRepository]; ids count up from 1. */
internal class FakeCharacterRepository(initial: List<Character> = emptyList()) : CharacterRepository {
    val characters = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeAll(): Flow<List<Character>> = characters

    override fun observe(id: Long): Flow<Character?> = characters.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun save(character: Character): Long {
        val id = nextId++
        characters.update { listOf(character.copy(id = id)) + it }
        return id
    }

    override suspend fun delete(id: Long) = characters.update { list -> list.filterNot { it.id == id } }
}

/**
 * Answers from the preview data: elf, wizard and acolyte as in the previews, any other index as a
 * copy renamed to it. A queue per list, or per detail index, lets a test fail the first call and
 * succeed on the retry.
 */
internal class FakeCharacterOptionsRepository : CharacterOptionsRepository {
    val races: MutableList<DataResult<List<CharacterOption>, DataError>> = mutableListOf()
    val classes: MutableList<DataResult<List<CharacterOption>, DataError>> = mutableListOf()
    val backgrounds: MutableList<DataResult<List<CharacterOption>, DataError>> = mutableListOf()
    val raceDetails: MutableMap<String, MutableList<DataResult<RaceOption, DataError>>> = mutableMapOf()
    val classDetails: MutableMap<String, MutableList<DataResult<ClassOption, DataError>>> = mutableMapOf()
    val backgroundDetails: MutableMap<String, MutableList<DataResult<BackgroundOption, DataError>>> = mutableMapOf()

    val requested = mutableListOf<String>()

    private fun <T> MutableList<DataResult<T, DataError>>.next(default: T): DataResult<T, DataError> =
        if (isEmpty()) DataResult.Success(default) else removeAt(0)

    private fun <T> MutableMap<String, MutableList<DataResult<T, DataError>>>.next(index: String, default: T) =
        getOrPut(index) { mutableListOf() }.next(default)

    private fun option(index: String) = CharacterOption(index, index.replaceFirstChar { it.uppercase() })

    override suspend fun races() = races.next(PreviewCharacters.races).also { requested += "races" }
    override suspend fun classes() = classes.next(PreviewCharacters.classes).also { requested += "classes" }
    override suspend fun backgrounds() = backgrounds.next(PreviewCharacters.backgrounds).also { requested += "backgrounds" }

    override suspend fun race(index: String) = raceDetails.next(
        index,
        if (index == "elf") PreviewCharacters.elf else PreviewCharacters.elf.copy(option = option(index)),
    ).also { requested += "race/$index" }

    override suspend fun characterClass(index: String) = classDetails.next(
        index,
        if (index == "wizard") PreviewCharacters.wizard else PreviewCharacters.wizard.copy(option = option(index)),
    ).also { requested += "class/$index" }

    override suspend fun background(index: String) = backgroundDetails.next(
        index,
        if (index == "acolyte") PreviewCharacters.acolyte else PreviewCharacters.acolyte.copy(option = option(index)),
    ).also { requested += "background/$index" }
}
