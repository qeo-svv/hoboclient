package com.hoboclient.module.modules.movement;

import com.hoboclient.module.Module;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class LegitScaffold extends Module {

    private boolean wasSneak = false;

    public LegitScaffold() {
        super("LegitScaffold", "Auto-crouches at block edges while bridging.", Category.MOVEMENT);
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null) mc.thePlayer.setSneaking(false);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        // Only when holding a block item
        boolean holdingBlock =
                mc.thePlayer.getHeldItem() != null &&
                mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock;

        if (!holdingBlock) {
            restore();
            return;
        }

        // Only when moving
        boolean moving = mc.thePlayer.moveForward != 0 || mc.thePlayer.moveStrafing != 0;
        if (!moving) {
            restore();
            return;
        }

        if (isNearEdge()) {
            wasSneak = mc.thePlayer.isSneaking();
            mc.thePlayer.setSneaking(true);
        } else {
            restore();
        }
    }

    private boolean isNearEdge() {
        double px = mc.thePlayer.posX;
        double py = mc.thePlayer.posY;
        double pz = mc.thePlayer.posZ;
        double w  = 0.3;

        double[][] corners = {
            { px - w, pz - w },
            { px - w, pz + w },
            { px + w, pz - w },
            { px + w, pz + w }
        };

        int solid = 0;
        for (double[] c : corners) {
            BlockPos below = new BlockPos(
                MathHelper.floor_double(c[0]),
                MathHelper.floor_double(py - 0.2),
                MathHelper.floor_double(c[1])
            );
            Block block = mc.theWorld.getBlockState(below).getBlock();
            if (block != Blocks.air) solid++;
        }
        return solid < 4 && solid > 0;
    }

    private void restore() {
        if (mc.thePlayer.isSneaking() && !wasSneak) {
            mc.thePlayer.setSneaking(false);
        }
    }
}
