package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.spell.FireBolt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiEntities {
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Magi.ID);

    /** It lives for a second or two, so it is not saved with the world. */
    public static final RegistryObject<EntityType<FireBolt>> FIRE_BOLT = ENTITIES.register("fire_bolt", () ->
            EntityType.Builder.<FireBolt>of(FireBolt::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(6)
                    .updateInterval(2).noSummon().noSave().fireImmune().build("fire_bolt"));

    public static final RegistryObject<EntityType<MoonRabbit>> MOON_RABBIT = ENTITIES.register("moon_rabbit", () ->
            EntityType.Builder.of(MoonRabbit::new, MobCategory.CREATURE).sized(0.4f, 0.5f).clientTrackingRange(8).build("moon_rabbit"));

    private MagiEntities() {
    }

    static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(MOON_RABBIT.get(), MoonRabbit.createAttributes().build());
    }

    static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(MOON_RABBIT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                MoonRabbit::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
