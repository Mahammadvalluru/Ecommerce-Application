import { useAuthStore } from '../store/useStore';

export default function Profile() {
  const { user } = useAuthStore();
  if (!user) return null;

  return (
    <div className="max-w-2xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-white mb-8">My Profile</h1>
      <div className="p-8 rounded-2xl bg-slate-900/50 border border-indigo-500/10">
        <div className="flex items-center gap-6 mb-8">
          <div className="w-20 h-20 rounded-full bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center text-3xl font-bold text-white">
            {user.firstName?.[0]}{user.lastName?.[0]}
          </div>
          <div>
            <h2 className="text-2xl font-bold text-white">{user.firstName} {user.lastName}</h2>
            <p className="text-slate-400">{user.email}</p>
            <span className="inline-block mt-1 px-3 py-1 text-xs rounded-full bg-indigo-500/20 text-indigo-300 font-medium">{user.role}</span>
          </div>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div><label className="text-sm text-slate-400">Email</label><p className="text-white mt-1">{user.email}</p></div>
          <div><label className="text-sm text-slate-400">Phone</label><p className="text-white mt-1">{user.phone || 'Not set'}</p></div>
          <div><label className="text-sm text-slate-400">Email Verified</label><p className="mt-1">{user.emailVerified ? <span className="text-green-400">✓ Verified</span> : <span className="text-amber-400">Not verified</span>}</p></div>
          <div><label className="text-sm text-slate-400">Account Type</label><p className="text-white mt-1">{user.role}</p></div>
        </div>
      </div>
    </div>
  );
}
