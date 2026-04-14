import { Outlet } from 'react-router-dom'
import Navbar from '../components/Navbar'

function MainLayout() {
  return (
    <div className="min-h-screen">
      <Navbar />
      <main className="mx-auto flex w-full max-w-6xl flex-1 flex-col gap-10 px-6 py-10 sm:py-14">
        <Outlet />
      </main>
      <footer className="border-t border-slate-200 bg-white/70">
        <div className="mx-auto max-w-6xl px-6 py-6 text-sm text-slate-500">
          Portfolio frontend foundation built with React, Vite, Tailwind CSS, and React Router.
        </div>
      </footer>
    </div>
  )
}

export default MainLayout
