import { useParams, Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { CheckCircle } from 'lucide-react'
import { ordersApi } from '../api/orders'
import Loading from '../components/common/Loading'

export default function OrderConfirmation() {
  const { orderId } = useParams()
  const { data: order, isLoading } = useQuery({
    queryKey: ['order', orderId],
    queryFn: () => ordersApi.get(orderId).then(r => r.data),
  })

  if (isLoading) return <Loading />

  return (
    <div className="max-w-2xl mx-auto px-4 py-12 text-center">
      <CheckCircle className="mx-auto text-green-500 mb-4" size={64} />
      <h1 className="text-3xl font-bold text-gray-900 mb-2">Purchase Successful!</h1>
      <p className="text-gray-500 mb-6">Order #{order?.orderNumber}</p>

      <div className="card p-6 text-left mb-6">
        {order?.items?.map(item => (
          <div key={item.id} className="flex gap-4 items-start mb-4 pb-4 border-b last:border-0 last:mb-0">
            <div className="flex-1">
              <p className="font-semibold">{item.titleSnapshot}</p>
              <p className="text-sm text-gray-500">{item.authorSnapshot}</p>
              <p className="text-xs text-gray-400">{item.formatSnapshot} × {item.quantity}</p>
              {item.estimatedDelivery && (
                <p className="text-xs text-green-600">Est. delivery: {new Date(item.estimatedDelivery).toLocaleDateString()}</p>
              )}
            </div>
            <p className="font-bold text-primary-600">${item.subtotal?.toFixed(2)}</p>
          </div>
        ))}

        <div className="border-t pt-3 mt-2 text-sm text-gray-600">
          <div className="flex justify-between font-bold text-base text-gray-900">
            <span>Total Paid</span><span>${order?.totalAmount?.toFixed(2)}</span>
          </div>
        </div>
      </div>

      <div className="flex gap-3 justify-center">
        <Link to="/orders" className="btn-secondary px-6 py-2.5">View My Orders</Link>
        <Link to="/" className="btn-primary px-6 py-2.5">Continue Shopping</Link>
      </div>
    </div>
  )
}
