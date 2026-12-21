package com.ordana.immersive_weathering.data;

import com.google.gson.JsonElement;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

/**
 * Reads the JSON files of a data pack folder and gives them to {@link #parse} with the registries of the server.
 */
public abstract class RegistryJsonReloadListener extends SimpleJsonResourceReloadListener<JsonElement> {

    private final HolderLookup.Provider registries;

    protected RegistryJsonReloadListener(HolderLookup.Provider registries, String directory) {
        super(ExtraCodecs.JSON, FileToIdConverter.json(directory));
        this.registries = registries;
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler) {
        parse(jsons, registries);
    }

    protected abstract void parse(Map<Identifier, JsonElement> jsons, HolderLookup.Provider registries);
}
