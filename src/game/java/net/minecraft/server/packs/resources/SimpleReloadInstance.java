package net.minecraft.server.packs.resources;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.InactiveProfiler;

public class SimpleReloadInstance<T> implements ReloadInstance {
   protected CompletableFuture<List<T>> allDone;
   private final AtomicInteger completedListeners = new AtomicInteger();
   private final int listenerCount;

   public SimpleReloadInstance(Executor preparationExecutor, Executor applyExecutor,
                               ResourceManager resourceManager, List<PreparableReloadListener> listeners,
                               ListenerFactory<T> factory, CompletableFuture<Unit> initialTask) {
      this.listenerCount = listeners.size();
      List<CompletableFuture<T>> results = new ArrayList<>(listeners.size());
      // A listener's apply stage must not start until the previous listener's
      // reload (including its apply stage) has completely finished. Listeners
      // are prepared in parallel, but the apply stages are handed to the
      // single game/render thread; if they are merely enqueued together their
      // execution order is not guaranteed. ItemRenderer, for example, rebuilds
      // its cache from ModelManager's baked registry, which ModelManager.apply
      // has not populated yet if it runs second.
      CompletableFuture<Unit>[] tail = new CompletableFuture[]{initialTask};
      CompletableFuture<Void> started = initialTask.thenRunAsync(() -> {
         for (PreparableReloadListener listener : listeners) {
            CompletableFuture<Unit> previous = tail[0];
            PreparableReloadListener.PreparationBarrier ordered =
                  new PreparableReloadListener.PreparationBarrier() {
                     @Override
                     public <V> CompletableFuture<V> wait(V value) {
                        return previous.thenApply((ignored) -> value);
                     }
                  };
            CompletableFuture<T> result = factory.create(ordered, resourceManager, listener,
                  preparationExecutor, applyExecutor);
            result.whenComplete((value, failure) -> this.completedListeners.incrementAndGet());
            results.add(result);
            tail[0] = result.thenApply((value) -> Unit.INSTANCE);
         }
      }, preparationExecutor);
      this.allDone = started.thenCompose((ignored) -> CompletableFuture.allOf(results.toArray(new CompletableFuture<?>[0])))
            .thenApplyAsync((ignored) -> results.stream().map(CompletableFuture::join).toList(), applyExecutor);
   }

   public static SimpleReloadInstance<Unit> create(ResourceManager resourceManager,
            List<PreparableReloadListener> listeners, Executor preparationExecutor,
            Executor applyExecutor, CompletableFuture<Unit> initialTask, boolean debug) {
      return new SimpleReloadInstance<>(preparationExecutor, applyExecutor, resourceManager, listeners,
            (barrier, manager, listener, prepare, apply) -> listener.reload(barrier, manager,
                  InactiveProfiler.INSTANCE, InactiveProfiler.INSTANCE, prepare, apply)
                  .thenApply((ignored) -> Unit.INSTANCE), initialTask);
   }

   @Override
   public CompletableFuture<?> done() {
      return this.allDone;
   }

   @Override
   public float getActualProgress() {
      return this.listenerCount == 0 ? 1.0F : (float)this.completedListeners.get() / (float)this.listenerCount;
   }

   @FunctionalInterface
   public interface ListenerFactory<T> {
      CompletableFuture<T> create(PreparableReloadListener.PreparationBarrier barrier,
            ResourceManager resourceManager, PreparableReloadListener listener,
            Executor preparationExecutor, Executor applyExecutor);
   }
}
