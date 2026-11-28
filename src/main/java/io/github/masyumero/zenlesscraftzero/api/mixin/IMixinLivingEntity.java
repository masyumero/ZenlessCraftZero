package io.github.masyumero.zenlesscraftzero.api.mixin;

import net.minecraft.world.damagesource.DamageSource;

public interface IMixinLivingEntity {

    boolean zenless_zone_craft$hurt(DamageSource source, float amount);
}
