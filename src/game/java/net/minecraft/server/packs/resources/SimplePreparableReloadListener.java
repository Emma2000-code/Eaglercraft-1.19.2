package net.minecraft.server.packs.resources;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.ProfilerFiller;

public abstract class SimplePreparableReloadListener<T> implements PreparableReloadListener {
   protected abstract T prepare(ResourceManager resourceManager, ProfilerFiller profiler);

   protected void apply(T prepared, ResourceManager resourceManager, ProfilerFiller profiler) {
   }

   @Override
   public CompletableFuture<Void> reload(
      PreparableReloadListener.PreparationBarrier barrier,
      ResourceManager resourceManager,
      ProfilerFiller profiler,
      ProfilerFiller profiler2,
      Executor executor,
      Executor executor2
   ) {
      return CompletableFuture.supplyAsync(() -> this.prepare(resourceManager, profiler), executor)
            .thenCompose(barrier::wait)
            .thenAcceptAsync((prepared) -> this.apply(prepared, resourceManager, profiler2), executor2)
            .exceptionally((throwable) -> {
               throwable.printStackTrace();
               throw new RuntimeException(throwable);
            });
   }
}
