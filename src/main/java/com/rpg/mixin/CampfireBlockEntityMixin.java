package com.rpg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CampfireBlockEntity.class)
public abstract class CampfireBlockEntityMixin {

    @Shadow
    private NonNullList<ItemStack> items;

    @Shadow
    public int[] cookingProgress;

    @Shadow
    private void markUpdated() {}

    @Inject(method = "placeFood", at = @At("HEAD"), cancellable = true)
    public void onPlaceFood(ServerLevel level, LivingEntity entity, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        for (int i = 0; i < this.items.size(); ++i) {
            ItemStack slotStack = this.items.get(i);
            if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, stack) && slotStack.getCount() < 4) {
                stack.consume(1, entity);
                slotStack.grow(1);
                CampfireBlockEntity blockEntity = (CampfireBlockEntity) (Object) this;
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockEntity.getBlockPos(), GameEvent.Context.of(entity, blockEntity.getBlockState()));
                this.markUpdated();
                cir.setReturnValue(true);
                return;
            }
        }
    }

    @Redirect(
        method = "cookTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/NonNullList;set(ILjava/lang/Object;)Ljava/lang/Object;"
        )
    )
    private static Object handleCookItemShrink(
        NonNullList<ItemStack> list,
        int index,
        Object emptyStack,
        ServerLevel level,
        BlockPos pos,
        BlockState state,
        CampfireBlockEntity blockEntity,
        RecipeManager.CachedCheck<?, ?> quickCheck
    ) {
        ItemStack current = list.get(index);
        if (current.getCount() > 1) {
            current.shrink(1);
            ((CampfireBlockEntityMixin) (Object) blockEntity).cookingProgress[index] = 0;
            return current;
        } else {
            return list.set(index, ItemStack.EMPTY);
        }
    }
}
