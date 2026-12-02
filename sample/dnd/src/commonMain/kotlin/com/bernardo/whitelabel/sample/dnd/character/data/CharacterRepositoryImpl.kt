package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItem
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.common.data.db.CharacterDao
import com.bernardo.whitelabel.sample.dnd.common.data.db.CharacterEntity
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed [CharacterRepository]. [now] returns epoch milliseconds (replaceable in tests). */
internal class CharacterRepositoryImpl(
    private val dao: CharacterDao,
    private val now: () -> Long,
) : CharacterRepository {

    override fun observeAll(): Flow<List<Character>> =
        dao.observeAll().map { entities -> entities.map { it.toCharacter() } }

    override fun observe(id: Long): Flow<Character?> = dao.observe(id).map { it?.toCharacter() }

    override suspend fun save(character: Character): Long = dao.insert(character.toEntity(createdAt = now()))

    override suspend fun delete(id: Long) = dao.delete(id)
}

internal fun Character.toEntity(createdAt: Long) = CharacterEntity(
    id = id,
    name = name,
    raceIndex = race.index,
    raceName = race.name,
    classIndex = characterClass.index,
    className = characterClass.name,
    backgroundIndex = background.index,
    backgroundName = background.name,
    method = method.name,
    baseScores = baseScores.encodeScores(),
    racialBonuses = racialBonuses.encodeScores(),
    speed = speed,
    hitDie = hitDie,
    savingThrows = Ability.entries.filter { it in savingThrows }.joinToString(",") { it.apiIndex },
    skills = Skill.entries.filter { it in skills }.joinToString(",") { it.apiIndex },
    equipment = equipment.joinToString("\n") { "${it.quantity}\t${it.name.oneLine()}" },
    equipmentChoices = equipmentChoices.joinToString("\n") { it.oneLine() },
    createdAt = createdAt,
)

/** Reads a row back. Damaged values fall back to safe defaults instead of failing the whole list. */
internal fun CharacterEntity.toCharacter() = Character(
    id = id,
    name = name,
    race = CharacterOption(raceIndex, raceName),
    characterClass = CharacterOption(classIndex, className),
    background = CharacterOption(backgroundIndex, backgroundName),
    method = ScoreMethod.entries.firstOrNull { it.name == method } ?: ScoreMethod.Manual,
    baseScores = baseScores.decodeScores(default = 10),
    racialBonuses = racialBonuses.decodeScores(default = 0).filterValues { it != 0 },
    speed = speed,
    hitDie = hitDie,
    savingThrows = savingThrows.splitList().mapNotNull(Ability::fromApiIndex).toSet(),
    skills = skills.splitList().mapNotNull(Skill::fromApiIndex).toSet(),
    equipment = equipment.lines().filter(String::isNotBlank).map { line ->
        val quantity = line.substringBefore('\t').toIntOrNull()
        if (quantity == null) EquipmentItem(line) else EquipmentItem(line.substringAfter('\t'), quantity)
    },
    equipmentChoices = equipmentChoices.lines().filter(String::isNotBlank),
)

private fun Map<Ability, Int>.encodeScores(): String = Ability.entries.joinToString(",") { (this[it] ?: 0).toString() }

private fun String.decodeScores(default: Int): Map<Ability, Int> {
    val values = split(',').map { it.trim().toIntOrNull() }
    return Ability.entries.mapIndexed { position, ability -> ability to (values.getOrNull(position) ?: default) }.toMap()
}

private fun String.splitList(): List<String> = split(',').map(String::trim).filter(String::isNotEmpty)

private fun String.oneLine(): String = replace('\n', ' ').replace('\t', ' ')
