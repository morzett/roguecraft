package de.roguecraft.core;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * Einstiegspunkt von RogueCraft Core.
 * Phase 0: Die Mod lädt nur und meldet sich im Log. Spielinhalte folgen ab Phase 1.
 */
@Mod(RogueCraft.MOD_ID)
public final class RogueCraft {
    public static final String MOD_ID = "roguecraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RogueCraft(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("RogueCraft Core geladen – die Seelenuhr tickt.");
    }
}
