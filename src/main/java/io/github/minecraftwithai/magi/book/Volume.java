package io.github.minecraftwithai.magi.book;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiItems;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** What is written in each Recipe Book. The volumes after the first only have their opening until there are potions. */
public enum Volume {
    I(leaf("welcome"),
            leaf("brew", MagiItems.WITCH_FINGER, MagiItems.MOON_RABBIT_TAIL, MagiItems.RAVEN_FEATHER, MagiItems.WITCH_TOAD_FOOT,
                    () -> Items.BONE, () -> Items.SUGAR, () -> Items.POPPY),
            crafting("spoon", "wooden_spoon"),
            leaf("drink", MagiItems.WOODEN_SPOON, () -> Items.GLASS_BOTTLE, MagiItems.WITCH_BREW),
            crafting("wand", "oak_wand"),
            leaf("altar", MagiItems.ALTAR_SHARD, MagiItems.ALTAR_SHARD, MagiItems.ALTAR_SHARD, MagiItems.WITCH_ALTAR),
            leaf("attunement", MagiItems.GROVE_BRANCH, MagiItems.PALE_BONE, MagiItems.BASILISK_FANG, MagiItems.GOLEM_CORE,
                    MagiItems.DRAGON_HEART),
            crafting("thread", "moon_thread"),
            crafting("anvil", "marble_anvil"),
            leaf("fusion")),
    II(leaf("welcome")), III(leaf("welcome")), IV(leaf("welcome")), V(leaf("welcome"));

    /**
     * One page of a book, with a drawing of a recipe or some items.
     *
     * @param recipe a recipe of the crafting table; the book shows the one the world has
     */
    public record Leaf(String name, Optional<ResourceLocation> recipe, List<Supplier<? extends ItemLike>> items) {
        public List<ItemStack> stacks() {
            return items.stream().map(item -> new ItemStack(item.get())).toList();
        }
    }

    private final List<Leaf> leaves;

    Volume(Leaf... leaves) {
        this.leaves = List.of(leaves);
    }

    @SafeVarargs
    @SuppressWarnings("varargs")
    private static Leaf leaf(String name, Supplier<? extends ItemLike>... items) {
        return new Leaf(name, Optional.empty(), List.of(items));
    }

    private static Leaf crafting(String name, String recipe) {
        return new Leaf(name, Optional.of(Magi.id(recipe)), List.of());
    }

    public List<Leaf> leaves() {
        return leaves;
    }

    public int number() {
        return ordinal() + 1;
    }

    public String itemName() {
        return "recipe_book_" + number();
    }

    public Component title(Leaf leaf) {
        return Component.translatable(key(leaf));
    }

    public Component text(Leaf leaf) {
        return Component.translatable(key(leaf) + ".text");
    }

    private String key(Leaf leaf) {
        return "magi.book." + number() + "." + leaf.name();
    }
}
