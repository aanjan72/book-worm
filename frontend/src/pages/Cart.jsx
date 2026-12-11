import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Trash2, Plus, Minus, Tag } from 'lucide-react'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import Loading from '../components/common/Loading'
import toast from 'react-hot-toast'

export default function Cart() {
  const { cart, loading, fetchCart, updateQuantity, removeItem, applyCoupon, removeCoupon } = useCart()
  const { isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const [couponCode, setCouponCode] = useState('')
  const [applyingCoupon, setApplyingCoupon] = useState(false)

  useEffect(() => { fetchCart() }, [fetchCart])

  const handleCoupon = async (e) => {
    e.preventDefault()
    setApplyingCoupon(true)
    try {
      await applyCoupon(couponCode)
      setCouponCode('')
    } catch (err) {
      toast.error(err.response?.data?.detail || 'Invalid coupon code')
    } finally {
      setApplyingCoupon(false)
    }
  }

  if (loading) return <Loading />

  if (!cart?.items?.length) return (
    <div className="max-w-2xl mx-auto px-4 py-20 text-center">
      <p className="text-6xl mb-4">🛒</p>
      <h1 className="text-2xl font-bold mb-2">Your cart is empty</h1>
      <p className="text-gray-500 mb-6">Discover books you'll love</p>
      <Link to="/catalog" className="btn-primary px-8 py-3">Browse Catalog</Link>
    </div>
  )

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">Shopping Cart</h1>
      <div className="grid lg:grid-cols-3 gap-6">

        {/* Items */}
        <div className="lg:col-span-2 space-y-4">
          {cart.items.map(item => (
            <div key={item.id} className="card p-4 flex gap-4">
              <Link to={`/books/${item.book?.id}`}>
                <img
                  src={item.book?.coverImageUrl || `https://placehold.co/80x120/e2e8f0/64748b?text=Book`}
                  alt={item.book?.title}
                  className="w-20 h-28 object-cover rounded-lg"
                />
              </Link>
              <div className="flex-1">
                <Link to={`/books/${item.book?.id}`} className="font-semibold hover:text-primary-600">{item.book?.title}</Link>
                <p className="text-sm text-gray-500">{item.book?.authors?.map(a => a.name).join(', ')}</p>
                <p className="text-xs text-gray-400 mt-0.5">{item.format}</p>
                {item.estimatedDelivery && (
                  <p className="text-xs text-green-600">Delivery by {new Date(item.estimatedDelivery).toLocaleDateString()}</p>
                )}
                <div className="flex items-center justify-between mt-3">
                  <div className="flex items-center gap-2 border border-gray-200 rounded-lg">
                    <button onClick={() => item.quantity > 1 ? updateQuantity(item.id, item.quantity - 1) : removeItem(item.id)}
                      className="p-1.5 hover:bg-gray-100 rounded-l-lg"><Minus size={14} /></button>
                    <span className="px-3 text-sm font-medium">{item.quantity}</span>
                    <button onClick={() => updateQuantity(item.id, item.quantity + 1)}
                      className="p-1.5 hover:bg-gray-100 rounded-r-lg"><Plus size={14} /></button>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="font-bold text-primary-600">${item.subtotal?.toFixed(2)}</span>
                    <button onClick={() => removeItem(item.id)} className="text-red-400 hover:text-red-600">
                      <Trash2 size={16} />
                    </button>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Summary */}
        <div className="card p-5 h-fit">
          <h2 className="font-bold text-lg mb-4">Order Summary</h2>

          {/* Coupon */}
          {cart.coupon ? (
            <div className="flex items-center justify-between mb-3 bg-green-50 rounded-lg p-2 text-sm">
              <span className="text-green-700 font-medium flex items-center gap-1"><Tag size={14} /> {cart.coupon?.code}</span>
              <button onClick={removeCoupon} className="text-red-400 text-xs hover:text-red-600">Remove</button>
            </div>
          ) : (
            <form onSubmit={handleCoupon} className="flex gap-2 mb-3">
              <input className="input-field text-sm" placeholder="Coupon code" value={couponCode}
                onChange={e => setCouponCode(e.target.value)} />
              <button type="submit" disabled={applyingCoupon || !couponCode} className="btn-secondary text-sm px-3 shrink-0">
                Apply
              </button>
            </form>
          )}

          <div className="space-y-2 text-sm text-gray-600 border-t pt-3">
            <div className="flex justify-between"><span>Subtotal</span><span>${cart.subtotal?.toFixed(2)}</span></div>
            {cart.taxAmount > 0 && <div className="flex justify-between"><span>Tax</span><span>${cart.taxAmount?.toFixed(2)}</span></div>}
            {cart.shippingCharge > 0
              ? <div className="flex justify-between"><span>Delivery</span><span>${cart.shippingCharge?.toFixed(2)}</span></div>
              : <div className="flex justify-between text-green-600"><span>Delivery</span><span>FREE</span></div>
            }
            {cart.discountAmount > 0 && (
              <div className="flex justify-between text-green-600"><span>Discount</span><span>-${cart.discountAmount?.toFixed(2)}</span></div>
            )}
          </div>

          <div className="flex justify-between font-bold text-lg border-t mt-3 pt-3">
            <span>Total</span><span className="text-primary-600">${cart.total?.toFixed(2)}</span>
          </div>

          <button
            onClick={() => { if (!isAuthenticated) navigate('/login', { state: { from: { pathname: '/checkout' } } }); else navigate('/checkout') }}
            className="btn-primary w-full mt-4 py-3"
          >
            {isAuthenticated ? 'Proceed to Checkout' : 'Sign In to Checkout'}
          </button>
        </div>
      </div>
    </div>
  )
}
