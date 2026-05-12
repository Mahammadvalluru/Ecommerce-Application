import { Link } from 'react-router-dom';
import { HiShoppingCart, HiUser, HiMenu, HiX } from 'react-icons/hi';
import { useAuthStore, useCartStore } from '../store/useStore';
import { useState } from 'react';

export default function Navbar() {
  const { isAuthenticated, user, logout } = useAuthStore();
  const { totalItems } = useCartStore();
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <nav className="sticky top-0 z-50 backdrop-blur-xl bg-slate-950/80 border-b border-indigo-500/20">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          <Link to="/" className="flex items-center gap-2">
            <div className="w-8 h-8 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg flex items-center justify-center text-white font-bold text-sm">SV</div>
            <span className="text-xl font-bold bg-gradient-to-r from-indigo-400 to-purple-400 bg-clip-text text-transparent">ShopVerse</span>
          </Link>

          <div className="hidden md:flex items-center gap-6">
            <Link to="/products" className="text-slate-300 hover:text-indigo-400 transition-colors font-medium">Products</Link>
            {user?.role === 'ADMIN' && <Link to="/admin" className="text-slate-300 hover:text-indigo-400 transition-colors font-medium">Admin</Link>}
          </div>

          <div className="hidden md:flex items-center gap-4">
            <Link to="/cart" className="relative p-2 text-slate-300 hover:text-indigo-400 transition-colors">
              <HiShoppingCart className="w-6 h-6" />
              {totalItems > 0 && (
                <span className="absolute -top-1 -right-1 w-5 h-5 bg-indigo-500 text-white text-xs rounded-full flex items-center justify-center font-bold">{totalItems}</span>
              )}
            </Link>
            {isAuthenticated ? (
              <div className="flex items-center gap-3">
                <Link to="/orders" className="text-slate-300 hover:text-indigo-400 transition-colors text-sm">Orders</Link>
                <Link to="/profile" className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-indigo-500/10 border border-indigo-500/30 hover:bg-indigo-500/20 transition-all">
                  <HiUser className="w-4 h-4 text-indigo-400" />
                  <span className="text-sm text-indigo-300">{user?.firstName}</span>
                </Link>
                <button onClick={logout} className="text-sm text-slate-400 hover:text-red-400 transition-colors">Logout</button>
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <Link to="/login" className="px-4 py-2 text-sm text-slate-300 hover:text-white transition-colors">Login</Link>
                <Link to="/register" className="px-4 py-2 text-sm bg-gradient-to-r from-indigo-600 to-purple-600 rounded-lg hover:from-indigo-500 hover:to-purple-500 transition-all font-medium">Sign Up</Link>
              </div>
            )}
          </div>

          <button onClick={() => setMenuOpen(!menuOpen)} className="md:hidden p-2 text-slate-300">
            {menuOpen ? <HiX className="w-6 h-6" /> : <HiMenu className="w-6 h-6" />}
          </button>
        </div>
      </div>

      {menuOpen && (
        <div className="md:hidden border-t border-indigo-500/20 bg-slate-950/95 backdrop-blur-xl p-4 space-y-3">
          <Link to="/products" onClick={() => setMenuOpen(false)} className="block text-slate-300 hover:text-indigo-400 py-2">Products</Link>
          <Link to="/cart" onClick={() => setMenuOpen(false)} className="block text-slate-300 hover:text-indigo-400 py-2">Cart ({totalItems})</Link>
          {isAuthenticated ? (
            <>
              <Link to="/orders" onClick={() => setMenuOpen(false)} className="block text-slate-300 hover:text-indigo-400 py-2">Orders</Link>
              <Link to="/profile" onClick={() => setMenuOpen(false)} className="block text-slate-300 hover:text-indigo-400 py-2">Profile</Link>
              {user?.role === 'ADMIN' && <Link to="/admin" onClick={() => setMenuOpen(false)} className="block text-slate-300 hover:text-indigo-400 py-2">Admin</Link>}
              <button onClick={() => { logout(); setMenuOpen(false); }} className="block text-red-400 py-2">Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" onClick={() => setMenuOpen(false)} className="block text-slate-300 hover:text-indigo-400 py-2">Login</Link>
              <Link to="/register" onClick={() => setMenuOpen(false)} className="block text-indigo-400 py-2">Sign Up</Link>
            </>
          )}
        </div>
      )}
    </nav>
  );
}
