import { NavLink } from 'react-router-dom'
import { navigationLinks } from '../assets/portfolioData'

function Navbar() {
  return (
    <header className="sticky top-0 z-30 border-b border-slate-200/80 bg-white/85 backdrop-blur">
      <nav className="mx-auto flex max-w-6xl flex-col gap-4 px-6 py-4 lg:flex-row lg:items-center lg:justify-between">
        <NavLink to="/" className="text-xl font-bold tracking-tight text-brand-navy">
          Raweesha Portfolio
        </NavLink>

        <div className="flex flex-wrap gap-2 text-sm font-medium text-slate-600">
          {navigationLinks.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              className={({ isActive }) =>
                `rounded-full px-4 py-2 transition ${
                  isActive
                    ? 'bg-brand-navy text-white'
                    : 'hover:bg-slate-100 hover:text-brand-navy'
                }`
              }
            >
              {link.label}
            </NavLink>
          ))}
        </div>
      </nav>
    </header>
  )
}

export default Navbar
