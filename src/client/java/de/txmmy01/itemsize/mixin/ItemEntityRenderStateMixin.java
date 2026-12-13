package de.txmmy01.itemsize.mixin;

import de.txmmy01.itemsize.mixin.access.ItemSizeRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements ItemSizeRenderState {
    @Unique private float itemsize$scale = 1.0f;

    @Override
    public void itemsize$setScale(float scale) { itemsize$scale = scale; }

    @Override
    public float itemsize$getScale() { return itemsize$scale; }
}
