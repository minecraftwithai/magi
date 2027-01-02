package io.github.minecraftwithai.magi.testmod;

import static io.github.minecraftwithai.magi.testmod.ClientSelfTest.*;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import io.github.minecraftwithai.magi.MagiItems;
import io.github.minecraftwithai.magi.book.FieldBook;
import io.github.minecraftwithai.magi.book.FieldPage;
import io.github.minecraftwithai.magi.client.FieldBookScreen;
import io.github.minecraftwithai.magi.client.ReadingScreens;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

/** The books that write themselves: a flower that is seen, the page it writes, and every page of the four. */
final class BookSteps {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Of a page, in pixels. */
    private static final int WIDE = 112;
    private static final List<String> LONG = new ArrayList<>();

    private BookSteps() {
    }

    private static FieldBookScreen book() {
        return (FieldBookScreen) GAME.screen;
    }

    private static void fits(String what) {
        step(what + " was measured", () -> {
            if (!book().fits()) {
                LONG.add(what);
            }
        }, () -> true);
    }

    /** The game shows one language; the words of the other are measured here, in the same spaces. */
    private static void otherLanguage() {
        try (var file = FieldBook.class.getResourceAsStream("/assets/magi/lang/en_us.json")) {
            var words = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
            for (FieldBook book : FieldBook.values()) {
                for (FieldPage page : book.pages()) {
                    String title = words.get(key(page.title(book))).getAsString();
                    String text = words.get(key(page.text(book))).getAsString();
                    int lines = GAME.font.split(Component.literal(text), book == FieldBook.POTIONS ? WIDE - 31 : WIDE).size();
                    if (GAME.font.width(title) > WIDE || lines > (book == FieldBook.CREATURES ? 6 : 4)) {
                        LONG.add(title + ": " + GAME.font.width(title) + " wide, " + lines + " lines");
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String key(Component text) {
        return ((TranslatableContents) text.getContents()).getKey();
    }

    static void books() {
        step("the book of plants, and a flower", () -> {
            commands("gamemode survival @a", "time set 6000", "kill @e[type=!player]", "fill -8 151 1 8 156 12 air", "setblock 0 151 3 magi:bluebell",
                    "tp @a 0.5 151 0.5 0 22").run();
            server(player -> player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MagiItems.FIELD_BOOKS.get(FieldBook.PLANTS).get()))).run();
        }, after(30, () -> GAME.player.getMainHandItem().is(MagiItems.FIELD_BOOKS.get(FieldBook.PLANTS).get())));
        picture("field_seen");
        step("looking away", commands("tp @a 0.5 151 0.5 180 0"), after(10, () -> true));
        step("a click opens it where the flower is", () -> click(GAME.options.keyUse), () -> GAME.screen instanceof FieldBookScreen
                && book().isKnown() && book().page().id().equals("bluebell"));
        step("the next one was not seen", () -> GAME.screen.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0), after(3, () -> !book().isKnown()));
        for (FieldBook book : FieldBook.values()) {
            List<FieldPage> pages = book.pages();
            Set<String> all = pages.stream().map(FieldPage::id).collect(Collectors.toCollection(HashSet::new));
            step("nothing in " + book, () -> ReadingScreens.open(book, Set.of(), ""), after(3, () -> !book().isKnown()));
            picture("field_" + book.id() + "_unknown");
            fits("what is not known of " + book);
            step("everything in " + book, () -> ReadingScreens.open(book, all, ""), () -> true);
            for (int i = 0; i < pages.size(); i++) {
                FieldPage page = pages.get(i);
                boolean first = i == 0;
                step("the page of " + page.id(), () -> {
                    if (!first) {
                        GAME.screen.mouseScrolled(0, 0, -1);
                    }
                }, after(2, () -> book().page() == page));
                picture("field_" + book.id() + "_" + page.id());
                fits(page.id());
            }
            step("the end of " + book, () -> { }, () -> !book().turn(1));
        }
        step("every page fits", () -> {
            otherLanguage();
            LOGGER.info("SELF TEST too long: {}", LONG);
        }, LONG::isEmpty);
        step("the shadow of a dragon", () -> ReadingScreens.open(FieldBook.CREATURES, Set.of(), "fire_dragon"), after(3, () -> !book().isKnown()));
        picture("field_creatures_shadow");
        step("the four books", () -> GAME.setScreen(new ShowcaseScreen(MagiItems.FIELD_BOOKS.values().stream().map(one -> new ItemStack(one.get())).toList(),
                List.of())), after(3, () -> true));
        picture("field_items");
        step("done with the books", () -> GAME.setScreen(null), after(3, () -> GAME.screen == null));
    }
}
