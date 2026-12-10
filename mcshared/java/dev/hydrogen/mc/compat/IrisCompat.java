package dev.hydrogen.mc.compat;

import dev.hydrogen.core.HLog;

import java.lang.reflect.Method;

/**
 * Asks Iris (or its Forge port Oculus) through its public API whether a shader
 * pack is in use. Reflection keeps Iris optional; the lookup happens once.
 */
public final class IrisCompat {
	private static volatile boolean resolved;
	private static volatile Object api;
	private static volatile Method inUse;

	private IrisCompat() {
	}

	public static boolean shadersActive() {
		if (!resolved) {
			synchronized (IrisCompat.class) {
				if (!resolved) {
					try {
						Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
						inUse = c.getMethod("isShaderPackInUse");
						api = c.getMethod("getInstance").invoke(null);
					} catch (ClassNotFoundException e) {
						api = null;
					} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
						HLog.warnOnce("iris-api-init", "Hydrogen: Iris API present but unreadable; shader detection off", e);
						api = null;
					} finally {
						resolved = true;
					}
				}
			}
		}

		Object instance = api;
		Method method = inUse;

		if (instance == null || method == null) {
			return false;
		}

		try {
			return Boolean.TRUE.equals(method.invoke(instance));
		} catch (ReflectiveOperationException | RuntimeException e) {
			HLog.warnOnce("iris-api-call", "Hydrogen: Iris shader query failed; assuming shaders inactive", e);
			return false;
		}
	}
}
