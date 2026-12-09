package com.ghostchu.quickshop.util;

import com.ghostchu.quickshop.common.util.CommonUtil;
import net.kyori.adventure.key.Key;
import net.tnemc.item.AbstractItemStack;
import net.tnemc.item.paper.PaperItemStack;
import net.tnemc.item.paper.platform.PaperItemPlatform;
import net.tnemc.item.platform.applier.ItemApplicator;
import net.tnemc.item.platform.check.ItemCheck;
import net.tnemc.item.platform.serialize.ItemSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public final class TNILCompat {

  private static final String DATA_COMPONENT_TYPES = "io.papermc.paper.datacomponent.DataComponentTypes";
  private static final String CONSUMABLE = "io.papermc.paper.datacomponent.item.Consumable";

  private TNILCompat() {}

  public static void disableBrokenComponents(@NotNull final Logger logger) {

    if(!CommonUtil.isClassAvailable(DATA_COMPONENT_TYPES)) {
      return;
    }

    final List<String> broken = new ArrayList<>();
    if(!hasField(DATA_COMPONENT_TYPES, "MAP_COLOR")) {
      broken.add("map_color");
    }
    if(!hasField(DATA_COMPONENT_TYPES, "SWING_ANIMATION")) {
      broken.add("swing_animation");
    }
    if(isRetyped(CONSUMABLE, "sound")) {
      broken.addAll(List.of("break_sound", "consumable", "equip", "kinetic_weapon", "piercing_weapon"));
    }
    if(broken.isEmpty()) {
      return;
    }

    final PaperItemPlatform platform = PaperItemPlatform.instance();
    for(final String identifier : broken) {
      final DisabledComponent disabled = new DisabledComponent(identifier);
      platform.addSerializer(disabled);
      platform.addApplicator(disabled);
      platform.addCheck(disabled);
    }
    logger.info("Disabled item components not supported by this server: {}", broken);
  }

  private static boolean hasField(@NotNull final String className, @NotNull final String field) {

    try {
      Class.forName(className).getField(field);
      return true;
    } catch(final ReflectiveOperationException e) {
      return false;
    }
  }

  private static boolean isRetyped(@NotNull final String className, @NotNull final String method) {

    try {
      return Class.forName(className).getMethod(method).getReturnType() != Key.class;
    } catch(final ReflectiveOperationException e) {
      return false;
    }
  }

  private record DisabledComponent(String identifier) implements ItemSerializer<PaperItemStack, ItemStack>, ItemApplicator<PaperItemStack, ItemStack>, ItemCheck<ItemStack> {

    @Override
    public boolean enabled(final String version) {

      return false;
    }

    @Override
    public PaperItemStack serialize(final ItemStack item, final PaperItemStack serialized) {

      return serialized;
    }

    @Override
    public ItemStack apply(final PaperItemStack serialized, final ItemStack item) {

      return item;
    }

    @Override
    public boolean applies(final AbstractItemStack<ItemStack> original, final AbstractItemStack<ItemStack> check) {

      return false;
    }

    @Override
    public boolean check(final AbstractItemStack<ItemStack> original, final AbstractItemStack<ItemStack> check) {

      return true;
    }
  }
}