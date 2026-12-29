package dev.ragdoll.forge.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaterBloodFadeTest {
    @Test void invisiblePatchesCannotBecomeVisibleAgain() {
        for (double strength : new double[]{.35, .5, .8}) {
            assertTrue(WaterBloodFade.visible(strength, 0));
            assertFalse(WaterBloodFade.visible(strength, 215));
            double previous = 1;
            for (int age = 0; age <= 300; age++) {
                double opacity = WaterBloodFade.opacity(strength, age, WaterBloodFade.radius(age));
                assertTrue(opacity <= previous && opacity >= 0);
                previous = opacity;
            }
        }
    }
}
