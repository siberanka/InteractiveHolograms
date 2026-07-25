package com.siberanka.interactiveholograms.packet.spi;

import java.net.URL;
import java.security.ProtectionDomain;

public final class ClassOrigin {

    private final String className;
    private final String classLoaderName;
    private final String codeSourceLocation;
    private final String implementationTitle;
    private final String implementationVersion;

    public ClassOrigin(String className, String classLoaderName, String codeSourceLocation, String implementationTitle, String implementationVersion) {
        this.className = className;
        this.classLoaderName = classLoaderName;
        this.codeSourceLocation = codeSourceLocation;
        this.implementationTitle = implementationTitle;
        this.implementationVersion = implementationVersion;
    }

    public static ClassOrigin of(Class<?> clazz) {
        if (clazz == null) {
            return new ClassOrigin("null", "null", "unknown", "unknown", "unknown");
        }

        String className = clazz.getName();
        ClassLoader loader = clazz.getClassLoader();
        String loaderName = loader != null ? loader.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(loader)) : "Bootstrap";

        String codeSourceLoc = "unknown";
        try {
            ProtectionDomain pd = clazz.getProtectionDomain();
            if (pd != null && pd.getCodeSource() != null) {
                URL location = pd.getCodeSource().getLocation();
                if (location != null) {
                    codeSourceLoc = location.toString();
                }
            }
        } catch (Throwable ignored) {
        }

        Package pkg = clazz.getPackage();
        String implTitle = pkg != null && pkg.getImplementationTitle() != null ? pkg.getImplementationTitle() : "unknown";
        String implVersion = pkg != null && pkg.getImplementationVersion() != null ? pkg.getImplementationVersion() : "unknown";

        return new ClassOrigin(className, loaderName, codeSourceLoc, implTitle, implVersion);
    }

    public String getClassName() {
        return className;
    }

    public String getClassLoaderName() {
        return classLoaderName;
    }

    public String getCodeSourceLocation() {
        return codeSourceLocation;
    }

    public String getImplementationTitle() {
        return implementationTitle;
    }

    public String getImplementationVersion() {
        return implementationVersion;
    }

    @Override
    public String toString() {
        return "ClassOrigin{" +
                "class=" + className +
                ", loader=" + classLoaderName +
                ", location=" + codeSourceLocation +
                ", version=" + implementationVersion +
                '}';
    }
}
