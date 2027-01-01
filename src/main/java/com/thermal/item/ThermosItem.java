package com.thermal.item;

import com.thermal.ThermalMod;
import com.thermal.network.TemperatureNetworking;
import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.TemperatureConfig;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

import java.util.List;

/**
 * Reusable water thermos with 4 fill states (empty, 1, 2, 3 sips) and
 * water temperature states (normal, hot, cold).
 */
public class ThermosItem extends Item {
    public static final int MAX_SIPS = 3;
    public static final int DRINK_TIME_TICKS = 24;
    public static final String SIPS_NBT_KEY = "sips";
    public static final String WATER_TEMP_NBT_KEY = "water_temp";

    public enum WaterTemperature {
        NORMAL("normal"),
        HOT("hot"),
        COLD("cold");

        private final String id;

        WaterTemperature(String id) {
            this.id = id;
        }

        public String getId() {
            return this.id;
        }

        public static WaterTemperature fromId(String id) {
            for (WaterTemperature value : values()) {
                if (value.id.equals(id)) {
                    return value;
                }
            }
            return NORMAL;
        }
    }

    public ThermosItem(Settings settings) {
        super(settings);
    }

    public static int getSips(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasNbt()) {
            return 0;
        }
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(SIPS_NBT_KEY, NbtElement.NUMBER_TYPE)) {
            return 0;
        }
        int sips = nbt.getInt(SIPS_NBT_KEY);
        return Math.max(0, Math.min(MAX_SIPS, sips));
    }

    public static WaterTemperature getWaterTemperature(ItemStack stack) {
        if (getSips(stack) <= 0 || !stack.hasNbt()) {
            return WaterTemperature.NORMAL;
        }
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(WATER_TEMP_NBT_KEY, NbtElement.STRING_TYPE)) {
            return WaterTemperature.NORMAL;
        }
        return WaterTemperature.fromId(nbt.getString(WATER_TEMP_NBT_KEY));
    }

    public static void setState(ItemStack stack, int sips, WaterTemperature temperature) {
        int clamped = Math.max(0, Math.min(MAX_SIPS, sips));
        NbtCompound nbt = stack.getOrCreateNbt();
        if (clamped == 0) {
            nbt.remove(SIPS_NBT_KEY);
            nbt.remove(WATER_TEMP_NBT_KEY);
            if (nbt.isEmpty()) {
                stack.setNbt(null);
            }
            return;
        }

        nbt.putInt(SIPS_NBT_KEY, clamped);
        if (temperature == null || temperature == WaterTemperature.NORMAL) {
            nbt.remove(WATER_TEMP_NBT_KEY);
        } else {
            nbt.putString(WATER_TEMP_NBT_KEY, temperature.getId());
        }
    }

    public static ItemStack createStack(Item item, int sips, WaterTemperature temperature) {
        ItemStack stack = new ItemStack(item);
        setState(stack, sips, temperature);
        return stack;
    }

    public static ItemStack copyWithTemperature(ItemStack source, WaterTemperature temperature) {
        ItemStack copy = source.copy();
        copy.setCount(1);
        setState(copy, getSips(source), temperature);
        return copy;
    }

    public static boolean canHeat(ItemStack stack) {
        return stack.getItem() instanceof ThermosItem
                && getSips(stack) > 0
                && getWaterTemperature(stack) != WaterTemperature.HOT;
    }

    public static boolean canCool(ItemStack stack) {
        return stack.getItem() instanceof ThermosItem
                && getSips(stack) > 0
                && getWaterTemperature(stack) != WaterTemperature.COLD;
    }

    @Override
    public Text getName(ItemStack stack) {
        MutableText name = Text.translatable(this.getTranslationKey());
        if (getSips(stack) > 0) {
            WaterTemperature temp = getWaterTemperature(stack);
            if (temp == WaterTemperature.HOT) {
                name.append(" ").append(Text.translatable("item.thermal.thermos.hot").formatted(Formatting.RED));
            } else if (temp == WaterTemperature.COLD) {
                name.append(" ").append(Text.translatable("item.thermal.thermos.cold").formatted(Formatting.BLUE));
            }
        }
        return name;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        int sips = getSips(stack);
        if (sips <= 0) {
            tooltip.add(Text.translatable("tooltip.thermal.thermos.empty").formatted(Formatting.GRAY));
        } else {
            tooltip.add(Text.translatable("tooltip.thermal.thermos.sips", sips, MAX_SIPS).formatted(Formatting.GRAY));
        }
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return getSips(stack) > 0 ? UseAction.DRINK : UseAction.NONE;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return getSips(stack) > 0 ? DRINK_TIME_TICKS : 0;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        int sips = getSips(stack);

        if (sips < MAX_SIPS) {
            BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = hit.getBlockPos();
                if (world.canPlayerModifyAt(user, pos) && world.getFluidState(pos).isIn(FluidTags.WATER)) {
                    world.playSound(user, user.getX(), user.getY(), user.getZ(),
                            SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.NEUTRAL, 1.0f, 1.0f);
                    world.emitGameEvent(user, GameEvent.FLUID_PICKUP, pos);
                    if (!world.isClient) {
                        setState(stack, MAX_SIPS, WaterTemperature.NORMAL);
                    }
                    return TypedActionResult.success(stack, world.isClient);
                }
            }
        }

        if (sips > 0) {
            return ItemUsage.consumeHeldItem(world, user, hand);
        }

        return TypedActionResult.pass(stack);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        int sips = getSips(stack);
        if (sips <= 0) {
            return stack;
        }

        WaterTemperature waterTemp = getWaterTemperature(stack);
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            applyDrinkEffect(player, waterTemp, ThermalMod.getConfig());
            setState(stack, sips - 1, waterTemp);
        }
        return stack;
    }

    private static void applyDrinkEffect(ServerPlayerEntity player, WaterTemperature waterTemp, TemperatureConfig config) {
        PlayerTemperatureData data = PlayerTemperatureData.get(player);
        double delta = switch (waterTemp) {
            case HOT -> config.thermosHotDrinkBonus;
            case COLD -> -config.thermosColdDrinkBonus;
            case NORMAL -> 0.0;
        };
        if (delta != 0.0) {
            double nextTemp = Math.max(
                    config.minBodyTemperature,
                    Math.min(config.maxBodyTemperature, data.getBodyTemperature() + delta)
            );
            data.setBodyTemperature(nextTemp);
        }
        data.restoreThirst(config.thirstSipRestore);
        TemperatureNetworking.sendSnapshot(player, data.getBodyTemperature(), data.getEnvironmentTemperature(), data.getState(config), data.getThirst());
    }
}
