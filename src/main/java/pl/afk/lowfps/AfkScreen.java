package pl.afk.lowfps;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AfkScreen extends Screen {
    public AfkScreen() {
        super(Component.literal("AFK Low FPS"));
    }

    @Override
    protected void init() {
        Config c = AfkMod.config;
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 80;

        addRenderableWidget(Button.builder(attackText(), b -> {
            AfkMod.setAttacking(this.minecraft, !AfkMod.isAttacking());
            b.setMessage(attackText());
        }).bounds(x, y, 200, 20).build());

        addRenderableWidget(Button.builder(limitText(), b -> {
            c.limitFps = !c.limitFps;
            b.setMessage(limitText());
        }).bounds(x, y + 24, 200, 20).build());

        addRenderableWidget(new FpsSlider(x, y + 48));
        addRenderableWidget(new DelaySlider(x, y + 72));

        addRenderableWidget(Button.builder(hostileText(), b -> {
            c.onlyHostile = !c.onlyHostile;
            b.setMessage(hostileText());
        }).bounds(x, y + 96, 200, 20).build());

        addRenderableWidget(Button.builder(chatText(), b -> {
            c.smoothChat = !c.smoothChat;
            b.setMessage(chatText());
        }).bounds(x, y + 120, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Auto Sign..."),
                b -> this.minecraft.setScreen(new SignSettingsScreen(this)))
                .bounds(x, y + 148, 98, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Spammer..."),
                b -> this.minecraft.setScreen(new SpammerScreen(this)))
                .bounds(x + 102, y + 148, 98, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
                .bounds(x, y + 172, 200, 20).build());
    }

    private static Component attackText() {
        return Component.literal("Bicie mobow: " + AfkMod.onOff(AfkMod.isAttacking()));
    }

    private static Component limitText() {
        return Component.literal("Limit FPS: " + AfkMod.onOff(AfkMod.config.limitFps));
    }

    private static Component hostileText() {
        return Component.literal("Tylko wrogie moby: " + AfkMod.onOff(AfkMod.config.onlyHostile));
    }

    private static Component chatText() {
        return Component.literal("Plynny czat: " + AfkMod.onOff(AfkMod.config.smoothChat));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 96, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        AfkMod.config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // suwak 1-60 FPS
    private static class FpsSlider extends AbstractSliderButton {
        FpsSlider(int x, int y) {
            super(x, y, 200, 20, Component.empty(), (AfkMod.config.fps - 1) / 59.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("FPS: " + AfkMod.config.fps));
        }

        @Override
        protected void applyValue() {
            AfkMod.config.fps = 1 + (int) Math.round(this.value * 59.0);
        }
    }

    // suwak 0.5-5.0 s
    private static class DelaySlider extends AbstractSliderButton {
        DelaySlider(int x, int y) {
            super(x, y, 200, 20, Component.empty(), (AfkMod.config.delaySeconds - 0.5) / 4.5);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Cios co: " + AfkMod.config.delaySeconds + " s"));
        }

        @Override
        protected void applyValue() {
            AfkMod.config.delaySeconds = Math.round((0.5 + this.value * 4.5) * 10.0) / 10.0;
        }
    }
}
