package io.github.masyumero.zenlesscraftzero.common.anomaly.effects;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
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

public class FireAttribute extends AbstractAttributeEffect {

    public static final FireAttribute INSTANCE = new FireAttribute();
    private static final Map<LivingEntity, IAttributeEffect> ATTRIBUTES = new HashMap<>();
    @Getter
    @Setter
    private int duration = 0;

    @Override
    public float getEffectMultiplier() {
        return 0.5f;
    }

    @Override
    public float getDisorderMultiplier() {
        return 4.5f + ((10 - duration) * 2) * 0.5f;
    }

    @Override
    public float getVortexMultiplier() {
        return 19f;
    }

    @Override
    public IAttributeAnomaly getAttributeAnomaly() {
        return AttributeAnomaly.FIRE;
    }

    @Override
    public ILangEntry getEffectLang() {
        return ZCZLang.ANOMALY_EFFECT_FIRE;
    }

    @Override
    public void anomalyEffectTick(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        durationDamage(attacker, anomalyTarget, 10);
    }

    @Override
    public void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source) {
        super.onAnomalyEffect(attacker, anomalyTarget, targetCap, source);
        sendEffectMessage(anomalyTarget);
    }

    @Override
    protected void removeAttribute(LivingEntity entity) {
        ATTRIBUTES.remove(entity);
    }

    @Override
    public void addInstance(LivingEntity entity, IAttributeEffect instance) {
        ATTRIBUTES.put(entity, instance);
    }

    @Override
    public FireAttribute getInstance(LivingEntity entity) {
        return (FireAttribute) ATTRIBUTES.get(entity);
    }

    @Override
    public FireAttribute create() {
        return new FireAttribute();
    }

    @Override
    protected int getDefaultDuration() {
        return 20;
    }
}
