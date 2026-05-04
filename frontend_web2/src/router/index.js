import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '../layouts/AdminLayout.vue'
import ClientLayout from '../layouts/ClientLayout.vue'

// ==========================================
// 1. CÁC TRANG PUBLIC (Nằm ngoài views/)
// ==========================================
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'

// ==========================================
// 2. CÁC TRANG ADMIN (Nằm trong views/admin/)
// ==========================================
import DashboardView from '../views/admin/Dashboard.vue'
import ProductView from '../views/admin/ProductView.vue'
import CategoryView from '../views/admin/CategoryView.vue'
import BrandView from '../views/admin/BrandView.vue'
import UserView from '../views/admin/UserView.vue'
import OrderView from '../views/admin/OrderView.vue'
import BannerView from '../views/admin/BannerView.vue'
import ReviewView from '../views/admin/ReviewView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // --- NHÓM PUBLIC ---
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },

    // --- NHÓM CLIENT (Khách hàng) ---
{
      path: '/',
      component: ClientLayout,
      children: [
        { 
          path: '', 
          name: 'Home',
          component: () => import('../views/client/HomeView.vue') 
          // 💡 TRANG CHỦ KHÔNG CÓ meta: { requiresAuth: true } NỮA -> Ai cũng vào được
        },
        {
          path: 'products',
          name: 'Products',
          component: () => import('../views/client/ProductsView.vue')
        },
        {
          path: 'contact',
          name: 'Contact',
          component: () => import('../views/client/ContactView.vue')
        },
        {
          path: 'my-profile',
          component: () => import('../views/client/ProfileView.vue'),
          meta: { requiresAuth: true } // Trang hồ sơ vẫn phải đăng nhập
        },
        {
          path: 'product/:id',
          name: 'ProductDetail',
          component: () => import('../views/client/ProductDetailView.vue')
        },
        {
          path: 'search',
          name: 'Search',
          component: () => import('../views/client/SearchView.vue')
        },
        {
          path: 'cart',
          name: 'Cart',
          component: () => import('../views/client/CartView.vue')
        },
        {
          path: 'checkout',
          name: 'Checkout',
          component: () => import('../views/client/CheckoutView.vue'),
          meta: { requiresAuth: true }
        },
        {
          path: 'payment/result',
          name: 'PaymentResult',
          component: () => import('../views/client/PaymentResultView.vue')
        }
      ]
    },

    // --- NHÓM ADMIN (Quản trị viên) ---
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, role: 'ROLE_ADMIN' },
      children: [
        { path: 'dashboard', component: DashboardView },
        { path: 'products', component: ProductView },
        { path: 'categories', component: CategoryView },
        { path: 'brands', component: BrandView },
        { path: 'orders', component: OrderView },
        { path: 'users', component: UserView },
        { path: 'banners', component: BannerView },
        { path: 'reviews', component: ReviewView },
      ]
    }
  ]
})

// =======================================================
// 🛡️ TRẠM KIỂM SOÁT BẢO VỆ ĐƯỜNG DẪN (Phân quyền 2 lớp)
// =======================================================
router.beforeEach((to, from) => {
  const userString = localStorage.getItem('user')
  const userData = userString ? JSON.parse(userString) : null

  // Đang ở trang Login/Register mà đã đăng nhập rồi thì đá về đúng nhà
  if ((to.path === '/login' || to.path === '/register') && userData) {
    return userData.role?.roleName === 'ROLE_ADMIN' ? '/admin/dashboard' : '/'
  }

  // Nơi sắp đến cần phải Đăng nhập
  if (to.meta.requiresAuth) {
    if (!userData) {
      alert("⚠️ Vui lòng đăng nhập để tiếp tục!")
      return '/login' 
    }

    const userRole = userData.role?.roleName

    // Kiểm tra chức vụ có khớp không
    if (to.meta.role && to.meta.role !== userRole) {
      alert("⛔ Bạn không có quyền truy cập khu vực này!")
      return userRole === 'ROLE_ADMIN' ? '/admin/dashboard' : '/'
    }
  }

  return true
})

export default router