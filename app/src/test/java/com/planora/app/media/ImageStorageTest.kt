package com.planora.app.media

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageStorageTest {
    @Test
    fun `facteur de réduction des images`() {
        assertEquals(1, ImageStorage.sampleSizeFor(1200, 900, 1600))
        assertEquals(2, ImageStorage.sampleSizeFor(4000, 3000, 1600))
        assertEquals(4, ImageStorage.sampleSizeFor(8000, 6000, 1600))
    }
}
