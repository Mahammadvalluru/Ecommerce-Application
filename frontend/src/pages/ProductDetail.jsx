import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { productApi, reviewApi } from '../services/api';
import { useCartStore } from '../store/useStore';
import { HiStar, HiMinus, HiPlus, HiShoppingCart } from 'react-icons/hi';
import toast from 'react-hot-toast';

export default function ProductDetail() {
  const { slug } = useParams();
  const [product, setProduct] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [selectedVariant, setSelectedVariant] = useState(null);
  const [selectedImage, setSelectedImage] = useState(0);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const { addItem } = useCartStore();

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        const res = await productApi.getBySlug(slug);
        setProduct(res.data.data);
        const revRes = await reviewApi.getByProduct(res.data.data.id, { page: 0, size: 10 });
        setReviews(revRes.data.data?.content || []);
      } catch {} finally { setLoading(false); }
    };
    fetchProduct();
  }, [slug]);

  const handleAddToCart = async () => {
    try {
      await addItem({ productId: product.id, variantId: selectedVariant?.id, quantity });
      toast.success('Added to cart!');
    } catch (err) { toast.error(err.response?.data?.message || 'Failed to add'); }
  };

  if (loading) return <div className="max-w-7xl mx-auto px-4 py-12"><div className="animate-pulse space-y-6"><div className="h-96 bg-slate-800 rounded-2xl"></div></div></div>;
  if (!product) return <div className="text-center py-20 text-slate-400">Product not found</div>;

  const currentPrice = selectedVariant?.priceOverride || product.effectivePrice;
  const stock = selectedVariant ? selectedVariant.stockQuantity : product.stockQuantity;

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-12">
        {/* Images */}
        <div className="space-y-4">
          <div className="aspect-square rounded-2xl bg-slate-900/50 border border-indigo-500/10 overflow-hidden">
            {product.images?.length > 0 ? (
              <img src={product.images[selectedImage]?.url} alt={product.name} className="w-full h-full object-cover" />
            ) : (
              <div className="w-full h-full flex items-center justify-center text-slate-600 text-lg">No Image</div>
            )}
          </div>
          {product.images?.length > 1 && (
            <div className="flex gap-3 overflow-x-auto">
              {product.images.map((img, i) => (
                <button key={img.id} onClick={() => setSelectedImage(i)}
                  className={`w-20 h-20 rounded-xl overflow-hidden border-2 transition-all flex-shrink-0 ${i === selectedImage ? 'border-indigo-500' : 'border-transparent opacity-60 hover:opacity-100'}`}>
                  <img src={img.url} alt="" className="w-full h-full object-cover" />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Details */}
        <div className="space-y-6">
          {product.category && <p className="text-sm text-indigo-400">{product.category.name}</p>}
          <h1 className="text-3xl font-bold text-white">{product.name}</h1>

          <div className="flex items-center gap-3">
            <div className="flex items-center gap-1">
              {[...Array(5)].map((_, i) => (
                <HiStar key={i} className={`w-5 h-5 ${i < Math.round(product.averageRating) ? 'text-amber-400' : 'text-slate-700'}`} />
              ))}
            </div>
            <span className="text-slate-400">{Number(product.averageRating).toFixed(1)} ({product.reviewCount} reviews)</span>
          </div>

          <div className="flex items-baseline gap-3">
            <span className="text-4xl font-bold text-white">₹{Number(currentPrice).toLocaleString()}</span>
            {product.discountPercent > 0 && (
              <>
                <span className="text-xl text-slate-500 line-through">₹{Number(product.price).toLocaleString()}</span>
                <span className="px-2 py-1 bg-green-500/20 text-green-400 text-sm rounded-lg font-semibold">{product.discountPercent}% OFF</span>
              </>
            )}
          </div>

          <p className="text-slate-400 leading-relaxed">{product.description}</p>

          {/* Variants */}
          {product.variants?.length > 0 && (
            <div className="space-y-3">
              <h3 className="text-sm font-medium text-slate-300">Variants</h3>
              <div className="flex flex-wrap gap-2">
                {product.variants.filter(v => v.active).map(v => (
                  <button key={v.id} onClick={() => setSelectedVariant(v)}
                    className={`px-4 py-2 rounded-xl text-sm border transition-all ${selectedVariant?.id === v.id ? 'border-indigo-500 bg-indigo-500/10 text-indigo-300' : 'border-indigo-500/20 text-slate-400 hover:border-indigo-500/40'}`}>
                    {v.size && `Size: ${v.size}`} {v.color && `Color: ${v.color}`} ({v.sku})
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Quantity & Add to Cart */}
          <div className="flex items-center gap-4">
            <div className="flex items-center border border-indigo-500/20 rounded-xl overflow-hidden">
              <button onClick={() => setQuantity(Math.max(1, quantity - 1))} className="px-4 py-3 text-slate-300 hover:bg-slate-800 transition-colors"><HiMinus /></button>
              <span className="px-6 py-3 text-white font-medium">{quantity}</span>
              <button onClick={() => setQuantity(Math.min(stock, quantity + 1))} className="px-4 py-3 text-slate-300 hover:bg-slate-800 transition-colors"><HiPlus /></button>
            </div>
            <button onClick={handleAddToCart} disabled={stock === 0}
              className="flex-1 flex items-center justify-center gap-2 py-3 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-xl font-semibold hover:from-indigo-500 hover:to-purple-500 transition-all disabled:opacity-50 shadow-lg shadow-indigo-500/25">
              <HiShoppingCart className="w-5 h-5" />
              {stock === 0 ? 'Out of Stock' : 'Add to Cart'}
            </button>
          </div>
          <p className="text-sm text-slate-500">{stock > 0 ? `${stock} in stock` : 'Currently unavailable'} • Sold by {product.seller?.firstName} {product.seller?.lastName}</p>

          {/* Reviews */}
          <div className="pt-8 border-t border-indigo-500/10">
            <h3 className="text-xl font-semibold text-white mb-4">Reviews ({product.reviewCount})</h3>
            {reviews.length === 0 ? (
              <p className="text-slate-500">No reviews yet</p>
            ) : (
              <div className="space-y-4">
                {reviews.map(r => (
                  <div key={r.id} className="p-4 rounded-xl bg-slate-900/30 border border-indigo-500/10">
                    <div className="flex items-center gap-3 mb-2">
                      <div className="w-8 h-8 rounded-full bg-indigo-500/20 flex items-center justify-center text-sm text-indigo-300 font-medium">{r.userName?.[0]}</div>
                      <span className="text-sm text-slate-300 font-medium">{r.userName}</span>
                      <div className="flex items-center gap-0.5">{[...Array(r.rating)].map((_, i) => <HiStar key={i} className="w-3.5 h-3.5 text-amber-400" />)}</div>
                    </div>
                    {r.title && <p className="text-sm font-medium text-slate-200 mb-1">{r.title}</p>}
                    <p className="text-sm text-slate-400">{r.comment}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
