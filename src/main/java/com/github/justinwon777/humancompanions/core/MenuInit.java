package com.github.justinwon777.humancompanions.core;

import com.github.justinwon777.humancompanions.HumanCompanions;
import com.github.justinwon777.humancompanions.container.CompanionContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class MenuInit {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, HumanCompanions.MOD_ID);

    public static final RegistryObject<MenuType<CompanionContainer>> COMPANION = MENUS.register("companion",
            () -> IForgeMenuType.create(CompanionContainer::fromNetwork));

    private MenuInit() {
    }
}
