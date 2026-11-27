package com.invbuttons;

import com.invbuttons.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Ek inventory button. Click = command chalao.
 * Edit mode me: left-click dabake drag karo, chhodte hi position save.
 * (Drag GLFW se poll hota hai, isliye alag-alag MC versions ke input API changes se bachta hai.)
 */
public class InvButtonWidget extends ButtonWidget {

    private final ButtonConfig.Entry entry;
    private final HandledScreen<?> screen;
    private final ItemStack icon;

    private boolean dragging, prevDown;
    private int grabX, grabY;

    public InvButtonWidget(HandledScreen<?> screen, ButtonConfig.Entry entry) {
        super(0, 0, entry.size, entry.size, Text.literal(entry.name),
                btn -> InvButtonsMod.press(entry), DEFAULT_NARRATION_SUPPLIER);
        this.entry = entry;
        this.screen = screen;
        this.icon = new ItemStack(Registries.ITEM.get(Identifier.of(entry.item)));
        setTooltip(Tooltip.of(Text.literal(entry.name + "  §7(/" + strip(entry.command) + ")")));
    }

    private static String strip(String c) {
        return c.startsWith("/") ? c.substring(1) : c;
    }

    @Override
    public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        HandledScreenAccessor acc = (HandledScreenAccessor) screen;
        int px = acc.invbuttons$getX(), py = acc.invbuttons$getY();

        if (InvButtonsMod.editMode) handleDrag(mouseX, mouseY, px, py);

        setX(px + entry.x);
        setY(py + entry.y);
        setWidth(entry.size);
        setHeight(entry.size);

        boolean hovered = mouseX >= getX() && mouseX < getX() + entry.size
                && mouseY >= getY() && mouseY < getY() + entry.size;

        ButtonStyle.byId(entry.style).draw(ctx, getX(), getY(), entry.size, hovered);
        ctx.drawItem(icon, getX() + (entry.size - 16) / 2, getY() + (entry.size - 16) / 2);

        if (InvButtonsMod.editMode) {
            ctx.drawBorder(getX() - 1, getY() - 1, entry.size + 2, entry.size + 2,
                    dragging ? 0xFF55FF55 : 0xFFFFFF55);
        }
    }

    private void handleDrag(int mouseX, int mouseY, int px, int py) {
        long win = MinecraftClient.getInstance().getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean over = mouseX >= getX() && mouseX < getX() + entry.size
                && mouseY >= getY() && mouseY < getY() + entry.size;

        if (down && !prevDown && over) { // sirf click ki shuruaat pe pakdo
            dragging = true;
            grabX = mouseX - getX();
            grabY = mouseY - getY();
        }
        if (dragging && down) {
            entry.x = mouseX - grabX - px;
            entry.y = mouseY - grabY - py;
        }
        if (dragging && !down) {
            dragging = false;
            ButtonConfig.save();
        }
        prevDown = down;
    }
}
