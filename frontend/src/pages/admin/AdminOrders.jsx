import { useState, useEffect } from 'react';
import { adminApi } from '../../services/api';
import toast from 'react-hot-toast';

const statusColors = { PLACED: 'bg-blue-500/20 text-blue-400', CONFIRMED: 'bg-indigo-500/20 text-indigo-400', SHIPPED: 'bg-amber-500/20 text-amber-400', DELIVERED: 'bg-green-500/20 text-green-400', CANCELLED: 'bg-red-500/20 text-red-400', RETURNED: 'bg-slate-500/20 text-slate-400' };
const statuses = ['PLACED', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURNED'];

export default function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [filter, setFilter] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => { fetchOrders(); }, [filter]);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const res = await adminApi.orders({ status: filter || undefined, page: 0, size: 50 });
      setOrders(res.data.data?.content || res.data.data || []);
    } catch {} finally { setLoading(false); }
  };

  const handleStatusUpdate = async (id, newStatus) => {
    try {
      await adminApi.updateOrderStatus(id, { status: newStatus });
      toast.success(`Order updated to ${newStatus}`);
      fetchOrders();
    } catch (err) { toast.error(err.response?.data?.message || 'Update failed'); }
  };

  const handleExport = async () => {
    try {
      const res = await adminApi.exportOrders();
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url; link.download = 'orders.csv'; link.click();
      toast.success('CSV downloaded');
    } catch { toast.error('Export failed'); }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-white">Manage Orders</h1>
        <button onClick={handleExport} className="px-4 py-2 text-sm border border-indigo-500/30 rounded-lg text-indigo-300 hover:bg-indigo-500/10">Export CSV</button>
      </div>
      <div className="flex gap-2 mb-6 flex-wrap">
        <button onClick={() => setFilter('')} className={`px-4 py-2 rounded-lg text-sm transition-all ${!filter ? 'bg-indigo-600 text-white' : 'bg-slate-800 text-slate-400 hover:bg-slate-700'}`}>All</button>
        {statuses.map(s => (
          <button key={s} onClick={() => setFilter(s)} className={`px-4 py-2 rounded-lg text-sm transition-all ${filter === s ? 'bg-indigo-600 text-white' : 'bg-slate-800 text-slate-400 hover:bg-slate-700'}`}>{s}</button>
        ))}
      </div>
      <div className="overflow-x-auto rounded-2xl border border-indigo-500/10">
        <table className="w-full text-sm">
          <thead><tr className="bg-slate-900/80"><th className="px-4 py-3 text-left text-slate-400">Order #</th><th className="px-4 py-3 text-left text-slate-400">Date</th><th className="px-4 py-3 text-left text-slate-400">Status</th><th className="px-4 py-3 text-left text-slate-400">Total</th><th className="px-4 py-3 text-left text-slate-400">Actions</th></tr></thead>
          <tbody>
            {orders.map(o => (
              <tr key={o.id} className="border-t border-indigo-500/5 hover:bg-slate-900/30">
                <td className="px-4 py-3 text-slate-200 font-medium">{o.orderNumber}</td>
                <td className="px-4 py-3 text-slate-400">{new Date(o.createdAt).toLocaleDateString()}</td>
                <td className="px-4 py-3"><span className={`px-2 py-1 rounded-lg text-xs font-semibold ${statusColors[o.status]}`}>{o.status}</span></td>
                <td className="px-4 py-3 text-white font-semibold">₹{Number(o.totalAmount).toLocaleString()}</td>
                <td className="px-4 py-3">
                  <select value={o.status} onChange={e => handleStatusUpdate(o.id, e.target.value)}
                    className="px-2 py-1 rounded bg-slate-800 border border-indigo-500/20 text-white text-xs focus:outline-none">
                    {statuses.map(s => <option key={s} value={s}>{s}</option>)}
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
