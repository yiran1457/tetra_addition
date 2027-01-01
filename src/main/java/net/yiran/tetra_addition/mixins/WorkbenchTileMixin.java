package net.yiran.tetra_addition.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.yiran.tetra_addition.WorkbenchTileCraftEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

@Mixin(value = WorkbenchTile.class,remap = false)
public class WorkbenchTileMixin {
    @Shadow
    private String currentSlot;

    @Shadow
    private UpgradeSchematic currentSchematic;

    @ModifyArg(
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/items/ItemStackHandler;setStackInSlot(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 1),
            method = "craft",
            remap = false,
            index = 1
    )
    public ItemStack craft(
            ItemStack upgradedStack,
            @Local(argsOnly = true) Player player,
            @Local(ordinal = 0) ItemStack targetStack,
            @Local(ordinal = 0) ItemStack[] materials,
            @Local(ordinal = 1) ItemStack[] materialsAltered
    ) {
        var event = new WorkbenchTileCraftEvent(
                targetStack,
                upgradedStack,
                player,
                (WorkbenchTile) (Object) this,
                materials,
                materialsAltered,
                currentSchematic,
                currentSlot
        );
        NeoForge.EVENT_BUS.post(event);

        return event.isCanceled() ? upgradedStack : event.getUpgradedStack();
    }
}
