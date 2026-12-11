import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { userApi } from '../api/user'
import { useCart } from '../context/CartContext'
import { Trash2, ShoppingCart } from 'lucide-react'
import Loading from '../components/common/Loading'
import toast from 'react-hot-toast'

export default function Wishlist() {
  const qc = useQueryClient()
  const { addToCart } = useCart()

  const { data: wishlist, isLoading } = useQuery({
    queryKey: ['wishlist'],
    queryFn: () => userApi.getWishlist().then(r => r.data),
  })

  const handleRemove = async (itemId) => {
    await userApi.removeFromWishlist(itemId)
    qc.invalidateQueries(['wishlist'])
    toast.success('Removed from wishlist')
  }

  const handleMoveToCart = async (item) => {
    const format = item.book?.formats?.[0]
    if (!format) return
    await addToCart(item.book.id, format.id)
    await handleRemove(item.id)
  }

  if (isLoading) return <Loading />

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">My Wishlist</h1>
      {!wishlist?.items?.length ? (
        <div className="text-center py-20 text-gray-400">
          <p className="text-5xl mb-4">❤️</p>
          <p className="text-lg mb-4">Your wishlist is empty</p>
          <Link to="/" className="btn-primary px-6 py-2.5">Discover Books</Link>
        </div>
      ) : (
        <div className="space-y-3">
          {wishlist.items.map(item => (
            <div key={item.id} className="card p-4 flex gap-4">
              <Link to={`/books/${item.book?.id}`}>
                <img src={item.book?.coverImageUrl || 'https://placehold.co/60x90/e2e8f0/64748b?text=Book'}
                  alt={item.book?.title} className="w-16 h-24 object-cover rounded-lg" />
              </Link>
              <div className="flex-1">
                <Link to={`/books/${item.book?.id}`} className="font-semibold hover:text-primary-600">{item.book?.title}</Link>
                <p className="text-sm text-gray-500">{item.book?.authors?.map(a => a.name).join(', ')}</p>
                <p className="text-primary-600 font-bold mt-1">
                  ${item.book?.formats?.[0]?.price?.toFixed(2)}
                </p>
              </div>
              <div className="flex flex-col gap-2">
                <button onClick={() => handleMoveToCart(item)} className="btn-secondary text-xs px-3 py-1.5 flex items-center gap-1">
                  <ShoppingCart size={14} /> Add to Cart
                </button>
                <button onClick={() => handleRemove(item.id)} className="text-red-400 hover:text-red-600 flex items-center gap-1 text-xs px-3 py-1.5">
                  <Trash2 size={14} /> Remove
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
