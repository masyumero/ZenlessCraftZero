package io.github.masyumero.zenlesscraftzero.api.anomaly;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public record AnomalySource(LivingEntity entity, DamageSource source, IAttributeAnomaly attributeAnomaly) {
    public boolean matches(LivingEntity entity) {
        return this.entity == entity;
    }
}
