package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.arms.FlyingAnchor;
import io.github.minecraftwithai.magi.arms.FlyingRay;
import io.github.minecraftwithai.magi.arms.MagicArrow;
import io.github.minecraftwithai.magi.arms.Pebble;
import io.github.minecraftwithai.magi.arms.StaffFlame;
import io.github.minecraftwithai.magi.arms.WatcherBlade;
import io.github.minecraftwithai.magi.brew.RuneCircle;
import io.github.minecraftwithai.magi.creature.MoonRabbit;
import io.github.minecraftwithai.magi.creature.Raven;
import io.github.minecraftwithai.magi.creature.SunCow;
import io.github.minecraftwithai.magi.creature.WitchToad;
import io.github.minecraftwithai.magi.creature.beast.Basilisk;
import io.github.minecraftwithai.magi.creature.beast.LakeMonster;
import io.github.minecraftwithai.magi.creature.beast.Ogre;
import io.github.minecraftwithai.magi.creature.beast.TrenchLeviathan;
import io.github.minecraftwithai.magi.creature.core.Births;
import io.github.minecraftwithai.magi.creature.core.Spit;
import io.github.minecraftwithai.magi.creature.dragon.ElementDragon;
import io.github.minecraftwithai.magi.creature.field.FarmerGiant;
import io.github.minecraftwithai.magi.creature.field.FieldGoblin;
import io.github.minecraftwithai.magi.creature.field.MarshCobra;
import io.github.minecraftwithai.magi.creature.field.MossBoar;
import io.github.minecraftwithai.magi.creature.field.PlainsCentaur;
import io.github.minecraftwithai.magi.creature.field.StormGriffin;
import io.github.minecraftwithai.magi.creature.field.WitchRat;
import io.github.minecraftwithai.magi.creature.grove.BluebellDuck;
import io.github.minecraftwithai.magi.creature.grove.ElixirSlime;
import io.github.minecraftwithai.magi.creature.grove.GroveElf;
import io.github.minecraftwithai.magi.creature.grove.OrchidFairy;
import io.github.minecraftwithai.magi.creature.grove.PearlUnicorn;
import io.github.minecraftwithai.magi.creature.grove.StarOwl;
import io.github.minecraftwithai.magi.creature.haunted.CrownSpider;
import io.github.minecraftwithai.magi.creature.haunted.CrownSpiderling;
import io.github.minecraftwithai.magi.creature.haunted.DarkSorcerer;
import io.github.minecraftwithai.magi.creature.haunted.Ghost;
import io.github.minecraftwithai.magi.creature.haunted.IslandSkeleton;
import io.github.minecraftwithai.magi.creature.haunted.NightWerewolf;
import io.github.minecraftwithai.magi.creature.nether.Salamander;
import io.github.minecraftwithai.magi.creature.nether.SalamanderMother;
import io.github.minecraftwithai.magi.creature.nether.SoulWraith;
import io.github.minecraftwithai.magi.creature.sea.CoralFlamingo;
import io.github.minecraftwithai.magi.creature.sea.GlowSeahorse;
import io.github.minecraftwithai.magi.creature.sea.MotherOfTides;
import io.github.minecraftwithai.magi.creature.sea.ReefMermaid;
import io.github.minecraftwithai.magi.creature.sea.StormEel;
import io.github.minecraftwithai.magi.creature.sea.TideCrab;
import io.github.minecraftwithai.magi.crystal.CrystalBolt;
import io.github.minecraftwithai.magi.spell.FireBolt;
import io.github.minecraftwithai.magi.tower.Boulder;
import io.github.minecraftwithai.magi.tower.TowerGolem;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiEntities {
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Magi.ID);
    private static final Map<RegistryObject<? extends EntityType<? extends Mob>>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();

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

    public static final RegistryObject<EntityType<ElixirSlime>> ELIXIR_SLIME = creature("elixir_slime", ElixirSlime::new, ElixirSlime::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1.3f, 1.2f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<StarOwl>> STAR_OWL = creature("star_owl", StarOwl::new, StarOwl::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.6f, 1.1f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<BluebellDuck>> BLUEBELL_DUCK = creature("bluebell_duck", BluebellDuck::new, BluebellDuck::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.5f, 0.9f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<OrchidFairy>> ORCHID_FAIRY = creature("orchid_fairy", OrchidFairy::new, OrchidFairy::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.6f, 1.3f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<GroveElf>> GROVE_ELF = creature("grove_elf", GroveElf::new, GroveElf::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.6f, 2).clientTrackingRange(8));
    public static final RegistryObject<EntityType<PearlUnicorn>> PEARL_UNICORN = creature("pearl_unicorn", PearlUnicorn::new, PearlUnicorn::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1.3f, 1.8f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<FieldGoblin>> FIELD_GOBLIN = creature("field_goblin", FieldGoblin::new, FieldGoblin::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(0.6f, 1.3f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<SunCow>> SUN_COW = creature("sun_cow", SunCow::new, SunCow::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.9f, 1.4f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<PlainsCentaur>> PLAINS_CENTAUR = creature("plains_centaur", PlainsCentaur::new, PlainsCentaur::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1.3f, 2.7f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<FarmerGiant>> FARMER_GIANT = creature("farmer_giant", FarmerGiant::new, FarmerGiant::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(2.4f, 5.2f).clientTrackingRange(12));
    public static final RegistryObject<EntityType<MarshCobra>> MARSH_COBRA = creature("marsh_cobra", MarshCobra::new, MarshCobra::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.8f, 0.7f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<WitchRat>> WITCH_RAT = creature("witch_rat", WitchRat::new, WitchRat::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.5f, 0.55f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<MossBoar>> MOSS_BOAR = creature("moss_boar", MossBoar::new, MossBoar::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1.1f, 1.5f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<StormGriffin>> STORM_GRIFFIN = creature("storm_griffin", StormGriffin::new, StormGriffin::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1.4f, 2.1f).clientTrackingRange(12));
    public static final RegistryObject<EntityType<Ghost>> LOST_GHOST = creature("lost_ghost", Ghost::new, Ghost::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(0.8f, 2).clientTrackingRange(8));
    public static final RegistryObject<EntityType<Ghost>> ANCIENT_GHOST = creature("ancient_ghost", Ghost::new, Ghost::createAncientAttributes,
            MobCategory.MONSTER, builder -> builder.sized(1, 2.6f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<NightWerewolf>> NIGHT_WEREWOLF = creature("night_werewolf", NightWerewolf::new, NightWerewolf::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(1, 2.3f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<CrownSpider>> CROWN_SPIDER = creature("crown_spider", CrownSpider::new, CrownSpider::createAttributes,
            MobCategory.MISC, builder -> builder.sized(2.8f, 1.9f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<CrownSpiderling>> CROWN_SPIDERLING = creature("crown_spiderling", CrownSpiderling::new, CrownSpiderling::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(0.7f, 0.5f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<DarkSorcerer>> DARK_SORCERER = creature("dark_sorcerer", DarkSorcerer::new, DarkSorcerer::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(0.6f, 2).clientTrackingRange(8));
    public static final RegistryObject<EntityType<IslandSkeleton>> ISLAND_SKELETON = creature("island_skeleton", IslandSkeleton::new, IslandSkeleton::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(0.6f, 1.99f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<ReefMermaid>> REEF_MERMAID = creature("reef_mermaid", ReefMermaid::new, ReefMermaid::createAttributes,
            MobCategory.WATER_CREATURE, builder -> builder.sized(0.9f, 2).clientTrackingRange(8));
    public static final RegistryObject<EntityType<CoralFlamingo>> CORAL_FLAMINGO = creature("coral_flamingo", CoralFlamingo::new, CoralFlamingo::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(0.6f, 1.5f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<GlowSeahorse>> GLOW_SEAHORSE = creature("glow_seahorse", GlowSeahorse::new, GlowSeahorse::createAttributes,
            MobCategory.WATER_CREATURE, builder -> builder.sized(0.5f, 0.9f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<TideCrab>> TIDE_CRAB = creature("tide_crab", TideCrab::new, TideCrab::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1, 0.75f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<StormEel>> STORM_EEL = creature("storm_eel", StormEel::new, StormEel::createAttributes,
            MobCategory.WATER_CREATURE, builder -> builder.sized(1.1f, 0.9f).clientTrackingRange(8));
    public static final RegistryObject<EntityType<MotherOfTides>> MOTHER_OF_TIDES = creature("mother_of_tides", MotherOfTides::new, MotherOfTides::createAttributes,
            MobCategory.MISC, builder -> builder.sized(4, 3).clientTrackingRange(12));
    public static final RegistryObject<EntityType<Salamander>> SALAMANDER = creature("salamander", Salamander::new, Salamander::createAttributes,
            MobCategory.CREATURE, builder -> builder.sized(1, 0.8f).clientTrackingRange(8).fireImmune());
    public static final RegistryObject<EntityType<SalamanderMother>> SALAMANDER_MOTHER = creature("salamander_mother", SalamanderMother::new, SalamanderMother::createAttributes,
            MobCategory.MISC, builder -> builder.sized(2.8f, 3.2f).clientTrackingRange(12).fireImmune());
    public static final RegistryObject<EntityType<SoulWraith>> SOUL_WRAITH = creature("soul_wraith", SoulWraith::new, SoulWraith::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(0.8f, 2.1f).clientTrackingRange(8).fireImmune());
    public static final RegistryObject<EntityType<ElementDragon>> FIRE_DRAGON = creature("fire_dragon", ElementDragon::new, ElementDragon::createAttributes,
            MobCategory.MISC, builder -> builder.sized(2.6f, 2.9f).clientTrackingRange(12).fireImmune());
    public static final RegistryObject<EntityType<ElementDragon>> ICE_DRAGON = creature("ice_dragon", ElementDragon::new, ElementDragon::createAttributes,
            MobCategory.MISC, builder -> builder.sized(2.6f, 2.9f).clientTrackingRange(12));
    public static final RegistryObject<EntityType<ElementDragon>> LIGHTNING_DRAGON = creature("lightning_dragon", ElementDragon::new, ElementDragon::createAttributes,
            MobCategory.MISC, builder -> builder.sized(2.6f, 2.9f).clientTrackingRange(12));
    public static final RegistryObject<EntityType<ElementDragon>> WATER_DRAGON = creature("water_dragon", ElementDragon::new, ElementDragon::createWaterAttributes,
            MobCategory.MISC, builder -> builder.sized(2.6f, 2.9f).clientTrackingRange(12));
    public static final RegistryObject<EntityType<Ogre>> OGRE = creature("ogre", Ogre::new, Ogre::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(1.9f, 2.7f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<Basilisk>> BASILISK = creature("basilisk", Basilisk::new, Basilisk::createAttributes,
            MobCategory.MONSTER, builder -> builder.sized(2.4f, 3.4f).clientTrackingRange(10));
    public static final RegistryObject<EntityType<LakeMonster>> LAKE_MONSTER = creature("lake_monster", LakeMonster::new, LakeMonster::createAttributes,
            MobCategory.MISC, builder -> builder.sized(2.6f, 3.6f).clientTrackingRange(12));
    public static final RegistryObject<EntityType<TrenchLeviathan>> TRENCH_LEVIATHAN = creature("trench_leviathan", TrenchLeviathan::new, TrenchLeviathan::createAttributes,
            MobCategory.MISC, builder -> builder.sized(5, 5).clientTrackingRange(14));

    /** What they throw. */
    public static final RegistryObject<EntityType<Spit>> SPIT = ENTITIES.register("spit", () ->
            EntityType.Builder.<Spit>of(Spit::new, MobCategory.MISC).sized(0.35f, 0.35f).clientTrackingRange(6)
                    .updateInterval(2).noSummon().noSave().fireImmune().build("spit"));

    /** What the players throw, and the sword that turns around them. */
    public static final RegistryObject<EntityType<Pebble>> PEBBLE = shot("pebble", Pebble::new, 0.25f);
    public static final RegistryObject<EntityType<StaffFlame>> STAFF_FLAME = shot("staff_flame", StaffFlame::new, 0.4f);
    public static final RegistryObject<EntityType<CrystalBolt>> CRYSTAL_BOLT = shot("crystal_bolt", CrystalBolt::new, 0.4f);
    public static final RegistryObject<EntityType<FlyingAnchor>> FLYING_ANCHOR = shot("flying_anchor", FlyingAnchor::new, 0.8f);
    public static final RegistryObject<EntityType<FlyingRay>> FLYING_RAY = shot("flying_ray", FlyingRay::new, 0.8f);
    public static final RegistryObject<EntityType<WatcherBlade>> WATCHER_BLADE = shot("watcher_blade", WatcherBlade::new, 0.4f);
    public static final RegistryObject<EntityType<MagicArrow>> MAGIC_ARROW = ENTITIES.register("magic_arrow", () ->
            EntityType.Builder.<MagicArrow>of(MagicArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20)
                    .build("magic_arrow"));

    private MagiEntities() {
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> shot(String name, EntityType.EntityFactory<T> factory, float size) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC).sized(size, size).clientTrackingRange(6)
                .updateInterval(1).noSummon().noSave().fireImmune().build(name));
    }

    private static <T extends Mob> RegistryObject<EntityType<T>> creature(String name, EntityType.EntityFactory<T> factory,
                                                                          Supplier<AttributeSupplier.Builder> attributes, MobCategory category,
                                                                          UnaryOperator<EntityType.Builder<T>> more) {
        RegistryObject<EntityType<T>> type = ENTITIES.register(name, () -> more.apply(EntityType.Builder.of(factory, category)).build(name));
        ATTRIBUTES.put(type, attributes);
        return type;
    }

    static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(MOON_RABBIT.get(), MoonRabbit.createAttributes().build());
        event.put(RAVEN.get(), Raven.createAttributes().build());
        event.put(WITCH_TOAD.get(), WitchToad.createAttributes().build());
        event.put(TOWER_GOLEM.get(), TowerGolem.createAttributes().build());
        ATTRIBUTES.forEach((type, attributes) -> event.put(type.get(), attributes.get().build()));
    }

    static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(MOON_RABBIT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                MoonRabbit::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        // Also over the leaves.
        event.register(RAVEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, Raven::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(WITCH_TOAD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WitchToad::checkFrogSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ELIXIR_SLIME.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheLight, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(STAR_OWL.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING,
                Births::overLeaves, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(BLUEBELL_DUCK.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ORCHID_FAIRY.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(GROVE_ELF.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PEARL_UNICORN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(FIELD_GOBLIN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::evenByDay, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SUN_COW.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PLAINS_CENTAUR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(FARMER_GIANT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(MARSH_COBRA.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheLight, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(WITCH_RAT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(MOSS_BOAR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overGrass, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(STORM_GRIFFIN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheLight, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(LOST_GHOST.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ANCIENT_GHOST.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(NIGHT_WEREWOLF.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::byNight, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(DARK_SORCERER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ISLAND_SKELETON.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(REEF_MERMAID.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                Births::inWater, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(CORAL_FLAMINGO.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overSand, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(GLOW_SEAHORSE.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                Births::inWater, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(TIDE_CRAB.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::overSand, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(STORM_EEL.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                Births::inTheStorm, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SALAMANDER.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::nearLava, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SOUL_WRAITH.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(OGRE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(BASILISK.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Births::inTheDark, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
