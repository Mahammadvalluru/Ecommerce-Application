import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { adminApi } from '../../services/api';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { HiCurrencyRupee, HiShoppingBag, HiUsers, HiExclamationTriangle } from 'react-icons/hi2';

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [statsRes, reportRes] = await Promise.all([
          adminApi.dashboard(),
          adminApi.salesReport(new Date(Date.now() - 30 * 86400000).toISOString().split('T')[0], new Date().toISOString().split('T')[0])
        ]);
        setStats(statsRes.data.data);
        setReport(reportRes.data.data);
      } catch {} finally { setLoading(false); }
    };
    fetchData();
  }, []);

  if (loading) return <div className="max-w-7xl mx-auto px-4 py-12"><div className="animate-pulse grid grid-cols-4 gap-6">{[...Array(4)].map((_, i) => <div key={i} className="h-32 bg-slate-800 rounded-2xl"></div>)}</div></div>;

  const statCards = [
    { icon: <HiCurrencyRupee className="w-7 h-7" />, label: 'Total Revenue', value: `₹${Number(stats?.totalRevenue || 0).toLocaleString()}`, color: 'from-green-500/20 to-emerald-500/20 border-green-500/20', textColor: 'text-green-400' },
    { icon: <HiShoppingBag className="w-7 h-7" />, label: 'Total Orders', value: stats?.totalOrders || 0, color: 'from-indigo-500/20 to-blue-500/20 border-indigo-500/20', textColor: 'text-indigo-400' },
    { icon: <HiShoppingBag className="w-7 h-7" />, label: 'Orders Today', value: stats?.ordersToday || 0, color: 'from-amber-500/20 to-orange-500/20 border-amber-500/20', textColor: 'text-amber-400' },
    { icon: <HiUsers className="w-7 h-7" />, label: 'New Users Today', value: stats?.newUsersToday || 0, color: 'from-purple-500/20 to-pink-500/20 border-purple-500/20', textColor: 'text-purple-400' },
  ];

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-8">
        <h1 className="text-3xl font-bold text-white">Admin Dashboard</h1>
        <div className="flex gap-3">
          <Link to="/admin/orders" className="px-4 py-2 text-sm border border-indigo-500/30 rounded-lg text-indigo-300 hover:bg-indigo-500/10">Orders</Link>
          <Link to="/admin/products" className="px-4 py-2 text-sm border border-indigo-500/30 rounded-lg text-indigo-300 hover:bg-indigo-500/10">Products</Link>
          <Link to="/admin/coupons" className="px-4 py-2 text-sm border border-indigo-500/30 rounded-lg text-indigo-300 hover:bg-indigo-500/10">Coupons</Link>
        </div>
      </div>

      {/* Stat Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        {statCards.map((s, i) => (
          <div key={i} className={`p-6 rounded-2xl bg-gradient-to-br ${s.color} border`}>
            <div className={`${s.textColor} mb-3`}>{s.icon}</div>
            <p className="text-sm text-slate-400">{s.label}</p>
            <p className="text-2xl font-bold text-white mt-1">{s.value}</p>
          </div>
        ))}
      </div>

      {/* Revenue Chart */}
      <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 mb-8">
        <h2 className="text-lg font-semibold text-white mb-6">Revenue (Last 30 Days)</h2>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={report?.revenueByDate || []}>
              <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
              <XAxis dataKey="date" tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <YAxis tick={{ fill: '#94a3b8', fontSize: 12 }} />
              <Tooltip contentStyle={{ background: '#1e1b4b', border: '1px solid rgba(99,102,241,0.2)', borderRadius: '12px', color: '#e0e7ff' }} />
              <Line type="monotone" dataKey="revenue" stroke="#6366f1" strokeWidth={2} dot={false} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Low Stock & Top Products */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
          <h2 className="text-lg font-semibold text-white mb-4 flex items-center gap-2"><HiExclamationTriangle className="text-amber-400" /> Low Stock Alerts</h2>
          {stats?.lowStockAlerts?.length > 0 ? (
            <div className="space-y-2">
              {stats.lowStockAlerts.map(a => (
                <div key={a.productId} className="flex justify-between items-center py-2 border-b border-indigo-500/5">
                  <span className="text-slate-300 text-sm">{a.productName}</span>
                  <span className="px-2 py-1 bg-red-500/20 text-red-400 text-xs rounded-lg font-semibold">{a.stockQuantity} left</span>
                </div>
              ))}
            </div>
          ) : <p className="text-slate-500 text-sm">All products well stocked</p>}
        </div>

        <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
          <h2 className="text-lg font-semibold text-white mb-4">Top Selling Products</h2>
          {report?.topProducts?.length > 0 ? (
            <div className="space-y-2">
              {report.topProducts.slice(0, 5).map((p, i) => (
                <div key={i} className="flex justify-between items-center py-2 border-b border-indigo-500/5">
                  <span className="text-slate-300 text-sm">{p.productName}</span>
                  <span className="text-slate-400 text-sm">{p.totalQuantity} sold • ₹{Number(p.totalRevenue).toLocaleString()}</span>
                </div>
              ))}
            </div>
          ) : <p className="text-slate-500 text-sm">No sales data yet</p>}
        </div>
      </div>
    </div>
  );
}
