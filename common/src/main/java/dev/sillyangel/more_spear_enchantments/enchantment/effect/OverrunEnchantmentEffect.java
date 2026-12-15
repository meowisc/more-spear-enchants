package dev.sillyangel.more_spear_enchantments.enchantment.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record OverrunEnchantmentEffect(LevelBasedValue duration) implements EnchantmentEntityEffect {

    public static final MapCodec<OverrunEnchantmentEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    LevelBasedValue.CODEC.fieldOf("duration")
                            .forGetter(OverrunEnchantmentEffect::duration)
            ).apply(instance, OverrunEnchantmentEffect::new)
    );


    @Override
    public void apply(
            ServerLevel world,
            int level,
            EnchantedItemInUse context,
            Entity target,
            Vec3 pos
    ) {

        if (!(context.owner() instanceof Player player)) {
            return;
        }

        if (!(target instanceof LivingEntity victim)) {
            return;
        }

        // Speed is unconditional: every hit refreshes it, no kill required.
        int time = (int) duration.calculate(level);

        player.addEffect(
                new MobEffectInstance(
                        MobEffects.SPEED,
                        time,
                        level - 1
                )
        );

        // The forward shove stays tied to killing the target.
        if (victim.isAlive()) {
            return;
        }

        // Push player forward
        double force = 0.8 + (level * 0.25);
        Vec3 movement = player.getLookAngle()
                .multiply(force, 0, force);

        player.push(
                movement.x,
                0.35,
                movement.z
        );

        player.syncVelocity = true;
    }


    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}