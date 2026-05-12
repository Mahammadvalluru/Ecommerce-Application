import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { orderApi } from '../services/api';

const statusColors = { PLACED: 'bg-blue-500/20 text-blue-400', CONFIRMED: 'bg-indigo-500/20 text-indigo-400', SHIPPED: 'bg-amber-500/20 text-amber-400', DELIVERED: 'bg-green-500/20 text-green-400', CANCELLED: 'bg-red-500/20 text-red-400', RETURNED: 'bg-slate-500/20 text-slate-400' };

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    orderApi.getMyOrders({ page: 0, size: 20 }).then(res => setOrders(res.data.data?.content || res.data.data || [])).catch(() => {}).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="max-w-4xl mx-auto px-4 py-12"><div className="animate-pulse space-y-4">{[...Array(3)].map((_, i) => <div key={i} className="h-24 bg-slate-800 rounded-2xl"></div>)}</div></div>;

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-white mb-8">My Orders</h1>
      {orders.length === 0 ? (
        <div className="text-center py-20">
          <p className="text-slate-400 text-lg mb-4">No orders yet</p>
          <Link to="/products" className="px-6 py-3 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl font-semibold">Start Shopping</Link>
        </div>
      ) : (
        <div className="space-y-4">
          {orders.map(order => (
            <Link key={order.id} to={`/orders/${order.id}`}
              className="block p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 hover:border-indigo-500/30 transition-all">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                  <p className="font-semibold text-white">#{order.orderNumber}</p>
                  <p className="text-sm text-slate-400 mt-1">{new Date(order.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })} • {order.itemCount} items</p>
                </div>
                <div className="flex items-center gap-4">
                  <span className={`px-3 py-1 rounded-lg text-xs font-semibold ${statusColors[order.status]}`}>{order.status}</span>
                  <span className="font-bold text-white text-lg">₹{Number(order.totalAmount).toLocaleString()}</span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
