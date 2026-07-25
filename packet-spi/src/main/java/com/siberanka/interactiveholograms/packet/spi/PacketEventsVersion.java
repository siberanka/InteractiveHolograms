package com.siberanka.interactiveholograms.packet.spi;

public final class PacketEventsVersion {

    private final String rawVersion;
    private final int major;
    private final int minor;
    private final int patch;
    private final boolean dev;
    private final boolean unknown;

    private PacketEventsVersion(String rawVersion, int major, int minor, int patch, boolean dev, boolean unknown) {
        this.rawVersion = rawVersion != null ? rawVersion : "unknown";
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.dev = dev;
        this.unknown = unknown;
    }

    public static PacketEventsVersion parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new PacketEventsVersion("unknown", 0, 0, 0, false, true);
        }

        String clean = raw.trim();
        if (clean.startsWith("v") || clean.startsWith("V")) {
            clean = clean.substring(1);
        }

        boolean isDev = clean.toLowerCase().contains("snapshot") ||
                        clean.toLowerCase().contains("dev") ||
                        clean.contains("+") ||
                        clean.contains("-") ||
                        clean.startsWith("git-");

        try {
            // Strip metadata after '-' or '+'
            String mainNum = clean;
            int dashIdx = mainNum.indexOf('-');
            if (dashIdx > 0) {
                mainNum = mainNum.substring(0, dashIdx);
            }
            int plusIdx = mainNum.indexOf('+');
            if (plusIdx > 0) {
                mainNum = mainNum.substring(0, plusIdx);
            }

            String[] parts = mainNum.split("\\.");
            int major = parts.length > 0 ? parseSegment(parts[0]) : 0;
            int minor = parts.length > 1 ? parseSegment(parts[1]) : 0;
            int patch = parts.length > 2 ? parseSegment(parts[2]) : 0;

            boolean isUnknown = (major == 0 && minor == 0 && patch == 0);
            return new PacketEventsVersion(raw, major, minor, patch, isDev, isUnknown);
        } catch (Throwable t) {
            return new PacketEventsVersion(raw, 0, 0, 0, isDev, true);
        }
    }

    private static int parseSegment(String seg) {
        try {
            StringBuilder sb = new StringBuilder();
            for (char c : seg.toCharArray()) {
                if (Character.isDigit(c)) {
                    sb.append(c);
                } else {
                    break;
                }
            }
            return sb.length() > 0 ? Integer.parseInt(sb.toString()) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isAtLeast(int reqMajor, int reqMinor, int reqPatch) {
        if (unknown) return false;
        if (this.major > reqMajor) return true;
        if (this.major < reqMajor) return false;
        if (this.minor > reqMinor) return true;
        if (this.minor < reqMinor) return false;
        return this.patch >= reqPatch;
    }

    public String getRawVersion() {
        return rawVersion;
    }

    public int getMajor() {
        return major;
    }

    public int getMinor() {
        return minor;
    }

    public int getPatch() {
        return patch;
    }

    public boolean isDev() {
        return dev;
    }

    public boolean isUnknown() {
        return unknown;
    }

    @Override
    public String toString() {
        return rawVersion + " (parsed: " + major + "." + minor + "." + patch + (dev ? "-dev" : "") + ")";
    }
}
