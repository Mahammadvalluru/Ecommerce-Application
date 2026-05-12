import { Link } from 'react-router-dom';
import { HiShoppingBag, HiSparkles, HiShieldCheck, HiTruck } from 'react-icons/hi2';

export default function Home() {
  const features = [
    { icon: <HiShoppingBag className="w-8 h-8" />, title: 'Curated Products', desc: 'Handpicked quality items from trusted sellers' },
    { icon: <HiShieldCheck className="w-8 h-8" />, title: 'Secure Payments', desc: 'Stripe-powered payments with full buyer protection' },
    { icon: <HiTruck className="w-8 h-8" />, title: 'Fast Delivery', desc: 'Free shipping on orders over ₹999' },
    { icon: <HiSparkles className="w-8 h-8" />, title: 'Best Deals', desc: 'Exclusive discounts and coupon codes' },
  ];

  return (
    <div>
      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_top,_var(--tw-gradient-stops))] from-indigo-900/40 via-transparent to-transparent"></div>
        <div className="max-w-7xl mx-auto px-4 py-24 md:py-36 relative">
          <div className="text-center max-w-3xl mx-auto">
            <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-300 text-sm mb-6">
              <HiSparkles className="w-4 h-4" /> New Season Collection is Here
            </div>
            <h1 className="text-5xl md:text-7xl font-bold mb-6">
              <span className="bg-gradient-to-r from-white via-indigo-200 to-purple-300 bg-clip-text text-transparent">
                Shop the Future
              </span>
            </h1>
            <p className="text-lg md:text-xl text-slate-400 mb-10 max-w-2xl mx-auto">
              Discover premium products at unbeatable prices. From electronics to fashion, find everything you need in one place.
            </p>
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Link to="/products" className="px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl text-lg font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all shadow-lg shadow-indigo-500/25 hover:shadow-indigo-500/40 hover:-translate-y-0.5">
                Browse Products
              </Link>
              <Link to="/register" className="px-8 py-4 border border-indigo-500/30 rounded-xl text-lg font-semibold text-slate-300 hover:bg-indigo-500/10 transition-all">
                Create Account
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="max-w-7xl mx-auto px-4 py-20">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {features.map((f, i) => (
            <div key={i} className="group p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 hover:border-indigo-500/30 transition-all hover:-translate-y-1">
              <div className="w-14 h-14 rounded-xl bg-indigo-500/10 flex items-center justify-center text-indigo-400 mb-4 group-hover:bg-indigo-500/20 transition-colors">
                {f.icon}
              </div>
              <h3 className="text-lg font-semibold text-slate-200 mb-2">{f.title}</h3>
              <p className="text-sm text-slate-400">{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* CTA */}
      <section className="max-w-7xl mx-auto px-4 py-20">
        <div className="rounded-3xl bg-gradient-to-r from-indigo-600/20 to-purple-600/20 border border-indigo-500/20 p-12 text-center">
          <h2 className="text-3xl md:text-4xl font-bold text-white mb-4">Ready to Start Shopping?</h2>
          <p className="text-slate-300 mb-8 max-w-lg mx-auto">Join thousands of satisfied customers. Sign up today and get 10% off your first order.</p>
          <Link to="/register" className="inline-block px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl text-lg font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all shadow-lg shadow-indigo-500/25">
            Get Started Free
          </Link>
        </div>
      </section>
    </div>
  );
}
