package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.TestPlayers.equal;

import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.MagiHaunted;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.MagiWorld;
import io.github.minecraftwithai.magi.world.CellarElement;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The haunted forest and its places, as the files say. How it looks and its long night are in the part {@code forest} of the client. */
@GameTestHolder(TestMod.ID)
@PrefixGameTestTemplate(false)
public final class HauntedGameTests {
    private static final Map<String, Integer> PLACES = Map.of("cemetery", 6, "sorcerer_castle", 8, "veil_altar", 0);

    private HauntedGameTests() {
    }

    @GameTest(template = "empty")
    public static void theForestHasItsPeople(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var forest = registries.registryOrThrow(Registries.BIOME).getOrThrow(MagiWorld.HAUNTED_FOREST);
        Set<String> born = Stream.of(MobCategory.values()).flatMap(kind -> forest.getMobSettings().getMobs(kind).unwrap().stream())
                .map(one -> EntityType.getKey(one.type).toString()).collect(Collectors.toSet());
        for (String one : List.of("lost_ghost", "ancient_ghost", "night_werewolf", "dark_sorcerer", "raven")) {
            helper.assertTrue(born.contains("magi:" + one), one + " is not born in the haunted forest: " + born);
        }
        for (String one : List.of("haunted_trees", "haunted_ground", "haunted_litter", "haunted_pond", "haunted_brush", "fallen_gloom_log", "foxglove", "mist_vine", "veil_lily",
                "crystal_ore_veil")) {
            var feature = registries.registryOrThrow(Registries.PLACED_FEATURE).getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Magi.id(one)));
            helper.assertTrue(forest.getGenerationSettings().hasFeature(feature), one + " does not grow in the haunted forest");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void thePlacesAreWhole(GameTestHelper helper) {
        GroveGameTests.lives(helper, "cemetery", "magi:lost_ghost", 3, "magi:chests/cemetery", 1);
        GroveGameTests.lives(helper, "cemetery", "magi:ancient_ghost", 1, "magi:chests/cemetery_crypt", 1);
        GroveGameTests.lives(helper, "sorcerer_castle", "magi:dark_sorcerer", 5, "magi:chests/castle_library", 2);
        for (String chest : List.of("potions", "bedroom", "altar", "golem")) {
            GroveGameTests.lives(helper, "sorcerer_castle", "magi:lost_ghost", 1, "magi:chests/castle_" + chest, 1);
        }
        var registries = helper.getLevel().registryAccess();
        PLACES.forEach((place, ground) -> {
            var structure = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Magi.id(place)));
            equal(helper, 1, structure.biomes().size(), "biomes of " + place);
            helper.assertTrue(structure.biomes().stream().allMatch(biome -> biome.is(MagiWorld.HAUNTED_FOREST)), place + " is in another land");
            var element = registries.registryOrThrow(Registries.TEMPLATE_POOL).getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL, Magi.id(place)))
                    .getRandomTemplate(helper.getLevel().random);
            equal(helper, ground > 0, element instanceof CellarElement, "a cellar in " + place);
            equal(helper, ground + 1, element.getGroundLevelDelta(), "the ground of " + place);
        });
        helper.succeed();
    }

    /** What there is only one of in a castle is always there, and only in its own chest. */
    @GameTest(template = "empty")
    public static void theTreasuresOfTheCastle(GameTestHelper helper) {
        Map<String, List<Item>> only = Map.of("castle_golem", List.of(MagiItems.GOLEM_CORE.get(), MagiHaunted.SORCERER_BARREL.get()),
                "castle_bedroom", List.of(MagiHaunted.LUNAR_CLOCK.get()));
        List<Item> all = only.values().stream().flatMap(List::stream).toList();
        for (String chest : List.of("castle", "castle_library", "castle_potions", "castle_bedroom", "castle_altar", "castle_golem")) {
            var table = helper.getLevel().getServer().getLootData().getLootTable(Magi.id("chests/" + chest));
            for (int i = 0; i < 30; i++) {
                List<ItemStack> found = table.getRandomItems(new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                        .create(LootContextParamSets.CHEST));
                for (Item one : all) {
                    equal(helper, only.getOrDefault(chest, List.of()).contains(one) ? 1 : 0, found.stream().filter(stack -> stack.is(one)).mapToInt(ItemStack::getCount).sum(),
                            one + " in " + chest);
                }
            }
        }
        helper.succeed();
    }
}
