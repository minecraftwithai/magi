package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.world.CellarElement;
import io.github.minecraftwithai.magi.world.DeepLakeFeature;
import io.github.minecraftwithai.magi.world.FallenLogFeature;
import io.github.minecraftwithai.magi.world.FoundationFeature;
import io.github.minecraftwithai.magi.world.GloomTreeFeature;
import io.github.minecraftwithai.magi.world.OutsideClearings;
import io.github.minecraftwithai.magi.world.PalmFeature;
import io.github.minecraftwithai.magi.world.ReefGroundFeature;
import io.github.minecraftwithai.magi.world.SunkenStructure;
import io.github.minecraftwithai.magi.world.TriangleGroundFeature;
import io.github.minecraftwithai.magi.world.trench.TrenchPiece;
import io.github.minecraftwithai.magi.world.trench.TrenchStructure;
import io.github.minecraftwithai.magi.world.trench.WreckPiece;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** What the lands of the mod need besides their files. */
public final class MagiWorld {
    /** Its land is a file: {@code worldgen/biome/creatures_grove.json}. */
    public static final ResourceKey<Biome> CREATURES_GROVE = ResourceKey.create(Registries.BIOME, Magi.id("creatures_grove"));
    /** Where it is always night: {@code worldgen/biome/haunted_forest.json}. */
    public static final ResourceKey<Biome> HAUNTED_FOREST = ResourceKey.create(Registries.BIOME, Magi.id("haunted_forest"));

    /** Shallow and clear: {@code worldgen/biome/tide_reef.json}. */
    public static final ResourceKey<Biome> TIDE_REEF = ResourceKey.create(Registries.BIOME, Magi.id("tide_reef"));

    /** Deep and dark, and nothing finds its way in it: {@code worldgen/biome/bermuda_triangle.json}. */
    public static final ResourceKey<Biome> BERMUDA_TRIANGLE = ResourceKey.create(Registries.BIOME, Magi.id("bermuda_triangle"));

    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, Magi.ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Magi.ID);
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Magi.ID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, Magi.ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, Magi.ID);
    private static final DeferredRegister<StructurePoolElementType<?>> ELEMENTS = DeferredRegister.create(Registries.STRUCTURE_POOL_ELEMENT, Magi.ID);

    public static final RegistryObject<PlacementModifierType<OutsideClearings>> OUTSIDE_CLEARINGS = PLACEMENTS.register("outside_clearings", () -> () -> OutsideClearings.CODEC);
    /** For a place with something under the ground. */
    public static final RegistryObject<StructurePoolElementType<CellarElement>> CELLAR = ELEMENTS.register("cellar", () -> () -> CellarElement.CODEC);
    /** For a place on the floor of the sea. */
    public static final RegistryObject<StructureType<SunkenStructure>> SUNKEN = STRUCTURES.register("sunken", () -> () -> SunkenStructure.CODEC);
    public static final RegistryObject<StructureType<TrenchStructure>> TRENCH = STRUCTURES.register("trench", () -> () -> TrenchStructure.CODEC);
    public static final RegistryObject<StructurePieceType> TRENCH_PIECE = PIECES.register("trench", () -> (context, tag) -> new TrenchPiece(tag));
    public static final RegistryObject<StructurePieceType> WRECK_PIECE = PIECES.register("wreck", () -> (StructurePieceType.StructureTemplateType) WreckPiece::new);
    public static final RegistryObject<FoundationFeature> FOUNDATION = FEATURES.register("foundation", FoundationFeature::new);
    public static final RegistryObject<DeepLakeFeature> DEEP_LAKE = FEATURES.register("deep_lake", DeepLakeFeature::new);
    public static final RegistryObject<FallenLogFeature> FALLEN_LOG = FEATURES.register("fallen_log", FallenLogFeature::new);
    public static final RegistryObject<GloomTreeFeature> GLOOM_TREE = FEATURES.register("gloom_tree", GloomTreeFeature::new);
    public static final RegistryObject<PalmFeature> PALM = FEATURES.register("palm", PalmFeature::new);
    public static final RegistryObject<ReefGroundFeature> REEF_GROUND = FEATURES.register("reef_ground", ReefGroundFeature::new);
    public static final RegistryObject<TriangleGroundFeature> TRIANGLE_GROUND = FEATURES.register("triangle_ground", TriangleGroundFeature::new);
    /** The biome asks for it all day long; who draws it only accepts by night. */
    public static final RegistryObject<SimpleParticleType> FIREFLY = PARTICLES.register("firefly", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> GLOOM_MIST = PARTICLES.register("gloom_mist", () -> new SimpleParticleType(false));

    private MagiWorld() {
    }

    static void register(IEventBus bus) {
        FEATURES.register(bus);
        PARTICLES.register(bus);
        PLACEMENTS.register(bus);
        ELEMENTS.register(bus);
        STRUCTURES.register(bus);
        PIECES.register(bus);
    }
}
