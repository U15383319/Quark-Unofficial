package org.violetmoon.zetaimplfabric.mixin.client.ext;

import org.spongepowered.asm.mixin.Mixin;
import org.violetmoon.zetaimplfabric.ext.client.IZetaSelectionListExtensions;

import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.network.chat.Component;

@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListExtMixin extends AbstractContainerWidget implements IZetaSelectionListExtensions {

	protected AbstractSelectionListExtMixin(int x, int y, int width, int height, Component message) {
		super(x, y, width, height, message);
	}

	@Override
	public int getLeft() {
		return getX();
	}

	@Override
	public int getTop() {
		return getY();
	}
}
