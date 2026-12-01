package com.bernardo.whitelabel.sample.dnd

import org.koin.dsl.module

/**
 * Koin bindings of the D&D sample app. The only thing `:shared` loads from this module; each
 * feature's own bindings are included here as the features are added.
 */
val dndModule = module { }
