import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { addressApi, orderApi } from '../services/api';
import toast from 'react-hot-toast';

export default function Checkout() {
  const [addresses, setAddresses] = useState([]);
  const [selectedAddress, setSelectedAddress] = useState(null);
  const [couponCode, setCouponCode] = useState('');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [showAddressForm, setShowAddressForm] = useState(false);
  const [newAddress, setNewAddress] = useState({ fullName: '', phone: '', addressLine1: '', addressLine2: '', city: '', state: '', postalCode: '', country: 'India', isDefault: false });
  const navigate = useNavigate();

  useEffect(() => {
    addressApi.getAll().then(res => {
      const addrs = res.data.data;
      setAddresses(addrs);
      const def = addrs.find(a => a.isDefault);
      if (def) setSelectedAddress(def.id);
      else if (addrs.length > 0) setSelectedAddress(addrs[0].id);
    }).catch(() => {});
  }, []);

  const handleAddAddress = async (e) => {
    e.preventDefault();
    try {
      const res = await addressApi.create(newAddress);
      setAddresses([...addresses, res.data.data]);
      setSelectedAddress(res.data.data.id);
      setShowAddressForm(false);
      toast.success('Address saved');
    } catch (err) { toast.error(err.response?.data?.message || 'Failed to save address'); }
  };

  const handlePlaceOrder = async () => {
    if (!selectedAddress) { toast.error('Please select a shipping address'); return; }
    setLoading(true);
    try {
      const res = await orderApi.place({ addressId: selectedAddress, couponCode: couponCode || null, notes });
      toast.success('Order placed successfully!');
      navigate(`/orders/${res.data.data.id}`);
    } catch (err) { toast.error(err.response?.data?.message || 'Failed to place order'); }
    finally { setLoading(false); }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-white mb-8">Checkout</h1>
      <div className="space-y-8">
        {/* Shipping Address */}
        <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
          <h2 className="text-lg font-semibold text-white mb-4">Shipping Address</h2>
          {addresses.length > 0 ? (
            <div className="space-y-3">
              {addresses.map(a => (
                <label key={a.id} className={`flex items-start gap-3 p-4 rounded-xl border cursor-pointer transition-all ${selectedAddress === a.id ? 'border-indigo-500 bg-indigo-500/5' : 'border-indigo-500/10 hover:border-indigo-500/30'}`}>
                  <input type="radio" name="address" checked={selectedAddress === a.id} onChange={() => setSelectedAddress(a.id)} className="mt-1 text-indigo-500" />
                  <div>
                    <p className="font-medium text-slate-200">{a.fullName} {a.label && <span className="text-xs text-indigo-400 ml-2">{a.label}</span>}</p>
                    <p className="text-sm text-slate-400">{a.addressLine1}{a.addressLine2 && `, ${a.addressLine2}`}, {a.city}, {a.state} - {a.postalCode}</p>
                    <p className="text-sm text-slate-500">{a.phone}</p>
                  </div>
                </label>
              ))}
            </div>
          ) : <p className="text-slate-400">No saved addresses. Add one below.</p>}
          <button onClick={() => setShowAddressForm(!showAddressForm)} className="mt-4 text-sm text-indigo-400 hover:text-indigo-300">+ Add New Address</button>
          {showAddressForm && (
            <form onSubmit={handleAddAddress} className="mt-4 grid grid-cols-1 sm:grid-cols-2 gap-4">
              {['fullName', 'phone', 'addressLine1', 'addressLine2', 'city', 'state', 'postalCode'].map(f => (
                <input key={f} type="text" placeholder={f.replace(/([A-Z])/g, ' $1').trim()} required={f !== 'addressLine2'}
                  value={newAddress[f]} onChange={e => setNewAddress({...newAddress, [f]: e.target.value})}
                  className="px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 text-sm" />
              ))}
              <button type="submit" className="sm:col-span-2 py-3 bg-indigo-600 rounded-xl font-medium hover:bg-indigo-500 transition-colors">Save Address</button>
            </form>
          )}
        </div>

        {/* Coupon */}
        <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
          <h2 className="text-lg font-semibold text-white mb-4">Coupon Code</h2>
          <div className="flex gap-3">
            <input type="text" placeholder="Enter coupon code" value={couponCode} onChange={e => setCouponCode(e.target.value)}
              className="flex-1 px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500" />
          </div>
        </div>

        {/* Notes */}
        <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
          <h2 className="text-lg font-semibold text-white mb-4">Order Notes (optional)</h2>
          <textarea rows={3} placeholder="Any special instructions..." value={notes} onChange={e => setNotes(e.target.value)}
            className="w-full px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 resize-none" />
        </div>

        <button onClick={handlePlaceOrder} disabled={loading || !selectedAddress}
          className="w-full py-4 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl text-lg font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all disabled:opacity-50 shadow-lg shadow-indigo-500/25">
          {loading ? 'Placing Order...' : 'Place Order'}
        </button>
      </div>
    </div>
  );
}
