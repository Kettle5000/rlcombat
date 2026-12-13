package com.rlcombat.forge.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.rlcombat.RLCombatMod;

@Mixin(Minecraft.class)
public abstract class RightClickMixin {

    @Shadow
    public LocalPlayer player;

    @ModifyVariable(method = "startUseItem()V", at = @At(target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", value = "INVOKE", shift = At.Shift.BEFORE, ordinal = 1), name = "itemstack")
    public ItemStack startUseItem(ItemStack itemStack) {
        RLCombatMod.Data data = RLCombatMod.get(this.player);
        InteractionHand hand = this.player.getItemInHand(InteractionHand.MAIN_HAND) == itemStack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        // Only the off hand waits 3 ticks after it stops being used. Skipping the main hand made a held right click
        // fall through to the off hand right after eating or drinking, so an off hand shield went up instead of the
        // next food or potion being used
        if (hand == InteractionHand.OFF_HAND && data.ticksSinceLastActiveStack < 3 && data.handOfLastActiveStack == hand) {
            return ItemStack.EMPTY;
        } else return itemStack;
    }
}
