package io.github.minecraftwithai.magi;

import io.github.minecraftwithai.magi.arms.CrystalRay;
import io.github.minecraftwithai.magi.arms.GhostScythe;
import io.github.minecraftwithai.magi.arms.GolemGauntlet;
import io.github.minecraftwithai.magi.arms.InvisibilityCloak;
import io.github.minecraftwithai.magi.arms.MagicArrow;
import io.github.minecraftwithai.magi.arms.MagicArrowItem;
import io.github.minecraftwithai.magi.arms.OgreClub;
import io.github.minecraftwithai.magi.arms.QueenScepter;
import io.github.minecraftwithai.magi.arms.SalamanderStaff;
import io.github.minecraftwithai.magi.arms.Shield;
import io.github.minecraftwithai.magi.arms.Slingshot;
import io.github.minecraftwithai.magi.arms.SpiderGloves;
import io.github.minecraftwithai.magi.arms.TrenchAnchor;
import io.github.minecraftwithai.magi.arms.WatcherSword;
import io.github.minecraftwithai.magi.arms.Weapon;
import io.github.minecraftwithai.magi.arms.WolfHood;
import io.github.minecraftwithai.magi.gear.Kit;
import io.github.minecraftwithai.magi.gear.KitArmor;
import io.github.minecraftwithai.magi.gear.ReinforcedShears;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The armors, the tools and the weapons. */
public final class MagiGear {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Magi.ID);

    // What some of them are made of.
    public static final RegistryObject<Item> REINFORCED_GOLD_INGOT = item("reinforced_gold_ingot", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<BlockItem> REINFORCED_GOLD_BLOCK = item("reinforced_gold_block", properties ->
            new BlockItem(MagiBlocks.REINFORCED_GOLD_BLOCK.get(), properties.fireResistant()));
    public static final RegistryObject<ReinforcedShears> REINFORCED_GOLD_SHEARS = item("reinforced_gold_shears", properties ->
            new ReinforcedShears(properties.durability(500).fireResistant()));
    public static final RegistryObject<Item> FIRE_DRAGON_HIDE = item("fire_dragon_hide", properties -> new Item(properties.rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> ICE_DRAGON_HIDE = item("ice_dragon_hide", properties -> new Item(properties.rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> LIGHTNING_DRAGON_HIDE = item("lightning_dragon_hide", properties -> new Item(properties.rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> WATER_DRAGON_HIDE = item("water_dragon_hide", properties -> new Item(properties.rarity(Rarity.EPIC)));

    static {
        for (Kit kit : Kit.values()) {
            for (String color : kit.colors()) {
                for (ArmorItem.Type type : List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS)) {
                    item(kit.id() + color + "_" + type.getName(), properties -> new KitArmor(kit, color, type, of(kit, properties)));
                }
                tools(kit, kit.toolId() + color + "_");
            }
        }
    }

    public static final RegistryObject<OgreClub> OGRE_CLUB = item("ogre_club", properties -> new OgreClub(new Weapon.Make(10, 0.8f, 600, MagiItems.GIANT_BONE)
            .with(properties).more(() -> Attributes.ATTACK_KNOCKBACK, 1.5)));
    public static final RegistryObject<Weapon> POISON_DAGGER = item("poison_dagger", properties -> new Weapon(new Weapon.Make(3, 2.2f, 250, MagiItems.SPIDER_FANG)
            .with(properties).then((who, hitter) -> who.addEffect(new MobEffectInstance(MobEffects.POISON, 80), hitter))));
    public static final RegistryObject<Weapon> SNAKE_SPEAR = item("snake_spear", properties -> new Weapon(new Weapon.Make(6, 1.2f, 350, MagiItems.SNAKE_FANG)
            .with(properties).more(ForgeMod.ENTITY_REACH, 1)
            .then((who, hitter) -> who.addEffect(new MobEffectInstance(MobEffects.POISON, 60), hitter))));
    public static final RegistryObject<SpiderGloves> SPIDER_GLOVES = item("spider_gloves", properties ->
            new SpiderGloves(new Weapon.Make(6, 1.6f, 400, MagiItems.SPIDER_FANG).with(properties)));
    public static final RegistryObject<Slingshot> RAT_SLINGSHOT = item("rat_slingshot", properties ->
            new Slingshot(MagiItems.RAT_HIDE, properties.durability(130)));
    public static final RegistryObject<Shield> TUSK_SHIELD = item("tusk_shield", properties ->
            new Shield(Shield.Kind.TUSK, MagiItems.BOAR_TUSK, properties.durability(450)));
    public static final RegistryObject<Shield> GIANT_SHIELD = item("giant_shield", properties ->
            new Shield(Shield.Kind.GIANT, MagiItems.GIANT_HIDE, properties.durability(2000).rarity(Rarity.RARE)));
    public static final RegistryObject<MagicArrowItem> GRIFFIN_ARROW = item("griffin_arrow", properties -> new MagicArrowItem(MagicArrow.Kind.GRIFFIN, properties));
    public static final RegistryObject<MagicArrowItem> GHOST_ARROW = item("ghost_arrow", properties -> new MagicArrowItem(MagicArrow.Kind.GHOST, properties));
    public static final RegistryObject<WolfHood> WOLF_HOOD = item("wolf_hood", properties -> new WolfHood(MagiItems.WEREWOLF_FUR, properties));
    public static final RegistryObject<InvisibilityCloak> INVISIBILITY_CLOAK = item("invisibility_cloak", properties ->
            new InvisibilityCloak(properties.stacksTo(1).rarity(Rarity.RARE)));

    // One for each boss that is not an armor.
    public static final RegistryObject<TrenchAnchor> TRENCH_ANCHOR = item("trench_anchor", properties ->
            new TrenchAnchor(new Weapon.Make(8, 0.9f, 800, MagiItems.MONSTER_TOOTH).with(properties.rarity(Rarity.EPIC))));
    public static final RegistryObject<WatcherSword> WATCHER_SWORD = item("watcher_sword", properties ->
            new WatcherSword(new Weapon.Make(7, 1.6f, 600, MagiItems.SORCERER_ASH).with(properties.rarity(Rarity.EPIC))));
    public static final RegistryObject<SalamanderStaff> SALAMANDER_STAFF = item("salamander_staff", properties ->
            new SalamanderStaff(false, 4, 10, MagiItems.ROYAL_HIDE, properties.durability(400).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<SalamanderStaff> SALAMANDER_STAFF_SOUL = item("salamander_staff_soul", properties ->
            new SalamanderStaff(true, 6, 16, MagiItems.ROYAL_HIDE, properties.durability(600).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<CrystalRay> CRYSTAL_RAY = item("crystal_ray", properties ->
            new CrystalRay(new Weapon.Make(5, 1.6f, 500, MagiItems.ROYAL_SCALE).with(properties.rarity(Rarity.EPIC))));
    public static final RegistryObject<QueenScepter> QUEEN_SCEPTER = item("queen_scepter", properties ->
            new QueenScepter(MagiItems.GOLDEN_THREAD, properties.durability(100).rarity(Rarity.EPIC)));
    public static final RegistryObject<GhostScythe> GHOST_SCYTHE = item("ghost_scythe", properties ->
            new GhostScythe(new Weapon.Make(8, 1, 700, MagiItems.ANCIENT_ECTOPLASM).with(properties.rarity(Rarity.EPIC))));
    public static final RegistryObject<GolemGauntlet> GOLEM_GAUNTLET = item("golem_gauntlet", properties ->
            new GolemGauntlet(new Weapon.Make(7, 1.2f, 300, MagiItems.REINFORCED_STONE).with(properties.rarity(Rarity.EPIC))));

    static {
        MagiItems.TABS.register("gear", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.magi.gear"))
                .icon(() -> TRENCH_ANCHOR.get().getDefaultInstance()).withTabsBefore(Magi.id("magi"))
                .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
    }

    private MagiGear() {
    }

    public static List<Item> all() {
        return ITEMS.getEntries().stream().map(Supplier::get).toList();
    }

    private static <T extends Item> RegistryObject<T> item(String name, Function<Item.Properties, T> make) {
        return ITEMS.register(name, () -> make.apply(new Item.Properties()));
    }

    private static Item.Properties of(Kit kit, Item.Properties properties) {
        Item.Properties rare = kit.isOfDragon() ? properties.rarity(Rarity.EPIC) : kit == Kit.BASILISK ? properties.rarity(Rarity.RARE) : properties;
        return kit.survivesFire() ? rare.fireResistant() : rare;
    }

    private static void tools(Kit kit, String name) {
        tools(kit.tier(), kit.isBest(), name, () -> of(kit, new Item.Properties()));
    }

    /**
     * With the damage and the speed that the ones of the game have for their material.
     *
     * @param best as good as diamond, and not between it and iron
     */
    static void tools(Tier tier, boolean best, String name, Supplier<Item.Properties> properties) {
        ITEMS.register(name + "sword", () -> new SwordItem(tier, 3, -2.4f, properties.get()));
        ITEMS.register(name + "pickaxe", () -> new PickaxeItem(tier, 1, -2.8f, properties.get()));
        ITEMS.register(name + "axe", () -> new AxeItem(tier, best ? 5 : 5.5f, best ? -3 : -3.1f, properties.get()));
        ITEMS.register(name + "shovel", () -> new ShovelItem(tier, 1.5f, -3, properties.get()));
        ITEMS.register(name + "hoe", () -> new HoeItem(tier, -(int) tier.getAttackDamageBonus(), best ? 0 : -1, properties.get()));
    }

    /** The arrows also leave a dispenser, and the shears also work in one. */
    static void onSetup() {
        DispenserBlock.registerBehavior(REINFORCED_GOLD_SHEARS.get(), new ShearsDispenseItemBehavior());
        for (Supplier<MagicArrowItem> arrow : List.of(GRIFFIN_ARROW, GHOST_ARROW)) {
            DispenserBlock.registerBehavior(arrow.get(), new AbstractProjectileDispenseBehavior() {
                @Override
                protected Projectile getProjectile(Level level, Position at, ItemStack stack) {
                    return arrow.get().at(level, at.x(), at.y(), at.z());
                }
            });
        }
    }
}
