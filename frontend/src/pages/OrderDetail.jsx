import { useParams, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ordersApi } from '../api/orders'
import { useCart } from '../context/CartContext'
import Loading from '../components/common/Loading'
import toast from 'react-hot-toast'
import { useState } from 'react'

const STATUS_STEPS = ['PLACED', 'PROCESSING', 'SHIPPED', 'DELIVERED']

export default function OrderDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { addToCart } = useCart()
  const [cancelling, setCancelling] = useState(false)

  const { data: order, isLoading, refetch } = useQuery({
    queryKey: ['order', id],
    queryFn: () => ordersApi.get(id).then(r => r.data),
  })

  const { data: shipment } = useQuery({
    queryKey: ['shipment', id],
    queryFn: () => ordersApi.getShipment(id).then(r => r.data),
    enabled: !!id,
  })

  const handleCancel = async () => {
    if (!confirm('Cancel this order?')) return
    setCancelling(true)
    try {
      await ordersApi.cancel(id)
      toast.success('Order cancelled')
      refetch()
    } catch (err) {
      toast.error(err.response?.data?.detail || 'Could not cancel order')
    } finally {
      setCancelling(false)
    }
  }

  const handleBuyAgain = async () => {
    for (const item of order.items) {
      await addToCart(item.bookId, item.formatId, item.quantity)
    }
    navigate('/cart')
  }

  if (isLoading) return <Loading />
  if (!order) return <div className="text-center py-20 text-gray-500">Order not found.</div>

  const canCancel = ['PLACED', 'PROCESSING'].includes(order.status) &&
    new Date() - new Date(order.placedAt) < 48 * 60 * 60 * 1000

  const stepIdx = STATUS_STEPS.indexOf(order.status)

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-1">Order #{order.orderNumber}</h1>
      <p className="text-gray-500 mb-6">Placed on {new Date(order.placedAt).toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}</p>

      {/* Status tracker */}
      {order.status !== 'CANCELLED' && (
        <div className="card p-5 mb-5">
          <div className="flex items-center">
            {STATUS_STEPS.map((step, i) => (
              <div key={step} className="flex-1 flex items-center">
                <div className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold border-2 shrink-0 ${i <= stepIdx ? 'bg-primary-600 border-primary-600 text-white' : 'border-gray-300 text-gray-400'}`}>
                  {i + 1}
                </div>
                {i < STATUS_STEPS.length - 1 && (
                  <div className={`flex-1 h-1 ${i < stepIdx ? 'bg-primary-600' : 'bg-gray-200'}`} />
                )}
              </div>
            ))}
          </div>
          <div className="flex justify-between mt-2">
            {STATUS_STEPS.map(s => <span key={s} className="text-xs text-gray-500 flex-1 text-center">{s}</span>)}
          </div>
        </div>
      )}

      {order.status === 'CANCELLED' && (
        <div className="bg-red-50 border border-red-200 rounded-xl p-4 mb-5">
          <p className="text-red-700 font-medium">This order was cancelled.</p>
        </div>
      )}

      <div className="grid md:grid-cols-2 gap-5">
        {/* Items */}
        <div className="card p-5">
          <h2 className="font-bold mb-4">Items Ordered</h2>
          {order.items?.map(item => (
            <div key={item.id} className="flex gap-3 mb-4 pb-4 border-b last:border-0">
              <div className="flex-1">
                <p className="font-medium text-sm">{item.titleSnapshot}</p>
                <p className="text-xs text-gray-500">{item.authorSnapshot}</p>
                <p className="text-xs text-gray-400">{item.formatSnapshot} × {item.quantity}</p>
                {item.estimatedDelivery && (
                  <p className="text-xs text-green-600">Est. delivery: {new Date(item.estimatedDelivery).toLocaleDateString()}</p>
                )}
              </div>
              <span className="font-bold text-sm">${item.subtotal?.toFixed(2)}</span>
            </div>
          ))}
        </div>

        <div className="space-y-4">
          {/* Delivery Address */}
          <div className="card p-5">
            <h2 className="font-bold mb-2">Delivery Address</h2>
            <p className="text-sm text-gray-700">{order.deliveryAddress?.firstName} {order.deliveryAddress?.lastName}</p>
            <p className="text-sm text-gray-500">{order.deliveryAddress?.addressLine1}</p>
            <p className="text-sm text-gray-500">{order.deliveryAddress?.city}, {order.deliveryAddress?.state} – {order.deliveryAddress?.postalCode}</p>
            <p className="text-sm text-gray-500">{order.deliveryAddress?.phone}</p>
          </div>

          {/* Price Summary */}
          <div className="card p-5">
            <h2 className="font-bold mb-3">Price Summary</h2>
            <div className="space-y-1.5 text-sm text-gray-600">
              <div className="flex justify-between"><span>Subtotal</span><span>${order.subtotal?.toFixed(2)}</span></div>
              <div className="flex justify-between"><span>Tax</span><span>${order.taxAmount?.toFixed(2)}</span></div>
              <div className="flex justify-between"><span>Delivery</span><span>{order.shippingCharge > 0 ? `$${order.shippingCharge.toFixed(2)}` : 'FREE'}</span></div>
              {order.discountAmount > 0 && <div className="flex justify-between text-green-600"><span>Discount</span><span>-${order.discountAmount?.toFixed(2)}</span></div>}
              <div className="flex justify-between font-bold text-base pt-2 border-t text-gray-900">
                <span>Total</span><span>${order.totalAmount?.toFixed(2)}</span>
              </div>
            </div>
          </div>

          {/* Shipment tracking */}
          {shipment && (
            <div className="card p-5">
              <h2 className="font-bold mb-2">Shipment Tracking</h2>
              <p className="text-sm text-gray-500">Tracking #: {shipment.trackingNumber}</p>
              <p className="text-sm text-gray-500">Carrier: {shipment.carrier}</p>
              <p className="text-sm font-medium text-primary-600 mt-1">{shipment.status?.replace('_', ' ')}</p>
              {shipment.events?.length > 0 && (
                <div className="mt-3 space-y-2">
                  {shipment.events.map(e => (
                    <div key={e.id} className="text-xs text-gray-500 flex gap-2">
                      <span className="text-gray-400">{new Date(e.occurredAt).toLocaleString()}</span>
                      <span>{e.description}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      <div className="flex gap-3 mt-6">
        {canCancel && (
          <button onClick={handleCancel} disabled={cancelling} className="btn-secondary text-red-600 border-red-300 hover:bg-red-50 px-5 py-2">
            {cancelling ? 'Cancelling...' : 'Cancel Order'}
          </button>
        )}
        {order.status === 'DELIVERED' && (
          <button onClick={handleBuyAgain} className="btn-secondary px-5 py-2">Buy Again</button>
        )}
      </div>
    </div>
  )
}
