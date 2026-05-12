import { create } from 'zustand';
import { authApi, cartApi } from '../services/api';

export const useAuthStore = create((set, get) => ({
  user: JSON.parse(localStorage.getItem('user') || 'null'),
  isAuthenticated: !!localStorage.getItem('accessToken'),
  loading: false,

  login: async (credentials) => {
    const { data } = await authApi.login(credentials);
    const { accessToken, user } = data.data;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('user', JSON.stringify(user));
    set({ user, isAuthenticated: true });
    // Merge guest cart
    const guestCart = JSON.parse(localStorage.getItem('guestCart') || '[]');
    if (guestCart.length > 0) {
      try { await cartApi.merge(guestCart); localStorage.removeItem('guestCart'); } catch {}
    }
    return data;
  },

  register: async (userData) => {
    const { data } = await authApi.register(userData);
    const { accessToken, user } = data.data;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('user', JSON.stringify(user));
    set({ user, isAuthenticated: true });
    return data;
  },

  logout: async () => {
    try { await authApi.logout(); } catch {}
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
    set({ user: null, isAuthenticated: false });
  },

  fetchUser: async () => {
    try {
      set({ loading: true });
      const { data } = await authApi.me();
      const user = data.data;
      localStorage.setItem('user', JSON.stringify(user));
      set({ user, isAuthenticated: true, loading: false });
    } catch {
      set({ user: null, isAuthenticated: false, loading: false });
    }
  },
}));

export const useCartStore = create((set, get) => ({
  items: [],
  subtotal: 0,
  totalItems: 0,
  loading: false,

  fetchCart: async () => {
    const { isAuthenticated } = useAuthStore.getState();
    if (!isAuthenticated) {
      const guestCart = JSON.parse(localStorage.getItem('guestCart') || '[]');
      set({ items: guestCart, totalItems: guestCart.length, subtotal: 0 });
      return;
    }
    try {
      set({ loading: true });
      const { data } = await cartApi.get();
      const cart = data.data;
      set({ items: cart.items, subtotal: cart.subtotal, totalItems: cart.totalItems, loading: false });
    } catch { set({ loading: false }); }
  },

  addItem: async (item) => {
    const { isAuthenticated } = useAuthStore.getState();
    if (!isAuthenticated) {
      const guestCart = JSON.parse(localStorage.getItem('guestCart') || '[]');
      const existing = guestCart.find(i => i.productId === item.productId && i.variantId === item.variantId);
      if (existing) existing.quantity += item.quantity || 1;
      else guestCart.push({ ...item, quantity: item.quantity || 1 });
      localStorage.setItem('guestCart', JSON.stringify(guestCart));
      set({ items: guestCart, totalItems: guestCart.length });
      return;
    }
    const { data } = await cartApi.addItem(item);
    const cart = data.data;
    set({ items: cart.items, subtotal: cart.subtotal, totalItems: cart.totalItems });
  },

  updateQuantity: async (itemId, quantity) => {
    const { data } = await cartApi.updateQty(itemId, quantity);
    const cart = data.data;
    set({ items: cart.items, subtotal: cart.subtotal, totalItems: cart.totalItems });
  },

  removeItem: async (itemId) => {
    const { data } = await cartApi.removeItem(itemId);
    const cart = data.data;
    set({ items: cart.items, subtotal: cart.subtotal, totalItems: cart.totalItems });
  },

  clearCart: async () => {
    await cartApi.clear();
    set({ items: [], subtotal: 0, totalItems: 0 });
  },
}));
