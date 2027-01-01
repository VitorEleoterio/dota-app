package br.com.eleoterio.dota2heroacademy.domain.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserProfileDataTest {
    @Test
    fun currentDraftRoundTripsThroughRoomJson() {
        val draft = SavedTeamDraft(
            id = "current",
            name = "Montagem atual",
            teamA = listOf(DraftHeroData(1, listOf(10, null, null, null, null, null), 20, 17)),
            teamB = listOf(DraftHeroData(2, level = 30)),
            savedAtMillis = 1234L
        )
        val gson = Gson()

        val restored = gson.fromJson(
            gson.toJson(UserProfileData(currentDraft = draft)),
            UserProfileData::class.java
        )

        assertEquals(draft, restored.currentDraft)
    }

    @Test
    fun profileJsonWrittenBeforeCurrentDraftWasAddedStillLoads() {
        val restored = Gson().fromJson("{}", UserProfileData::class.java)

        assertNull(restored.currentDraft)
    }
}
