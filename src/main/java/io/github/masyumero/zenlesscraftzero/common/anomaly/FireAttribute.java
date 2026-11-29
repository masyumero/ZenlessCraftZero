package io.github.masyumero.zenlesscraftzero.common.anomaly;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.DamageIndicatorPacket;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.ZCZS2CNetwork;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZDamageTypes;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
        return 4.5f + (10 - (duration >> 1) * 2) * 0.5f;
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
        super.anomalyEffectTick(attacker, anomalyTarget, targetCap);
        if (anomalyTarget.tickCount % 10 == 0) {
            if (duration != 0) {
                var damageSource = new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT), attacker);
                this.hurt(anomalyTarget, damageSource, computeDamage(attacker));
                reduceDuration();
            }
        }
    }

    @Override
    public void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source) {
        super.onAnomalyEffect(attacker, anomalyTarget, targetCap, source);
        if (anomalyTarget.level() instanceof ServerLevel level) {
            ZCZS2CNetwork.sendIndicator(level, anomalyTarget.getX(), anomalyTarget.getY() + anomalyTarget.getBbHeight(), anomalyTarget.getZ(), 64.0, new DamageIndicatorPacket((AttributeAnomaly) getAttributeAnomaly(), anomalyTarget.getX(), anomalyTarget.getY() + anomalyTarget.getBbHeight(), anomalyTarget.getZ(), 0, true, false, Component.translatable(getEffectLang().getTranslationKey())));
        }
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
