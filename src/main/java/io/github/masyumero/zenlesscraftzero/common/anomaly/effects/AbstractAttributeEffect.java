package io.github.masyumero.zenlesscraftzero.common.anomaly.effects;

import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.IAttributeAnomalyCapability;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.DamageIndicatorPacket;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.ZCZS2CNetwork;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZAttributes;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class AbstractAttributeEffect implements IAttributeEffect {

    @Override
    public void onAnomalyEffect(LivingEntity attacker, LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap, DamageSource source) {
        setDuration(getDefaultDuration());
        if (!getAttributeAnomaly().isSpecial()) {
            targetCap.setActiveAttribute(getAttributeAnomaly());
        }
        if (!source.is(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT)) {
            resetAttribute(attacker, targetCap);
        }
        targetCap.setCooldowns(Map.of(getAttributeAnomaly(), 3));
    }

    public void resetAttribute(LivingEntity attacker, IAttributeAnomalyCapability targetCap) {
        targetCap.setAnomalyBuildup(attacker.getUUID(), getAttributeAnomaly(), 0);
    }

    @Override
    public float computeDamage(LivingEntity attacker) {
        var anomalyProficiency = attacker.getAttribute(ZCZAttributes.ANOMALY_PROFICIENCY.get());
        var dmgBonus = attacker.getAttribute(ZCZAttributes.ATTRIBUTE_DMG_BONUS.get(getAttributeAnomaly()).get());
        var damage = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        if (anomalyProficiency != null && dmgBonus != null && damage != null) {
            return (float) (damage.getValue() * (anomalyProficiency.getValue() / 100) * getEffectMultiplier() * (1 + 1) * (1 + dmgBonus.getValue()));
        }
        return 0.0f;
    }

    @Override
    public float computeDisorderDamage(LivingEntity attacker) {
        var baseDamage = computeDamage(attacker);
        return baseDamage * getDisorderMultiplier();
    }

    @Override
    public float computeVortexDamage(LivingEntity attacker) {
        var baseDamage = computeDamage(attacker);
        return baseDamage * getVortexMultiplier();
    }

    @Override
    public void onLeaveLevel(LivingEntity anomalyTarget, IAttributeAnomalyCapability targetCap) {
        if (anomalyTarget.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION && anomalyTarget.getRemovalReason() != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            removeAttribute(anomalyTarget);
        }
    }

    @Override
    public void tick(int tickCount, IAttributeAnomalyCapability capability) {
        if (tickCount % 20 == 0) {
            for (Map.Entry<UUID, IAttributeAnomaly> entry : capability.getAttribute().entrySet()) {
                IAttributeAnomaly anomaly = entry.getValue();
                Map<IAttributeAnomaly, Integer> cooldown = new HashMap<>();
                cooldown.put(anomaly, Math.max(capability.getCooldowns().getOrDefault(anomaly, 0) -1, 0));
                capability.setCooldowns(cooldown);
            }
        }
        if (getDuration() == 0) {
            capability.setActiveAttribute(null);
        }
    }

    protected void removeAttribute(LivingEntity entity) {}

    protected void reduceDuration() {
        setDuration(Math.max(getDuration() - 1, 0));
    }

    protected int getDefaultDuration() {
        return 10;
    }

    protected void sendEffectMessage(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            ZCZS2CNetwork.sendIndicator(level, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), 64.0, new DamageIndicatorPacket((AttributeAnomaly) getAttributeAnomaly(), entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), 0, true, false, Component.translatable(getEffectLang().getTranslationKey())));
        }
    }

    protected void durationDamage(LivingEntity attacker, LivingEntity anomalyTarget, int interval) {
        if (anomalyTarget.tickCount % interval == 0) {
            if (getDuration() != 0) {
                var damageSource = new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT), attacker);
                this.hurt(anomalyTarget, damageSource, computeDamage(attacker));
                reduceDuration();
            }
        }
    }
}
