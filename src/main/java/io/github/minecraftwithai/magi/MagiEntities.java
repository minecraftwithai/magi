package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.brew.RuneCircle;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.creature.Raven;
import io.github.minecraftwithai.magi.creature.WitchToad;
import io.github.minecraftwithai.magi.spell.FireBolt;
import io.github.minecraftwithai.magi.tower.Boulder;
import io.github.minecraftwithai.magi.tower.TowerGolem;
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

    public static final RegistryObject<EntityType<Raven>> RAVEN = ENTITIES.register("raven", () ->
            EntityType.Builder.of(Raven::new, MobCategory.CREATURE).sized(0.5f, 0.8f).clientTrackingRange(8).build("raven"));

    public static final RegistryObject<EntityType<WitchToad>> WITCH_TOAD = ENTITIES.register("witch_toad", () ->
            EntityType.Builder.of(WitchToad::new, MobCategory.CREATURE).sized(0.65f, 0.65f).clientTrackingRange(10).build("witch_toad"));

    /** It lives for three seconds. */
    public static final RegistryObject<EntityType<RuneCircle>> RUNE_CIRCLE = ENTITIES.register("rune_circle", () ->
            EntityType.Builder.<RuneCircle>of(RuneCircle::new, MobCategory.MISC).sized(3, 0.1f).clientTrackingRange(4)
                    .updateInterval(RuneCircle.END).noSummon().noSave().fireImmune().build("rune_circle"));

    /** The door of the tower is three blocks wide: it goes through. */
    public static final RegistryObject<EntityType<TowerGolem>> TOWER_GOLEM = ENTITIES.register("tower_golem", () ->
            EntityType.Builder.of(TowerGolem::new, MobCategory.MISC).sized(1.9f, 2.9f).clientTrackingRange(10).build("tower_golem"));

    public static final RegistryObject<EntityType<Boulder>> BOULDER = ENTITIES.register("boulder", () ->
            EntityType.Builder.<Boulder>of(Boulder::new, MobCategory.MISC).sized(0.9f, 0.9f).clientTrackingRange(6)
                    .updateInterval(2).noSummon().noSave().build("boulder"));

    private MagiEntities() {
    }

    static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(MOON_RABBIT.get(), MoonRabbit.createAttributes().build());
        event.put(RAVEN.get(), Raven.createAttributes().build());
        event.put(WITCH_TOAD.get(), WitchToad.createAttributes().build());
        event.put(TOWER_GOLEM.get(), TowerGolem.createAttributes().build());
    }

    static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(MOON_RABBIT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                MoonRabbit::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        // Also over the leaves.
        event.register(RAVEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, Raven::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(WITCH_TOAD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WitchToad::checkFrogSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
