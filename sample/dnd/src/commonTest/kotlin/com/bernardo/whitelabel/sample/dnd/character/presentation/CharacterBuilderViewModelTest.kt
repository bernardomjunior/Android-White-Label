package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterBuilderViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val options = FakeCharacterOptionsRepository()
    private val characters = FakeCharacterRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.builder(): CharacterBuilderViewModel =
        CharacterBuilderViewModel(options, characters).also { advanceUntilIdle() }

    /** Picks elf, wizard and acolyte (each pick moves on after a short pause), then opens skills. */
    private fun TestScope.toSkills(viewModel: CharacterBuilderViewModel) {
        pickAll(viewModel)
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Skills))
    }

    private fun TestScope.pickAll(viewModel: CharacterBuilderViewModel) {
        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        advanceUntilIdle()
        viewModel.onAction(CharacterBuilderAction.ClassPicked("wizard"))
        advanceUntilIdle()
        viewModel.onAction(CharacterBuilderAction.BackgroundPicked("acolyte"))
        advanceUntilIdle()
    }

    @Test
    fun loadsTheThreeListsAtStart() = runTest(dispatcher) {
        val viewModel = CharacterBuilderViewModel(options, characters)
        assertEquals(OptionList.Loading, viewModel.state.value.races)

        advanceUntilIdle()

        assertEquals(OptionList.Ready(PreviewCharacters.races), viewModel.state.value.races)
        assertEquals(OptionList.Ready(PreviewCharacters.classes), viewModel.state.value.classes)
        assertEquals(OptionList.Ready(PreviewCharacters.backgrounds), viewModel.state.value.backgrounds)
    }

    @Test
    fun everyOptionsDetailsLoadWithTheListsSoEachRowCanShowThem() = runTest(dispatcher) {
        val viewModel = builder()

        val state = viewModel.state.value
        assertEquals(setOf("dwarf", "elf", "halfling"), state.raceDetails.keys)
        assertTrue(state.raceDetails.values.all { it is Picked.Ready })
        assertEquals(Picked.Ready("wizard", PreviewCharacters.wizard), state.classDetails["wizard"])
        assertEquals(Picked.Ready("acolyte", PreviewCharacters.acolyte), state.backgroundDetails["acolyte"])
        assertEquals(Picked.None, state.race)
    }

    @Test
    fun pickingAnOptionMovesToTheNextStepAfterAShortPause() = runTest(dispatcher) {
        val viewModel = builder()

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        // The picked row stays on screen briefly, so the tap cannot land on the next list too.
        assertEquals(BuilderStep.Race, viewModel.state.value.step)
        advanceTimeBy(299)
        assertEquals(BuilderStep.Race, viewModel.state.value.step)
        advanceUntilIdle()
        assertEquals(BuilderStep.Class, viewModel.state.value.step)

        viewModel.onAction(CharacterBuilderAction.ClassPicked("wizard"))
        advanceUntilIdle()
        assertEquals(BuilderStep.Background, viewModel.state.value.step)
        viewModel.onAction(CharacterBuilderAction.BackgroundPicked("acolyte"))
        advanceUntilIdle()
        assertEquals(BuilderStep.Abilities, viewModel.state.value.step)
    }

    @Test
    fun openingAnotherStepDuringThePauseCancelsTheMove() = runTest(dispatcher) {
        val viewModel = builder()
        pickAll(viewModel)
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Race))

        viewModel.onAction(CharacterBuilderAction.RacePicked("dwarf"))
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Abilities))
        advanceUntilIdle()

        assertEquals(BuilderStep.Abilities, viewModel.state.value.step)
    }

    @Test
    fun aPickWhoseDetailsAreStillLoadingMovesOnWhenTheyArrive() = runTest(dispatcher) {
        // Picked before the list (and so the details) has loaded.
        val viewModel = CharacterBuilderViewModel(options, characters)

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        assertEquals(Picked.Loading("elf"), viewModel.state.value.race)
        assertEquals(BuilderStep.Race, viewModel.state.value.step)

        advanceUntilIdle()
        assertEquals(Picked.Ready("elf", PreviewCharacters.elf), viewModel.state.value.race)
        assertEquals(BuilderStep.Class, viewModel.state.value.step)
    }

    @Test
    fun stepsOpenOnlyOnceEveryStepBeforeThemIsComplete() = runTest(dispatcher) {
        val viewModel = builder()
        assertTrue(viewModel.state.value.isReachable(BuilderStep.Race))
        assertFalse(viewModel.state.value.isReachable(BuilderStep.Class))

        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Background))
        assertEquals(BuilderStep.Race, viewModel.state.value.step)

        pickAll(viewModel)
        // Abilities start valid (standard array), skills do not: review stays locked.
        assertTrue(viewModel.state.value.isReachable(BuilderStep.Skills))
        assertFalse(viewModel.state.value.isReachable(BuilderStep.Review))

        // Going back to an earlier step is always allowed, and a pick there does not jump ahead.
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Race))
        assertEquals(BuilderStep.Race, viewModel.state.value.step)
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Review))
        assertEquals(BuilderStep.Race, viewModel.state.value.step)
    }

    @Test
    fun pickingUsesTheLoadedDetailsWithoutAnotherRequest() = runTest(dispatcher) {
        val viewModel = builder()

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        assertEquals(Picked.Ready("elf", PreviewCharacters.elf), viewModel.state.value.race)
        viewModel.onAction(CharacterBuilderAction.RacePicked("dwarf"))
        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        advanceUntilIdle()

        assertEquals(1, options.requested.count { it == "race/elf" })
        assertEquals(1, options.requested.count { it == "race/dwarf" })
    }

    @Test
    fun pickingAnOptionWhoseDetailsFailedTriesAgain() = runTest(dispatcher) {
        options.raceDetails["elf"] = mutableListOf(DataResult.Failure(DataError.Network))
        val viewModel = builder()
        assertEquals(Picked.Failed("elf", DataError.Network), viewModel.state.value.raceDetails["elf"])

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        advanceUntilIdle()

        assertEquals(Picked.Ready("elf", PreviewCharacters.elf), viewModel.state.value.race)
        assertEquals(2, options.requested.count { it == "race/elf" })
    }

    @Test
    fun changingTheMethodResetsTheScores() = runTest(dispatcher) {
        val viewModel = builder()

        viewModel.onAction(CharacterBuilderAction.MethodSelected(ScoreMethod.PointBuy))
        assertEquals(AbilityScoreRules.initialScores(ScoreMethod.PointBuy), viewModel.state.value.scores)
        assertEquals(27, viewModel.state.value.pointsLeft)

        viewModel.onAction(CharacterBuilderAction.ScoreChanged(Ability.Strength, +1))
        assertEquals(9, viewModel.state.value.scores[Ability.Strength])
        assertEquals(26, viewModel.state.value.pointsLeft)

        // Standard array assignments are ignored outside the standard array.
        viewModel.onAction(CharacterBuilderAction.ScoreAssigned(Ability.Strength, 15))
        assertEquals(9, viewModel.state.value.scores[Ability.Strength])

        viewModel.onAction(CharacterBuilderAction.MethodSelected(ScoreMethod.StandardArray))
        assertNull(viewModel.state.value.pointsLeft)
        viewModel.onAction(CharacterBuilderAction.ScoreAssigned(Ability.Charisma, 15))
        assertEquals(15, viewModel.state.value.scores[Ability.Charisma])
        assertEquals(8, viewModel.state.value.scores[Ability.Strength])
    }

    @Test
    fun skillsAreCappedAndBackgroundSkillsCannotBePicked() = runTest(dispatcher) {
        val viewModel = builder()
        toSkills(viewModel)
        assertEquals(BuilderStep.Skills, viewModel.state.value.step)
        assertEquals(2, viewModel.state.value.skillsRequired)

        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Insight)) // from the background
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Stealth)) // not a wizard skill
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.History))
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Medicine)) // over the cap
        assertEquals(setOf(Skill.Arcana, Skill.History), viewModel.state.value.skills)
        assertTrue(viewModel.state.value.isReachable(BuilderStep.Review))

        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.History))
        assertEquals(setOf(Skill.Arcana), viewModel.state.value.skills)
        assertFalse(viewModel.state.value.isReachable(BuilderStep.Review))
    }

    @Test
    fun anotherClassClearsTheSkillsAndABackgroundDropsTheSkillsItGives() = runTest(dispatcher) {
        val viewModel = builder()
        toSkills(viewModel)
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))

        viewModel.onAction(CharacterBuilderAction.ClassPicked("fighter"))
        assertEquals(emptySet(), viewModel.state.value.skills)
        advanceUntilIdle()

        // A background that gives Arcana removes it from the class picks.
        options.backgroundDetails["sage"] = mutableListOf(
            DataResult.Success(PreviewCharacters.acolyte.copy(skills = setOf(Skill.Arcana))),
        )
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))
        viewModel.onAction(CharacterBuilderAction.BackgroundPicked("sage"))
        advanceUntilIdle()
        assertEquals(emptySet(), viewModel.state.value.skills)
    }

    @Test
    fun savingStoresTheCharacterAndReportsItsId() = runTest(dispatcher) {
        val viewModel = builder()
        toSkills(viewModel)
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.History))
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Review))
        assertEquals(BuilderStep.Review, viewModel.state.value.step)
        assertFalse(viewModel.state.value.canSave) // no name yet

        viewModel.onAction(CharacterBuilderAction.NameChanged("  Elara "))
        assertTrue(viewModel.state.value.canSave)
        viewModel.onAction(CharacterBuilderAction.Save)
        advanceUntilIdle()

        val saved = characters.characters.value.single()
        assertEquals("Elara", saved.name)
        assertEquals(setOf(Skill.Arcana, Skill.History, Skill.Insight, Skill.Religion), saved.skills)
        assertEquals(saved.id, viewModel.state.value.savedId)
        assertFalse(viewModel.state.value.canSave)

        viewModel.onAction(CharacterBuilderAction.Save)
        advanceUntilIdle()
        assertEquals(1, characters.characters.value.size)
    }

    @Test
    fun retryReloadsOnlyWhatFailed() = runTest(dispatcher) {
        options.classes += DataResult.Failure(DataError.Network)
        options.raceDetails["halfling"] = mutableListOf(DataResult.Failure(DataError.Network))
        val viewModel = builder()
        assertIs<OptionList.Failed>(viewModel.state.value.classes)
        assertTrue(viewModel.state.value.classDetails.isEmpty())
        assertEquals(Picked.Failed("halfling", DataError.Network), viewModel.state.value.raceDetails["halfling"])

        viewModel.onAction(CharacterBuilderAction.Retry)
        advanceUntilIdle()

        assertEquals(OptionList.Ready(PreviewCharacters.classes), viewModel.state.value.classes)
        assertEquals(setOf("fighter", "wizard"), viewModel.state.value.classDetails.keys)
        assertIs<Picked.Ready<*>>(viewModel.state.value.raceDetails["halfling"])
        assertEquals(1, options.requested.count { it == "races" })
        assertEquals(2, options.requested.count { it == "classes" })
        assertEquals(1, options.requested.count { it == "race/elf" })
        assertEquals(2, options.requested.count { it == "race/halfling" })
    }
}
