package io.github.masyumero.zenlesscraftzero.common.event;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.ZenlessCraftZero;
import io.github.masyumero.zenlesscraftzero.api.anomaly.AnomalySource;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.api.equip.disc.DiscPartition;
import io.github.masyumero.zenlesscraftzero.api.equip.disc.sets.IDiscBonuses;
import io.github.masyumero.zenlesscraftzero.common.CritRecord;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.anomaly.effects.DisorderAttribute;
import io.github.masyumero.zenlesscraftzero.common.anomaly.effects.VortexAttribute;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.AttributeAnomalyProvider;
import io.github.masyumero.zenlesscraftzero.common.capability.entity.AttributeProvider;
import io.github.masyumero.zenlesscraftzero.common.equip.disc.sets.DiscSet;
import io.github.masyumero.zenlesscraftzero.common.item.DiscItem;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.AttributeAnomalySyncPacket;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.DamageIndicatorPacket;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.HealthIndicatorPacket;
import io.github.masyumero.zenlesscraftzero.common.network.s2c.ZCZS2CNetwork;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZAttributes;
import io.github.masyumero.zenlesscraftzero.common.registries.ZCZDamageTypes;
import io.github.masyumero.zenlesscraftzero.common.utils.ZCZAnomalyUtil;
import io.github.masyumero.zenlesscraftzero.common.utils.ZCZUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = ZenlessCraftZero.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ZCZEvents {

    private static void dispatchBonuses(LivingEntity entity, BiConsumer<IDiscBonuses, ItemStack> action) {
        if (entity == null) {
            return;
        }

        List<DiscSet> acceptedDiscSets = new ArrayList<>();

        CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
            for (DiscPartition partition : DiscPartition.values()) {
                inventory.getStacksHandler(partition.getId()).ifPresent(handler -> {
                    IItemHandler stacks = handler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);

                        if (stack.isEmpty()) {
                            continue;
                        }

                        if (stack.getItem() instanceof DiscItem discItem) {
                            DiscSet set = discItem.getDiscSet();
                            if (!acceptedDiscSets.contains(set)) {
                                acceptedDiscSets.add(set);
                                action.accept(set.getDiscBonuses(), stack);
                            }
                        }
                    }
                });
            }
        });
    }

    private static void dispatchAttributeEffect(LivingEntity entity, IAttributeAnomaly attribute, Consumer<IAttributeEffect> action) {
        IAttributeEffect attributeEffect = attribute.getAttributeEffect();
        IAttributeEffect instance = attributeEffect.getInstance(entity);
        if (instance == null) {
            attributeEffect.addInstance(entity, attributeEffect.create());
            instance = attributeEffect.getInstance(entity);
        }
        action.accept(instance);
    }

    private static void dispatchDisorder(LivingEntity entity, Consumer<DisorderAttribute> action) {
        DisorderAttribute disorderAttribute = DisorderAttribute.INSTANCE;
        IAttributeEffect instance = disorderAttribute.create();
        disorderAttribute.addInstance(entity, instance);
        action.accept(disorderAttribute.getInstance(entity));
    }

    private static void dispatchVortex(LivingEntity entity, Consumer<VortexAttribute> action) {
        VortexAttribute vortexAttribute = VortexAttribute.INSTANCE;
        IAttributeEffect instance = vortexAttribute.create();
        vortexAttribute.addInstance(entity, instance);
        action.accept(vortexAttribute.getInstance(entity));
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Player player) {
            dispatchBonuses(player, (bonuses, stack) -> {
                if (!event.isCanceled()) {
                    bonuses.onAttackEntity(event, stack, player);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        Entity entity = event.getEntity();
        Level level = entity.level();
        Entity attacker = event.getSource().getDirectEntity();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
            var attributes = attributeAnomaly.getAttribute();
            if (!attributes.isEmpty() && attacker != null) {
                for (Map.Entry<UUID, IAttributeAnomaly> entry : attributes.entrySet()) {
                    IAttributeAnomaly attribute = entry.getValue();
                    if (entity instanceof LivingEntity livingEntity) {
                        if (attribute != AttributeAnomaly.NONE) {
                            dispatchAttributeEffect(livingEntity, attribute, instance -> {
                                instance.onLivingDeath((LivingEntity) attacker, livingEntity, attributeAnomaly);
                            });
                        }
                    }
                }
            }
        }, true);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            Level level = entity.level();
            if (!(level instanceof ServerLevel)) {
                return;
            }
            ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
                var anomalyLimit = attributeAnomaly.getAnomalyLimit();
                if (anomalyLimit.isEmpty()) {
                    for (AttributeAnomaly anomaly : AttributeAnomaly.values()) {
                        if (!anomaly.isSpecial()) {
                            var limit = (int) ((30) * entity.getMaxHealth());
                            if (anomaly.equals(AttributeAnomaly.PHYSICAL)) {
                                limit = (int) (limit * 1.2);
                            }
                            if (anomaly.equals(AttributeAnomaly.WIND)) {
                                limit = (int) (limit * 0.5);
                            }
                            attributeAnomaly.addAnomalyLimit(anomaly, 30);
                        }
                    }
                }
            }, true);
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            if (!entity.level().isClientSide()){
                entity.reviveCaps();
                ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
                    var attributes = attributeAnomaly.getAttribute();
                    for (Map.Entry<UUID, IAttributeAnomaly> entry : attributes.entrySet()) {
                        IAttributeAnomaly attribute = entry.getValue();
                        if (attribute != AttributeAnomaly.NONE) {
                            dispatchAttributeEffect(entity, attribute, instance -> {
                                instance.onLeaveLevel(entity, attributeAnomaly);
                            });
                        }
                    }
                }, true);
                entity.invalidateCaps();
            }
        }
    }

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        Entity entity = event.getTarget();
        Level level = entity.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }

        ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
            var attributes = attributeAnomaly.getAttribute();
            if (!attributes.isEmpty()) {
                for (Map.Entry<UUID, IAttributeAnomaly> entry : attributes.entrySet()) {
                    UUID uuid = entry.getKey();
                    IAttributeAnomaly attribute = entry.getValue();
                    if (uuid.equals(event.getEntity().getUUID())) {
                        if (entity instanceof LivingEntity livingEntity) {
                            if (attribute != AttributeAnomaly.NONE) {
                                dispatchAttributeEffect(livingEntity, attribute, instance -> {
                                    instance.onCriticalHit(event.getEntity(), livingEntity, attributeAnomaly);
                                });
                            }
                        }
                    }
                }
            }
        }, true);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
            var attributes = attributeAnomaly.getAttribute();
            if (!attributes.isEmpty()) {
                for (Map.Entry<UUID, IAttributeAnomaly> entry : attributes.entrySet()) {
                    UUID uuid = entry.getKey();
                    IAttributeAnomaly attribute = entry.getValue();
                    dispatchAttributeEffect(entity, attribute, instance -> {
                        if (attributeAnomaly.getActiveAttribute() == attribute) {
                            if (serverLevel.getEntity(uuid) instanceof LivingEntity livingEntity) {
                                if (attribute != AttributeAnomaly.NONE) {
                                    instance.anomalyEffectTick(livingEntity, entity, attributeAnomaly);
                                }
                            }
                        }
                        instance.tick(entity.tickCount, attributeAnomaly);
                    });
                }
            }
        }, true);
    }

    public static void onLivingDamage(AnomalySource anomalySource, float amount) {
        DamageSource damageSource = anomalySource.source();
        LivingEntity entity = anomalySource.entity();
        IAttributeAnomaly attribute = anomalySource.attributeAnomaly();
        Level level = entity.level();
        boolean isAttributeEffect = damageSource.is(ZCZDamageTypes.ATTRIBUTE_EFFECT) || attribute.isSpecial();
        boolean isAttributeDot = damageSource.is(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT);
        boolean isShatter = damageSource.is(ZCZDamageTypes.SHATTER);
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        ZCZS2CNetwork.sendIndicator(serverLevel, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), 64.0, new HealthIndicatorPacket((AttributeAnomaly) attribute, entity.getId()));
        if (isShatter) {
            ZCZS2CNetwork.sendIndicator(serverLevel, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), 64.0, new DamageIndicatorPacket((AttributeAnomaly) attribute, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), amount, true, CritRecord.matches(damageSource), Component.translatable(ZCZLang.ANOMALY_EFFECT_ICE_SHATTER.getTranslationKey())));
        } else {
            ZCZS2CNetwork.sendIndicator(serverLevel, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), 64.0, new DamageIndicatorPacket((AttributeAnomaly) attribute, entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(), amount, isAttributeEffect, CritRecord.matches(damageSource), Component.translatable(attribute != AttributeAnomaly.NONE ? attribute.getAttributeEffect().getEffectLang().getTranslationKey() : "")));
        }

        ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
            if (attribute != AttributeAnomaly.NONE && !isAttributeDot) {
                dispatchAttributeEffect(entity, attribute, instance -> {
                    instance.onLivingDamage(anomalySource, attributeAnomaly);
                });
            }
        }, true);
    }

    @SubscribeEvent
    public static void onLivingKnockback(LivingKnockBackEvent event) {
        DamageSource source = event.getEntity().getLastDamageSource();
        if (source != null) {
            boolean isAttributeEffect = source.is(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT);
            if (isAttributeEffect) {
                event.cancel();
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        DamageSource source = event.getSource();
        var attacker = source.getDirectEntity();
        boolean isAttributeEffect = source.is(ZCZDamageTypes.ATTRIBUTE_EFFECT) || source.is(ZCZDamageTypes.ATTRIBUTE_EFFECT_DOT) || source.is(ZCZDamageTypes.SHATTER) || source.is(ZCZDamageTypes.DISORDER) || source.is(ZCZDamageTypes.VORTEX);
        if (!(level instanceof ServerLevel)) {
            return;
        }

        if (!isAttributeEffect) {
            ZCZUtil.getAttributeAnomaly(entity, attributeAnomaly -> {
                if (attacker instanceof LivingEntity livingEntity) {
                    ZCZUtil.getAttribute(attacker, attackerAttribute -> {
                        var attribute = attackerAttribute.getAttributeAnomaly();
                        if (attribute != null) {
                            if (attribute != AttributeAnomaly.NONE) {
                                UUID attackerUUID = attacker.getUUID();
                                double masterly = livingEntity.getAttributeValue(ZCZAttributes.ANOMALY_MASTERY.get());
                                int buildupEfficiency = 0;
                                var buildupValue = 0;
                                var targetAnomalyResistance = entity.getAttributeValue(ZCZAttributes.ANOMALY_RESISTANCE.get());
                                int buildup = ZCZAnomalyUtil.calcBuildup(100, (int) masterly, buildupEfficiency, buildupValue, (int) targetAnomalyResistance);
                                attributeAnomaly.addAttribute(attackerUUID, attribute);
                                attributeAnomaly.addAnomalyBuildup(attackerUUID, attribute, buildup);
                                var anomalyLimit = attributeAnomaly.getAnomalyLimit().getOrDefault(attribute, 0);
                                var anomalyBuildup = attributeAnomaly.getAnomalyBuildup().get(attackerUUID, attribute);
                                dispatchAttributeEffect(entity, attribute, instance -> {
                                    IAttributeAnomaly activeAttribute = attributeAnomaly.getActiveAttribute();
                                    if (anomalyBuildup != null && anomalyBuildup.equals(anomalyLimit) && attributeAnomaly.getCooldowns().getOrDefault(attribute, 0) == 0) {
                                        var damageSource = new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ZCZDamageTypes.ATTRIBUTE_EFFECT), attacker);
                                        instance.onAnomalyEffect(livingEntity, entity, attributeAnomaly, damageSource);
                                        if (activeAttribute != null && activeAttribute != attribute) {
                                            if (activeAttribute == AttributeAnomaly.WIND || attribute == AttributeAnomaly.WIND) {
                                                dispatchVortex(entity, vortexInstance -> {
                                                    vortexInstance.onVortex(livingEntity, entity, attributeAnomaly);
                                                });
                                            } else {
                                                dispatchDisorder(entity, disorderInstance -> {
                                                    disorderInstance.onDisorder(livingEntity, entity, attributeAnomaly);
                                                });
                                            }
                                        }
                                    }
                                });
                            }
                        }
                    });
                }}, true);

            if (attacker instanceof LivingEntity livingAttacker) {
                var critRate = livingAttacker.getAttribute(ZCZAttributes.CRIT_RATE.get());
                var critDamage = livingAttacker.getAttribute(ZCZAttributes.CRIT_DAMAGE.get());
                if (critRate != null && critDamage != null) {
                    if (Math.random() < critRate.getValue()) {
                        event.setAmount((float) (event.getAmount() * (1 + critDamage.getValue())));
                        CritRecord.DAMAGE_SOURCES.add(source);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof LivingEntity)) {
            return;
        }

        var attributeAnomalyProvider = new AttributeAnomalyProvider();
        var attributeProvider = new AttributeProvider();

        event.addCapability(ZCZUtil.rl("attribute_anomaly"), attributeAnomalyProvider);
        event.addCapability(ZCZUtil.rl("attribute"), attributeProvider);
        event.addListener(attributeAnomalyProvider::invalidate);
        event.addListener(attributeProvider::invalidate);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }

        Player original = event.getOriginal();
        Player clone = event.getEntity();

        original.reviveCaps();

        try {
            ZCZUtil.getAttributeAnomaly(original, oldAttributeAnomaly -> {
                ZCZUtil.getAttributeAnomaly(clone, newAttributeAnomaly -> {
                    newAttributeAnomaly.deserializeNBT(oldAttributeAnomaly.serializeNBT());
                }, true);
            }, false);
            ZCZUtil.getAttribute(original, oldAttribute -> {
                ZCZUtil.getAttribute(clone, newAttribute -> {
                    newAttribute.deserializeNBT(oldAttribute.serializeNBT());
                });
            });
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        Entity target = event.getTarget();

        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }

        AttributeAnomalySyncPacket.syncAttributeAnomaly(target);
    }
}
