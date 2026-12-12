package io.github.masyumero.zenlesscraftzero.common.anomaly.effects;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.api.anomaly.AnomalySource;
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

public class EtherAttribute extends AbstractAttributeEffect {

    public static final EtherAttribute INSTANCE = new EtherAttribute();
    private static final Map<LivingEntity, IAttributeEffect> ATTRIBUTES = new HashMap<>();
    @Setter
    @Getter
    private int duration;
    private boolean bonusDamage;

    @Override
    public float getEffectMultiplier() {
        return 0.625f;
    }

    @Override
    public float getDisorderMultiplier() {
        return 4.5f + ((10 - duration) * 2) * 0.625f;
    }

    @Override
    public float getVortexMultiplier() {
        return 19f;
    }

    @Override
    public IAttributeAnomaly getAttributeAnomaly() {
        return AttributeAnomaly.ETHER;
    }

    @Override
    public ILangEntry getEffectLang() {
        return ZCZLang.ANOMALY_EFFECT_ETHER;
    }

    @Override
    public void anomalyEffectTick(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        if (anomalyTarget.tickCount % 10 == 0) {
            bonusDamage = true;
        }
        if (anomalyTarget.tickCount % 20 == 0) {
            reduceDuration();
        }
    }

    @Override
    public void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source) {
        super.onAnomalyEffect(attacker, anomalyTarget, targetCap, source);
        bonusDamage = true;
        sendEffectMessage(anomalyTarget);
    }

    @Override
    public void onLivingDamage(AnomalySource anomalySource, IAttributeAnomalyCapability targetCap) {
        if (duration != 0) {
            if (bonusDamage) {
                if (anomalySource.source().getDirectEntity() instanceof LivingEntity attacker) {
                    DamageSource source = new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT), attacker);
                    this.hurt(anomalySource.entity(), source, computeDamage(attacker));
                    bonusDamage = false;
                }
            }
        }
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
    public EtherAttribute getInstance(LivingEntity entity) {
        return (EtherAttribute) ATTRIBUTES.get(entity);
    }

    @Override
    public EtherAttribute create() {
        return new EtherAttribute();
    }
}
