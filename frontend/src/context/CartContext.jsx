import { createContext, useContext, useState, useCallback } from 'react'
import { cartApi } from '../api/cart'
import toast from 'react-hot-toast'

const CartContext = createContext(null)

export function CartProvider({ children }) {
  const [cart, setCart] = useState(null)
  const [loading, setLoading] = useState(false)

  const fetchCart = useCallback(async () => {
    try {
      setLoading(true)
      const { data } = await cartApi.get()
      setCart(data)
    } catch {
      // Guest with no cart is normal — ignore 404
    } finally {
      setLoading(false)
    }
  }, [])

  const addToCart = useCallback(async (bookId, formatId, quantity = 1) => {
    const { data } = await cartApi.addItem({ bookId, formatId, quantity })
    setCart(data)
    toast.success('Added to cart')
    return data
  }, [])

  const updateQuantity = useCallback(async (itemId, quantity) => {
    const { data } = await cartApi.updateItem(itemId, { quantity })
    setCart(data)
  }, [])

  const removeItem = useCallback(async (itemId) => {
    const { data } = await cartApi.removeItem(itemId)
    setCart(data)
    toast.success('Removed from cart')
  }, [])

  const applyCoupon = useCallback(async (code) => {
    const { data } = await cartApi.applyCoupon(code)
    setCart(data)
    toast.success('Coupon applied')
  }, [])

  const removeCoupon = useCallback(async () => {
    const { data } = await cartApi.removeCoupon()
    setCart(data)
  }, [])

  const itemCount = cart?.items?.reduce((sum, i) => sum + i.quantity, 0) ?? 0

  return (
    <CartContext.Provider value={{ cart, loading, fetchCart, addToCart, updateQuantity, removeItem, applyCoupon, removeCoupon, itemCount }}>
      {children}
    </CartContext.Provider>
  )
}

export const useCart = () => {
  const ctx = useContext(CartContext)
  if (!ctx) throw new Error('useCart must be inside CartProvider')
  return ctx
}
