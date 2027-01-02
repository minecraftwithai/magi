package io.github.minecraftwithai.magi.book;

import io.github.minecraftwithai.magi.tree.PalmPart;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/** One page of a {@link FieldBook}: it is written when the player sees what it is about. */
public sealed interface FieldPage {
    String id();

    /** How a creature takes the player who did nothing to it. */
    enum Mood {
        GENTLE, NEUTRAL, HOSTILE
    }

    /**
     * @param plants one, or some that share the page
     * @param home   a block of where it grows
     * @param rarity from 1, common, to 4, epic
     * @param use    empty while nobody knows what it is for
     */
    record Plant(String id, List<Supplier<? extends ItemLike>> plants, Supplier<? extends ItemLike> home, int rarity,
                 List<Supplier<? extends ItemLike>> use) implements FieldPage {
        boolean isOf(Block block) {
            return block instanceof PalmPart && id.equals(PalmPart.PAGE) || plants.stream().map(plant -> plant.get().asItem()).anyMatch(item -> item instanceof BlockItem plant && plant.getBlock() == block);
        }
    }

    /** @param gives what it leaves or gives, the best first */
    record Creature(String id, Supplier<? extends EntityType<? extends LivingEntity>> type, Mood mood,
                    List<Supplier<? extends ItemLike>> gives) implements FieldPage {
    }

    /** @param where the block or the tool it is made with */
    record Brew(String id, Supplier<? extends ItemLike> made, List<Supplier<? extends ItemLike>> needs, Supplier<? extends ItemLike> where)
            implements FieldPage {
    }

    record Spell(Page page) implements FieldPage {
        @Override
        public String id() {
            return page.id();
        }
    }

    static List<ItemStack> stacks(List<Supplier<? extends ItemLike>> items) {
        return items.stream().map(item -> new ItemStack(item.get())).toList();
    }

    default Component title(FieldBook book) {
        if (this instanceof Creature creature) {
            return creature.type().get().getDescription();
        }
        if (this instanceof Brew brew) {
            return brew.made().get().asItem().getDescription();
        }
        return this instanceof Spell spell ? spell.page().title() : Component.translatable(key(book));
    }

    default Component text(FieldBook book) {
        return Component.translatable((this instanceof Spell ? "magi.page." + id() : key(book)) + ".text");
    }

    /** Where its words are in the language files. */
    default String key(FieldBook book) {
        return "magi.field." + book.id() + "." + id();
    }
}
