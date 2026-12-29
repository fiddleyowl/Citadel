package com.github.alexthe666.citadel.server.generation;

import com.github.alexthe666.citadel.config.ServerConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.EnvironmentAttributeMapBuilder;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public class SpawnProbabilityModifier implements BiomeModifier {

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.MODIFY && ServerConfig.chunkGenSpawnModifierVal != 1.0D) {
            EnvironmentAttribute<Float> probability = EnvironmentAttributes.CREATURE_WORLD_GEN_SPAWN_PROBABILITY;
            EnvironmentAttributeMapBuilder attributes = builder.getAttributes();
            EnvironmentAttributeMap.Entry<Float, ?> entry = attributes.get(probability);
            float multiplier = (float) ServerConfig.chunkGenSpawnModifierVal;
            if (entry == null) {
                attributes.modify(probability, FloatModifier.MULTIPLY, multiplier);
            } else {
                attributes.set(probability, probability.sanitizeValue(entry.applyModifier(probability.defaultValue()) * multiplier));
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return makeCodec();
    }

    public static MapCodec<SpawnProbabilityModifier> makeCodec() {
        return MapCodec.unit(SpawnProbabilityModifier::new);
    }
}
