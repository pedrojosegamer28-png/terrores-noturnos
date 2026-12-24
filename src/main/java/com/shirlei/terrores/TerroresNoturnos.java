package com.shirlei.terrores;

import com.shirlei.terrores.entity.HorrorMob;
import com.shirlei.terrores.entity.HorrorSpawner;
import com.shirlei.terrores.item.LivroEnaljackItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public class TerroresNoturnos implements ModInitializer {

    public static final String MOD_ID = "terroresnoturnos";

    public static final EntityType<HorrorMob.Enaljack> ENALJACK = Registry.register(
            Registries.ENTITY_TYPE, id("enaljack"),
            EntityType.Builder.create(HorrorMob.Enaljack::new, SpawnGroup.MONSTER).dimensions(0.7F, 2.2F).build());

    public static final EntityType<HorrorMob.Boca> BOCA = Registry.register(
            Registries.ENTITY_TYPE, id("boca"),
            EntityType.Builder.create(HorrorMob.Boca::new, SpawnGroup.MONSTER).dimensions(0.9F, 2.0F).build());

    public static final EntityType<HorrorMob.Vigia> VIGIA = Registry.register(
            Registries.ENTITY_TYPE, id("vigia"),
            EntityType.Builder.create(HorrorMob.Vigia::new, SpawnGroup.MONSTER).dimensions(0.6F, 1.9F).build());

    public static final EntityType<HorrorMob.Rastejador> RASTEJADOR = Registry.register(
            Registries.ENTITY_TYPE, id("rastejador"),
            EntityType.Builder.create(HorrorMob.Rastejador::new, SpawnGroup.MONSTER).dimensions(0.8F, 0.9F).build());

    public static final EntityType<HorrorMob.Enforcado> ENFORCADO = Registry.register(
            Registries.ENTITY_TYPE, id("enforcado"),
            EntityType.Builder.create(HorrorMob.Enforcado::new, SpawnGroup.MONSTER).dimensions(0.7F, 2.1F).build());

    public static final EntityType<HorrorMob.Sussurador> SUSSURRADOR = Registry.register(
            Registries.ENTITY_TYPE, id("sussurador"),
            EntityType.Builder.create(HorrorMob.Sussurador::new, SpawnGroup.MONSTER).dimensions(0.6F, 1.9F).build());

    public static final Item LIVRO_ENALJACK = Registry.register(
            Registries.ITEM, id("livro_enaljack"),
            new LivroEnaljackItem(new Item.Settings().maxCount(1)));

    public static final Item EGG_ENALJACK = egg("enaljack", ENALJACK, 0x37443a, 0xd9d2c8);
    public static final Item EGG_BOCA = egg("boca", BOCA, 0x1b1b1b, 0x8c1c1c);
    public static final Item EGG_VIGIA = egg("vigia", VIGIA, 0x3a3a44, 0xc9c9d4);
    public static final Item EGG_RASTEJADOR = egg("rastejador", RASTEJADOR, 0x22252a, 0x6b6b6b);
    public static final Item EGG_ENFORCADO = egg("enforcado", ENFORCADO, 0x2b3138, 0x9aa4ad);
    public static final Item EGG_SUSSURRADOR = egg("sussurador", SUSSURRADOR, 0x14121a, 0x7a6f8c);

    private static Identifier id(String name) {
        return Identifier.of(MOD_ID, name);
    }

    private static Item egg(String name, EntityType<? extends MobEntity> type, int a, int b) {
        return Registry.register(Registries.ITEM, id(name + "_spawn_egg"),
                new SpawnEggItem(type, a, b, new Item.Settings()));
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(ENALJACK, HorrorMob.stats(300.0D, 9.0D, 0.30D, 64.0D));
        FabricDefaultAttributeRegistry.register(BOCA, HorrorMob.stats(120.0D, 7.0D, 0.26D, 40.0D));
        FabricDefaultAttributeRegistry.register(VIGIA, HorrorMob.stats(90.0D, 5.0D, 0.28D, 64.0D));
        FabricDefaultAttributeRegistry.register(RASTEJADOR, HorrorMob.stats(60.0D, 4.0D, 0.36D, 40.0D));
        FabricDefaultAttributeRegistry.register(ENFORCADO, HorrorMob.stats(140.0D, 10.0D, 0.30D, 40.0D));
        FabricDefaultAttributeRegistry.register(SUSSURRADOR, HorrorMob.stats(80.0D, 3.0D, 0.26D, 40.0D));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(EGG_ENALJACK);
            entries.add(EGG_BOCA);
            entries.add(EGG_VIGIA);
            entries.add(EGG_RASTEJADOR);
            entries.add(EGG_ENFORCADO);
            entries.add(EGG_SUSSURRADOR);
            entries.add(LIVRO_ENALJACK);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 100 != 0) return;
            for (ServerWorld world : server.getWorlds()) {
                HorrorSpawner.tick(world);
            }
        });
    }
}
