package com.tty.lib.services.impl;

import com.tty.lib.Lib;
import com.tty.api.service.NBTDataService;
import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.iface.NBTFileHandle;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.World;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class NBTDataServiceImpl implements NBTDataService {

    @Override
    public NBTFileHandle getData(String playerUUID) {
        try {
            UUID.fromString(playerUUID);
        } catch (IllegalArgumentException ignored) {
            Lib.instance.getLog().error("invalid player uuid: {}", playerUUID);
            return null;
        }

        File playerDataFile = this.locatePlayerDataFile(playerUUID);
        if (playerDataFile == null) {
            Lib.instance.getLog().debug("player data file not found for {}.", playerUUID);
            return null;
        }

        try {
            return NBT.getFileHandle(playerDataFile);
        } catch (IOException e) {
            Lib.instance.getLog().error(e, "load file data {} error. ", playerUUID);
            return null;
        }
    }

    private File locatePlayerDataFile(String playerUUID) {
        File worldRoot = this.getWorldRoot();

        File newLayoutFile = new File(new File(new File(worldRoot, "players"), "data"), playerUUID + ".dat");
        if (newLayoutFile.exists()) return newLayoutFile;

        File oldLayoutFile = new File(new File(worldRoot, "playerdata"), playerUUID + ".dat");
        if (oldLayoutFile.exists()) return oldLayoutFile;

        return null;
    }

    private File getWorldRoot() {
        Server server = Bukkit.getServer();

        try {
            Method getter = server.getClass().getMethod("getLevelDirectory");
            Object result = getter.invoke(server);
            if (result instanceof Path path) {
                return path.toFile();
            }
        } catch (ReflectiveOperationException ignored) {}

        List<? extends World> worlds = Bukkit.getWorlds();
        for (World world : worlds) {
            if (world.getEnvironment() == World.Environment.NORMAL) {
                return world.getWorldFolder();
            }
        }
        if (!worlds.isEmpty()) {
            return worlds.getFirst().getWorldFolder();
        }

        return server.getWorldContainer();
    }

}
