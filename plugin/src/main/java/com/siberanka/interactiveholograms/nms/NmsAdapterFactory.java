package com.siberanka.interactiveholograms.nms;

import com.siberanka.interactiveholograms.api.utils.reflect.Version;
import com.siberanka.interactiveholograms.nms.api.InteractiveHologramsNmsException;
import com.siberanka.interactiveholograms.nms.api.NmsAdapter;
import com.siberanka.interactiveholograms.shared.reflect.ReflectUtil;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

/**
 * This factory is responsible for creating the {@link NmsAdapter} for the current server version.
 *
 * @author d0by
 * @see NmsAdapter
 * @since 2.9.0
 */
public class NmsAdapterFactory {

    public NmsAdapter createNmsAdapter(Version version) {
        Objects.requireNonNull(version, "version cannot be null");

        String className = "com.siberanka.interactiveholograms.nms." + version.name() + ".NmsAdapterImpl";
        try {
            Class<?> nmsAdapterClass = ReflectUtil.getClass(className);
            if (!NmsAdapter.class.isAssignableFrom(nmsAdapterClass)) {
                throw new InteractiveHologramsNmsException("NMS adapter class " + className + " does not implement "
                        + NmsAdapter.class.getName());
            }
            Constructor<?> constructor = nmsAdapterClass.getDeclaredConstructor();
            return (NmsAdapter) constructor.newInstance();
        } catch (InteractiveHologramsNmsException e) {
            throw e;
        } catch (ClassNotFoundException e) {
            throw new InteractiveHologramsNmsException(
                    "Broken distribution: Declared NMS adapter class is missing from plugin jar: " + className + " (version: " + version.name() + ")", e);
        } catch (LinkageError e) {
            throw new InteractiveHologramsNmsException(
                    "Adapter linkage failure: " + className + " exists but failed linkage on server version " + version.name() + ": " + e.getMessage(), e);
        } catch (NoSuchMethodException e) {
            throw new InteractiveHologramsNmsException(
                    "NmsAdapter implementation is missing the default constructor: " + className, e);
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new InteractiveHologramsNmsException(
                    "Failed to construct a new instance of NmsAdapter implementation: " + className, e);
        } catch (Exception e) {
            throw new InteractiveHologramsNmsException(
                    "Unknown error occurred while initializing NmsAdapter implementation: " + className, e);
        }
    }
}