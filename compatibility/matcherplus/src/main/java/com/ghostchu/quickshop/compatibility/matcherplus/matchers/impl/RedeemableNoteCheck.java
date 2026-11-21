package com.ghostchu.quickshop.compatibility.matcherplus.matchers.impl;

import com.ghostchu.quickshop.compatibility.matcherplus.matchers.ItemCheck;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

public class RedeemableNoteCheck implements ItemCheck {

  private static final NamespacedKey TYPE_KEY = new NamespacedKey("redeemable-notes", "type");
  private static final NamespacedKey AMOUNT_KEY = new NamespacedKey("redeemable-notes", "amount");
  private static final NamespacedKey SERIAL_KEY = new NamespacedKey("redeemable-notes", "serial");
  private static final NamespacedKey SIGNATURE_KEY = new NamespacedKey("redeemable-notes", "signature");
  private static final NamespacedKey SENDER_KEY = new NamespacedKey("redeemable-notes", "sender");

  /**
   * Check if this check applies to the specified ItemStack.
   *
   * @param stack the ItemStack to check
   *
   * @return true if the item is an LGCommonCore money or experience note, otherwise false
   */
  @Override
  public boolean applies(final @Nullable ItemStack stack) {

    if(stack == null || stack.getItemMeta() == null) {

      return false;
    }

    final PersistentDataContainer container = stack.getItemMeta().getPersistentDataContainer();
    return container.has(TYPE_KEY, PersistentDataType.STRING) && container.has(AMOUNT_KEY, PersistentDataType.DOUBLE);
  }

  /**
   * Checks if two notes match, ignoring the per-note serial, the signature derived from it and who
   * signed the note. The type and amount still have to match.
   *
   * @param stack   the first ItemStack to compare
   * @param compare the second ItemStack to compare
   *
   * @return true if the two items are the same note, false otherwise
   */
  @Override
  public boolean matches(final @Nullable ItemStack stack, final @Nullable ItemStack compare) {

    if(stack == null || compare == null) {

      return stack == compare;
    }
    return withoutIdentity(stack).isSimilar(withoutIdentity(compare));
  }

  /**
   * Return a clone of the note with its serial, signature and signer removed, so two notes that
   * differ only by those compare as similar. The lore is dropped too: it only shows the amount (still
   * compared through its key) and the signer's name.
   *
   * @param original the item to copy
   *
   * @return a clone without the serial, signature and sender keys, and without lore
   */
  private ItemStack withoutIdentity(final ItemStack original) {

    final ItemStack copy = original.clone();
    final ItemMeta meta = copy.getItemMeta();
    if(meta != null) {

      meta.getPersistentDataContainer().remove(SERIAL_KEY);
      meta.getPersistentDataContainer().remove(SIGNATURE_KEY);
      meta.getPersistentDataContainer().remove(SENDER_KEY);
      meta.lore(null);
      copy.setItemMeta(meta);
    }
    return copy;
  }
}