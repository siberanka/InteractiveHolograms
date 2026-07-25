package com.siberanka.interactiveholograms.display.render.state;

import com.siberanka.interactiveholograms.packet.spi.LogicalMetadataEntry;
import com.siberanka.interactiveholograms.packet.spi.LogicalMetadataType;

import java.util.ArrayList;
import java.util.List;

public class MetadataProfile {

    public static List<LogicalMetadataEntry> buildTextDisplayMetadata(
            Object component,
            int lineWidth,
            int backgroundColor,
            byte textOpacity,
            byte textFlags,
            float[] translation,
            float[] scale,
            byte billboard
    ) {
        List<LogicalMetadataEntry> entries = new ArrayList<>();
        // Entity flags (0x20 = invisible)
        entries.add(new LogicalMetadataEntry(0, LogicalMetadataType.BYTE, (byte) 0x20));
        // Display translation
        if (translation != null) {
            entries.add(new LogicalMetadataEntry(11, LogicalMetadataType.VECTOR3F, translation));
        }
        // Display scale
        if (scale != null) {
            entries.add(new LogicalMetadataEntry(12, LogicalMetadataType.VECTOR3F, scale));
        }
        // Billboard
        entries.add(new LogicalMetadataEntry(15, LogicalMetadataType.BYTE, billboard));
        // Text
        entries.add(new LogicalMetadataEntry(23, LogicalMetadataType.COMPONENT, component));
        // Line width
        entries.add(new LogicalMetadataEntry(24, LogicalMetadataType.VAR_INT, lineWidth));
        // Background color
        entries.add(new LogicalMetadataEntry(25, LogicalMetadataType.VAR_INT, backgroundColor));
        // Text opacity
        entries.add(new LogicalMetadataEntry(26, LogicalMetadataType.BYTE, textOpacity));
        // Text flags
        entries.add(new LogicalMetadataEntry(27, LogicalMetadataType.BYTE, textFlags));

        return entries;
    }

    public static List<LogicalMetadataEntry> buildInteractionMetadata(float width, float height, boolean responsive) {
        List<LogicalMetadataEntry> entries = new ArrayList<>();
        entries.add(new LogicalMetadataEntry(8, LogicalMetadataType.FLOAT, width));
        entries.add(new LogicalMetadataEntry(9, LogicalMetadataType.FLOAT, height));
        entries.add(new LogicalMetadataEntry(10, LogicalMetadataType.BOOLEAN, responsive));
        return entries;
    }
}
