package io.github.masyumero.zenlesscraftzero.client.indicator;

import com.google.common.collect.Table;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.indicator.AbstractIndicator;
import io.github.masyumero.zenlesscraftzero.client.ZCZClientUtil;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.utils.ZCZUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public class HealthIndicator extends AbstractIndicator<HealthIndicator.Entry> {

    public static final HealthIndicator INSTANCE = new HealthIndicator();
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final ResourceLocation HEALTH_EMPTY = ZCZUtil.rl("textures/health_indicator/empty.png");
    private static final ResourceLocation HEALTH_FULL = ZCZUtil.rl("textures/health_indicator/full.png");
    private static final ResourceLocation HEALTH_DAMAGE = ZCZUtil.rl("textures/health_indicator/damage.png");
    private static final ResourceLocation ANOMALY_EMPTY = ZCZUtil.rl("textures/anomaly_indicator/empty.png");
    private static final ResourceLocation ANOMALY_FULL = ZCZUtil.rl("textures/anomaly_indicator/full.png");
    private static final float HEALTH_BAR_START_U = 3.0F / 64.0F;
    private static final float HEALTH_BAR_WIDTH_U = 40.0F / 64.0F;
    private static final float ANOMALY_CENTER_U = 53.0F / 64.0F;
    private static final float ANOMALY_CENTER_V = 24.5F / 64.0F;
    private static final float ANOMALY_RADIUS = 7.5F / 64.0F;
    private static final int DAMAGE_HOLD_TICKS = 20;
    private static final int DAMAGE_FADE_TICKS = 20;

    public void add(AttributeAnomaly attributeAnomaly, int entityId) {
        Level level = Minecraft.getInstance().level;
        Entity entity = level == null ? null : level.getEntity(entityId);
        boolean healthInitialized = entity instanceof LivingEntity;
        float initialHealthRatio = entity instanceof LivingEntity livingEntity
                ? getHealthRatio(livingEntity)
                : 0.0F;
        this.add(new Entry(attributeAnomaly, entityId, initialHealthRatio, healthInitialized));
    }

    @Override
    public void render(PoseStack poseStack, Level level, Camera camera, MultiBufferSource.BufferSource buffer) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 cameraPosition = camera.getPosition();
        RenderSystem.disableDepthTest();
        for (Entry entry : ENTRIES) {
            Entity entity = level.getEntity(entry.entityId);
            if (!(entity instanceof LivingEntity livingEntity)) {
                continue;
            }

            double x = entity.getX() - cameraPosition.x;
            double y = entity.getY() + entity.getBbHeight() + 0.1 - cameraPosition.y;
            double z = entity.getZ() - cameraPosition.z;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            float healthRatio = getHealthRatio(livingEntity);
            ZCZClientUtil.drawTexture(poseStack, buffer, HEALTH_EMPTY, -1.0f, 1.0f, 0xFFFFFFFF);
            if (healthRatio > 0.0F) {
                float healthEndU = HEALTH_BAR_START_U + HEALTH_BAR_WIDTH_U * healthRatio;
                ZCZClientUtil.drawTextureClippedHorizontally(poseStack, buffer, HEALTH_FULL, -1.0f, 1.0f, 0xFFFFFFFF, healthEndU);
            }
            if (entry.damageAgeTicks < DAMAGE_HOLD_TICKS + DAMAGE_FADE_TICKS) {
                float fadeProgress = Mth.clamp(
                        (entry.damageAgeTicks - DAMAGE_HOLD_TICKS) / (float) DAMAGE_FADE_TICKS,
                        0.0F,
                        1.0F
                );

                float damageEndRatio = Mth.lerp(fadeProgress, entry.damageEndRatio, entry.damageStartRatio);
                float damageStartU = HEALTH_BAR_START_U + HEALTH_BAR_WIDTH_U * entry.damageStartRatio;
                float damageEndU = HEALTH_BAR_START_U + HEALTH_BAR_WIDTH_U * damageEndRatio;
                if (damageEndU > damageStartU) {
                    ZCZClientUtil.drawTextureSegmentHorizontally(
                            poseStack, buffer, HEALTH_DAMAGE, -1.0f, 1.0f, 0xFFFFFFFF, damageStartU, damageEndU
                    );
                }
            }
            var color = (255 << 24) | entry.attributeAnomaly.getColor();
            ZCZUtil.getAttributeAnomaly(entity, anomaly -> {
                if (!anomaly.getAnomalyBuildup().isEmpty()) {
                    int anomalyBuildup = 0;
                    for (Table.Cell<UUID, IAttributeAnomaly, Integer> buildup : anomaly.getAnomalyBuildup().cellSet()) {
                        if (entry.attributeAnomaly.equals(buildup.getColumnKey())) {
                            anomalyBuildup += buildup.getValue();
                        }
                    }
                    var anomalyLimit = anomaly.getAnomalyLimit();
                    int limit = anomalyLimit.getOrDefault(entry.attributeAnomaly, 0);
                    float anomalyRatio = limit > 0
                            ? Mth.clamp(anomalyBuildup / (float) limit, 0.0F, 1.0F)
                            : 0.0F;
                    ZCZClientUtil.drawTexture(poseStack, buffer, ANOMALY_EMPTY, -1.0f, 1.0f, color);
                    ZCZClientUtil.drawTextureRadialProgress(
                            poseStack, buffer, ANOMALY_FULL, -1.0f, 1.0f, color,
                            ANOMALY_CENTER_U, ANOMALY_CENTER_V, ANOMALY_RADIUS, anomalyRatio
                    );
                }}, false);
            poseStack.popPose();
        }
        buffer.endBatch();
        RenderSystem.enableDepthTest();
    }

    @Override
    protected void add(Entry indicator) {
        for (Entry entry : ENTRIES) {
            if (entry.entityId == indicator.entityId) {
                entry.attributeAnomaly = indicator.attributeAnomaly;
                entry.age = 0;
                return;
            }
        }
        ENTRIES.add(indicator);
    }

    @Override
    public void tick() {
        Level level = Minecraft.getInstance().level;
        ENTRIES.removeIf(entry -> {
            Entity entity = level == null ? null : level.getEntity(entry.entityId);
            if (entity instanceof LivingEntity livingEntity) {
                entry.trackHealth(getHealthRatio(livingEntity));
            }
            entry.damageAgeTicks = Math.min(entry.damageAgeTicks + 1, DAMAGE_HOLD_TICKS + DAMAGE_FADE_TICKS);
            return ++entry.age >= 100;
        });
    }

    private static float getHealthRatio(LivingEntity livingEntity) {
        float maxHealth = livingEntity.getMaxHealth();
        return maxHealth > 0.0F ? Mth.clamp(livingEntity.getHealth() / maxHealth, 0.0F, 1.0F) : 0.0F;
    }

    protected static class Entry implements IEntry {
        public AttributeAnomaly attributeAnomaly;
        public final int entityId;
        public int age;
        public float lastHealthRatio;
        public boolean healthInitialized;
        public float damageStartRatio;
        public float damageEndRatio;
        public int damageAgeTicks = DAMAGE_HOLD_TICKS + DAMAGE_FADE_TICKS;

        public Entry(AttributeAnomaly attributeAnomaly, int entityId, float initialHealthRatio, boolean healthInitialized) {
            this.attributeAnomaly = attributeAnomaly;
            this.entityId = entityId;
            this.lastHealthRatio = initialHealthRatio;
            this.healthInitialized = healthInitialized;
            this.age = 0;
        }

        private void trackHealth(float healthRatio) {
            if (!healthInitialized) {
                lastHealthRatio = healthRatio;
                healthInitialized = true;
                return;
            }
            if (healthRatio < lastHealthRatio) {
                recordDamage(lastHealthRatio, healthRatio);
            }
            lastHealthRatio = healthRatio;
        }

        private void recordDamage(float healthBeforeRatio, float healthAfterRatio) {
            if (healthAfterRatio >= healthBeforeRatio) {
                return;
            }

            boolean damageIsActive = damageAgeTicks < DAMAGE_HOLD_TICKS + DAMAGE_FADE_TICKS;
            boolean healthWasRestored = damageIsActive && healthBeforeRatio > damageStartRatio;
            damageStartRatio = healthAfterRatio;
            damageEndRatio = damageIsActive && !healthWasRestored
                    ? Math.max(damageEndRatio, healthBeforeRatio)
                    : healthBeforeRatio;
            damageAgeTicks = 0;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Entry entry) {
                return entry.entityId == this.entityId;
            }
            return false;
        }
    }
}
