package com.ghostchu.quickshop.compatibility.matcherplus.matchers.impl;

import com.ghostchu.quickshop.compatibility.matcherplus.matchers.ItemCheck;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

/**
 * DStoreCurrency notes (Lemons) record who signed them, in their data and in their lore, so notes
 * of the same value from different players did not match.
 */
public class StoreCurrencyNoteCheck implements ItemCheck {

  private static final NamespacedKey CURRENCY_KEY = new NamespacedKey("dstorecurrency", "note_currency");
  private static final NamespacedKey AMOUNT_KEY = new NamespacedKey("dstorecurrency", "note_amount");
  private static final NamespacedKey SENDER_KEY = new NamespacedKey("dstorecurrency", "note_sender");

  /**
   * Check if this check applies to the specified ItemStack.
   *
   * @param stack the ItemStack to check
   *
   * @return true if the item is a DStoreCurrency note, otherwise false
   */
  @Override
  public boolean applies(final @Nullable ItemStack stack) {

    if(stack == null || stack.getItemMeta() == null) {

      return false;
    }

    final PersistentDataContainer container = stack.getItemMeta().getPersistentDataContainer();
    return container.has(CURRENCY_KEY, PersistentDataType.STRING) && container.has(AMOUNT_KEY, PersistentDataType.DOUBLE);
  }

  /**
   * Checks if two notes match, ignoring who signed them. The currency and amount still have to match.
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
    return withoutSigner(stack).isSimilar(withoutSigner(compare));
  }

  /**
   * Return a clone of the note without its signer key and lore. The lore only shows the amount (still
   * compared through its key) and the signer's name.
   *
   * @param original the item to copy
   *
   * @return a clone without the {@code dstorecurrency:note_sender} key and without lore
   */
  private ItemStack withoutSigner(final ItemStack original) {

    final ItemStack copy = original.clone();
    final ItemMeta meta = copy.getItemMeta();
    if(meta != null) {

      meta.getPersistentDataContainer().remove(SENDER_KEY);
      meta.lore(null);
      copy.setItemMeta(meta);
    }
    return copy;
  }
}
