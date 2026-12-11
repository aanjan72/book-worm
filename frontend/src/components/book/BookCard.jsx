import { Link } from 'react-router-dom'
import { Heart, ShoppingCart } from 'lucide-react'
import StarRating from '../common/StarRating'
import { useCart } from '../../context/CartContext'

export default function BookCard({ book }) {
  const { addToCart } = useCart()
  const paperback = book.formats?.find(f => f.formatType === 'PAPERBACK') || book.formats?.[0]

  return (
    <div className="card hover:shadow-md transition-shadow flex flex-col">
      <Link to={`/books/${book.id}`} className="block">
        <div className="aspect-[2/3] bg-gray-100 rounded-t-xl overflow-hidden">
          <img
            src={book.coverImageUrl || `https://placehold.co/200x300/e2e8f0/64748b?text=${encodeURIComponent(book.title)}`}
            alt={book.title}
            className="w-full h-full object-cover hover:scale-105 transition-transform duration-300"
          />
        </div>
        <div className="p-3">
          <h3 className="font-semibold text-sm text-gray-900 line-clamp-2 leading-tight">{book.title}</h3>
          <p className="text-xs text-gray-500 mt-1">
            {book.authors?.map(a => a.name).join(', ')}
          </p>
          <div className="flex items-center gap-1 mt-1">
            <StarRating rating={book.averageRating} size={12} />
            <span className="text-xs text-gray-400">({book.totalReviews})</span>
          </div>
          {paperback && (
            <p className="text-primary-600 font-bold text-sm mt-1">
              ${paperback.price?.toFixed(2)}
            </p>
          )}
          {book.estimatedDelivery && (
            <p className="text-xs text-green-600 mt-0.5">
              Delivery by {new Date(book.estimatedDelivery).toLocaleDateString()}
            </p>
          )}
        </div>
      </Link>
      {paperback && (
        <div className="px-3 pb-3 mt-auto">
          <button
            onClick={() => addToCart(book.id, paperback.id)}
            className="w-full btn-primary text-xs py-1.5 flex items-center justify-center gap-1"
          >
            <ShoppingCart size={14} /> Add to Cart
          </button>
        </div>
      )}
    </div>
  )
}
