import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { ordersApi } from '../api/orders'
import Loading from '../components/common/Loading'

const STATUS_COLORS = {
  PLACED: 'bg-blue-100 text-blue-700',
  PROCESSING: 'bg-yellow-100 text-yellow-700',
  SHIPPED: 'bg-purple-100 text-purple-700',
  DELIVERED: 'bg-green-100 text-green-700',
  CANCELLED: 'bg-red-100 text-red-700',
}

export default function OrderHistory() {
  const { data, isLoading } = useQuery({
    queryKey: ['orders'],
    queryFn: () => ordersApi.list({ size: 20, sort: 'placedAt,desc' }).then(r => r.data),
  })

  if (isLoading) return <Loading />

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">My Orders</h1>
      {!data?.content?.length ? (
        <div className="text-center py-20 text-gray-400">
          <p className="text-5xl mb-4">📦</p>
          <p className="text-lg mb-4">No orders yet</p>
          <Link to="/" className="btn-primary px-6 py-2.5">Start Shopping</Link>
        </div>
      ) : (
        <div className="space-y-4">
          {data.content.map(order => (
            <div key={order.id} className="card p-5">
              <div className="flex items-start justify-between gap-4 flex-wrap">
                <div>
                  <p className="font-bold text-gray-900">Order #{order.orderNumber}</p>
                  <p className="text-sm text-gray-500">{new Date(order.placedAt).toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}</p>
                  <p className="text-sm text-gray-500 mt-1">{order.itemCount} item{order.itemCount !== 1 ? 's' : ''}</p>
                </div>
                <div className="text-right">
                  <span className={`inline-block text-xs font-medium px-2.5 py-1 rounded-full ${STATUS_COLORS[order.status] || 'bg-gray-100 text-gray-600'}`}>
                    {order.status}
                  </span>
                  <p className="font-bold text-primary-600 mt-1">${order.totalAmount?.toFixed(2)}</p>
                </div>
              </div>
              <div className="flex gap-2 mt-4">
                <Link to={`/orders/${order.id}`} className="btn-secondary text-sm px-4 py-1.5">View Details</Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
