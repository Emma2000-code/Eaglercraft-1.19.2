package net.minecraft.advancements.critereon;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;

public abstract class SimpleCriterionTrigger<T extends AbstractCriterionTriggerInstance> implements CriterionTrigger<T> {
   private final Map<PlayerAdvancements, Set<CriterionTrigger.Listener<T>>> players = new IdentityHashMap<>();

   public void addPlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener) {
      this.players.computeIfAbsent(playerAdvancements, key -> Sets.newHashSet()).add(listener);
   }

   public void removePlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener) {
      Set<CriterionTrigger.Listener<T>> listeners = this.players.get(playerAdvancements);
      if (listeners != null) {
         listeners.remove(listener);
         if (listeners.isEmpty()) {
            this.players.remove(playerAdvancements);
         }
      }
   }

   public void removePlayerListeners(PlayerAdvancements playerAdvancements) {
      this.players.remove(playerAdvancements);
   }

   public T createInstance(JsonObject json, DeserializationContext context) {
      EntityPredicate.Composite playerPredicate = EntityPredicate.Composite.fromJson(json, "player", context);
      return this.createInstance(json, playerPredicate, context);
   }

   public abstract T createInstance(JsonObject json, EntityPredicate.Composite playerPredicate, DeserializationContext context);

   protected void trigger(ServerPlayer player, Predicate<T> predicate) {
      PlayerAdvancements advancements = player.getAdvancements();
      Set<CriterionTrigger.Listener<T>> listeners = this.players.get(advancements);
      if (listeners != null) {
         List<CriterionTrigger.Listener<T>> matching = new ArrayList<>();
         for (CriterionTrigger.Listener<T> listener : listeners) {
            if (predicate.test(listener.getTriggerInstance())) {
               matching.add(listener);
            }
         }

         for (CriterionTrigger.Listener<T> listener : matching) {
            listener.run(advancements);
         }
      }
   }
}
