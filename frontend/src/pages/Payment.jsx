import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { ordersApi } from '../api/orders'
import { paymentApi } from '../api/payment'
import { useCart } from '../context/CartContext'
import { CreditCard, Smartphone, Wallet } from 'lucide-react'
import toast from 'react-hot-toast'

const METHODS = [
  { key: 'CREDIT_CARD', label: 'Credit Card', icon: CreditCard },
  { key: 'DEBIT_CARD', label: 'Debit Card', icon: CreditCard },
  { key: 'UPI', label: 'UPI', icon: Smartphone },
  { key: 'WALLET', label: 'Wallet', icon: Wallet },
]

export default function Payment() {
  const { state } = useLocation()
  const navigate = useNavigate()
  const { fetchCart } = useCart()
  const [method, setMethod] = useState('CREDIT_CARD')
  const [card, setCard] = useState({ cardNumber: '', nameOnCard: '', expiryMonth: '', expiryYear: '', cvv: '' })
  const [upiId, setUpiId] = useState('')
  const [loading, setLoading] = useState(false)

  const cart = state?.cart
  const addressData = state?.addressData

  const handlePay = async () => {
    setLoading(true)
    try {
      // 1. Place order
      const orderPayload = {
        cartId: cart.id,
        ...(addressData?.addressId ? { addressId: addressData.addressId } : { address: addressData?.newAddress }),
      }
      const { data: order } = await ordersApi.place(orderPayload)

      // 2. Process payment
      const paymentPayload = {
        orderId: order.orderId,
        method,
        ...(method !== 'UPI' && method !== 'WALLET' ? { cardDetails: card } : {}),
        ...(method === 'UPI' ? { upiId } : {}),
      }
      await paymentApi.pay(paymentPayload)

      await fetchCart()
      navigate(`/order-confirmation/${order.orderId}`)
    } catch (err) {
      toast.error(err.response?.data?.detail || 'Payment failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  if (!cart) return <div className="text-center py-20 text-gray-500">No order data. <a href="/cart" className="text-primary-600">Back to cart</a></div>

  return (
    <div className="max-w-2xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">Payment</h1>

      <div className="card p-5 mb-4">
        <p className="text-sm text-gray-500 mb-1">Amount Payable</p>
        <p className="text-3xl font-bold text-primary-600">${cart.total?.toFixed(2)}</p>
      </div>

      {/* Method selector */}
      <div className="card p-5 mb-4">
        <h2 className="font-bold mb-4">Select Payment Method</h2>
        <div className="grid grid-cols-2 gap-3">
          {METHODS.map(({ key, label, icon: Icon }) => (
            <button key={key} onClick={() => setMethod(key)}
              className={`flex items-center gap-3 p-4 rounded-xl border-2 transition-colors ${method === key ? 'border-primary-500 bg-primary-50 text-primary-700' : 'border-gray-200 hover:border-gray-300'}`}>
              <Icon size={20} />
              <span className="font-medium text-sm">{label}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Card form */}
      {(method === 'CREDIT_CARD' || method === 'DEBIT_CARD') && (
        <div className="card p-5 mb-4 space-y-3">
          <h2 className="font-bold mb-2">Card Details</h2>
          <div>
            <label className="text-xs font-medium mb-1 block">Card Number</label>
            <input className="input-field" placeholder="1234 5678 9012 3456" maxLength={19}
              value={card.cardNumber} onChange={e => setCard(c => ({ ...c, cardNumber: e.target.value }))} />
          </div>
          <div>
            <label className="text-xs font-medium mb-1 block">Name on Card</label>
            <input className="input-field" placeholder="Jane Doe"
              value={card.nameOnCard} onChange={e => setCard(c => ({ ...c, nameOnCard: e.target.value }))} />
          </div>
          <div className="grid grid-cols-3 gap-3">
            <div>
              <label className="text-xs font-medium mb-1 block">Month</label>
              <input className="input-field" placeholder="MM" maxLength={2}
                value={card.expiryMonth} onChange={e => setCard(c => ({ ...c, expiryMonth: e.target.value }))} />
            </div>
            <div>
              <label className="text-xs font-medium mb-1 block">Year</label>
              <input className="input-field" placeholder="YYYY" maxLength={4}
                value={card.expiryYear} onChange={e => setCard(c => ({ ...c, expiryYear: e.target.value }))} />
            </div>
            <div>
              <label className="text-xs font-medium mb-1 block">CVV</label>
              <input className="input-field" placeholder="•••" maxLength={4} type="password"
                value={card.cvv} onChange={e => setCard(c => ({ ...c, cvv: e.target.value }))} />
            </div>
          </div>
        </div>
      )}

      {method === 'UPI' && (
        <div className="card p-5 mb-4">
          <label className="text-sm font-medium mb-2 block">UPI ID</label>
          <input className="input-field" placeholder="yourname@upi"
            value={upiId} onChange={e => setUpiId(e.target.value)} />
        </div>
      )}

      {method === 'WALLET' && (
        <div className="card p-5 mb-4">
          <p className="text-sm text-gray-600">Wallet balance will be used to complete the payment.</p>
        </div>
      )}

      <button onClick={handlePay} disabled={loading} className="btn-primary w-full py-4 text-lg">
        {loading ? 'Processing...' : `Pay $${cart.total?.toFixed(2)}`}
      </button>
      <p className="text-xs text-gray-400 text-center mt-3">🔒 Payments are simulated — no real charges will be made</p>
    </div>
  )
}
