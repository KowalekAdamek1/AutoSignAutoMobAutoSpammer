package pl.afk.lowfps;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class SignSettingsScreen extends Screen {
    private final Screen parent;
    private Button bindButton;
    private boolean waitingForKey = false;

    public SignSettingsScreen(Screen parent) {
        super(Component.literal("Auto Sign"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = AfkMod.config;
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 80;

        addRenderableWidget(Button.builder(toggleText(), b -> {
            c.autoSign = !c.autoSign;
            b.setMessage(toggleText());
        }).bounds(x, y, 200, 20).build());

        bindButton = addRenderableWidget(Button.builder(bindText(), b -> {
            waitingForKey = true;
            b.setMessage(Component.literal("Wcisnij klawisz... (ESC = anuluj)"));
        }).bounds(x, y + 24, 200, 20).build());

        for (int i = 0; i < 4; i++) {
            final int line = i;
            Component label = Component.literal("Linijka " + (i + 1));
            EditBox box = new EditBox(this.font, x, y + 52 + i * 24, 200, 20, label);
            box.setMaxLength(32);
            box.setHint(label);
            box.setValue(c.signLines[i]);
            box.setResponder(text -> c.signLines[line] = text);
            addRenderableWidget(box);
        }

        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
                .bounds(x, y + 152, 200, 20).build());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!waitingForKey) return super.keyPressed(event);
        waitingForKey = false;
        if (event.key() != GLFW.GLFW_KEY_ESCAPE) {
            AfkMod.signKey.setKey(InputConstants.Type.KEYSYM.getOrCreate(event.key()));
            KeyMapping.resetMapping();
            this.minecraft.options.save();
        }
        bindButton.setMessage(bindText());
        return true;
    }

    private static Component toggleText() {
        return Component.literal("Auto Sign: " + AfkMod.onOff(AfkMod.config.autoSign));
    }

    private static Component bindText() {
        return Component.literal("Klawisz: ").append(AfkMod.signKey.getTranslatedKeyMessage());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 96, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        AfkMod.config.save();
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
