import { Link, useNavigate } from 'react-router-dom'
import { ShoppingCart, Heart, User, BookOpen, LogOut, Search } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import { useState } from 'react'

export default function Navbar() {
  const { user, logout, isAuthenticated } = useAuth()
  const { itemCount } = useCart()
  const navigate = useNavigate()
  const [query, setQuery] = useState('')

  const handleSearch = (e) => {
    e.preventDefault()
    if (query.trim()) navigate(`/catalog?q=${encodeURIComponent(query.trim())}`)
  }

  return (
    <header className="bg-gray-900 text-white sticky top-0 z-50 shadow-lg">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16 gap-4">

          {/* Logo */}
          <Link to="/" className="flex items-center gap-2 font-bold text-xl shrink-0">
            <BookOpen className="text-primary-500" size={24} />
            <span>Book Worm</span>
          </Link>

          {/* Search */}
          <form onSubmit={handleSearch} className="flex-1 max-w-xl hidden sm:flex">
            <div className="relative w-full">
              <input
                type="text"
                value={query}
                onChange={e => setQuery(e.target.value)}
                placeholder="Search books, authors..."
                className="w-full bg-gray-800 text-white placeholder-gray-400 rounded-lg pl-4 pr-10 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500"
              />
              <button type="submit" className="absolute right-2 top-1/2 -translate-y-1/2 text-gray-400 hover:text-white">
                <Search size={18} />
              </button>
            </div>
          </form>

          {/* Nav links */}
          <nav className="flex items-center gap-2">
            <Link to="/orders" className="hidden md:flex items-center gap-1 text-sm text-gray-300 hover:text-white px-2 py-1">
              My Orders
            </Link>
            {isAuthenticated && (
              <Link to="/wishlist" className="text-gray-300 hover:text-white p-2">
                <Heart size={20} />
              </Link>
            )}
            <Link to="/cart" className="relative text-gray-300 hover:text-white p-2">
              <ShoppingCart size={20} />
              {itemCount > 0 && (
                <span className="absolute -top-1 -right-1 bg-primary-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                  {itemCount}
                </span>
              )}
            </Link>
            {isAuthenticated ? (
              <div className="flex items-center gap-1">
                <span className="text-sm text-gray-300 hidden md:block">{user?.firstName}</span>
                <button onClick={() => { logout(); navigate('/') }} className="text-gray-300 hover:text-white p-2">
                  <LogOut size={20} />
                </button>
              </div>
            ) : (
              <Link to="/login" className="flex items-center gap-1 text-gray-300 hover:text-white p-2">
                <User size={20} />
              </Link>
            )}
          </nav>
        </div>
      </div>
    </header>
  )
}
