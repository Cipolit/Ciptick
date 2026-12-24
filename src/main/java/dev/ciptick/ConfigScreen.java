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
								.description(OptionDescription.of(text("step.desc")))
								.binding(1, () -> c.step, v -> c.step = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 20).step(1))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("toggleRate"))
								.description(OptionDescription.of(text("toggleRate.desc")))
								.binding(40, () -> c.toggleRate, v -> c.toggleRate = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 200).step(1))
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("syncClient"))
								.description(OptionDescription.of(text("syncClient.desc")))
								.binding(true, () -> c.syncClient, v -> c.syncClient = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("normalPlayer"))
								.description(OptionDescription.of(text("normalPlayer.desc")))
								.binding(false, () -> c.normalPlayer, v -> c.normalPlayer = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("showMessage"))
								.description(OptionDescription.of(text("showMessage.desc")))
								.binding(true, () -> c.showMessage, v -> c.showMessage = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("shiftPitch"))
								.description(OptionDescription.of(text("shiftPitch.desc")))
								.binding(true, () -> c.shiftPitch, v -> c.shiftPitch = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("smoothPiston"))
								.description(OptionDescription.of(text("smoothPiston.desc")))
								.binding(true, () -> c.smoothPiston, v -> c.smoothPiston = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Float>createBuilder()
								.name(text("pistonTicks"))
								.description(OptionDescription.of(text("pistonTicks.desc")))
								.binding(2f, () -> c.pistonTicks, v -> c.pistonTicks = v)
								.controller(o -> FloatSliderControllerBuilder.create(o).range(2f, 3f).step(0.1f))
								.build())
						.option(Option.<Boolean>createBuilder()
								.name(text("dithering"))
								.description(OptionDescription.of(text("dithering.desc")))
								.binding(true, () -> c.dithering, v -> c.dithering = v)
								.controller(TickBoxControllerBuilder::create)
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("ditherDistance"))
								.description(OptionDescription.of(text("ditherDistance.desc")))
								.binding(4, () -> c.ditherDistance, v -> c.ditherDistance = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 32).step(1))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("ditherPixelSize"))
								.description(OptionDescription.of(text("ditherPixelSize.desc")))
								.binding(1, () -> c.ditherPixelSize, v -> c.ditherPixelSize = v)
								.controller(o -> IntegerSliderControllerBuilder.create(o).range(1, 8).step(1))
								.build())
						.option(Option.<Integer>createBuilder()
								.name(text("ditherVisibility"))
								.description(OptionDescription.of(text("ditherVisibility.desc")))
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
