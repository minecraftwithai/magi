package io.github.minecraftwithai.magi.world;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.minecraftwithai.magi.MagiWorld;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** A place with a cellar: the land is shaped to its ground, and not to its lowest layer as the game does. */
public final class CellarElement extends SinglePoolElement {
    public static final Codec<CellarElement> CODEC = RecordCodecBuilder.create(instance -> instance.group(templateCodec(), processorsCodec(), projectionCodec(),
            Codec.intRange(0, 64).fieldOf("ground").forGetter(element -> element.ground)).apply(instance, CellarElement::new));

    /** How many layers are under the one that takes the place of the grass. */
    private final int ground;

    private CellarElement(Either<ResourceLocation, StructureTemplate> template, Holder<StructureProcessorList> processors, StructureTemplatePool.Projection projection, int ground) {
        super(template, processors, projection);
        this.ground = ground;
    }

    @Override
    public int getGroundLevelDelta() {
        return ground + super.getGroundLevelDelta();
    }

    @Override
    public StructurePoolElementType<?> getType() {
        return MagiWorld.CELLAR.get();
    }
}
