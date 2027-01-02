package io.github.minecraftwithai.magi.wand;

import io.github.minecraftwithai.japi.api.Modifier;
import io.github.minecraftwithai.japi.api.Stat;
import io.github.minecraftwithai.japi.api.event.GatherModifiersEvent;
import io.github.minecraftwithai.japi.api.event.PowerEvent;
import io.github.minecraftwithai.magi.Magi;
import io.github.minecraftwithai.magi.wizard.Wizard;
import io.github.minecraftwithai.magi.world.Nights;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What the attunement and the thread of the wand in the hand do, and how the attunement grows. Only in the server. */
@Mod.EventBusSubscriber(modid = Magi.ID)
public final class WandEffects {
    /** With the highest attunement; less before it. */
    static final double MORE_STRENGTH = 0.25;
    static final double MORE_COST = 0.15;
    static final double MOON_RECOVERY = 0.2;
    static final double UNICORN_COST = -0.1;
    static final int WEB_TICKS = 20;
    /** So much less that nothing is left, whatever else changes the cost. */
    private static final double NOTHING = -1000;

    private static final ResourceLocation ATTUNEMENT = Magi.id("attunement");

    private WandEffects() {
    }

    @SubscribeEvent
    static void onModifiers(GatherModifiersEvent event) {
        ServerPlayer player = event.getEntity();
        WandItem.held(player).map(Wand::in).ifPresent(wand -> {
            double strength = wand.strength();
            if (strength > 0) {
                event.add(Modifier.percent(ATTUNEMENT, Stat.STRENGTH, MORE_STRENGTH * strength));
                event.add(Modifier.percent(ATTUNEMENT, Stat.DURATION, MORE_STRENGTH * strength));
                event.add(Modifier.percent(ATTUNEMENT, Stat.COST, MORE_COST * strength));
            }
            ResourceLocation origin = Magi.id(wand.thread().id());
            switch (wand.thread()) {
                case MOON_THREAD -> {
                    if (Nights.isNight(player)) {
                        event.add(Modifier.percent(origin, Stat.RESERVE_RECOVERY, MOON_RECOVERY).onlyFor(Wizard.MANA));
                    }
                }
                case UNICORN_LOCK -> event.add(Modifier.percent(origin, Stat.COST, UNICORN_COST));
                case ROYAL_SILK -> {
                    if (wand.nextIsFree()) {
                        event.add(Modifier.percent(origin, Stat.COST, NOTHING));
                    }
                }
                default -> { }
            }
        });
    }

    @SubscribeEvent
    static void onCast(PowerEvent.Used event) {
        if (event.use().node().getNamespace().equals(Magi.ID)) {
            WandItem.held(event.getEntity()).ifPresent(stack -> Wand.in(stack).cast().putIn(stack));
        }
    }

    /** A spell did something: the wand learns. Once for each spell, whoever it reached. */
    public static void worked(ServerPlayer wizard) {
        WandItem.held(wizard).ifPresent(stack -> {
            Wand before = Wand.in(stack);
            Wand after = before.practiced();
            if (after == before) {
                return;
            }
            after.putIn(stack);
            if (after.attunement() > before.attunement()) {
                wizard.displayClientMessage(Component.translatable("magi.wand.attuned", after.attunement())
                        .withStyle(style -> style.withColor(after.core().color())), true);
                wizard.level().playSound(null, wizard.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 1.2f);
            }
        });
    }

    /** What the thread does to someone a spell reached. */
    public static void touch(ServerPlayer wizard, LivingEntity target) {
        if (WandItem.held(wizard).filter(stack -> Wand.in(stack).thread() == WandThread.WEB_BALL).isPresent()) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, WEB_TICKS, 1), wizard);
        }
    }
}
