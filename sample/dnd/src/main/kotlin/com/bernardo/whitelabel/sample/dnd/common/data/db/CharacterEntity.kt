package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row of the `characters` table. Lists are stored as text (see the character feature's
 * mapper) so the table needs no type converters. It lives here, next to the database, because
 * the database lists every entity and `common/` never imports a feature.
 */
@Entity(tableName = "characters")
internal data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val raceIndex: String,
    val raceName: String,
    val classIndex: String,
    val className: String,
    val backgroundIndex: String,
    val backgroundName: String,
    /** A `ScoreMethod` name. */
    val method: String,
    /** Six comma-separated base scores, in ability order (STR to CHA). */
    val baseScores: String,
    /** Six comma-separated racial bonuses, in ability order. */
    val racialBonuses: String,
    val speed: Int,
    val hitDie: Int,
    /** Comma-separated ability API indexes. */
    val savingThrows: String,
    /** Comma-separated skill API indexes. */
    val skills: String,
    /** One `quantity<TAB>name` per line. */
    val equipment: String,
    /** One choice per line. */
    val equipmentChoices: String,
    /** Epoch milliseconds, for newest-first ordering. */
    val createdAt: Long,
)
