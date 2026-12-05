package io.github.masyumero.zenlesscraftzero.api.anomaly;

import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.api.mixin.IMixinLivingEntity;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface IAttributeEffect {

    void anomalyEffectTick(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap);

    float getEffectMultiplier();

    float getDisorderMultiplier();

    int getDuration();

    void setDuration(int duration);

    IAttributeAnomaly getAttributeAnomaly();

    ILangEntry getEffectLang();

    void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source);

    default void onCriticalHit(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void onLivingDeath(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void onLivingDamage(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {};

    default void onLeaveLevel(LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    default void onDisorder(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {}

    void addInstance(LivingEntity entity, IAttributeEffect instance);

    IAttributeEffect getInstance(LivingEntity entity);

    IAttributeEffect create();

    default float computeDamage(LivingEntity attacker) { return 0.0f; }

    default float computeDisorderDamage(LivingEntity attacker) { return 0.0f; }

    default boolean hurt(LivingEntity entity, DamageSource source, float amount) {
        return ((IMixinLivingEntity) entity).zenless_zone_craft$hurt(new AnomalySource(entity, source, getAttributeAnomaly()), amount);
    }
}
