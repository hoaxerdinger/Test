package com.example

import com.example.ui.components.CharacterAnimationRegistry
import com.example.ui.components.CharacterAnimationState
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests validating core app and animation player mechanics.
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun onionKnightAttackSpec_hasFourteenSequentialFrames() {
        val spec = CharacterAnimationRegistry.resolveSpec("onion_knight", CharacterAnimationState.ATTACK)
        assertNotNull(spec)
        val nonNullSpec = spec!!
        assertEquals(14, nonNullSpec.frames.size)
        assertFalse(nonNullSpec.loop)
        assertTrue("Total duration should be around 1.0-1.2s", nonNullSpec.totalDurationMs in 1000..1250)

        // Start and end on neutral stance; middle 12 frames are all distinct drawable resources
        assertEquals(nonNullSpec.frames.first().resId, nonNullSpec.frames.last().resId)
        val middleFrames = nonNullSpec.frames.subList(1, 13).map { it.resId }
        assertEquals(12, middleFrames.distinct().size)
        assertFalse(middleFrames.contains(nonNullSpec.frames.first().resId))
    }

    @Test
    fun onionKnightAttackSpec_resolvesAllFramesMonotonicallyAcrossProgress() {
        val spec = CharacterAnimationRegistry.resolveSpec("onion_knight", CharacterAnimationState.ATTACK)!!
        val visited = mutableSetOf<Int>()
        var lastIndex = -1
        for (step in 0..200) {
            val p = step / 200f
            val idx = spec.resolveFrameIndex(p)
            assertTrue("Frame index $idx regressed below $lastIndex at progress $p", idx >= lastIndex)
            lastIndex = idx
            visited += idx
        }
        assertEquals((0 until 14).toSet(), visited)
    }

    @Test
    fun warriorAttackSpec_hasFourteenSequentialFramesAndAlignsImpact() {
        val spec = CharacterAnimationRegistry.resolveSpec("warrior", CharacterAnimationState.ATTACK)
        assertNotNull(spec)
        val nonNullSpec = spec!!
        assertEquals(14, nonNullSpec.frames.size)
        assertFalse(nonNullSpec.loop)
        assertTrue("Total duration should be around 1.0-1.2s", nonNullSpec.totalDurationMs in 1000..1250)

        assertEquals(nonNullSpec.frames.first().resId, nonNullSpec.frames.last().resId)
        val middleFrames = nonNullSpec.frames.subList(1, 13).map { it.resId }
        assertEquals(12, middleFrames.distinct().size)
        assertFalse(middleFrames.contains(nonNullSpec.frames.first().resId))

        // Impact frame (index 8 = hero_warrior_atk_09) aligns with BattleScreen hitstop at 0.54f
        assertEquals(8, nonNullSpec.resolveFrameIndex(0.54f))
    }

    @Test
    fun warriorAttackSpec_resolvesAllFramesMonotonicallyAcrossProgress() {
        val spec = CharacterAnimationRegistry.resolveSpec("warrior", CharacterAnimationState.ATTACK)!!
        val visited = mutableSetOf<Int>()
        var lastIndex = -1
        for (step in 0..200) {
            val p = step / 200f
            val idx = spec.resolveFrameIndex(p)
            assertTrue("Frame index $idx regressed below $lastIndex at progress $p", idx >= lastIndex)
            lastIndex = idx
            visited += idx
        }
        assertEquals((0 until 14).toSet(), visited)
    }

    @Test
    fun whiteMageAttackSpec_hasEightSequentialFramesAndAlignsImpact() {
        val spec = CharacterAnimationRegistry.resolveSpec("white_mage", CharacterAnimationState.ATTACK)
        assertNotNull(spec)
        val nonNullSpec = spec!!
        assertEquals(8, nonNullSpec.frames.size)
        assertFalse(nonNullSpec.loop)
        assertTrue(nonNullSpec.totalDurationMs in 1000..1250)
        assertEquals(nonNullSpec.frames.first().resId, nonNullSpec.frames.last().resId)
        val middleFrames = nonNullSpec.frames.subList(1, 7).map { it.resId }
        assertEquals(6, middleFrames.distinct().size)
        // Impact horizontal staff thrust (index 3 = hero_white_mage_atk_04) aligns with hit window
        assertEquals(3, nonNullSpec.resolveFrameIndex(0.52f))
    }

    @Test
    fun blackMageAttackSpec_hasSixSequentialFramesAndAlignsImpact() {
        val spec = CharacterAnimationRegistry.resolveSpec("black_mage", CharacterAnimationState.ATTACK)
        assertNotNull(spec)
        val nonNullSpec = spec!!
        assertEquals(6, nonNullSpec.frames.size)
        assertFalse(nonNullSpec.loop)
        assertTrue(nonNullSpec.totalDurationMs in 1000..1250)
        assertEquals(nonNullSpec.frames.first().resId, nonNullSpec.frames.last().resId)
        val middleFrames = nonNullSpec.frames.subList(1, 5).map { it.resId }
        assertEquals(4, middleFrames.distinct().size)
        assertEquals(3, nonNullSpec.resolveFrameIndex(0.54f))
    }

    @Test
    fun martialSkillSpecs_areRegisteredForOnionKnightAndWarrior() {
        val okSkill = CharacterAnimationRegistry.resolveSpec("onion_knight", CharacterAnimationState.SKILL)
        val waSkill = CharacterAnimationRegistry.resolveSpec("warrior", CharacterAnimationState.SKILL)
        assertNotNull(okSkill)
        assertNotNull(waSkill)
        assertEquals(11, okSkill!!.frames.size)
        assertEquals(12, waSkill!!.frames.size)
    }
}
