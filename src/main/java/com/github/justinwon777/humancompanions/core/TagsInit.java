package com.github.justinwon777.humancompanions.core;

import com.github.justinwon777.humancompanions.HumanCompanions;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class TagsInit {
    public static final class Items {
        public static final TagKey<Item> AXES = TagKey.create(Registries.ITEM, HumanCompanions.id("axes"));
        public static final TagKey<Item> SWORDS = TagKey.create(Registries.ITEM, HumanCompanions.id("swords"));
        public static final TagKey<Item> SPEARS = TagKey.create(Registries.ITEM, HumanCompanions.id("spears"));

        private Items() {
        }
    }

    private TagsInit() {
    }
}
