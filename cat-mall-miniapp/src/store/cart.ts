import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { CartVO } from '../api/types'
import * as cartApi from '../api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartVO[]>([])
  const loading = ref(false)

  const selectedItems = computed(() => items.value.filter(i => i.selected === 1))
  const selectedCount = computed(() => selectedItems.value.reduce((s, i) => s + i.quantity, 0))
  const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
  const totalPrice = computed(() => {
    return selectedItems.value.reduce((s, i) => {
      const price = i.vipPrice || i.price
      return s + price * i.quantity
    }, 0)
  })

  async function fetchCart() {
    loading.value = true
    try {
      items.value = await cartApi.getCartList()
    } catch {
      // silently fail
    } finally {
      loading.value = false
    }
  }

  async function addItem(productId: number, skuId: number, quantity: number = 1) {
    await cartApi.addToCart(productId, skuId, quantity)
    await fetchCart()
  }

  async function updateItem(id: number, quantity?: number, selected?: number) {
    await cartApi.updateCartItem(id, quantity, selected)
    await fetchCart()
  }

  async function deleteItem(id: number) {
    await cartApi.deleteCartItem(id)
    await fetchCart()
  }

  async function clearCart() {
    await cartApi.clearCart()
    items.value = []
  }

  async function selectAll(selected: boolean) {
    await cartApi.selectAllCart(selected)
    await fetchCart()
  }

  return {
    items,
    loading,
    selectedItems,
    selectedCount,
    totalCount,
    totalPrice,
    fetchCart,
    addItem,
    updateItem,
    deleteItem,
    clearCart,
    selectAll
  }
})
