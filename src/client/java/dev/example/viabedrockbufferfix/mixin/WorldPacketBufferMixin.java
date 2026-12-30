package dev.example.viabedrockbufferfix.mixin;

import dev.example.viabedrockbufferfix.BufferFixConfig;

import net.raphimc.viabedrock.protocol.storage.WorldPacketBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = WorldPacketBuffer.class, remap = false)
public abstract class WorldPacketBufferMixin {

    @ModifyConstant(
            method = "queue",
            constant = @Constant(
                    intValue = 0,
                    ordinal = 0,
                    matchByType = true
            ),
            require = 1,
            remap = false
    )
    private int viaBedrockBufferFix$modifyLimit(int original) {
        return BufferFixConfig.scaleLimit(original);
    }
}