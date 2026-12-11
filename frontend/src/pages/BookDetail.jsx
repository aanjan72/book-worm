import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { ShoppingCart, Heart, Star } from 'lucide-react'
import { booksApi } from '../api/books'
import { userApi } from '../api/user'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import StarRating from '../components/common/StarRating'
import BookCard from '../components/book/BookCard'
import Loading from '../components/common/Loading'
import toast from 'react-hot-toast'
import client from '../api/client'

export default function BookDetail() {
  const { id } = useParams()
  const { addToCart } = useCart()
  const { isAuthenticated } = useAuth()
  const queryClient = useQueryClient()
  const [selectedFormat, setSelectedFormat] = useState(null)
  const [review, setReview] = useState({ rating: 5, title: '', body: '' })
  const [submittingReview, setSubmittingReview] = useState(false)

  const { data: book, isLoading, refetch } = useQuery({
    queryKey: ['book', id],
    queryFn: () => booksApi.get(id).then(r => r.data),
  })

  const { data: related } = useQuery({
    queryKey: ['related', id],
    queryFn: () => booksApi.related(id).then(r => r.data?.content || r.data || []),
    enabled: !!id,
  })

  const { data: reviewPage, refetch: refetchReviews } = useQuery({
    queryKey: ['reviews', id],
    queryFn: () => client.get(`/books/${id}/reviews`).then(r => r.data),
    enabled: !!id,
  })
  const reviews = reviewPage?.content || []

  const activeFormat = selectedFormat || book?.formats?.[0]

  const handleAddToCart = () => {
    if (!activeFormat) return
    addToCart(book.id, activeFormat.id)
  }

  const handleAddToWishlist = async () => {
    if (!isAuthenticated) { toast.error('Please sign in to save to wishlist'); return }
    try {
      await userApi.addToWishlist(book.id)
      toast.success('Saved to wishlist')
    } catch { toast.error('Could not add to wishlist') }
  }

  const handleReview = async (e) => {
    e.preventDefault()
    setSubmittingReview(true)
    try {
      await client.post(`/books/${id}/reviews`, review)
      toast.success('Review submitted!')
      setReview({ rating: 5, title: '', body: '' })
      await Promise.all([refetch(), refetchReviews()])
      queryClient.invalidateQueries({ queryKey: ['books'] })
    } catch (err) {
      toast.error(err.response?.data?.detail || 'Could not submit review')
    } finally {
      setSubmittingReview(false)
    }
  }

  if (isLoading) return <Loading />
  if (!book) return <div className="text-center py-20 text-gray-500">Book not found.</div>

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      {/* Book Info */}
      <div className="grid md:grid-cols-3 gap-8 mb-10">
        <div className="md:col-span-1">
          <img
            src={book.coverImageUrl || `https://placehold.co/300x450/e2e8f0/64748b?text=${encodeURIComponent(book.title)}`}
            alt={book.title}
            className="w-full max-w-xs mx-auto rounded-xl shadow-md"
          />
        </div>
        <div className="md:col-span-2">
          <h1 className="text-3xl font-bold text-gray-900 mb-1">{book.title}</h1>
          {book.subtitle && <p className="text-lg text-gray-500 mb-2">{book.subtitle}</p>}
          <p className="text-gray-600 mb-1">
            by {book.authors?.map((a, i) => (
              <span key={a.id}>{i > 0 && ', '}<span className="font-medium text-primary-600">{a.name}</span></span>
            ))}
          </p>
          <p className="text-sm text-gray-500 mb-3">Publisher: {book.publisher?.name}</p>

          <div className="flex items-center gap-2 mb-4">
            <StarRating rating={book.averageRating} />
            <span className="text-sm text-gray-500">{book.averageRating?.toFixed(1)} ({book.totalReviews} reviews)</span>
          </div>

          <div className="flex items-center gap-2 mb-2">
            {book.categories?.map(c => (
              <Link key={c.id} to={`/catalog/${c.slug}`}
                className="bg-primary-50 text-primary-700 text-xs px-3 py-1 rounded-full hover:bg-primary-100">
                {c.name}
              </Link>
            ))}
          </div>

          {/* Format selector */}
          <div className="flex gap-2 mb-4 mt-3">
            {book.formats?.map(f => (
              <button key={f.id} onClick={() => setSelectedFormat(f)}
                className={`border rounded-lg px-4 py-2 text-sm font-medium transition-colors
                  ${activeFormat?.id === f.id ? 'border-primary-500 bg-primary-50 text-primary-700' : 'border-gray-300 text-gray-700 hover:border-gray-400'}`}>
                {f.formatType}<br />
                <span className="font-bold">${f.price?.toFixed(2)}</span>
              </button>
            ))}
          </div>

          {book.estimatedDelivery && (
            <p className="text-green-600 text-sm mb-4">Free delivery by {new Date(book.estimatedDelivery).toLocaleDateString()}</p>
          )}

          <div className="flex gap-3">
            <button onClick={handleAddToCart} className="btn-primary flex items-center gap-2 px-6 py-3">
              <ShoppingCart size={18} /> Add to Cart
            </button>
            <button onClick={handleAddToWishlist} className="btn-secondary flex items-center gap-2 px-4 py-3">
              <Heart size={18} /> Wishlist
            </button>
          </div>

          <div className="mt-6 text-sm text-gray-600 space-y-1">
            <p><span className="font-medium">Language:</span> {book.language}</p>
            {book.pageCount && <p><span className="font-medium">Pages:</span> {book.pageCount}</p>}
            {book.isbn && <p><span className="font-medium">ISBN:</span> {book.isbn}</p>}
            {book.publishedDate && <p><span className="font-medium">Published:</span> {book.publishedDate}</p>}
          </div>
        </div>
      </div>

      {/* Description */}
      <div className="card p-6 mb-6">
        <h2 className="text-xl font-bold mb-3">About this Book</h2>
        <p className="text-gray-700 leading-relaxed">{book.description}</p>
      </div>

      {/* About the Author */}
      {book.authors?.map(a => a.biography && (
        <div key={a.id} className="card p-6 mb-6">
          <h2 className="text-xl font-bold mb-2">About the Author</h2>
          <p className="font-medium text-gray-900 mb-1">{a.name}</p>
          <p className="text-gray-600 text-sm">{a.biography}</p>
        </div>
      ))}

      {/* Reviews */}
      <div className="card p-6 mb-6">
        <h2 className="text-xl font-bold mb-4">Reviews</h2>

        {/* Submit review form */}
        {isAuthenticated && (
          <form onSubmit={handleReview} className="bg-gray-50 rounded-lg p-4 mb-6">
            <h3 className="font-medium mb-3">Write a Review</h3>
            <div className="flex gap-1 mb-3">
              {[1,2,3,4,5].map(n => (
                <button key={n} type="button" onClick={() => setReview(r => ({ ...r, rating: n }))}>
                  <Star size={24} className={n <= review.rating ? 'text-yellow-400 fill-yellow-400' : 'text-gray-300'} />
                </button>
              ))}
            </div>
            <input
              className="input-field mb-2"
              placeholder="Review title (optional)"
              value={review.title}
              onChange={e => setReview(r => ({ ...r, title: e.target.value }))}
            />
            <textarea
              className="input-field mb-3"
              rows={3}
              placeholder="Share your thoughts..."
              value={review.body}
              onChange={e => setReview(r => ({ ...r, body: e.target.value }))}
            />
            <button type="submit" disabled={submittingReview} className="btn-primary text-sm py-1.5">
              {submittingReview ? 'Submitting...' : 'Submit Review'}
            </button>
          </form>
        )}

        {reviews.length === 0 && <p className="text-gray-400 text-sm">No reviews yet. Be the first!</p>}
        {reviews.map(r => (
          <div key={r.id} className="border-b border-gray-100 pb-4 mb-4 last:border-0">
            <div className="flex items-center gap-2 mb-1">
              <StarRating rating={r.rating} size={14} />
              <span className="font-medium text-sm">{r.reviewerName}</span>
              <span className="text-xs text-gray-400">{new Date(r.createdAt).toLocaleDateString()}</span>
            </div>
            {r.title && <p className="font-medium text-sm mb-0.5">{r.title}</p>}
            <p className="text-gray-600 text-sm">{r.body}</p>
          </div>
        ))}
      </div>

      {/* Related Reads */}
      {related?.length > 0 && (
        <div>
          <h2 className="text-xl font-bold mb-4">Related Reads</h2>
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-4">
            {related.slice(0, 5).map(b => <BookCard key={b.id} book={b} />)}
          </div>
        </div>
      )}
    </div>
  )
}
