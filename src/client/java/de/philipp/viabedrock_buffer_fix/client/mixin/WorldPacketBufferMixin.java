package de.philipp.viabedrock_buffer_fix.client.mixin;

import de.philipp.viabedrock_buffer_fix.client.BufferFixConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
        targets = "net.raphimc.viabedrock.protocol.storage.WorldPacketBuffer",
        remap = false
)
public abstract class WorldPacketBufferMixin {

    @ModifyConstant(
            method = "queue",
            constant = @Constant(intValue = 10_000),
            require = 1,
            remap = false
    )
    private int modifyPacketLimit(int original) {
        return BufferFixConfig.maxPackets();
    }

    @ModifyConstant(
            method = "queue",
            constant = @Constant(intValue = 67_108_864),
            require = 1,
            remap = false
    )
    private int modifyByteLimit(int original) {
        return BufferFixConfig.maxBytes();
    }
}