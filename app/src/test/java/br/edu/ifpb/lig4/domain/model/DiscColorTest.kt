package br.edu.ifpb.lig4.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DiscColorTest {

    @Test
    fun `opponent swaps red and blue`() {
        assertEquals(DiscColor.BLUE, DiscColor.RED.opponent())
        assertEquals(DiscColor.RED, DiscColor.BLUE.opponent())
    }
}
