import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="border-t border-indigo-500/10 bg-slate-950/50">
      <div className="max-w-7xl mx-auto px-4 py-12 grid grid-cols-1 md:grid-cols-4 gap-8">
        <div>
          <div className="flex items-center gap-2 mb-4">
            <div className="w-8 h-8 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg flex items-center justify-center text-white font-bold text-sm">SV</div>
            <span className="text-lg font-bold bg-gradient-to-r from-indigo-400 to-purple-400 bg-clip-text text-transparent">ShopVerse</span>
          </div>
          <p className="text-slate-400 text-sm">Premium e-commerce platform with the best deals on electronics, fashion, and more.</p>
        </div>
        <div>
          <h3 className="text-sm font-semibold text-slate-200 uppercase tracking-wider mb-4">Shop</h3>
          <div className="space-y-2">
            <Link to="/products" className="block text-sm text-slate-400 hover:text-indigo-400 transition-colors">All Products</Link>
            <Link to="/products?sort=newest" className="block text-sm text-slate-400 hover:text-indigo-400 transition-colors">New Arrivals</Link>
            <Link to="/products?sort=popularity" className="block text-sm text-slate-400 hover:text-indigo-400 transition-colors">Best Sellers</Link>
          </div>
        </div>
        <div>
          <h3 className="text-sm font-semibold text-slate-200 uppercase tracking-wider mb-4">Account</h3>
          <div className="space-y-2">
            <Link to="/profile" className="block text-sm text-slate-400 hover:text-indigo-400 transition-colors">My Profile</Link>
            <Link to="/orders" className="block text-sm text-slate-400 hover:text-indigo-400 transition-colors">Order History</Link>
            <Link to="/cart" className="block text-sm text-slate-400 hover:text-indigo-400 transition-colors">Shopping Cart</Link>
          </div>
        </div>
        <div>
          <h3 className="text-sm font-semibold text-slate-200 uppercase tracking-wider mb-4">Support</h3>
          <div className="space-y-2">
            <p className="text-sm text-slate-400">support@shopverse.com</p>
            <p className="text-sm text-slate-400">+91 98765 43210</p>
            <p className="text-sm text-slate-400">Mon - Sat, 9AM - 6PM IST</p>
          </div>
        </div>
      </div>
      <div className="border-t border-indigo-500/10 py-6 text-center">
        <p className="text-sm text-slate-500">&copy; 2026 ShopVerse. All rights reserved.</p>
      </div>
    </footer>
  );
}
