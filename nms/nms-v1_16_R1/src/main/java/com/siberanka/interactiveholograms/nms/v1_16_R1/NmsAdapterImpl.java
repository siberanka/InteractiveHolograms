package com.siberanka.interactiveholograms.nms.v1_16_R1;

import com.siberanka.interactiveholograms.nms.api.NmsAdapter;
import com.siberanka.interactiveholograms.nms.api.renderer.NmsHologramRendererFactory;


@SuppressWarnings("unused") // Instantiated via reflection
public class NmsAdapterImpl implements NmsAdapter {

    private final HologramRendererFactory hologramComponentFactory;

    public NmsAdapterImpl() {
        this.hologramComponentFactory = new HologramRendererFactory(new EntityIdGenerator());
    }

    @Override
    public NmsHologramRendererFactory getHologramComponentFactory() {
        return hologramComponentFactory;
    }

}