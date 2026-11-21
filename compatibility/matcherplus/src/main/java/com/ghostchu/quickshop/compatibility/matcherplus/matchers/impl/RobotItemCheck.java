package com.ghostchu.quickshop.compatibility.matcherplus.matchers.impl;

import com.ghostchu.quickshop.compatibility.matcherplus.matchers.ItemCheck;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * LGRobots gives every non-stackable custom item (robot spawners, robot cores) a random UUID so
 * the items never stack. Without this check a shop only matches the exact copy it was made with.
 */
public class RobotItemCheck implements ItemCheck {

  private static final NamespacedKey NOSTACK_KEY = new NamespacedKey("lgrobots", "lgr_ci_nostack");

  /**
   * Check if this check applies to the specified ItemStack.
   *
   * @param stack the ItemStack to check
   *
   * @return true if the item is a non-stackable LGRobots item, otherwise false
   */
  @Override
  public boolean applies(final @Nullable ItemStack stack) {

    if(stack == null || stack.getItemMeta() == null) {

      return false;
    }
    return stack.getItemMeta().getPersistentDataContainer().has(NOSTACK_KEY, PersistentDataType.STRING);
  }

  /**
   * Checks if two ItemStack objects match, ignoring only the no-stack UUID.
   *
   * @param stack   the first ItemStack to compare
   * @param compare the second ItemStack to compare
   *
   * @return true if the two items are the same robot item, false otherwise
   */
  @Override
  public boolean matches(final @Nullable ItemStack stack, final @Nullable ItemStack compare) {

    if(stack == null || compare == null) {

      return stack == compare;
    }
    return withoutId(stack).isSimilar(withoutId(compare));
  }

  /**
   * Robot items must stay unstackable, so each delivered copy needs its own UUID.
   *
   * @return true, robot items always require unique processing
   */
  @Override
  public boolean requiresUniqueProcessing() {

    return true;
  }

  /**
   * Prepares a robot item for delivery by giving it a new no-stack UUID.
   *
   * @param stack the robot ItemStack to prepare
   *
   * @return the item with a new UUID
   */
  @Override
  public @NotNull ItemStack prepareForDelivery(final @NotNull ItemStack stack) {

    final ItemMeta meta = stack.getItemMeta();
    if(meta != null && meta.getPersistentDataContainer().has(NOSTACK_KEY, PersistentDataType.STRING)) {

      meta.getPersistentDataContainer().set(NOSTACK_KEY, PersistentDataType.STRING, UUID.randomUUID().toString());
      stack.setItemMeta(meta);
    }
    return stack;
  }

  /**
   * Return a clone of the item with the no-stack UUID removed, so two copies that differ only by
   * that UUID compare as similar.
   *
   * @param original the item to copy
   *
   * @return a clone without the {@code lgrobots:lgr_ci_nostack} key
   */
  private ItemStack withoutId(final ItemStack original) {

    final ItemStack copy = original.clone();
    final ItemMeta meta = copy.getItemMeta();
    if(meta != null && meta.getPersistentDataContainer().has(NOSTACK_KEY, PersistentDataType.STRING)) {

      meta.getPersistentDataContainer().remove(NOSTACK_KEY);
      copy.setItemMeta(meta);
    }
    return copy;
  }
}
