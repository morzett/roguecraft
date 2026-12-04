package de.roguecraft.core;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Automatische Tests, die in einer echten Spielwelt laufen.
 * Der Build startet dafür einen Server ohne Fenster.
 */
@GameTestHolder(RogueCraft.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RogueCraftGameTests {
    @GameTest(template = "empty")
    public static void modLoads(GameTestHelper helper) {
        helper.succeed();
    }
}
