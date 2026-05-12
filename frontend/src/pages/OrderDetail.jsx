import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { orderApi } from '../services/api';
import toast from 'react-hot-toast';

const statusColors = { PLACED: 'bg-blue-500/20 text-blue-400', CONFIRMED: 'bg-indigo-500/20 text-indigo-400', SHIPPED: 'bg-amber-500/20 text-amber-400', DELIVERED: 'bg-green-500/20 text-green-400', CANCELLED: 'bg-red-500/20 text-red-400', RETURNED: 'bg-slate-500/20 text-slate-400' };
const statusSteps = ['PLACED', 'CONFIRMED', 'SHIPPED', 'DELIVERED'];

export default function OrderDetail() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    orderApi.getById(id).then(res => setOrder(res.data.data)).catch(() => {}).finally(() => setLoading(false));
  }, [id]);

  const handleCancel = async () => {
    if (!confirm('Are you sure you want to cancel this order?')) return;
    try {
      const res = await orderApi.cancel(id, 'Customer requested cancellation');
      setOrder(res.data.data);
      toast.success('Order cancelled');
    } catch (err) { toast.error(err.response?.data?.message || 'Failed to cancel'); }
  };

  const handleDownloadInvoice = async () => {
    try {
      const res = await orderApi.downloadInvoice(id);
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.download = `invoice-${order.orderNumber}.pdf`;
      link.click();
    } catch { toast.error('Failed to download invoice'); }
  };

  if (loading) return <div className="max-w-4xl mx-auto px-4 py-12"><div className="animate-pulse"><div className="h-96 bg-slate-800 rounded-2xl"></div></div></div>;
  if (!order) return <div className="text-center py-20 text-slate-400">Order not found</div>;

  const activeStep = statusSteps.indexOf(order.status);

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-white">Order #{order.orderNumber}</h1>
          <p className="text-slate-400 mt-1">{new Date(order.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'long', year: 'numeric', hour: '2-digit', minute: '2-digit' })}</p>
        </div>
        <span className={`px-4 py-2 rounded-xl text-sm font-semibold ${statusColors[order.status]}`}>{order.status}</span>
      </div>

      {/* Status Tracker */}
      {!['CANCELLED', 'RETURNED'].includes(order.status) && (
        <div className="mb-8 p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
          <div className="flex items-center justify-between relative">
            <div className="absolute top-4 left-0 right-0 h-0.5 bg-slate-700"></div>
            <div className="absolute top-4 left-0 h-0.5 bg-indigo-500 transition-all" style={{ width: `${(activeStep / (statusSteps.length - 1)) * 100}%` }}></div>
            {statusSteps.map((s, i) => (
              <div key={s} className="relative flex flex-col items-center z-10">
                <div className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold ${i <= activeStep ? 'bg-indigo-500 text-white' : 'bg-slate-700 text-slate-400'}`}>{i + 1}</div>
                <span className="text-xs text-slate-400 mt-2">{s}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Items */}
      <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 mb-6">
        <h2 className="text-lg font-semibold text-white mb-4">Items</h2>
        <div className="space-y-3">
          {order.items?.map(item => (
            <div key={item.id} className="flex justify-between items-center py-3 border-b border-indigo-500/5 last:border-0">
              <div>
                <p className="text-slate-200 font-medium">{item.productName}</p>
                {item.variantInfo && <p className="text-xs text-slate-500">{item.variantInfo}</p>}
                <p className="text-sm text-slate-400">Qty: {item.quantity} × ₹{Number(item.unitPrice).toLocaleString()}</p>
              </div>
              <span className="font-semibold text-white">₹{Number(item.totalPrice).toLocaleString()}</span>
            </div>
          ))}
        </div>
      </div>

      {/* Summary */}
      <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 mb-6">
        <h2 className="text-lg font-semibold text-white mb-4">Price Summary</h2>
        <div className="space-y-2">
          <div className="flex justify-between text-sm"><span className="text-slate-400">Subtotal</span><span className="text-white">₹{Number(order.subtotal).toLocaleString()}</span></div>
          {order.discountAmount > 0 && <div className="flex justify-between text-sm"><span className="text-slate-400">Discount {order.couponCode && `(${order.couponCode})`}</span><span className="text-green-400">-₹{Number(order.discountAmount).toLocaleString()}</span></div>}
          <div className="flex justify-between text-sm"><span className="text-slate-400">Tax (GST 18%)</span><span className="text-white">₹{Number(order.taxAmount).toLocaleString()}</span></div>
          <div className="flex justify-between text-sm"><span className="text-slate-400">Shipping</span><span className="text-white">₹{Number(order.shippingFee).toLocaleString()}</span></div>
          <hr className="border-indigo-500/10" />
          <div className="flex justify-between"><span className="font-semibold text-white">Total</span><span className="text-xl font-bold text-white">₹{Number(order.totalAmount).toLocaleString()}</span></div>
        </div>
      </div>

      {/* Actions */}
      <div className="flex gap-4">
        <button onClick={handleDownloadInvoice} className="px-6 py-3 border border-indigo-500/30 rounded-xl text-indigo-300 hover:bg-indigo-500/10 transition-all font-medium">Download Invoice</button>
        {order.status === 'PLACED' && (
          <button onClick={handleCancel} className="px-6 py-3 border border-red-500/30 rounded-xl text-red-400 hover:bg-red-500/10 transition-all font-medium">Cancel Order</button>
        )}
      </div>
    </div>
  );
}
