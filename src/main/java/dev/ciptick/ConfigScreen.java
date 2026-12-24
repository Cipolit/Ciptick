package dev.ciptick;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen {
	public static Screen create(Screen parent) {
		Config c = Config.INSTANCE;
		return YetAnotherConfigLib.createBuilder()
				.title(text("title"))
				.category(ConfigCategory.createBuilder()
						.name(text("title"))
						.option(Option.<Integer>createBuilder()
								.name(text("step"))
								.binding(1, () -> c.step, v -> c.step = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 20).step(1))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("toggleRate"))
								.binding(40, () -> c.toggleRate, v -> c.toggleRate = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 200).step(1))
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("syncClient"))
								.binding(true, () -> c.syncClient, v -> c.syncClient = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("normalPlayer"))
								.binding(false, () -> c.normalPlayer, v -> c.normalPlayer = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("showMessage"))
								.binding(true, () -> c.showMessage, v -> c.showMessage = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("shiftPitch"))
								.binding(true, () -> c.shiftPitch, v -> c.shiftPitch = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("smoothPiston"))
								.binding(true, () -> c.smoothPiston, v -> c.smoothPiston = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Float>createBuilder()
								.name(text("pistonTicks"))
								.binding(2f, () -> c.pistonTicks, v -> c.pistonTicks = v)
								.controller(o -> FloatSliderControllerBuilder.create(o).range(2f, 3f).step(0.1f))
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("dithering"))
								.binding(true, () -> c.dithering, v -> c.dithering = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("ditherDistance"))
								.binding(4, () -> c.ditherDistance, v -> c.ditherDistance = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 32).step(1))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("ditherPixelSize"))
								.binding(1, () -> c.ditherPixelSize, v -> c.ditherPixelSize = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 8).step(1))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("ditherVisibility"))
								.binding(50, () -> c.ditherVisibility, v -> c.ditherVisibility = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(0, 100).step(10))
								.build())
						.build())
				.save(Config::save)
				.build()
				.generateScreen(parent);
	}

	private static Component text(String key) {
		return Component.translatable("config.ciptick." + key);
	}
}
