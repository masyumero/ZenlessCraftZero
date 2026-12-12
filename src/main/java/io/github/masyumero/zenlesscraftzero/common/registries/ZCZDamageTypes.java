package io.github.masyumero.zenlesscraftzero.common.registries;

import io.github.masyumero.zenlesscraftzero.common.utils.ZCZUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class ZCZDamageTypes {

    public static final ResourceKey<DamageType> ATTRIBUTE_EFFECT = ResourceKey.create(Registries.DAMAGE_TYPE, ZCZUtil.rl("attribute_effect"));
    public static final ResourceKey<DamageType> ATTRIBUTE_EFFECT_DOT = ResourceKey.create(Registries.DAMAGE_TYPE, ZCZUtil.rl("attribute_effect_dot"));
    public static final ResourceKey<DamageType> SHATTER = ResourceKey.create(Registries.DAMAGE_TYPE, ZCZUtil.rl("shatter"));
    public static final ResourceKey<DamageType> DISORDER = ResourceKey.create(Registries.DAMAGE_TYPE, ZCZUtil.rl("disorder"));
    public static final ResourceKey<DamageType> VORTEX = ResourceKey.create(Registries.DAMAGE_TYPE, ZCZUtil.rl("vortex"));
}
