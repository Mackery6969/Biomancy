package com.github.elenterius.biomancy.gametest;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.block.membrane.BiometricMembraneBlock;
import com.github.elenterius.biomancy.crafting.recipe.BiometricMembraneRecipe;
import com.github.elenterius.biomancy.entity.projectile.ImpalerProjectile;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.item.EssenceItem;
import com.github.elenterius.biomancy.item.armor.LivingArmorItem;
import com.github.elenterius.biomancy.item.armor.WarriorArmorItem;
import com.github.elenterius.biomancy.item.injector.InjectorItem;
import com.github.elenterius.biomancy.item.weapon.RavenousClawsItem;
import com.github.elenterius.biomancy.util.CombatUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.function.ToIntFunction;

import static com.github.elenterius.biomancy.gametest.GameTestTemplates.EMPTY_PLATFORM;
import static com.github.elenterius.biomancy.gametest.GameTestTemplates.PLATFORM_CENTER;

@GameTestHolder(BiomancyMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ItemRegressionGameTests {

	private ItemRegressionGameTests() {}

	@GameTest(template = EMPTY_PLATFORM)
	public static void dispenserInjectorAppliesStoredPotionEffects(GameTestHelper helper) {
		BlockPos pos = PLATFORM_CENTER;
		LivingEntity target = helper.spawnWithNoFreeWill(EntityType.COW, pos);
		ItemStack injector = ModItems.INJECTOR.get().getDefaultInstance();
		ItemStack vials = ModItems.POTION_SERUM.get().getInstanceFrom(Potions.SWIFTNESS,
				List.of(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1))).copyWithCount(2);
		InjectorItem.getItemHandler(injector).orElseThrow().setStack(vials);

		helper.assertTrue(InjectorItem.tryInjectLivingEntity(helper.getLevel(), helper.absolutePos(pos), injector),
				"dispenser injector rejected an unarmored cow");
		helper.assertLivingEntityHasMobEffect(target, MobEffects.MOVEMENT_SPEED, 0);
		helper.assertLivingEntityHasMobEffect(target, MobEffects.DAMAGE_RESISTANCE, 1);
		helper.assertValueEqual(InjectorItem.getItemHandler(injector).orElseThrow().getAmount(), 1,
				"remaining serum doses");
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void impalerConsumesPiercingAcrossHitsAndReload(GameTestHelper helper) {
		LivingEntity target = helper.spawnWithNoFreeWill(EntityType.COW, PLATFORM_CENTER);
		TestImpaler projectile = new TestImpaler(helper.getLevel());
		projectile.setPierceLevel(2);
		projectile.hit(target);
		helper.assertValueEqual(projectile.getPierceLevel(), (byte) 1, "piercing after first hit");

		CompoundTag saved = new CompoundTag();
		projectile.addAdditionalSaveData(saved);
		TestImpaler restored = new TestImpaler(helper.getLevel());
		restored.readAdditionalSaveData(saved);
		helper.assertValueEqual(restored.getPierceLevel(), (byte) 1, "piercing after reload");
		restored.hit(target);
		helper.assertValueEqual(restored.getPierceLevel(), (byte) 0, "piercing after second hit");
		restored.hit(target);
		helper.assertTrue(restored.isRemoved(), "impaler survived after exhausting its piercing");
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void warriorArmorRecognizesFourPiecePlayerSet(GameTestHelper helper) {
		Player player = equipWarriorArmor(helper);
		helper.assertTrue(CombatUtil.hasFullArmorSetEquipped(player, WarriorArmorItem.ARMOR_SET_PREDICATE),
				"four warrior armor pieces were not recognized as a full player set");
		player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
		helper.assertFalse(CombatUtil.hasFullArmorSetEquipped(player, WarriorArmorItem.ARMOR_SET_PREDICATE),
				"warrior armor was considered complete without boots");
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void armorNutrientCostSkipsDepletedPieces(GameTestHelper helper) {
		Player player = equipWarriorArmor(helper);
		setNutrients(player, slot -> slot == EquipmentSlot.FEET ? 0 : 100);

		consumeNutrients(player, 100);
		helper.assertValueEqual(totalNutrients(player), 200, "nutrients after paying roar cost with depleted boots");
		for (ItemStack stack : player.getArmorSlots()) {
			LivingArmorItem armor = (LivingArmorItem) stack.getItem();
			int nutrients = armor.getNutrients(stack);
			if (armor.getType().getSlot() == EquipmentSlot.FEET) {
				helper.assertValueEqual(nutrients, 0, "depleted boots nutrients");
			}
			else {
				helper.assertTrue(nutrients == 66 || nutrients == 67, "nutrient cost was not balanced across the three charged pieces");
			}
		}

		consumeNutrients(player, 200);
		helper.assertValueEqual(totalNutrients(player), 0, "nutrients after consuming the uneven remaining reserves");
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void armorNutrientCostSmallerThanChargedPieceCountTerminates(GameTestHelper helper) {
		Player player = equipWarriorArmor(helper);
		setNutrients(player, slot -> slot == EquipmentSlot.FEET || slot == EquipmentSlot.LEGS ? 0 : 5);

		consumeNutrients(player, 1);
		helper.assertValueEqual(totalNutrients(player), 9, "nutrients after paying a cost of one across two charged pieces");
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void armorLosesNutrientsWhenWearerIsHurt(GameTestHelper helper) {
		Player player = equipWarriorArmor(helper);
		setNutrients(player, slot -> 2);

		hurtArmor(player, 1);
		helper.assertValueEqual(totalNutrients(player), 4, "nutrients after one armor hit");

		hurtArmor(player, 4);
		helper.assertValueEqual(totalNutrients(player), 0, "nutrients after an armor hit larger than the stored nutrients");

		hurtArmor(player, 1);
		for (ItemStack stack : player.getArmorSlots()) {
			helper.assertFalse(stack.isEmpty(), "depleted living armor broke when hit");
		}
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void livingClawsIgnoreVanillaDurabilityDamage(GameTestHelper helper) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		RavenousClawsItem item = ModItems.RAVENOUS_CLAWS.get();
		ItemStack claws = item.getDefaultInstance();
		item.setNutrients(claws, 10);
		claws.set(DataComponents.DAMAGE, 500);
		player.setItemSlot(EquipmentSlot.MAINHAND, claws);

		claws.hurtAndBreak(claws.getMaxDamage(), player, EquipmentSlot.MAINHAND);
		helper.assertFalse(claws.isEmpty(), "living claws broke from vanilla durability damage");
		helper.assertFalse(claws.isDamaged(), "living claws reported hidden vanilla durability damage");
		helper.assertValueEqual(item.getNutrients(claws), 10, "nutrients after vanilla durability damage");
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void livingGearSupportsVanillaEnchantmentsOutsideCreative(GameTestHelper helper) {
		HolderLookup.RegistryLookup<Enchantment> enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

		assertSupportsEnchantment(helper, enchantments, ModItems.ACOLYTE_ARMOR_HELMET.get(), Enchantments.RESPIRATION, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.ACOLYTE_ARMOR_CHESTPLATE.get(), Enchantments.PROTECTION, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_CHESTPLATE.get(), Enchantments.THORNS, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_LEGGINGS.get(), Enchantments.SWIFT_SNEAK, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_BOOTS.get(), Enchantments.FEATHER_FALLING, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_HELMET.get(), Enchantments.BINDING_CURSE, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_HELMET.get(), Enchantments.VANISHING_CURSE, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_HELMET.get(), Enchantments.FEATHER_FALLING, false);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_CHESTPLATE.get(), Enchantments.FIRE_PROTECTION, false);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_BOOTS.get(), Enchantments.UNBREAKING, false);
		assertSupportsEnchantment(helper, enchantments, ModItems.WARRIOR_ARMOR_BOOTS.get(), Enchantments.MENDING, false);

		assertSupportsEnchantment(helper, enchantments, ModItems.RAVENOUS_CLAWS.get(), Enchantments.SHARPNESS, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.RAVENOUS_CLAWS.get(), Enchantments.SMITE, true);
		assertSupportsEnchantment(helper, enchantments, ModItems.RAVENOUS_CLAWS.get(), Enchantments.LOOTING, true);
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void livingArmorIsTaggedAsArmorButCannotBeTrimmed(GameTestHelper helper) {
		helper.assertTrue(ModItems.ACOLYTE_ARMOR_HELMET.get().getDefaultInstance().is(ItemTags.HEAD_ARMOR), "acolyte helmet missing from head armor tag");
		helper.assertTrue(ModItems.WARRIOR_ARMOR_CHESTPLATE.get().getDefaultInstance().is(ItemTags.CHEST_ARMOR), "warrior chestplate missing from chest armor tag");
		helper.assertTrue(ModItems.WARRIOR_ARMOR_LEGGINGS.get().getDefaultInstance().is(ItemTags.LEG_ARMOR), "warrior leggings missing from leg armor tag");
		helper.assertTrue(ModItems.WARRIOR_ARMOR_BOOTS.get().getDefaultInstance().is(Tags.Items.ARMORS), "warrior boots missing from conventional armors tag");

		List<RecipeHolder<SmithingRecipe>> trimRecipes = helper.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.SMITHING).stream()
				.filter(holder -> holder.value() instanceof SmithingTrimRecipe)
				.toList();
		helper.assertFalse(trimRecipes.isEmpty(), "no armor trim recipes loaded");
		for (RecipeHolder<SmithingRecipe> holder : trimRecipes) {
			helper.assertFalse(holder.value().isBaseIngredient(ModItems.WARRIOR_ARMOR_HELMET.get().getDefaultInstance()), holder.id() + " accepts living armor");
			helper.assertTrue(holder.value().isBaseIngredient(Items.IRON_HELMET.getDefaultInstance()), holder.id() + " rejects vanilla armor");
		}
		helper.succeed();
	}

	@GameTest(template = EMPTY_PLATFORM)
	public static void biometricMembraneRecipeAcceptsSideBySideIngredients(GameTestHelper helper) {
		ItemStack essence = EssenceItem.fromEntityType(EntityType.COW, 1);
		CraftingInput input = CraftingInput.of(2, 1, List.of(ModItems.BIOMETRIC_MEMBRANE.get().getDefaultInstance(), essence));
		BiometricMembraneRecipe recipe = new BiometricMembraneRecipe(CraftingBookCategory.MISC);

		helper.assertTrue(recipe.matches(input, helper.getLevel()), "membrane recipe rejected a membrane and essence placed side by side");
		ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
		helper.assertValueEqual(BiometricMembraneBlock.getTintColor(result, 0), ModItems.ESSENCE.get().getColors(essence)[0], "membrane tint copied from the essence");
		helper.succeed();
	}

	private static void setNutrients(Player player, ToIntFunction<EquipmentSlot> nutrientsBySlot) {
		for (ItemStack stack : player.getArmorSlots()) {
			LivingArmorItem armor = (LivingArmorItem) stack.getItem();
			armor.setNutrients(stack, nutrientsBySlot.applyAsInt(armor.getType().getSlot()));
		}
	}

	private static void assertSupportsEnchantment(GameTestHelper helper, HolderLookup.RegistryLookup<Enchantment> enchantments, Item item, ResourceKey<Enchantment> enchantment, boolean expected) {
		boolean supported = item.getDefaultInstance().supportsEnchantment(enchantments.getOrThrow(enchantment));
		helper.assertValueEqual(supported, expected, BuiltInRegistries.ITEM.getKey(item) + " supports " + enchantment.location());
	}

	private static void consumeNutrients(Player player, int amount) {
		LivingArmorItem.consumeNutrientsFromEquippedArmor(player, amount, WarriorArmorItem.ARMOR_SET_PREDICATE);
	}

	private static void hurtArmor(Player player, float damagePerPiece) {
		EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
		CommonHooks.onArmorHurt(player.damageSources().generic(), slots, damagePerPiece, player);
	}

	private static int totalNutrients(Player player) {
		return LivingArmorItem.getNutrientsFromEquippedArmor(player, WarriorArmorItem.ARMOR_SET_PREDICATE);
	}

	private static Player equipWarriorArmor(GameTestHelper helper) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setItemSlot(EquipmentSlot.HEAD, ModItems.WARRIOR_ARMOR_HELMET.get().getDefaultInstance());
		player.setItemSlot(EquipmentSlot.CHEST, ModItems.WARRIOR_ARMOR_CHESTPLATE.get().getDefaultInstance());
		player.setItemSlot(EquipmentSlot.LEGS, ModItems.WARRIOR_ARMOR_LEGGINGS.get().getDefaultInstance());
		player.setItemSlot(EquipmentSlot.FEET, ModItems.WARRIOR_ARMOR_BOOTS.get().getDefaultInstance());
		return player;
	}

	private static final class TestImpaler extends ImpalerProjectile {
		private TestImpaler(Level level) {
			super(level, 0, 0, 0);
			setDamage(0);
		}

		private void hit(LivingEntity target) {
			onHitEntity(new EntityHitResult(target));
		}
	}

}
