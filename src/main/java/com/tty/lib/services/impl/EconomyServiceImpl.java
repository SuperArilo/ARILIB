package com.tty.lib.services.impl;

import com.tty.api.service.EconomyService;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

public record EconomyServiceImpl(Economy economy) implements EconomyService {

    @Override
    @Nullable
    public EconomyResponse depositPlayer(Player player, double cost) {
        if (!this.isNull()) return this.economy.depositPlayer(player, cost);
        return null;
    }

    @Override
    @Nullable
    public EconomyResponse withdrawPlayer(Player player, double cost) {
        if(!this.isNull()) return this.economy.withdrawPlayer(player, cost);
        return null;
    }

    @Override
    public Double getBalance(Player player) {
        if (!this.isNull()) return this.economy.getBalance(player);
        return 0.0;
    }

    @Override
    public boolean hasEnoughBalance(Player player, double cost) {
        if(this.isNull()) return true;
        return this.getBalance(player) >= cost;
    }

    @Override
    @Nullable
    public String getNamePlural() {
        if (this.isNull()) return null;
        return this.economy.currencyNamePlural();
    }

    @Override
    @Nullable
    public String getNameSingular() {
        if (this.isNull()) return null;
        return this.economy.currencyNameSingular();
    }

    @Override
    public boolean isNull() {
        return this.economy == null;
    }

}