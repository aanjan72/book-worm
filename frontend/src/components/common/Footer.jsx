import { BookOpen } from 'lucide-react'

export default function Footer() {
  return (
    <footer className="bg-gray-900 text-gray-400 py-8 mt-auto">
      <div className="max-w-7xl mx-auto px-4 text-center">
        <div className="flex items-center justify-center gap-2 mb-2">
          <BookOpen size={18} className="text-primary-500" />
          <span className="text-white font-semibold">Book Worm</span>
        </div>
        <p className="text-sm">© 2026 Book Worm. IBM Applied AI Specialist Capstone Project.</p>
      </div>
    </footer>
  )
}
