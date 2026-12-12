package com.kyansoftco.instore.ordering.core.model.cart

/**
 * چیزی که ثبت نهایی باید به سرور بفرستد. نوعش مشخص می‌کند کدام API صدا زده شود:
 *  - [CreateOrder]: این اپراتور سفارش قبلی ندارد → API ساخت سفارش.
 *  - [UpdateOrder]: سفارش قبلی دارد → API ویرایش سفارش، فقط با تغییرات.
 */
sealed interface CartCheckoutPlan {

    /** همه‌ی ردیف‌های سفارش جدید (همه لوکال و حذف‌نشده‌اند). */
    data class CreateOrder(
        val lines: List<CartLineItem>,
    ) : CartCheckoutPlan

    /**
     * @property addedLines کالاهای جدید (لوکال).
     * @property changedLines کالاهای سفارش قبلی که تعدادشان فرق کرده (تعداد جدید در `quantity`،
     * تعداد قبلی در `initialServerQuantity`).
     * @property removedLines کالاهای سفارش قبلی که حذف شده‌اند.
     * @property isOrderEmptiedOut بعد از اعمال تغییرات هیچ ردیفی از اپراتور نمی‌ماند؛ احتمالاً
     * باید به‌جای ویرایش، «لغو سفارش» صدا زده شود.
     */
    data class UpdateOrder(
        val addedLines: List<CartLineItem>,
        val changedLines: List<CartLineItem>,
        val removedLines: List<CartLineItem>,
        val isOrderEmptiedOut: Boolean,
    ) : CartCheckoutPlan
}

/**
 * طرح ثبت نهایی از روی سبد، یا `null` اگر چیزی برای ارسال نیست (تغییر لوکالی وجود ندارد).
 * ردیف‌های باجه‌های دیگر هیچ‌وقت در طرح نیستند.
 */
fun ShoppingCart.toCheckoutPlan(): CartCheckoutPlan? {
    if (!hasLocalChanges) return null
    val ownLines = editableItems

    if (!hasPreviousOrder) {
        val newLines = ownLines.filter { !it.isDeleted }
        return if (newLines.isEmpty()) null else CartCheckoutPlan.CreateOrder(lines = newLines)
    }

    val added = ownLines.filter { it.source == CartItemSource.LOCAL && !it.isDeleted }
    val removed = ownLines.filter { it.source == CartItemSource.SERVER && it.isDeleted }
    val changed = ownLines.filter {
        it.source == CartItemSource.SERVER && !it.isDeleted && it.hasQuantityChanged()
    }
    if (added.isEmpty() && changed.isEmpty() && removed.isEmpty()) return null

    return CartCheckoutPlan.UpdateOrder(
        addedLines = added,
        changedLines = changed,
        removedLines = removed,
        isOrderEmptiedOut = ownLines.none { !it.isDeleted },
    )
}

private fun CartLineItem.hasQuantityChanged(): Boolean =
    initialServerQuantity?.compareTo(quantity) != 0
