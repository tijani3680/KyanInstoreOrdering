package com.kyansoftco.instore.ordering.core.model.cart

/**
 * خروجی محاسبه‌شده برای ثبت نهایی سبد خرید که نوع عملیات سمت سرور را مشخص می‌کند:
 * - [CreateOrder]: اپراتور سفارش قبلی ندارد و سفارش جدید ساخته می‌شود.
 * - [UpdateOrder]: سفارش قبلی وجود دارد و فقط تغییرات ارسالی اعمال می‌شوند.
 */
sealed interface CartCheckoutPlan {

    /** ردیف‌های جدید و حذف‌نشده برای ساخت سفارش جدید. */
    data class CreateOrder(val lines: List<CartLineItem>) : CartCheckoutPlan

    /**
     * جزئیات تغییرات نسبت به سفارش قبلیِ ثبت‌شده روی سرور.
     *
     * @property addedLines ردیف‌های جدید اضافه شده به‌صورت محلی.
     * @property changedLines ردیف‌های قبلی که تعدادشان تغییر کرده است.
     * @property removedLines ردیف‌های قبلی که به‌صورت منطقی حذف شده‌اند.
     * @property isOrderEmptiedOut زمانی که پس از اعمال تغییرات هیچ ردیف فعالی از اپراتور باقی نماند.
     */
    data class UpdateOrder(
        val addedLines: List<CartLineItem>,
        val changedLines: List<CartLineItem>,
        val unchangedLines: List<CartLineItem>,
        val removedLines: List<CartLineItem>,
        val isOrderEmptiedOut: Boolean,
    ) : CartCheckoutPlan
}

fun ShoppingCart.asCheckoutPlan(hasActiveServerOrder: Boolean = hasPreviousOrder): CartCheckoutPlan? {
    if (!hasLocalChanges) return null

    val ownLines = editableItems
    if (!hasActiveServerOrder) {
        val newLines = ownLines.filterNot { it.isDeleted }
        return newLines.takeIf { it.isNotEmpty() }?.let(CartCheckoutPlan::CreateOrder)
    }

    val added = ownLines.filter { it.source == CartItemSource.LOCAL && !it.isDeleted }
    val removed = ownLines.filter { it.source == CartItemSource.SERVER && it.isDeleted }
    val changed = ownLines.filter {
        it.source == CartItemSource.SERVER && !it.isDeleted && it.hasQuantityChanged()
    }
    val unchanged = ownLines.filter {
        it.source == CartItemSource.SERVER && !it.isDeleted && !it.hasQuantityChanged()
    }

    if (added.isEmpty() && changed.isEmpty() && removed.isEmpty()) return null

    val hasOtherVendorServerLines = readOnlyOtherVendorItems.any { it.source == CartItemSource.SERVER }
    val isOrderEmptiedOut = ownLines.none { !it.isDeleted } && !hasOtherVendorServerLines

    return CartCheckoutPlan.UpdateOrder(
        addedLines = added,
        changedLines = changed,
        unchangedLines = unchanged,
        removedLines = removed,
        isOrderEmptiedOut = isOrderEmptiedOut,
    )
}

private fun CartLineItem.hasQuantityChanged(): Boolean = initialServerQuantity?.compareTo(quantity) != 0
