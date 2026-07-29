package com.siberanka.interactiveholograms.nms.v1_21_R7;

import com.siberanka.interactiveholograms.nms.api.NmsAdapter;
import com.siberanka.interactiveholograms.nms.api.display.NmsDisplayRendererFactory;
import com.siberanka.interactiveholograms.nms.api.renderer.NmsHologramRendererFactory;


@SuppressWarnings("unused") // Instantiated via reflection
public class NmsAdapterImpl implements NmsAdapter {

    private final HologramRendererFactory hologramComponentFactory;
    private final DisplayRendererFactory displayComponentFactory;

    public NmsAdapterImpl() {
        EntityIdGenerator entityIdGenerator = new EntityIdGenerator();
        this.hologramComponentFactory = new HologramRendererFactory(entityIdGenerator);
        this.displayComponentFactory = new DisplayRendererFactory(entityIdGenerator);
    }

    @Override
    public NmsHologramRendererFactory getHologramComponentFactory() {
        return hologramComponentFactory;
    }

    @Override
    public NmsDisplayRendererFactory getDisplayRendererFactory() {
        return displayComponentFactory;
    }

}