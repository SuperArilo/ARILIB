package com.tty.lib.command;

import com.tty.api.command.BaseRequiredArgumentCommand;
import com.tty.lib.Lib;
import com.tty.lib.tool.LibConfigUtils;
import com.tty.api.annotations.command.InfoMessages;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;


@InfoMessages(base = LibBaseInfoMessages.class)
public abstract class RequiredArgumentCommand<T> extends BaseRequiredArgumentCommand<T> {

    protected RequiredArgumentCommand() {
        super(Lib.instance);
    }

    @Override
    protected boolean havePermission(CommandSender sender, String permission) {
        return Lib.PERMISSION_SERVICE.hasPermission(sender, permission);
    }

    @Override
    protected boolean isEnableInGame() {
        return true;
    }

}
