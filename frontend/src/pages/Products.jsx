import { useState, useEffect } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { productApi, categoryApi } from '../services/api';
import { HiStar, HiSearch, HiAdjustments } from 'react-icons/hi';

export default function Products() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [page, setPage] = useState({ totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [filtersOpen, setFiltersOpen] = useState(false);

  const [filters, setFilters] = useState({
    search: searchParams.get('search') || '',
    categoryId: searchParams.get('categoryId') || '',
    minPrice: searchParams.get('minPrice') || '',
    maxPrice: searchParams.get('maxPrice') || '',
    inStock: searchParams.get('inStock') === 'true',
    sort: searchParams.get('sort') || 'newest',
    page: parseInt(searchParams.get('page') || '0'),
  });

  useEffect(() => {
    categoryApi.getAll().then(res => setCategories(res.data.data)).catch(() => {});
  }, []);

  useEffect(() => {
    fetchProducts();
  }, [filters]);

  const fetchProducts = async () => {
    setLoading(true);
    try {
      const params = {};
      if (filters.search) params.search = filters.search;
      if (filters.categoryId) params.categoryId = filters.categoryId;
      if (filters.minPrice) params.minPrice = filters.minPrice;
      if (filters.maxPrice) params.maxPrice = filters.maxPrice;
      if (filters.inStock) params.inStock = true;
      params.sort = filters.sort;
      params.page = filters.page;
      params.size = 12;

      const res = await productApi.getAll(params);
      setProducts(res.data.data);
      if (res.data.page) setPage(res.data.page);
    } catch {} finally { setLoading(false); }
  };

  const sortOptions = [
    { value: 'newest', label: 'Newest' },
    { value: 'price_asc', label: 'Price: Low to High' },
    { value: 'price_desc', label: 'Price: High to Low' },
    { value: 'popularity', label: 'Popularity' },
    { value: 'rating', label: 'Rating' },
  ];

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="flex flex-col md:flex-row gap-8">
        {/* Filters sidebar */}
        <aside className={`md:w-64 flex-shrink-0 ${filtersOpen ? 'block' : 'hidden md:block'}`}>
          <div className="p-6 rounded-2xl bg-slate-900/50 border border-indigo-500/10 space-y-6 sticky top-24">
            <h3 className="text-lg font-semibold text-slate-200">Filters</h3>
            <div>
              <label className="text-sm text-slate-400 mb-2 block">Category</label>
              <select value={filters.categoryId} onChange={e => setFilters({...filters, categoryId: e.target.value, page: 0})}
                className="w-full px-3 py-2 rounded-lg bg-slate-800 border border-indigo-500/20 text-white text-sm focus:outline-none focus:border-indigo-500">
                <option value="">All Categories</option>
                {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
            <div>
              <label className="text-sm text-slate-400 mb-2 block">Price Range</label>
              <div className="flex gap-2">
                <input type="number" placeholder="Min" value={filters.minPrice} onChange={e => setFilters({...filters, minPrice: e.target.value, page: 0})}
                  className="w-1/2 px-3 py-2 rounded-lg bg-slate-800 border border-indigo-500/20 text-white text-sm focus:outline-none focus:border-indigo-500" />
                <input type="number" placeholder="Max" value={filters.maxPrice} onChange={e => setFilters({...filters, maxPrice: e.target.value, page: 0})}
                  className="w-1/2 px-3 py-2 rounded-lg bg-slate-800 border border-indigo-500/20 text-white text-sm focus:outline-none focus:border-indigo-500" />
              </div>
            </div>
            <label className="flex items-center gap-2 text-sm text-slate-300 cursor-pointer">
              <input type="checkbox" checked={filters.inStock} onChange={e => setFilters({...filters, inStock: e.target.checked, page: 0})}
                className="rounded border-indigo-500/30 bg-slate-800 text-indigo-500 focus:ring-indigo-500" />
              In Stock Only
            </label>
            <button onClick={() => setFilters({ search: '', categoryId: '', minPrice: '', maxPrice: '', inStock: false, sort: 'newest', page: 0 })}
              className="w-full py-2 text-sm text-indigo-400 hover:text-indigo-300 border border-indigo-500/20 rounded-lg hover:bg-indigo-500/10 transition-all">
              Clear Filters
            </button>
          </div>
        </aside>

        {/* Main content */}
        <div className="flex-1">
          <div className="flex flex-col sm:flex-row gap-4 mb-6 items-center justify-between">
            <div className="relative flex-1 max-w-md">
              <HiSearch className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400" />
              <input type="text" placeholder="Search products..." value={filters.search}
                onChange={e => setFilters({...filters, search: e.target.value, page: 0})}
                className="w-full pl-10 pr-4 py-3 rounded-xl bg-slate-900/50 border border-indigo-500/20 text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 transition-all" />
            </div>
            <div className="flex items-center gap-3">
              <button onClick={() => setFiltersOpen(!filtersOpen)} className="md:hidden p-2 rounded-lg bg-slate-800 border border-indigo-500/20 text-slate-300">
                <HiAdjustments className="w-5 h-5" />
              </button>
              <select value={filters.sort} onChange={e => setFilters({...filters, sort: e.target.value, page: 0})}
                className="px-4 py-3 rounded-xl bg-slate-900/50 border border-indigo-500/20 text-white text-sm focus:outline-none focus:border-indigo-500">
                {sortOptions.map(o => <option key={o.value} value={o.value}>{o.label}</option>)}
              </select>
            </div>
          </div>

          {loading ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
              {[...Array(6)].map((_, i) => (
                <div key={i} className="animate-pulse rounded-2xl bg-slate-900/50 border border-indigo-500/10 overflow-hidden">
                  <div className="h-56 bg-slate-800"></div>
                  <div className="p-4 space-y-3">
                    <div className="h-4 bg-slate-800 rounded w-3/4"></div>
                    <div className="h-4 bg-slate-800 rounded w-1/2"></div>
                  </div>
                </div>
              ))}
            </div>
          ) : products.length === 0 ? (
            <div className="text-center py-20">
              <p className="text-slate-400 text-lg">No products found</p>
              <p className="text-slate-500 text-sm mt-2">Try adjusting your search or filters</p>
            </div>
          ) : (
            <>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
                {products.map(p => (
                  <Link key={p.id} to={`/products/${p.slug}`}
                    className="group rounded-2xl bg-slate-900/50 border border-indigo-500/10 overflow-hidden hover:border-indigo-500/30 transition-all hover:-translate-y-1 hover:shadow-xl hover:shadow-indigo-500/5">
                    <div className="h-56 bg-slate-800 overflow-hidden">
                      {p.primaryImage ? (
                        <img src={p.primaryImage} alt={p.name} className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" />
                      ) : (
                        <div className="w-full h-full flex items-center justify-center text-slate-600">
                          <HiSearch className="w-12 h-12" />
                        </div>
                      )}
                      {p.discountPercent > 0 && (
                        <span className="absolute top-3 left-3 px-2 py-1 bg-red-500 text-white text-xs rounded-lg font-semibold">
                          -{p.discountPercent}%
                        </span>
                      )}
                    </div>
                    <div className="p-4">
                      <p className="text-xs text-indigo-400 mb-1">{p.categoryName || 'Uncategorized'}</p>
                      <h3 className="font-semibold text-slate-200 mb-2 line-clamp-2 group-hover:text-indigo-300 transition-colors">{p.name}</h3>
                      <div className="flex items-center gap-2 mb-2">
                        <div className="flex items-center gap-1">
                          <HiStar className="w-4 h-4 text-amber-400" />
                          <span className="text-sm text-slate-400">{Number(p.averageRating).toFixed(1)}</span>
                        </div>
                        <span className="text-xs text-slate-500">({p.reviewCount})</span>
                      </div>
                      <div className="flex items-baseline gap-2">
                        <span className="text-lg font-bold text-white">₹{Number(p.effectivePrice).toLocaleString()}</span>
                        {p.discountPercent > 0 && (
                          <span className="text-sm text-slate-500 line-through">₹{Number(p.price).toLocaleString()}</span>
                        )}
                      </div>
                      {p.stockQuantity === 0 && <p className="text-xs text-red-400 mt-1">Out of Stock</p>}
                    </div>
                  </Link>
                ))}
              </div>

              {page.totalPages > 1 && (
                <div className="flex justify-center gap-2 mt-8">
                  {[...Array(page.totalPages)].map((_, i) => (
                    <button key={i} onClick={() => setFilters({...filters, page: i})}
                      className={`w-10 h-10 rounded-lg text-sm font-medium transition-all ${filters.page === i ? 'bg-indigo-600 text-white' : 'bg-slate-800 text-slate-400 hover:bg-slate-700'}`}>
                      {i + 1}
                    </button>
                  ))}
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
