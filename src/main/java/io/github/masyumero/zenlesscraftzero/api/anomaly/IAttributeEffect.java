package io.github.masyumero.zenlesscraftzero.api.anomaly;

import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.api.mixin.IMixinLivingEntity;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface IAttributeEffect {

    float getEffectMultiplier();

    float getDisorderMultiplier();

    float getVortexMultiplier();

    int getDuration();

    void setDuration(int duration);

    IAttributeAnomaly getAttributeAnomaly();

    ILangEntry getEffectLang();

    void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source);

    default void onCriticalHit(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void onLivingDeath(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void onLivingDamage(AnomalySource anomalySource, IAttributeAnomalyCapability targetCap) {}

    default void onLeaveLevel(LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void anomalyEffectTick(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void tick(int tickCount, IAttributeAnomalyCapability capability) {}

    void addInstance(LivingEntity entity, IAttributeEffect instance);

    IAttributeEffect getInstance(LivingEntity entity);

    IAttributeEffect create();

    default float computeDamage(LivingEntity attacker) { return 0.0f; }

    default float computeDisorderDamage(LivingEntity attacker) { return 0.0f; }

    default float computeVortexDamage(LivingEntity attacker) { return 0.0f; }

    default boolean hurt(LivingEntity target, DamageSource source, float amount) {
        return ((IMixinLivingEntity) target).zenless_zone_craft$hurt(new AnomalySource(target, source, getAttributeAnomaly()), amount);
    }
}
