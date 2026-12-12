package pl.afk.lowfps;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SpammerScreen extends Screen {
    private final Screen parent;

    public SpammerScreen(Screen parent) {
        super(Component.literal("Spammer: wiadomosc / co ile sekund"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 150;
        int y = this.height / 2 - 76;

        for (int i = 0; i < Spammer.COUNT; i++) {
            Spammer s = AfkMod.config.spammers[i];
            int rowY = y + i * 24;

            EditBox text = new EditBox(this.font, x, rowY, 200, 20, Component.literal("Wiadomosc " + (i + 1)));
            text.setMaxLength(256);
            text.setHint(Component.literal("Wiadomosc " + (i + 1)));
            text.setValue(s.message);
            text.setResponder(value -> s.message = value);
            addRenderableWidget(text);

            EditBox time = new EditBox(this.font, x + 204, rowY, 40, 20, Component.literal("Sekundy"));
            time.setMaxLength(4);
            time.setValue(String.valueOf(s.seconds));
            time.setResponder(value -> {
                try {
                    s.seconds = Math.max(Spammer.MIN_SECONDS, Integer.parseInt(value.trim()));
                } catch (NumberFormatException ignored) {
                    // zostaje poprzednia wartosc
                }
            });
            addRenderableWidget(time);

            addRenderableWidget(Button.builder(state(s), b -> {
                s.toggle();
                b.setMessage(state(s));
            }).bounds(x + 248, rowY, 52, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Wylacz wszystkie"), b -> {
            Spammer.stopAll(AfkMod.config.spammers);
            rebuildWidgets();
        }).bounds(x, y + 128, 148, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
                .bounds(x + 152, y + 128, 148, 20).build());
    }

    private static Component state(Spammer s) {
        return Component.literal(AfkMod.onOff(s.enabled));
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
