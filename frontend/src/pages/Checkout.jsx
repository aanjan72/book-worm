import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { userApi } from '../api/user'
import { useCart } from '../context/CartContext'
import Loading from '../components/common/Loading'

export default function Checkout() {
  const { cart, fetchCart } = useCart()
  const navigate = useNavigate()
  const [selectedAddressId, setSelectedAddressId] = useState(null)
  const [newAddress, setNewAddress] = useState({
    firstName: '', lastName: '', addressLine1: '', city: '', state: '', postalCode: '', country: 'India', phone: '', email: ''
  })
  const [useNew, setUseNew] = useState(false)

  useEffect(() => { fetchCart() }, [fetchCart])

  const { data: addresses, isLoading } = useQuery({
    queryKey: ['addresses'],
    queryFn: () => userApi.getAddresses().then(r => r.data),
  })

  useEffect(() => {
    if (addresses?.length && !selectedAddressId) {
      const def = addresses.find(a => a.defaultAddress) || addresses[0]
      setSelectedAddressId(def.id)
    }
    if (!addresses?.length) setUseNew(true)
  }, [addresses])

  const handleProceed = () => {
    if (!cart?.items?.length) return
    const addressData = useNew ? { newAddress } : { addressId: selectedAddressId }
    navigate('/payment', { state: { cart, addressData } })
  }

  if (isLoading) return <Loading />

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">Checkout</h1>
      <div className="grid md:grid-cols-2 gap-6">

        {/* Address */}
        <div className="card p-5">
          <h2 className="font-bold text-lg mb-4">Delivery Address</h2>

          {addresses?.length > 0 && (
            <div className="space-y-3 mb-4">
              {addresses.map(a => (
                <label key={a.id} className={`flex gap-3 p-3 rounded-lg border cursor-pointer ${selectedAddressId === a.id && !useNew ? 'border-primary-500 bg-primary-50' : 'border-gray-200'}`}>
                  <input type="radio" name="address" checked={selectedAddressId === a.id && !useNew}
                    onChange={() => { setSelectedAddressId(a.id); setUseNew(false) }} />
                  <div className="text-sm">
                    <p className="font-medium">{a.firstName} {a.lastName}</p>
                    <p className="text-gray-500">{a.addressLine1}, {a.city}, {a.state} – {a.postalCode}</p>
                    <p className="text-gray-500">{a.country} | {a.phone}</p>
                  </div>
                </label>
              ))}
              <label className={`flex gap-3 p-3 rounded-lg border cursor-pointer ${useNew ? 'border-primary-500 bg-primary-50' : 'border-gray-200'}`}>
                <input type="radio" name="address" checked={useNew} onChange={() => setUseNew(true)} />
                <span className="text-sm font-medium">+ Add new address</span>
              </label>
            </div>
          )}

          {useNew && (
            <div className="space-y-2 mt-2">
              {[['firstName','First Name'],['lastName','Last Name'],['addressLine1','Address'],['city','City'],['state','State'],['postalCode','PIN/Postal Code'],['country','Country'],['phone','Phone'],['email','Email']].map(([k, label]) => (
                <div key={k}>
                  <label className="text-xs font-medium mb-0.5 block">{label}</label>
                  <input className="input-field" value={newAddress[k]}
                    onChange={e => setNewAddress(a => ({ ...a, [k]: e.target.value }))} />
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Summary */}
        <div>
          <div className="card p-5 mb-4">
            <h2 className="font-bold text-lg mb-3">Order Items</h2>
            {cart?.items?.map(item => (
              <div key={item.id} className="flex gap-3 items-start mb-3">
                <img src={item.book?.coverImageUrl || 'https://placehold.co/50x70/e2e8f0/64748b?text=Book'}
                  alt="" className="w-12 h-16 object-cover rounded" />
                <div className="flex-1 text-sm">
                  <p className="font-medium">{item.book?.title}</p>
                  <p className="text-gray-500">{item.format} × {item.quantity}</p>
                </div>
                <p className="font-medium text-sm">${item.subtotal?.toFixed(2)}</p>
              </div>
            ))}
          </div>

          <div className="card p-5">
            <div className="space-y-2 text-sm text-gray-600">
              <div className="flex justify-between"><span>Subtotal</span><span>${cart?.subtotal?.toFixed(2)}</span></div>
              <div className="flex justify-between"><span>Tax</span><span>${cart?.taxAmount?.toFixed(2)}</span></div>
              <div className="flex justify-between text-green-600"><span>Delivery</span><span>FREE</span></div>
              {cart?.discountAmount > 0 && <div className="flex justify-between text-green-600"><span>Discount</span><span>-${cart.discountAmount?.toFixed(2)}</span></div>}
            </div>
            <div className="flex justify-between font-bold text-lg border-t mt-3 pt-3">
              <span>Total</span><span className="text-primary-600">${cart?.total?.toFixed(2)}</span>
            </div>
            <button onClick={handleProceed} className="btn-primary w-full mt-4 py-3">
              Continue to Payment
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
