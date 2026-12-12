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

public class ElectricAttribute extends AbstractAttributeEffect {

    public static final ElectricAttribute INSTANCE = new ElectricAttribute();
    private static final Map<LivingEntity, IAttributeEffect> ATTRIBUTES = new HashMap<>();
    @Getter
    @Setter
    private int duration = 0;

    @Override
    public float getEffectMultiplier() {
        return 1.25f;
    }

    @Override
    public float getDisorderMultiplier() {
        return 4.5f + (10 - duration) * 1.25f;
    }

    @Override
    public float getVortexMultiplier() {
        return 19f;
    }

    @Override
    public IAttributeAnomaly getAttributeAnomaly() {
        return AttributeAnomaly.ELECTRIC;
    }

    @Override
    public ILangEntry getEffectLang() {
        return ZCZLang.ANOMALY_EFFECT_ELECTRIC;
    }

    @Override
    public void anomalyEffectTick(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        durationDamage(attacker, anomalyTarget, 20);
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
    public IAttributeEffect getInstance(LivingEntity entity) {
        return ATTRIBUTES.get(entity);
    }

    @Override
    public IAttributeEffect create() {
        return new ElectricAttribute();
    }
}
