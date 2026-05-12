import { useState, useEffect } from 'react';
import { adminApi } from '../../services/api';
import toast from 'react-hot-toast';

export default function AdminCoupons() {
  const [coupons, setCoupons] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ code: '', description: '', discountType: 'PERCENTAGE', discountValue: '', minOrderAmount: '', maxDiscountAmount: '', usageLimit: '', expiryDate: '' });

  useEffect(() => { fetchCoupons(); }, []);
  const fetchCoupons = async () => {
    try { const res = await adminApi.coupons(); setCoupons(res.data.data || []); } catch {}
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await adminApi.createCoupon({ ...form, discountValue: Number(form.discountValue), minOrderAmount: form.minOrderAmount ? Number(form.minOrderAmount) : 0, maxDiscountAmount: form.maxDiscountAmount ? Number(form.maxDiscountAmount) : null, usageLimit: form.usageLimit ? Number(form.usageLimit) : null });
      toast.success('Coupon created');
      setShowForm(false);
      setForm({ code: '', description: '', discountType: 'PERCENTAGE', discountValue: '', minOrderAmount: '', maxDiscountAmount: '', usageLimit: '', expiryDate: '' });
      fetchCoupons();
    } catch (err) { toast.error(err.response?.data?.message || 'Failed'); }
  };

  const handleDelete = async (id) => {
    try { await adminApi.deleteCoupon(id); toast.success('Coupon deactivated'); fetchCoupons(); }
    catch { toast.error('Failed'); }
  };

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-white">Manage Coupons</h1>
        <button onClick={() => setShowForm(!showForm)} className="px-4 py-2 text-sm bg-indigo-600 rounded-lg hover:bg-indigo-500">+ New Coupon</button>
      </div>

      {showForm && (
        <form onSubmit={handleCreate} className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 mb-6 grid grid-cols-1 sm:grid-cols-2 gap-4">
          <input placeholder="Code (e.g. SAVE20)" required value={form.code} onChange={e => setForm({...form, code: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 uppercase" />
          <select value={form.discountType} onChange={e => setForm({...form, discountType: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white focus:outline-none focus:border-indigo-500">
            <option value="PERCENTAGE">Percentage</option>
            <option value="FIXED">Fixed Amount</option>
          </select>
          <input type="number" placeholder="Discount Value" required value={form.discountValue} onChange={e => setForm({...form, discountValue: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500" />
          <input type="number" placeholder="Min Order Amount" value={form.minOrderAmount} onChange={e => setForm({...form, minOrderAmount: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500" />
          <input type="number" placeholder="Max Discount (for %)" value={form.maxDiscountAmount} onChange={e => setForm({...form, maxDiscountAmount: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500" />
          <input type="number" placeholder="Usage Limit" value={form.usageLimit} onChange={e => setForm({...form, usageLimit: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500" />
          <input type="datetime-local" required value={form.expiryDate} onChange={e => setForm({...form, expiryDate: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white focus:outline-none focus:border-indigo-500" />
          <input placeholder="Description (optional)" value={form.description} onChange={e => setForm({...form, description: e.target.value})}
            className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500" />
          <button type="submit" className="sm:col-span-2 py-3 bg-indigo-600 rounded-xl font-medium hover:bg-indigo-500">Create Coupon</button>
        </form>
      )}

      <div className="overflow-x-auto rounded-2xl border border-indigo-500/10">
        <table className="w-full text-sm">
          <thead><tr className="bg-slate-900/80"><th className="px-4 py-3 text-left text-slate-400">Code</th><th className="px-4 py-3 text-left text-slate-400">Type</th><th className="px-4 py-3 text-left text-slate-400">Value</th><th className="px-4 py-3 text-left text-slate-400">Used</th><th className="px-4 py-3 text-left text-slate-400">Expires</th><th className="px-4 py-3 text-left text-slate-400">Status</th><th className="px-4 py-3 text-left text-slate-400">Actions</th></tr></thead>
          <tbody>
            {coupons.map(c => (
              <tr key={c.id} className="border-t border-indigo-500/5 hover:bg-slate-900/30">
                <td className="px-4 py-3 text-white font-mono font-semibold">{c.code}</td>
                <td className="px-4 py-3 text-slate-300">{c.discountType}</td>
                <td className="px-4 py-3 text-white">{c.discountType === 'PERCENTAGE' ? `${c.discountValue}%` : `₹${c.discountValue}`}</td>
                <td className="px-4 py-3 text-slate-300">{c.usedCount}{c.usageLimit ? `/${c.usageLimit}` : ''}</td>
                <td className="px-4 py-3 text-slate-400">{new Date(c.expiryDate).toLocaleDateString()}</td>
                <td className="px-4 py-3"><span className={`px-2 py-1 rounded-lg text-xs font-semibold ${c.active ? 'bg-green-500/20 text-green-400' : 'bg-red-500/20 text-red-400'}`}>{c.active ? 'Active' : 'Inactive'}</span></td>
                <td className="px-4 py-3">
                  {c.active && <button onClick={() => handleDelete(c.id)} className="px-3 py-1 text-xs border border-red-500/30 text-red-400 rounded-lg hover:bg-red-500/10">Deactivate</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
