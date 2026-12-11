import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { BookOpen } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', phoneNumber: '', password: '' })
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await register(form)
      toast.success('Account created! Please sign in.')
      navigate('/login')
    } catch (err) {
      const msg = err.response?.data?.detail || err.response?.data?.fieldErrors
        ? Object.values(err.response.data.fieldErrors).join(', ')
        : 'Registration failed'
      toast.error(msg)
    } finally {
      setLoading(false)
    }
  }

  const set = (field) => (e) => setForm(f => ({ ...f, [field]: e.target.value }))

  return (
    <div className="min-h-[80vh] flex items-center justify-center px-4 py-8">
      <div className="card p-8 w-full max-w-sm">
        <div className="text-center mb-6">
          <BookOpen className="inline text-primary-600 mb-2" size={36} />
          <h1 className="text-2xl font-bold">Create Account</h1>
        </div>
        <form onSubmit={handleSubmit} className="space-y-3">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium mb-1">First Name</label>
              <input className="input-field" value={form.firstName} onChange={set('firstName')} required />
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Last Name</label>
              <input className="input-field" value={form.lastName} onChange={set('lastName')} required />
            </div>
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Email</label>
            <input className="input-field" type="email" value={form.email} onChange={set('email')} />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Phone Number</label>
            <input className="input-field" type="tel" value={form.phoneNumber} onChange={set('phoneNumber')} />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Password</label>
            <input className="input-field" type="password" minLength={8} value={form.password} onChange={set('password')} required />
          </div>
          <button type="submit" disabled={loading} className="btn-primary w-full mt-2">
            {loading ? 'Creating...' : 'Create Account'}
          </button>
        </form>
        <p className="mt-4 text-center text-sm text-gray-500">
          Already have an account? <Link to="/login" className="text-primary-600 font-medium hover:underline">Sign In</Link>
        </p>
      </div>
    </div>
  )
}
