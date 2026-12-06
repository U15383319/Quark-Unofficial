package org.violetmoon.zeta.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.zeta.Zeta;
import org.violetmoon.zeta.config.ConfigFlagManager;

import java.util.Arrays;
import java.util.stream.Stream;

/**
 * @author WireSegal
 * Created at 3:44 PM on 10/20/19.
 */
public class FlagIngredient implements IZetaCustomIngredient {

	private final Ingredient parent;
	private final ConfigFlagManager cfm;
	private final String flag;
	private final CustomIngredientSerializer<FlagIngredient> serializer;

	public FlagIngredient(Ingredient parent, String flag, ConfigFlagManager cfm) {
		this(parent, flag, cfm, cfm.flagIngredientSerializer);
	}

	public FlagIngredient(Ingredient parent, String flag, ConfigFlagManager cfm, CustomIngredientSerializer<FlagIngredient> serializer) {
		this.parent = parent;
		this.cfm = cfm;
		this.flag = flag;
		this.serializer = serializer;
	}

	@Override
	public Stream<ItemStack> getItems() {
		return (!cfm.getFlag(flag)) ? Stream.empty() : Arrays.stream(parent.getItems());
	}

	@Override
	public boolean test(@Nullable ItemStack target) {
		return target != null && cfm.getFlag(flag) && parent.test(target);
	}

	@Override
	public boolean isSimple() {
		return false;
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return serializer;
	}

	@Override
	public Zeta getZeta() {
		return cfm.zeta;
	}

	public static class Serializer implements CustomIngredientSerializer<FlagIngredient> {
		private final ResourceLocation id;
		private final MapCodec<FlagIngredient> codec;
		private final StreamCodec<RegistryFriendlyByteBuf, FlagIngredient> packetCodec;

		public Serializer(ConfigFlagManager cfm, ResourceLocation id) {
			this.id = id;
			this.codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
					Ingredient.CODEC_NONEMPTY.fieldOf("value").forGetter(fi -> fi.parent),
					Codec.STRING.fieldOf("flag").forGetter(fi -> fi.flag)
			).apply(inst, (parent, flag) -> new FlagIngredient(parent, flag, cfm, this)));
			this.packetCodec = StreamCodec.composite(
					Ingredient.CONTENTS_STREAM_CODEC, fi -> fi.parent,
					ByteBufCodecs.STRING_UTF8, fi -> fi.flag,
					(parent, flag) -> new FlagIngredient(parent, flag, cfm, this)
			);
		}

		@Override
		public ResourceLocation getIdentifier() {
			return id;
		}

		@Override
		public MapCodec<FlagIngredient> getCodec(boolean allowEmpty) {
			return codec;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FlagIngredient> getPacketCodec() {
			return packetCodec;
		}
	}
}
