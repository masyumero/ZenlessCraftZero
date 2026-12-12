package io.github.masyumero.zenlesscraftzero.common.anomaly.effects;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZDamageTypes;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public class DisorderAttribute extends AbstractAttributeEffect {

    public static final DisorderAttribute INSTANCE = new DisorderAttribute();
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
        return AttributeAnomaly.DISORDER;
    }

    @Override
    public ILangEntry getEffectLang() {
        return ZCZLang.ANOMALY_EFFECT_DISORDER;
    }

    @Override
    public void addInstance(LivingEntity entity, IAttributeEffect instance) {
        ATTRIBUTES.put(entity, instance);
    }

    @Override
    public DisorderAttribute getInstance(LivingEntity entity) {
        return (DisorderAttribute) ATTRIBUTES.get(entity);
    }

    @Override
    public DisorderAttribute create() {
        return new DisorderAttribute();
    }

    public void onDisorder(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        var activeAttribute = targetCap.getActiveAttribute();
        var instance = activeAttribute.getAttributeEffect().getInstance(anomalyTarget);
        var source = new DamageSource(anomalyTarget.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ZCZDamageTypes.DISORDER), attacker);
        this.hurt(anomalyTarget, source, instance.computeDisorderDamage(attacker));
        ATTRIBUTES.remove(anomalyTarget);
    }
}
