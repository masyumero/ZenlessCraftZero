package io.github.masyumero.zenlesscraftzero.common.anomaly.effects;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public class VortexAttribute extends AbstractAttributeEffect {

    public static final VortexAttribute INSTANCE = new VortexAttribute();
    private static final Map<LivingEntity, IAttributeEffect> ATTRIBUTES = new HashMap<>();

    @Override
    public float getEffectMultiplier() {
        return 0;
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
    public int getDuration() {
        return 0;
    }

    @Override
    public void setDuration(int duration) {}

    @Override
    public IAttributeAnomaly getAttributeAnomaly() {
        return AttributeAnomaly.VORTEX;
    }

    @Override
    public ILangEntry getEffectLang() {
        return ZCZLang.ANOMALY_EFFECT_VORTEX;
    }

    @Override
    public void addInstance(LivingEntity entity, IAttributeEffect instance) {
        ATTRIBUTES.put(entity, instance);
    }

    @Override
    public VortexAttribute getInstance(LivingEntity entity) {
        return (VortexAttribute) ATTRIBUTES.get(entity);
    }

    @Override
    public VortexAttribute create() {
        return new VortexAttribute();
    }

    public void onVortex(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        var activeAttribute = targetCap.getActiveAttribute();
        var instance = activeAttribute.getAttributeEffect().getInstance(anomalyTarget);
        var source = new DamageSource(anomalyTarget.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ZCZDamageTypes.VORTEX), attacker);
        this.hurt(anomalyTarget, source, instance.computeVortexDamage(attacker));
        ATTRIBUTES.remove(anomalyTarget);
        targetCap.setActiveAttribute(AttributeAnomaly.WIND);
    }
}
