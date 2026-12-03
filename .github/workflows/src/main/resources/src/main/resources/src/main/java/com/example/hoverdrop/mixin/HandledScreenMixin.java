package com.example.hoverdrop.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Shadow protected Slot focusedSlot;

    @Unique private Slot hoverdrop$last = null;

    @Inject(method = "render", at = @At("TAIL"))
    private void hoverdrop$render(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        Object self = this;
        if (self instanceof CreativeInventoryScreen) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        long win = mc.getWindow().getHandle();
        boolean q = InputUtil.isKeyPressed(win, GLFW.GLFW_KEY_Q);
        boolean ctrl = InputUtil.isKeyPressed(win, GLFW.GLFW_KEY_LEFT_CONTROL)
                || InputUtil.isKeyPressed(win, GLFW.GLFW_KEY_RIGHT_CONTROL);

        if (!(q && ctrl) || mc.player == null || mc.interactionManager == null) {
            hoverdrop$last = null;
            return;
        }

        Slot s = this.focusedSlot;
        if (s == null || s == hoverdrop$last) return;
        hoverdrop$last = s;

        if (s.hasStack() && mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId,
                    s.id, 1, SlotActionType.THROW, mc.player);
        }
    }
}
