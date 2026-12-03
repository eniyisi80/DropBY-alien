package com.example.hoverdrop.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.slot.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Shadow protected Slot focusedSlot;
    @Unique private Slot last;

    @Inject(method = "render", at = @At("TAIL"))
    private void hoverdrop$r(DrawContext c, int x, int y, float d, CallbackInfo ci) {
        if ((Object) this instanceof CreativeInventoryScreen) return;
        MinecraftClient mc = MinecraftClient.getInstance();        long w = mc.getWindow().getHandle();
        boolean on = InputUtil.isKeyPressed(w, 81)
                && (InputUtil.isKeyPressed(w, 341) || InputUtil.isKeyPressed(w, 345));
        if (!on || mc.player == null) { last = null; return; }
        Slot s = focusedSlot;
        if (s == null || s == last) return;
        last = s;
        if (s.hasStack() && mc.player.currentScreenHandler.getCursorStack().isEmpty())
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId,
                    s.id, 1, SlotActionType.THROW, mc.player);
    }
}
