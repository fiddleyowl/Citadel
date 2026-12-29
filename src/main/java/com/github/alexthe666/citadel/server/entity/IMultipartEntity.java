package com.github.alexthe666.citadel.server.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.entity.PartEntity;

public interface IMultipartEntity extends IEntityWithComplexSpawn {

    PartEntity<?>[] getParts();

    @Override
    default void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        // Parts are not necessarily constructed in the order returned by getParts().
        for (PartEntity<?> part : getParts()) {
            buffer.writeVarInt(part.getId());
        }
    }

    @Override
    default void readSpawnData(RegistryFriendlyByteBuf buffer) {
        for (PartEntity<?> part : getParts()) {
            part.setId(buffer.readVarInt());
        }
    }
}
