package io.github.masyumero.zenlesscraftzero.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.mixin.IMixinLivingEntity;
import io.github.masyumero.zenlesscraftzero.api.anomaly.AnomalySource;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.capability.ZCZCapabilities;
import io.github.masyumero.zenlesscraftzero.common.event.ZCZEvents;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZAttributes;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity implements IMixinLivingEntity {

    @Shadow
    public abstract int getArmorValue();

    @Shadow
    public abstract double getAttributeValue(Attribute attribute);

    @Shadow
    public abstract boolean hurt(DamageSource source, float amount);

    @Unique
    private IAttributeAnomaly zenless_zone_craft$currentAttributeAnomaly = AttributeAnomaly.NONE;

    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"))
    private void setHealthWarpOperation(LivingEntity entity, float health, Operation<Void> original, DamageSource damageSource) {
        var originalHealth = entity.getHealth();
        var damage = originalHealth - health;
        if (zenless_zone_craft$currentAttributeAnomaly == AttributeAnomaly.NONE && damageSource.getDirectEntity() != null) {
            damageSource.getDirectEntity().getCapability(ZCZCapabilities.ATTRIBUTE).ifPresent(attribute -> zenless_zone_craft$currentAttributeAnomaly = attribute.getAttributeAnomaly());
        }
        ZCZEvents.onLivingDamage(new AnomalySource(entity, damageSource, zenless_zone_craft$currentAttributeAnomaly), damage);
        zenless_zone_craft$currentAttributeAnomaly = AttributeAnomaly.NONE;
        original.call(entity, health);
    }

    @ModifyExpressionValue(method = "getDamageAfterArmorAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterAbsorb(FFF)F"))
    private float applyPen(float original, @Local(argsOnly = true) DamageSource damageSource, @Local(argsOnly = true) float damageAmount) {
        float totalArmor = getArmorValue();
        float toughnessAttribute = (float) getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        if (damageSource.getDirectEntity() instanceof LivingEntity livingAttacker) {
            float pen = (float) livingAttacker.getAttributeValue(ZCZAttributes.PEN.get());
            float penRatio = (float) livingAttacker.getAttributeValue(ZCZAttributes.PEN_RATIO.get());
            float effectiveArmor = totalArmor * (1.0F - Math.max(0.0F, Math.min(1.0F, penRatio))) - pen;
            effectiveArmor = Math.max(0.0F, effectiveArmor);
            return CombatRules.getDamageAfterAbsorb(damageAmount, effectiveArmor, toughnessAttribute);
        }
        return original;
    }

    @Override
    public boolean zenless_zone_craft$hurt(AnomalySource source, float amount) {
        zenless_zone_craft$currentAttributeAnomaly = source.attributeAnomaly();
        return this.hurt(source.source(), amount);
    }
}
