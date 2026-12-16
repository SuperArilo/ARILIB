package com.tty.lib.command;

import com.tty.api.command.InfoMessageListener;
import com.tty.lib.tool.LibConfigUtils;
import net.kyori.adventure.text.Component;

import java.util.concurrent.CompletableFuture;

public class LibBaseInfoMessages implements InfoMessageListener {

    @Override
    public CompletableFuture<Component> tokenNotAllow() {
        return LibConfigUtils.tAsync("function.public.fail");
    }

    @Override
    public CompletableFuture<Component> onlyUseInGame() {
        return LibConfigUtils.tAsync("function.public.not-player");
    }

    @Override
    public CompletableFuture<Component> disableInGame() {
        return LibConfigUtils.tAsync("base.command.disabled");
    }

    @Override
    public CompletableFuture<Component> taskAlreadyExits() {
        return LibConfigUtils.tAsync("base.task.already-exits");
    }

}
