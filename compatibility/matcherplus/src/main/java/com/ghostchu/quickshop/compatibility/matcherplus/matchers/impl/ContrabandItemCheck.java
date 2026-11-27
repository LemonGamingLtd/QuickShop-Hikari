package com.ghostchu.quickshop.compatibility.matcherplus.matchers.impl;

import com.ghostchu.quickshop.compatibility.matcherplus.matchers.ItemCheck;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

/**
 * LGContraband rewrites the name, lore, glint and model of contraband built before a config change
 * (and stamps the look it was built with) when a player joins, opens a container or picks it up.
 * Shop templates are never rewritten, so held or restocked contraband stopped matching the shop it
 * was listed in. Redeeming reads everything from the config by contraband id, so items with the
 * same id are the same contraband whatever they look like.
 */
public class ContrabandItemCheck implements ItemCheck {

  private static final NamespacedKey ID_KEY = new NamespacedKey("lgcontraband", "contraband_id");

  /**
   * Check if this check applies to the specified ItemStack.
   *
   * @param stack the ItemStack to check
   *
   * @return true if the item is contraband, otherwise false
   */
  @Override
  public boolean applies(final @Nullable ItemStack stack) {

    return contrabandId(stack) != null;
  }

  /**
   * Checks if two items are the same contraband: both must carry the same contraband id.
   *
   * @param stack   the first ItemStack to compare
   * @param compare the second ItemStack to compare
   *
   * @return true if the two items are the same contraband, false otherwise
   */
  @Override
  public boolean matches(final @Nullable ItemStack stack, final @Nullable ItemStack compare) {

    final String id = contrabandId(stack);
    return id != null && id.equals(contrabandId(compare));
  }

  private static @Nullable String contrabandId(final @Nullable ItemStack stack) {

    if(stack == null) {

      return null;
    }

    final ItemMeta meta = stack.getItemMeta();
    if(meta == null) {

      return null;
    }
    return meta.getPersistentDataContainer().get(ID_KEY, PersistentDataType.STRING);
  }
}
