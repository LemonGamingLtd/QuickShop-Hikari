package com.ghostchu.quickshop.compatibility.matcherplus.matchers.impl;

import com.ghostchu.quickshop.compatibility.matcherplus.matchers.ItemCheck;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

/**
 * LGRankPapers gives every rank note and upgrade gem a random id (a PDC key plus a legacy root NBT
 * key) and refuses to redeem an id twice. Without this check a shop only matched the exact copy it
 * was made with.
 */
public class RankPaperCheck implements ItemCheck {

  private static final NamespacedKey ID_KEY = new NamespacedKey("lgrankpapers", "rank_paper_id");

  /**
   * Check if this check applies to the specified ItemStack.
   *
   * @param stack the ItemStack to check
   *
   * @return true if the item is a rank paper, otherwise false
   */
  @Override
  public boolean applies(final @Nullable ItemStack stack) {

    if(stack == null || stack.getItemMeta() == null) {

      return false;
    }
    return stack.getItemMeta().getPersistentDataContainer().has(ID_KEY, PersistentDataType.STRING);
  }

  /**
   * Checks if two rank papers match. LGRankPapers decides which paper an item is from its material,
   * name and lore, so those must match; the ids are ignored. A paper flagged as duplicated has an
   * extra lore line, so it never matches a clean one.
   *
   * @param stack   the first ItemStack to compare
   * @param compare the second ItemStack to compare
   *
   * @return true if the two items are the same rank paper, false otherwise
   */
  @Override
  @SuppressWarnings("deprecation")
  public boolean matches(final @Nullable ItemStack stack, final @Nullable ItemStack compare) {

    if(!applies(stack) || !applies(compare)) {

      return false;
    }

    final ItemMeta stackMeta = stack.getItemMeta();
    final ItemMeta compareMeta = compare.getItemMeta();
    return stack.getType() == compare.getType()
           && Objects.equals(stackMeta.getDisplayName(), compareMeta.getDisplayName())
           && Objects.equals(stackMeta.getLore(), compareMeta.getLore());
  }

  /**
   * Each paper must keep its own id, or the second copy would be refused as already redeemed.
   *
   * @return true, rank papers always require unique processing
   */
  @Override
  public boolean requiresUniqueProcessing() {

    return true;
  }

  /**
   * Prepares a rank paper for delivery by giving it a new id. LGRankPapers reads the PDC id first and
   * only falls back to the legacy NBT id when it is missing, so the PDC id is the one that counts.
   *
   * @param stack the rank paper ItemStack to prepare
   *
   * @return the paper with a new id
   */
  @Override
  public @NotNull ItemStack prepareForDelivery(final @NotNull ItemStack stack) {

    final ItemMeta meta = stack.getItemMeta();
    if(meta != null && meta.getPersistentDataContainer().has(ID_KEY, PersistentDataType.STRING)) {

      meta.getPersistentDataContainer().set(ID_KEY, PersistentDataType.STRING, UUID.randomUUID().toString());
      stack.setItemMeta(meta);
    }
    return stack;
  }
}
