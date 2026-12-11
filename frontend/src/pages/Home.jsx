import { useEffect } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import BookSection from '../components/book/BookSection'
import { booksApi } from '../api/books'
import { userApi } from '../api/user'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import Loading from '../components/common/Loading'

export default function Home() {
  const { isAuthenticated } = useAuth()
  const { fetchCart } = useCart()

  useEffect(() => { fetchCart() }, [fetchCart])

  const { data: bestsellers, isLoading: loadingBest } = useQuery({
    queryKey: ['bestsellers'],
    queryFn: () => booksApi.bestsellers().then(r => r.data?.content || r.data),
  })

  const { data: newReleases, isLoading: loadingNew } = useQuery({
    queryKey: ['new-releases'],
    queryFn: () => booksApi.newReleases().then(r => r.data?.content || r.data),
  })

  const { data: recommendations } = useQuery({
    queryKey: ['recommendations'],
    queryFn: () => userApi.getRecommendations().then(r => r.data?.content || r.data),
    enabled: isAuthenticated,
  })

  const { data: categories } = useQuery({
    queryKey: ['categories'],
    queryFn: () => booksApi.categories().then(r => r.data?.categories || r.data),
  })

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      {/* Hero */}
      <div className="bg-gradient-to-r from-gray-900 to-primary-700 rounded-2xl p-10 mb-10 text-white">
        <h1 className="text-4xl font-bold mb-3">Your next great read awaits</h1>
        <p className="text-gray-200 mb-6">Millions of books, delivered to your door.</p>
        <Link to="/catalog" className="inline-block bg-white text-primary-700 font-semibold px-6 py-3 rounded-lg hover:bg-gray-100 transition-colors">
          Browse Catalog
        </Link>
      </div>

      {/* Category pills */}
      {categories?.length > 0 && (
        <div className="flex gap-2 overflow-x-auto pb-2 mb-8 scrollbar-hide">
          {categories.map(c => (
            <Link
              key={c.id}
              to={`/catalog/${c.slug}`}
              className="shrink-0 bg-white border border-gray-200 rounded-full px-4 py-1.5 text-sm text-gray-700 hover:border-primary-500 hover:text-primary-600 transition-colors whitespace-nowrap"
            >
              {c.name}
            </Link>
          ))}
        </div>
      )}

      {isAuthenticated && recommendations?.length > 0 && (
        <BookSection title="Recommended for You" books={recommendations} loading={false} />
      )}
      <BookSection title="Bestsellers this Month" books={bestsellers} loading={loadingBest} />
      <BookSection title="New Launches" books={newReleases} loading={loadingNew} />
    </div>
  )
}
