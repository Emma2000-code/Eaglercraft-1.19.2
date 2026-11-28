package net.minecraft.server.packs.resources;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;

public abstract class SimpleJsonResourceReloadListener extends SimplePreparableReloadListener<Map<ResourceLocation, JsonElement>> {
   private final Gson gson;
   private final String directory;

   protected SimpleJsonResourceReloadListener(Gson gson, String directory) {
      this.gson = gson;
      this.directory = directory;
   }

   protected Gson getGson() {
      return this.gson;
   }

   protected String getDirectory() {
      return this.directory;
   }

   @Override
   protected Map<ResourceLocation, JsonElement> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
      Map<ResourceLocation, JsonElement> prepared = new HashMap<>();
      resourceManager.listResources(this.directory, (location) -> true).forEach((location, resource) -> {
         try (Reader reader = resource.openAsReader()) {
            JsonElement json = this.gson.fromJson(reader, JsonElement.class);
            if (json != null) {
               prepared.put(location, json);
            }
         } catch (IOException exception) {
            throw new JsonParseException("Failed to read resource " + location, exception);
         }
      });
      return prepared;
   }

   protected abstract void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager resourceManager, ProfilerFiller profiler);
}
