import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useSearchParams, useParams, Link } from 'react-router-dom'
import { booksApi } from '../api/books'
import BookCard from '../components/book/BookCard'
import Loading from '../components/common/Loading'
import { ChevronDown } from 'lucide-react'

const FORMATS = ['PAPERBACK', 'EBOOK', 'HARDCOVER', 'AUDIOBOOK']
const SORT_OPTIONS = [
  { value: 'title,asc', label: 'Title A–Z' },
  { value: 'averageRating,desc', label: 'Top Rated' },
  { value: 'totalSales,desc', label: 'Best Selling' },
  { value: 'publishedDate,desc', label: 'Newest First' },
  { value: 'price,asc', label: 'Price: Low to High' },
  { value: 'price,desc', label: 'Price: High to Low' },
]

export default function Catalog() {
  const { categorySlug } = useParams()
  const [searchParams, setSearchParams] = useSearchParams()
  const [page, setPage] = useState(0)

  const filters = {
    q: searchParams.get('q') || '',
    format: searchParams.get('format') || '',
    minPrice: searchParams.get('minPrice') || '',
    maxPrice: searchParams.get('maxPrice') || '',
    sort: searchParams.get('sort') || 'totalSales,desc',
  }

  const { data: categories } = useQuery({
    queryKey: ['categories'],
    queryFn: () => booksApi.categories().then(r => r.data?.categories || r.data),
  })

  const activeCat = categories?.find(c => c.slug === categorySlug)

  const { data, isLoading } = useQuery({
    queryKey: ['books', categorySlug, filters, page],
    queryFn: () => booksApi.list({
      q: filters.q || undefined,
      categorySlug: categorySlug || undefined,
      format: filters.format || undefined,
      minPrice: filters.minPrice || undefined,
      maxPrice: filters.maxPrice || undefined,
      sort: filters.sort,
      page,
      size: 24,
    }).then(r => r.data),
    keepPreviousData: true,
  })

  const setFilter = (key, val) => {
    setSearchParams(prev => { prev.set(key, val); return prev })
    setPage(0)
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-6 flex gap-6">
      {/* Sidebar */}
      <aside className="hidden md:block w-52 shrink-0">
        <h2 className="font-bold text-gray-900 mb-3">Categories</h2>
        <nav className="space-y-1">
          <Link to="/catalog" className={`block px-3 py-1.5 rounded text-sm ${!categorySlug ? 'bg-primary-50 text-primary-700 font-medium' : 'text-gray-700 hover:bg-gray-100'}`}>
            All Books
          </Link>
          {categories?.map(c => (
            <Link key={c.id} to={`/catalog/${c.slug}`}
              className={`block px-3 py-1.5 rounded text-sm ${c.slug === categorySlug ? 'bg-primary-50 text-primary-700 font-medium' : 'text-gray-700 hover:bg-gray-100'}`}
            >{c.name}</Link>
          ))}
        </nav>
      </aside>

      {/* Main */}
      <div className="flex-1">
        <div className="flex flex-wrap gap-3 mb-5 items-center">
          <h1 className="font-bold text-xl text-gray-900 mr-auto">
            {activeCat?.name || (filters.q ? `Results for "${filters.q}"` : 'All Books')}
          </h1>

          <select className="input-field w-auto text-sm" value={filters.format} onChange={e => setFilter('format', e.target.value)}>
            <option value="">All Formats</option>
            {FORMATS.map(f => <option key={f} value={f}>{f}</option>)}
          </select>

          <select className="input-field w-auto text-sm" value={filters.sort} onChange={e => setFilter('sort', e.target.value)}>
            {SORT_OPTIONS.map(o => <option key={o.value} value={o.value}>{o.label}</option>)}
          </select>
        </div>

        {isLoading ? <Loading /> : (
          <>
            <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4">
              {data?.content?.map(book => <BookCard key={book.id} book={book} />)}
            </div>
            {data?.content?.length === 0 && (
              <div className="text-center py-20 text-gray-400">No books found. Try adjusting your filters.</div>
            )}
            {/* Pagination */}
            {data?.totalPages > 1 && (
              <div className="flex justify-center gap-2 mt-8">
                <button disabled={data.first} onClick={() => setPage(p => p - 1)} className="btn-secondary px-4 py-2 text-sm disabled:opacity-40">Previous</button>
                <span className="px-4 py-2 text-sm text-gray-600">Page {page + 1} of {data.totalPages}</span>
                <button disabled={data.last} onClick={() => setPage(p => p + 1)} className="btn-secondary px-4 py-2 text-sm disabled:opacity-40">Next</button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
}
