package com.tty.lib.services.impl;

import com.tty.api.scheduler.Scheduler;
import com.tty.api.service.TeleportContext;
import com.tty.api.service.TeleportingService;
import com.tty.lib.Lib;
import com.tty.lib.tool.LibConfigUtils;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static org.bukkit.Sound.ENTITY_ENDER_EYE_DEATH;

public class TeleportingServiceImpl implements TeleportingService {

    private final Map<UUID, TeleportContextImpl> contexts = new ConcurrentHashMap<>();

    @Override
    public synchronized UUID teleport(Entity entity, Location targetLocation) {
        UUID uuid = UUID.randomUUID();
        TeleportContextImpl context = new TeleportContextImpl(uuid, entity, targetLocation);
        this.contexts.put(uuid, context);
        context.start();
        return uuid;
    }

    @Override
    public TeleportContext getContext(UUID uuid) {
        return this.contexts.get(uuid);
    }

    @Override
    public void before(UUID uuid, Consumer<TeleportContext> consumer) {
        TeleportContextImpl context = this.contexts.get(uuid);
        if (context != null) {
            context.before = consumer;
        }
    }

    @Override
    public void after(UUID uuid, Consumer<Boolean> consumer) {
        TeleportContextImpl context = this.contexts.get(uuid);
        if (context != null) {
            context.after = consumer;
        }
    }

    @Override
    public void aborted(UUID uuid, Runnable runnable) {
        TeleportContextImpl context = this.contexts.get(uuid);
        if (context != null) {
            context.aborted = runnable;
        }
    }

    @Override
    public void cancel(UUID uuid) {
        TeleportContextImpl context = this.contexts.get(uuid);
        if (context != null) {
            context.cancelled = true;
        }
    }

    @Override
    public synchronized void reset() {
        for (TeleportContextImpl context : this.contexts.values()) {
            context.cancelled = true;
        }
        this.contexts.clear();
    }

    private class TeleportContextImpl implements TeleportContext {

        private final UUID uuid;
        private final Entity entity;
        private final Location targetLocation;

        volatile Consumer<TeleportContext> before;
        volatile Consumer<Boolean> after = success -> {};
        volatile Runnable aborted = () -> {};
        volatile boolean cancelled = false;

        TeleportContextImpl(UUID uuid, Entity entity, Location targetLocation) {
            this.uuid = uuid;
            this.entity = entity;
            this.targetLocation = targetLocation;
        }

        @Override
        public UUID getId() {
            return this.uuid;
        }

        @Override
        public Entity getEntity() {
            return this.entity;
        }

        @Override
        public Location getTargetLocation() {
            return this.targetLocation;
        }

        @Override
        public boolean isCancelled() {
            return this.cancelled;
        }

        private void start() {
            Lib.instance.getScheduler().runAtRegion(this.targetLocation, i -> {
                if (this.cancelled) {
                    this.finish(this.aborted);
                    return;
                }
                if (!(entity instanceof Player player)) {
                    this.finish(this.aborted);
                    return;
                }

                if (this.before != null) {
                    this.before.accept(this);
                }

                for (int y = 0; y <= this.targetLocation.getWorld().getMaxHeight(); y++) {
                    if (this.targetLocation.clone().add(0, y, 0).getBlock().isEmpty()) {
                        this.targetLocation.add(0, y, 0);
                        break;
                    }
                }

                Lib.instance.getScheduler().runAtEntity(this.entity, t -> {
                    if (this.cancelled) {
                        this.finish(this.aborted);
                        return;
                    }

                    boolean isFolia = Scheduler.isFolia();
                    boolean eventCancelled = false;

                    if (isFolia) {
                        PlayerTeleportEvent event = new PlayerTeleportEvent(player, this.entity.getLocation(), this.targetLocation, PlayerTeleportEvent.TeleportCause.PLUGIN);
                        eventCancelled = !event.callEvent();
                    }

                    if (eventCancelled) {
                        finish(() -> {
                            this.after.accept(false);
                            this.entity.sendMessage(LibConfigUtils.t("function.teleport.error"));
                        });
                        return;
                    }

                    this.entity.teleportAsync(this.targetLocation, PlayerTeleportEvent.TeleportCause.PLUGIN).thenAccept(status -> finish(() -> {
                        if (status) {
                            Lib.instance.getScheduler().runAtEntity(player, o -> player.playSound(Sound.sound(ENTITY_ENDER_EYE_DEATH, SoundCategory.PLAYERS, 1.0f, 1.0f)), null);
                        }
                        this.after.accept(status);
                        this.entity.sendMessage(LibConfigUtils.t(status ? "function.teleport.success" : "function.teleport.error"));
                    }));
                }, () -> finish(() -> this.entity.sendMessage(LibConfigUtils.t("function.teleport.error"))));
            });
        }

        private void finish(Runnable tail) {
            contexts.remove(this.uuid);
            tail.run();
        }
    }

}
