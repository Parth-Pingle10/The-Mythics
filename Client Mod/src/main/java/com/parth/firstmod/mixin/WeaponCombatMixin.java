package com.parth.firstmod.mixin;

import com.parth.firstmod.LegendaryRegistry;
import com.parth.firstmod.ModItems;
import com.parth.firstmod.WeaponAbilitiesManager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class WeaponCombatMixin {

    @Inject(
            method = "hurtServer",
            at = @At("HEAD"),
            cancellable = true
    )
    private void firstmod$blockStunnedOrInterceptSpear(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (source.getEntity() instanceof LivingEntity attacker
                && WeaponAbilitiesManager.isStunned(attacker, level.getServer().getTickCount())) {
            cir.setReturnValue(false);
            return;
        }
        if ((source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.SPEAR))
                && source.getEntity() instanceof ServerPlayer attacker
                && source.getDirectEntity() == attacker
                && WeaponAbilitiesManager.isSpearArmed(attacker)
                && !WeaponAbilitiesManager.isDashingWithSpear(attacker)
                && ModItems.isLegendarySpear(attacker.getMainHandItem())) {
            cir.setReturnValue(false);
            WeaponAbilitiesManager.handleSpearDashAttack(attacker);
        }
    }

    @Inject(
            method = "hurtServer",
            at = @At("RETURN")
    )
    private void firstmod$handleWeaponMeleeHit(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()) {
            return;
        }
        if (!source.is(DamageTypes.PLAYER_ATTACK)
                && !source.is(DamageTypes.SPEAR)
                && !source.is(DamageTypes.MACE_SMASH)) {
            return;
        }
        if (!(source.getEntity() instanceof ServerPlayer attacker)
                || source.getDirectEntity() != attacker) {
            return;
        }
        LivingEntity target = (LivingEntity) (Object) this;
        WeaponAbilitiesManager.onMeleeHit(attacker, target, level);
    }

    @Inject(
            method = "getDamageAfterArmorAbsorb",
            at = @At("HEAD"),
            cancellable = true
    )
    private void firstmod$applyAxeArmorPierce(
            DamageSource source,
            float damage,
            CallbackInfoReturnable<Float> cir
    ) {
        if (source.is(DamageTypeTags.BYPASSES_ARMOR) || !source.is(DamageTypes.PLAYER_ATTACK)) {
            return;
        }
        if (!(source.getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        if (!(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        if (!LegendaryRegistry.get(level.getServer()).areWeaponsEnabled()) {
            return;
        }
        if (!ModItems.isLegendaryAxe(attacker.getWeaponItem())) {
            return;
        }
        if (level.getRandom().nextFloat() < 0.10F) {
            LivingEntity target = (LivingEntity) (Object) this;
            float reducedDamage = CombatRules.getDamageAfterAbsorb(
                    target,
                    damage,
                    source,
                    target.getArmorValue() * 0.5F,
                    (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 0.5F
            );
            WeaponAbilitiesManager.notifyAxeArmorPierce(attacker);
            cir.setReturnValue(reducedDamage);
        }
    }
}
