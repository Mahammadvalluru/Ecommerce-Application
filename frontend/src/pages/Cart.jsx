import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useCartStore, useAuthStore } from '../store/useStore';
import { HiMinus, HiPlus, HiTrash, HiArrowRight } from 'react-icons/hi';
import toast from 'react-hot-toast';

export default function Cart() {
  const { items, subtotal, totalItems, fetchCart, updateQuantity, removeItem } = useCartStore();
  const { isAuthenticated } = useAuthStore();

  useEffect(() => { fetchCart(); }, []);

  if (items.length === 0) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-20 text-center">
        <div className="w-20 h-20 mx-auto mb-6 rounded-full bg-slate-800 flex items-center justify-center">
          <span className="text-4xl">🛒</span>
        </div>
        <h2 className="text-2xl font-bold text-slate-200 mb-2">Your Cart is Empty</h2>
        <p className="text-slate-400 mb-6">Looks like you haven't added anything yet.</p>
        <Link to="/products" className="inline-flex items-center gap-2 px-6 py-3 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all">
          Browse Products <HiArrowRight />
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-white mb-8">Shopping Cart ({totalItems} items)</h1>
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-4">
          {items.map(item => (
            <div key={item.id || item.productId} className="flex gap-4 p-4 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
              <div className="w-24 h-24 rounded-xl bg-slate-800 overflow-hidden flex-shrink-0">
                {item.primaryImage && <img src={item.primaryImage} alt={item.productName} className="w-full h-full object-cover" />}
              </div>
              <div className="flex-1 min-w-0">
                <Link to={`/products/${item.productSlug}`} className="font-medium text-slate-200 hover:text-indigo-300 transition-colors line-clamp-1">{item.productName}</Link>
                {item.variantInfo && <p className="text-xs text-slate-500 mt-1">{item.variantInfo}</p>}
                <p className="text-lg font-bold text-white mt-2">₹{Number(item.unitPrice).toLocaleString()}</p>
              </div>
              <div className="flex flex-col items-end justify-between">
                <button onClick={async () => { await removeItem(item.id); toast.success('Removed'); }}
                  className="p-2 text-slate-500 hover:text-red-400 transition-colors"><HiTrash className="w-5 h-5" /></button>
                <div className="flex items-center border border-indigo-500/20 rounded-lg overflow-hidden">
                  <button onClick={() => item.quantity > 1 && updateQuantity(item.id, item.quantity - 1)} className="px-3 py-1.5 text-slate-400 hover:bg-slate-800"><HiMinus className="w-3 h-3" /></button>
                  <span className="px-3 py-1.5 text-sm text-white font-medium">{item.quantity}</span>
                  <button onClick={() => updateQuantity(item.id, item.quantity + 1)} className="px-3 py-1.5 text-slate-400 hover:bg-slate-800"><HiPlus className="w-3 h-3" /></button>
                </div>
              </div>
            </div>
          ))}
        </div>

        <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 h-fit sticky top-24">
          <h3 className="text-lg font-semibold text-white mb-4">Order Summary</h3>
          <div className="space-y-3 mb-6">
            <div className="flex justify-between text-sm"><span className="text-slate-400">Subtotal</span><span className="text-white">₹{Number(subtotal).toLocaleString()}</span></div>
            <div className="flex justify-between text-sm"><span className="text-slate-400">Tax (GST 18%)</span><span className="text-white">₹{(subtotal * 0.18).toFixed(2)}</span></div>
            <div className="flex justify-between text-sm"><span className="text-slate-400">Shipping</span><span className="text-white">{subtotal >= 999 ? 'Free' : '₹49'}</span></div>
            <hr className="border-indigo-500/10" />
            <div className="flex justify-between"><span className="font-semibold text-white">Total</span><span className="font-bold text-xl text-white">₹{(subtotal * 1.18 + (subtotal >= 999 ? 0 : 49)).toFixed(2)}</span></div>
          </div>
          <Link to={isAuthenticated ? "/checkout" : "/login"}
            className="block w-full py-3 text-center bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all shadow-lg shadow-indigo-500/25">
            {isAuthenticated ? 'Proceed to Checkout' : 'Login to Checkout'}
          </Link>
          {subtotal < 999 && <p className="text-xs text-slate-500 mt-3 text-center">Add ₹{(999 - subtotal).toFixed(0)} more for free shipping</p>}
        </div>
      </div>
    </div>
  );
}
