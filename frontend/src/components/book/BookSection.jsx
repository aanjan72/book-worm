import BookCard from './BookCard'
import Loading from '../common/Loading'

export default function BookSection({ title, books, loading }) {
  if (loading) return <Loading />
  if (!books?.length) return null
  return (
    <section className="mb-10">
      <h2 className="text-xl font-bold text-gray-900 mb-4 border-l-4 border-primary-500 pl-3">{title}</h2>
      <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6 gap-4">
        {books.map(book => <BookCard key={book.id} book={book} />)}
      </div>
    </section>
  )
}
