package com.github.elenterius.biomancy.integration.iceberg;

import com.github.elenterius.biomancy.BiomancyMod;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class IcebergTooltipColors {

	private static final String MOD_ID = "iceberg";
	private static final String TOOLTIPS_CLASS = "com.anthonyhilyard.iceberg.util.Tooltips";
	private static final String TOOLTIP_COLORS_CLASS = TOOLTIPS_CLASS + "$TooltipColors";

	private static @Nullable MethodHandle currentColorsSetter;
	private static boolean initialized;

	private IcebergTooltipColors() {}

	public static void setCurrentColors(int backgroundStart, int backgroundEnd, int borderStart, int borderEnd) {
		MethodHandle setter = getCurrentColorsSetter();
		if (setter == null) return;

		try {
			setter.invokeExact(backgroundStart, backgroundEnd, borderStart, borderEnd);
		}
		catch (Throwable throwable) {
			currentColorsSetter = null;
			BiomancyMod.LOGGER.warn("Failed to update Iceberg tooltip colors, disabling Iceberg tooltip compat", throwable);
		}
	}

	private static @Nullable MethodHandle getCurrentColorsSetter() {
		if (initialized) return currentColorsSetter;
		initialized = true;

		if (!ModList.get().isLoaded(MOD_ID)) return null;

		try {
			Class<?> tooltipsClass = Class.forName(TOOLTIPS_CLASS);
			Class<?> colorsClass = Class.forName(TOOLTIP_COLORS_CLASS);
			MethodHandles.Lookup lookup = MethodHandles.publicLookup();
			MethodHandle constructor = lookup.findConstructor(colorsClass, MethodType.methodType(void.class, int.class, int.class, int.class, int.class));
			MethodHandle setter = lookup.findStaticSetter(tooltipsClass, "currentColors", colorsClass);
			currentColorsSetter = MethodHandles.collectArguments(setter, 0, constructor);
		}
		catch (ReflectiveOperationException | RuntimeException e) {
			BiomancyMod.LOGGER.warn("Iceberg is installed but its tooltip colors could not be found, disabling Iceberg tooltip compat", e);
		}

		return currentColorsSetter;
	}

}
