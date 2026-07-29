package com.siberanka.interactiveholograms.nms.api;

import com.siberanka.interactiveholograms.nms.api.display.NmsDisplayRendererFactory;
import com.siberanka.interactiveholograms.nms.api.renderer.NmsHologramRendererFactory;

/**
 * This class serves as the main access-point to an NMS implementation.
 *
 * @author d0by
 * @since 2.9.0
 */
public interface NmsAdapter {

    /**
     * Get the factory for creating hologram renderers.
     *
     * @return An instance of {@link NmsHologramRendererFactory}.
     */
    NmsHologramRendererFactory getHologramComponentFactory();

    /**
     * Get the factory for creating display renderers.
     *
     * @return An instance of {@link NmsDisplayRendererFactory}. Or {@code null} if not supported by the implementation.
     */
    default NmsDisplayRendererFactory getDisplayRendererFactory() {
        return null;
    }

}
