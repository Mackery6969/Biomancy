package com.github.elenterius.biomancy.mixin.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.MultifaceSpreader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.github.elenterius.biomancy.block.veins.MalignantFleshSpreaderConfig")
public abstract class MalignantFleshSpreaderConfigMixin {

	@Inject(method = "canSpreadInto", at = @At("HEAD"), cancellable = true)
	private void biomancy$stopSpreadBeyondSubLevel(BlockGetter level, BlockPos pos, MultifaceSpreader.SpreadPos spreadPos, CallbackInfoReturnable<Boolean> cir) {
		if (!(level instanceof Level realLevel)) return;

		SubLevel subLevel = Sable.HELPER.getContaining(realLevel, pos);
		if (subLevel == null) return; // not on a structure, spread normally

		LevelPlot plot = subLevel.getPlot();
		BlockPos target = spreadPos.pos();
		int margin = 3;
		boolean insidePlot = plot.contains(target.getX() - margin, target.getZ() - margin) && plot.contains(target.getX() + margin, target.getZ() + margin);
		if (!insidePlot) {
			cir.setReturnValue(false);
		}
	}

}
