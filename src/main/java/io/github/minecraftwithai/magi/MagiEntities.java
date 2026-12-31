package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.spell.FireBolt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MagiEntities {
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Magi.ID);

    /** It lives for a second or two, so it is not saved with the world. */
    public static final RegistryObject<EntityType<FireBolt>> FIRE_BOLT = ENTITIES.register("fire_bolt", () ->
            EntityType.Builder.<FireBolt>of(FireBolt::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(6)
                    .updateInterval(2).noSummon().noSave().fireImmune().build("fire_bolt"));

    private MagiEntities() {
    }
}
