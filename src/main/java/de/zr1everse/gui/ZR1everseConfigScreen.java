package de.zr1everse.gui;

import de.zr1everse.ZR1everseConfig;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.util.math.Rect2i;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ZR1everseConfigScreen extends Screen {
    private final Screen parent;
    private int selectedIndex = 0;
    private final List<String> killModes = List.of("Kill Animation", "Maze Animation");

    public ZR1everseConfigScreen(Screen parent) {
        super(Text.literal("zR1everse"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();

        int panelX = width / 2 - 170;
        int panelY = height / 2 - 110;

        addDrawableChild(ButtonWidget.builder(Text.literal("Kill Animation"), btn -> {
            selectedIndex = 0;
            ZR1everseConfig.INSTANCE.killEffect = "kill";
            ZR1everseConfig.save();
        }).dimensions(panelX + 16, panelY + 36, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Maze Animation"), btn -> {
            selectedIndex = 1;
            ZR1everseConfig.INSTANCE.totemEffect = "maze";
            ZR1everseConfig.save();
        }).dimensions(panelX + 16, panelY + 60, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Kill Sound: " + onOff(ZR1everseConfig.INSTANCE.killSound)), btn -> {
            ZR1everseConfig.INSTANCE.killSound = !ZR1everseConfig.INSTANCE.killSound;
            ZR1everseConfig.save();
            rebuild();
        }).dimensions(panelX + 16, panelY + 84, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Only My Kills: " + onOff(ZR1everseConfig.INSTANCE.onlyMyKills)), btn -> {
            ZR1everseConfig.INSTANCE.onlyMyKills = !ZR1everseConfig.INSTANCE.onlyMyKills;
            ZR1everseConfig.save();
            rebuild();
        }).dimensions(panelX + 16, panelY + 108, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), btn -> close()).dimensions(panelX + 16, panelY + 184, 70, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset to default"), btn -> {
            ZR1everseConfig.reset();
            rebuild();
        }).dimensions(panelX + 96, panelY + 184, 140, 20).build());
    }

    private void rebuild() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new ZR1everseConfigScreen(parent));
        }
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int panelX = width / 2 - 170;
        int panelY = height / 2 - 110;
        int panelW = 340;
        int panelH = 220;

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xAA240C2E);
        context.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + panelH - 1, 0x881B0822);

        context.drawText(textRenderer, Text.literal("zR1everse").formatted(Formatting.WHITE), panelX + 16, panelY + 12, 0xFFFFFF, false);
        context.drawText(textRenderer, Text.literal("Menu").formatted(Formatting.GRAY), panelX + 86, panelY + 12, 0xC0C0C0, false);

        context.drawText(textRenderer, Text.literal("Effects").formatted(Formatting.WHITE), panelX + 16, panelY + 26, 0xFFFFFF, false);
        context.drawText(textRenderer, Text.literal(killModes.get(selectedIndex)).formatted(Formatting.WHITE), panelX + 186, panelY + 40, 0xFFFFFF, false);
        context.drawText(textRenderer, Text.literal(selectedIndex == 1 ? "100%" : "100%").formatted(Formatting.GRAY), panelX + 290, panelY + 40, 0xFFFFFF, false);

        int previewX = panelX + 182;
        int previewY = panelY + 58;

        context.fill(previewX, previewY, panelX + 325, panelY + 166, 0x66000000);
        context.fill(previewX + 58, previewY + 34, previewX + 86, previewY + 62, 0xFF5A7A2E);
        context.fill(previewX + 58, previewY + 62, previewX + 86, previewY + 88, 0xFF7B5A3A);
        context.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), previewX + 68, previewY + 4);
        context.drawItem(new ItemStack(Items.GRASS_BLOCK), previewX + 54, previewY + 32);
        context.drawItem(new ItemStack(Items.DIAMOND_SWORD), previewX + 10, previewY + 78);

        int particleColor = selectedIndex == 0 ? 0xFF7AE3FF : 0xFFFF7AE3;
        for (int i = 0; i < 14; i++) {
            double t = (System.currentTimeMillis() / 120.0) + i * 0.45;
            int x = previewX + 18 + (int) (Math.cos(t) * 22);
            int y = previewY + 20 + (int) (Math.sin(t) * 16);
            context.fill(x, y, x + 3, y + 3, particleColor);
        }

        context.drawText(textRenderer, Text.literal("Back").formatted(Formatting.WHITE), panelX + 16, panelY + 172, 0xFFFFFF, false);
        context.drawText(textRenderer, Text.literal("Reset to default").formatted(Formatting.WHITE), panelX + 230, panelY + 172, 0xFFFFFF, false);

        super.render(context, mouseX, mouseY, delta);
    }

    private static String onOff(boolean value) {
        return value ? "On" : "Off";
    }
}
