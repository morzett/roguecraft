package de.roguecraft.core.run;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import de.roguecraft.core.RogueCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

/** Lädt alle Stages aus den Datenpaketen (auch nach /reload). */
public final class StageLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    private static final Map<ResourceLocation, StageDef> STAGES = new HashMap<>();
    public static final ResourceLocation FOREST = RogueCraft.id("forest");

    public StageLoader() {
        super(GSON, "roguecraft_stages");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        STAGES.clear();
        files.forEach((id, json) -> {
            try {
                STAGES.put(id, StageDef.parse(id, json.getAsJsonObject()));
            } catch (Exception e) {
                RogueCraft.LOGGER.error("Stage {} konnte nicht geladen werden", id, e);
            }
        });
        RogueCraft.LOGGER.info("{} Stage(s) geladen: {}", STAGES.size(), STAGES.keySet());
    }

    /** Liefert die Stage oder einen eingebauten Standard, falls die Datei fehlt. */
    public static StageDef get(ResourceLocation id) {
        StageDef def = STAGES.get(id);
        return def != null ? def : new StageDef(id);
    }

    public static boolean isLoaded(ResourceLocation id) {
        return STAGES.containsKey(id);
    }
}
