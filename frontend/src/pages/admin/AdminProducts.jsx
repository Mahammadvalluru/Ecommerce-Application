import { useState, useEffect } from 'react';
import { productApi } from '../../services/api';
import { adminApi } from '../../services/api';
import toast from 'react-hot-toast';

export default function AdminProducts() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => { fetchProducts(); }, []);
  const fetchProducts = async () => {
    try {
      const res = await productApi.getAll({ page: 0, size: 50 });
      setProducts(res.data.data || []);
    } catch {} finally { setLoading(false); }
  };

  const handleExport = async () => {
    try {
      const res = await adminApi.exportProducts();
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url; link.download = 'products.csv'; link.click();
      toast.success('CSV downloaded');
    } catch { toast.error('Export failed'); }
  };

  const handleDelete = async (id) => {
    if (!confirm('Delete this product?')) return;
    try { await productApi.delete(id); toast.success('Deleted'); fetchProducts(); }
    catch { toast.error('Delete failed'); }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-white">Manage Products</h1>
        <button onClick={handleExport} className="px-4 py-2 text-sm border border-indigo-500/30 rounded-lg text-indigo-300 hover:bg-indigo-500/10">Export CSV</button>
      </div>
      <div className="overflow-x-auto rounded-2xl border border-indigo-500/10">
        <table className="w-full text-sm">
          <thead><tr className="bg-slate-900/80"><th className="px-4 py-3 text-left text-slate-400">Product</th><th className="px-4 py-3 text-left text-slate-400">Price</th><th className="px-4 py-3 text-left text-slate-400">Stock</th><th className="px-4 py-3 text-left text-slate-400">Rating</th><th className="px-4 py-3 text-left text-slate-400">Sold</th><th className="px-4 py-3 text-left text-slate-400">Actions</th></tr></thead>
          <tbody>
            {products.map(p => (
              <tr key={p.id} className="border-t border-indigo-500/5 hover:bg-slate-900/30">
                <td className="px-4 py-3">
                  <div className="flex items-center gap-3">
                    {p.primaryImage && <img src={p.primaryImage} className="w-10 h-10 rounded-lg object-cover" />}
                    <span className="text-slate-200 font-medium">{p.name}</span>
                  </div>
                </td>
                <td className="px-4 py-3 text-white">₹{Number(p.effectivePrice).toLocaleString()}{p.discountPercent > 0 && <span className="text-green-400 text-xs ml-1">-{p.discountPercent}%</span>}</td>
                <td className="px-4 py-3"><span className={p.stockQuantity <= 10 ? 'text-red-400 font-semibold' : 'text-slate-300'}>{p.stockQuantity}</span></td>
                <td className="px-4 py-3 text-slate-300">⭐ {Number(p.averageRating).toFixed(1)} ({p.reviewCount})</td>
                <td className="px-4 py-3 text-slate-300">{p.totalSold || 0}</td>
                <td className="px-4 py-3">
                  <button onClick={() => handleDelete(p.id)} className="px-3 py-1 text-xs border border-red-500/30 text-red-400 rounded-lg hover:bg-red-500/10">Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
