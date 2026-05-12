import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../store/useStore';
import toast from 'react-hot-toast';

export default function Register() {
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '', phone: '' });
  const [loading, setLoading] = useState(false);
  const { register } = useAuthStore();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await register(form);
      toast.success('Account created! Check your email to verify.');
      navigate('/');
    } catch (err) {
      toast.error(err.response?.data?.message || err.response?.data?.errors?.[0] || 'Registration failed');
    } finally { setLoading(false); }
  };

  const fields = [
    { name: 'firstName', label: 'First Name', type: 'text', placeholder: 'John', half: true },
    { name: 'lastName', label: 'Last Name', type: 'text', placeholder: 'Doe', half: true },
    { name: 'email', label: 'Email', type: 'email', placeholder: 'you@example.com' },
    { name: 'phone', label: 'Phone (optional)', type: 'tel', placeholder: '+91 98765 43210', required: false },
    { name: 'password', label: 'Password', type: 'password', placeholder: '••••••••' },
  ];

  return (
    <div className="min-h-[80vh] flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold bg-gradient-to-r from-indigo-400 to-purple-400 bg-clip-text text-transparent">Create Account</h1>
          <p className="text-slate-400 mt-2">Join ShopVerse today</p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-4 p-8 rounded-2xl bg-slate-900/50 border border-indigo-500/10 backdrop-blur-sm">
          <div className="grid grid-cols-2 gap-4">
            {fields.filter(f => f.half).map(f => (
              <div key={f.name}>
                <label className="block text-sm font-medium text-slate-300 mb-1.5">{f.label}</label>
                <input type={f.type} required value={form[f.name]} onChange={e => setForm({...form, [f.name]: e.target.value})}
                  className="w-full px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 transition-all"
                  placeholder={f.placeholder} />
              </div>
            ))}
          </div>
          {fields.filter(f => !f.half).map(f => (
            <div key={f.name}>
              <label className="block text-sm font-medium text-slate-300 mb-1.5">{f.label}</label>
              <input type={f.type} required={f.required !== false} value={form[f.name]} onChange={e => setForm({...form, [f.name]: e.target.value})}
                className="w-full px-4 py-3 rounded-xl bg-slate-800/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 transition-all"
                placeholder={f.placeholder} />
            </div>
          ))}
          <p className="text-xs text-slate-500">Password must contain uppercase, lowercase, digit, and special character (min 8 chars)</p>
          <button type="submit" disabled={loading}
            className="w-full py-3 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all disabled:opacity-50 shadow-lg shadow-indigo-500/25">
            {loading ? 'Creating account...' : 'Create Account'}
          </button>
          <p className="text-center text-sm text-slate-400">
            Already have an account? <Link to="/login" className="text-indigo-400 hover:text-indigo-300 font-medium">Sign in</Link>
          </p>
        </form>
      </div>
    </div>
  );
}
