package com.navidad;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public final class ModItems {
    /** Material navideño: un poco mejor que la netherite (más durabilidad, velocidad y daño), sin pasarse. */
    public static final Tier NAVIDAD = new Tier() {
        @Override
        public int getUses() {
            return 3000; // netherite: 2031
        }

        @Override
        public float getSpeed() {
            return 10.0f; // netherite: 9
        }

        @Override
        public float getAttackDamageBonus() {
            return 5.0f; // netherite: 4
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 20;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.DIAMOND);
        }
    };

    /** Daño total de la espada de caramelo: 14 (1 base del jugador + 13 de la espada). */
    private static final double DANO_ESPADA_MODIFICADOR = 13.0;

    public static final Item REGALO_ESCUDO = register("regalo_escudo",
            new RegaloShieldItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final Item CARAMELO_ESPADA = register("caramelo_espada",
            new CaramelSwordItem(new Item.Properties().rarity(Rarity.RARE).attributes(
                    SwordItem.createAttributes(Tiers.DIAMOND,
                            (int) (DANO_ESPADA_MODIFICADOR - Tiers.DIAMOND.getAttackDamageBonus()), -2.4f))));

    public static final Item ESPADA = register("navidad_espada", new SwordItem(NAVIDAD,
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(SwordItem.createAttributes(NAVIDAD, 3, -2.4f))));
    public static final Item PICO = register("navidad_pico", new PickaxeItem(NAVIDAD,
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(PickaxeItem.createAttributes(NAVIDAD, 1.0f, -2.8f))));
    public static final Item HACHA = register("navidad_hacha", new AxeItem(NAVIDAD,
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(AxeItem.createAttributes(NAVIDAD, 5.0f, -3.0f))));
    public static final Item PALA = register("navidad_pala", new ShovelItem(NAVIDAD,
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(ShovelItem.createAttributes(NAVIDAD, 1.5f, -3.0f))));
    public static final Item AZADA = register("navidad_azada", new HoeItem(NAVIDAD,
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(HoeItem.createAttributes(NAVIDAD, -4.0f, 0.0f))));
    public static final Item BASTON = register("navidad_baston",
            new BastonItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(NavidadMod.MOD_ID, name), item);
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(REGALO_ESCUDO);
            entries.accept(CARAMELO_ESPADA);
            entries.accept(ESPADA);
            entries.accept(HACHA);
            entries.accept(BASTON);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(PICO);
            entries.accept(PALA);
            entries.accept(AZADA);
        });
    }

    private ModItems() {
    }
}
