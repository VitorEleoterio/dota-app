package br.com.eleoterio.dota2heroacademy.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class OpenDotaRepositoryTextTest {
    @Test
    fun removesValveEnglishHeadingWithoutDroppingPortugueseDescription() {
        val description = "Em inglês: Quas\n\nPermite manipular elementos do gelo."

        assertEquals(
            "Permite manipular elementos do gelo.",
            stripValveEnglishHeading(description)
        )
    }

    @Test
    fun removesValveEnglishHeadingWhenSeparatedByHtmlBreak() {
        val description = "Em inglês: <b>Quas</b><br>Permite manipular elementos do gelo."

        assertEquals(
            "Permite manipular elementos do gelo.",
            stripValveEnglishHeading(description)
        )
    }

    @Test
    fun preservesDescriptionsWithoutValveEnglishHeading() {
        val description = "Causa dano aos inimigos."

        assertEquals(description, stripValveEnglishHeading(description))
    }
}
