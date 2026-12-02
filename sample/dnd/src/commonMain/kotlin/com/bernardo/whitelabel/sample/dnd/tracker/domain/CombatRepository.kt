package com.bernardo.whitelabel.sample.dnd.tracker.domain

/** Keeps the current fight on the device, so it survives closing the app. */
interface CombatRepository {
    /** The saved fight, or an empty one when nothing is saved (or the saved data is damaged). */
    suspend fun load(): Combat

    suspend fun save(combat: Combat)
}
