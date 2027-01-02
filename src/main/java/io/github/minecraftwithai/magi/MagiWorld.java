package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.world.DeepLakeFeature;
import io.github.minecraftwithai.magi.world.FallenLogFeature;
import io.github.minecraftwithai.magi.world.FoundationFeature;
import io.github.minecraftwithai.magi.world.OutsideClearings;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** What the lands of the mod need besides their files. */
public final class MagiWorld {
    /** Its land is a file: {@code worldgen/biome/creatures_grove.json}. */
    public static final ResourceKey<Biome> CREATURES_GROVE = ResourceKey.create(Registries.BIOME, Magi.id("creatures_grove"));

    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, Magi.ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Magi.ID);
    private static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Magi.ID);

    public static final RegistryObject<PlacementModifierType<OutsideClearings>> OUTSIDE_CLEARINGS = PLACEMENTS.register("outside_clearings", () -> () -> OutsideClearings.CODEC);
    public static final RegistryObject<FoundationFeature> FOUNDATION = FEATURES.register("foundation", FoundationFeature::new);
    public static final RegistryObject<DeepLakeFeature> DEEP_LAKE = FEATURES.register("deep_lake", DeepLakeFeature::new);
    public static final RegistryObject<FallenLogFeature> FALLEN_LOG = FEATURES.register("fallen_log", FallenLogFeature::new);
    /** The biome asks for it all day long; who draws it only accepts by night. */
    public static final RegistryObject<SimpleParticleType> FIREFLY = PARTICLES.register("firefly", () -> new SimpleParticleType(false));

    private MagiWorld() {
    }

    static void register(IEventBus bus) {
        FEATURES.register(bus);
        PARTICLES.register(bus);
        PLACEMENTS.register(bus);
    }
}
