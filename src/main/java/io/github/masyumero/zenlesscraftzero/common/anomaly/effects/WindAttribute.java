package io.github.masyumero.zenlesscraftzero.common.anomaly.effects;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.api.anomaly.AnomalySource;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public class WindAttribute extends AbstractAttributeEffect {

    public static final WindAttribute INSTANCE = new WindAttribute();
    private static final Map<LivingEntity, IAttributeEffect> ATTRIBUTES = new HashMap<>();
    @Setter
    @Getter
    private int duration;

    @Override
    public float getEffectMultiplier() {
        return 12.5f;
    }

    @Override
    public float getDisorderMultiplier() {
        return 0;
    }

    @Override
    public float getVortexMultiplier() {
        return 0;
    }

    @Override
    public IAttributeAnomaly getAttributeAnomaly() {
        return AttributeAnomaly.WIND;
    }

    @Override
    public ILangEntry getEffectLang() {
        return ZCZLang.ANOMALY_EFFECT_WIND;
    }

    @Override
    public void anomalyEffectTick(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        if (anomalyTarget.tickCount % 20 == 0) {
            reduceDuration();
        }
    }

    @Override
    public void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source) {
        this.hurt(anomalyTarget, source, computeDamage(attacker));
        super.onAnomalyEffect(attacker, anomalyTarget, targetCap, source);
    }

    @Override
    public void addInstance(LivingEntity entity, IAttributeEffect instance) {
        ATTRIBUTES.put(entity, instance);
    }

    @Override
    public WindAttribute getInstance(LivingEntity entity) {
        return (WindAttribute) ATTRIBUTES.get(entity);
    }

    @Override
    public WindAttribute create() {
        return new WindAttribute();
    }

    @Override
    protected int getDefaultDuration() {
        return 30;
    }
}
