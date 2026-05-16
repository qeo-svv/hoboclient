package com.hoboclient.module.modules.combat;

import com.hoboclient.module.Module;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

import java.util.Comparator;
import java.util.List;

public class AimAssist extends Module {

    private static final float RANGE     = 4.5f;
    private static final float SMOOTHING = 0.18f;

    public AimAssist() {
        super("AimAssist", "Smoothly aims at the nearest player.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (!Mouse.isButtonDown(0)) return; // only while attacking

        EntityLivingBase target = findTarget();
        if (target == null) return;

        // Aim at eye level
        double tx = target.posX - mc.thePlayer.posX;
        double ty = (target.posY + target.getEyeHeight() * 0.9) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double tz = target.posZ - mc.thePlayer.posZ;

        double dist = Math.sqrt(tx * tx + tz * tz);

        float targetYaw   = (float)(Math.toDegrees(Math.atan2(tz, tx))) - 90f;
        float targetPitch = (float)(-Math.toDegrees(Math.atan2(ty, dist)));

        float yawDelta = MathHelper.wrapAngleTo180_float(targetYaw - mc.thePlayer.rotationYaw);

        mc.thePlayer.rotationYaw   += yawDelta * SMOOTHING;
        mc.thePlayer.rotationPitch += (targetPitch - mc.thePlayer.rotationPitch) * SMOOTHING;
        mc.thePlayer.rotationPitch  = MathHelper.clamp_float(mc.thePlayer.rotationPitch, -90f, 90f);
    }

    private EntityLivingBase findTarget() {
        List<EntityPlayer> players = mc.theWorld.playerEntities;
        return players.stream()
                .filter(p -> p != mc.thePlayer && p.isEntityAlive()
                          && mc.thePlayer.getDistanceToEntity(p) <= RANGE)
                .min(Comparator.comparingDouble(p -> mc.thePlayer.getDistanceToEntity(p)))
                .orElse(null);
    }
}
