package pl.afk.lowfps;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import pl.afk.lowfps.mixin.SignScreenAccessor;

public class AfkMod implements ClientModInitializer {
    public static Config config = new Config();
    private static boolean attacking = false;
    private static boolean oldPauseOnLostFocus = true;
    private static long lastAttack = 0L;

    private KeyMapping menuKey;
    private KeyMapping attackKey;
    private KeyMapping fpsKey;
    public static KeyMapping signKey;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        menuKey = key("key.afklowfps.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        attackKey = key("key.afklowfps.attack", GLFW.GLFW_KEY_K);
        fpsKey = key("key.afklowfps.fps", GLFW.GLFW_KEY_J);
        signKey = key("key.afklowfps.sign", GLFW.GLFW_KEY_Y);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) {
            mc.setScreen(new AfkScreen());
        }
        while (attackKey.consumeClick()) {
            setAttacking(mc, !attacking);
            message(mc, "Bicie mobow: " + onOff(attacking));
        }
        while (fpsKey.consumeClick()) {
            config.limitFps = !config.limitFps;
            config.save();
            message(mc, "Limit FPS (" + config.fps + "): " + onOff(config.limitFps));
        }

        while (signKey.consumeClick()) {
            config.autoSign = !config.autoSign;
            config.save();
            message(mc, "Auto Sign: " + onOff(config.autoSign));
        }

        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            // wyjscie z serwera wylacza bicie
            if (attacking) setAttacking(mc, false);
            Spammer.stopAll(config.spammers);
            return;
        }
        if (config.autoSign) writeSign(mc);
        Spammer.tick(mc, config.spammers);
        if (attacking) attack(mc);
    }

    // Wpisuje 4 linijki i zamyka tabliczke (zamkniecie wysyla tekst na serwer)
    private void writeSign(Minecraft mc) {
        if (!(mc.screen instanceof AbstractSignEditScreen screen)) return;
        // puste ustawienia nie kasuja tekstu na tabliczce
        if (String.join("", config.signLines).isEmpty()) return;
        String[] messages = ((SignScreenAccessor) screen).afklowfps$getMessages();
        System.arraycopy(config.signLines, 0, messages, 0, 4);
        screen.onClose();
    }

    // Atakuje tylko moba, na ktorego patrzy celownik (nigdy graczy)
    private void attack(Minecraft mc) {
        if (!mc.player.isAlive() || mc.player.isSpectator() || mc.player.isUsingItem()) return;
        if (!(mc.hitResult instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (!(target instanceof Mob mob) || !mob.isAlive()) return;
        if (config.onlyHostile && target.getType().getCategory() != MobCategory.MONSTER) return;
        if (mc.player.getAttackStrengthScale(0.0F) < 1.0F) return;

        // Czas rzeczywisty: przy 1 FPS ticki ida paczkami, wiec bez tego ciosy bylyby slabe
        long now = System.nanoTime();
        if (now - lastAttack < (long) ((config.delaySeconds - 0.05) * 1_000_000_000L)) return;
        lastAttack = now;

        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    public static boolean isAttacking() {
        return attacking;
    }

    public static void setAttacking(Minecraft mc, boolean value) {
        if (value == attacking) return;
        attacking = value;
        // bez tego po alt-tab wyskakuje menu pauzy
        if (value) {
            oldPauseOnLostFocus = mc.options.pauseOnLostFocus;
            mc.options.pauseOnLostFocus = false;
        } else {
            mc.options.pauseOnLostFocus = oldPauseOnLostFocus;
        }
    }

    // Czy w tej chwili ma dzialac niski limit FPS
    public static boolean shouldLimit() {
        Minecraft mc = Minecraft.getInstance();
        if (!config.limitFps || mc.level == null) return false;
        if (!mc.isWindowActive()) return true;
        if (mc.screen == null) return true;
        // w menu i ekwipunku normalne FPS, zeby dalo sie klikac
        return mc.screen instanceof ChatScreen && !config.smoothChat;
    }

    public static String onOff(boolean value) {
        return value ? "WL" : "WYL";
    }

    private static void message(Minecraft mc, String text) {
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(text), true);
    }
}
