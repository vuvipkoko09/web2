<template>
  <div class="home-client pb-5 bg-white">
    <!-- DYNAMIC HERO BANNER -->
    <div class="hero-wrapper px-3 pt-3 mb-5">
      <CCarousel v-if="activeBanners.length > 0" indicators controls dark class="hero-carousel rounded-5 overflow-hidden shadow-premium">
        <CCarouselItem v-for="banner in activeBanners" :key="banner.id">
          <div class="hero-section premium-card position-relative" :style="{ backgroundImage: `linear-gradient(rgba(15, 23, 42, 0.7), rgba(15, 23, 42, 0.7)), url(${getImageUrl(banner.imageUrl)})`, backgroundSize: 'cover', backgroundPosition: 'center' }">
            <CContainer class="h-100">
              <CRow class="align-items-center h-100 gy-5">
                <CCol lg="8" class="hero-content text-start">
                  <div class="badge-premium mb-3 d-inline-block px-3 py-2 fw-bold tracking-wider uppercase small">
                    {{ banner.title }}
                  </div>
                  <h1 class="display-2 fw-black mb-4 text-white tracking-tight">
                    {{ banner.subtitle }}
                  </h1>
                  <div class="d-flex gap-3 mt-5">
                    <CButton v-if="banner.link" color="primary" class="btn-gradient px-5 py-3 fs-6 rounded-pill shadow-lg" @click="router.push(banner.link)">
                      KHÁM PHÁ NGAY
                    </CButton>
                  </div>
                </CCol>
              </CRow>
            </CContainer>
          </div>
        </CCarouselItem>
      </CCarousel>

      <!-- Fallback static hero if no banners -->
      <div v-else class="hero-section premium-card entry-fade">
        <div class="hero-overlay"></div>
        <CContainer class="h-100">
          <CRow class="align-items-center h-100 gy-5">
            <CCol lg="7" class="hero-content text-start">
              <div class="badge-premium mb-3 d-inline-block px-3 py-2 fw-bold tracking-wider uppercase small anim-slide-in">
                New Collection 2026
              </div>
              <h1 class="display-2 fw-black mb-4 text-white tracking-tight anim-slide-in" style="animation-delay: 0.1s">
                Định Nghĩa Lại <br/> <span class="text-primary-light">Trải Nghiệm</span> Công Nghệ
              </h1>
              <p class="lead text-white-50 mb-5 fs-5 anim-slide-in" style="animation-delay: 0.2s">
                Khám phá những thiết bị tinh tuyển giúp nâng tầm phong cách sống và hiệu suất làm việc của bạn. Đẳng cấp trong từng chi tiết.
              </p>
              <div class="d-flex gap-3 anim-slide-in" style="animation-delay: 0.3s">
                <CButton color="primary" class="btn-gradient px-5 py-3 fs-6 rounded-pill shadow-lg" @click="router.push('/search?q=')">
                  MUA SẮM NGAY
                </CButton>
                <CButton variant="outline" color="light" class="rounded-pill px-5 py-3 fw-bold border-2 transition-all">
                  KHÁM PHÁ THÊM
                </CButton>
              </div>
            </CCol>
            <CCol lg="5" class="d-none d-lg-block position-relative anim-float">
               <div class="hero-image-box shadow-premium rounded-5 overflow-hidden p-2 bg-glass border-glass">
                  <img src="https://images.unsplash.com/photo-1542491595-3392849e6162?q=80&w=1000&auto=format&fit=crop" class="img-fluid rounded-4 h-100 w-100 object-fit-cover" />
               </div>
            </CCol>
          </CRow>
        </CContainer>
      </div>
    </div>

    <CContainer>
      <CRow class="gx-lg-5">
        <!-- SIDEBAR (TASKBAR LEFT) PREMIUM -->
        <CCol lg="3" class="mb-5 mb-lg-0">
          <div class="sticky-top" style="top: 100px; z-index: 10;">
             <!-- Categories Widget -->
             <div class="sidebar-widget bg-white p-4 rounded-5 shadow-premium border-0 mb-4 entry-fade">
                <h5 class="fw-black text-dark mb-4 d-flex align-items-center uppercase small ls-1">
                   <CIcon :icon="cilList" class="me-2 text-primary" /> Danh mục
                </h5>
                <div class="d-flex flex-column gap-2">
                   <div v-for="cat in categories" :key="cat.id" 
                        class="sidebar-item p-3 rounded-4 transition-all cursor-pointer d-flex align-items-center justify-content-between"
                        :class="selectedCategory === cat.id ? 'active-sidebar-item' : 'hover-bg-light'"
                        @click="filterByCategory(cat.id)">
                      <div class="d-flex align-items-center">
                         <div class="cat-dot me-3"></div>
                         <span class="fw-bold small">{{ cat.name }}</span>
                      </div>
                      <CIcon :icon="cilChevronRight" size="sm" class="opacity-25" />
                   </div>
                   <div class="sidebar-item p-3 rounded-4 transition-all cursor-pointer text-center mt-2 border border-dashed text-primary-light fw-bold small"
                        @click="filterByCategory(null)" v-if="selectedCategory">
                      Xóa bộ lọc
                   </div>
                </div>
             </div>

             <!-- Brands Widget -->
             <div class="sidebar-widget bg-white p-4 rounded-5 shadow-premium border-0 entry-fade" style="animation-delay: 0.1s">
                <h5 class="fw-black text-dark mb-4 d-flex align-items-center uppercase small ls-1">
                   <CIcon :icon="cilTags" class="me-2 text-primary" /> Thương hiệu
                </h5>
                <div class="d-flex flex-wrap gap-2">
                   <CBadge v-for="brand in brands" :key="brand.id" 
                           class="py-2 px-3 rounded-pill cursor-pointer transition-all brand-pill shadow-sm border-0"
                           :class="selectedBrand === brand.id ? 'bg-primary text-white shadow-premium' : 'bg-light text-dark'"
                           @click="filterByBrand(brand.id)">
                      {{ brand.name }}
                   </CBadge>
                </div>
             </div>
          </div>
        </CCol>

        <!-- MAIN CONTENT AREA -->
        <CCol lg="9">
          <!-- SECTION: HOT PRODUCTS (First 4 items) -->
          <div v-if="hotProducts.length > 0" class="mb-5 entry-fade" style="animation-delay: 0.2s">
             <div class="d-flex justify-content-between align-items-end mb-4">
               <div>
                 <h2 class="fw-black text-dark m-0"><span class="text-danger me-2">🔥</span> Sản phẩm HOT</h2>
                 <p class="text-muted small m-0 mt-1">Xu hướng công nghệ hàng đầu tuần này</p>
               </div>
               <router-link to="/search?q=" class="text-primary small fw-bold text-decoration-none">Xem tất cả</router-link>
             </div>
             <CRow class="g-4">
                <CCol xs="12" sm="6" v-for="product in hotProducts" :key="product.id">
                   <CCard class="h-100 premium-card p-0 border-0 shadow-premium horizontal-card-hover overflow-hidden">
                      <CRow class="g-0 h-100">
                         <CCol xs="4" class="bg-light p-3 d-flex align-items-center justify-content-center cursor-pointer" @click="goToDetail(product.id)">
                            <img :src="getImageUrl(product.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE" class="img-fluid rounded-3" />
                         </CCol>
                         <CCol xs="8">
                            <CCardBody class="p-4 d-flex flex-column h-100">
                               <div class="extra-small text-danger fw-bold uppercase ls-1 mb-2">Trend</div>
                               <h6 class="fw-black product-title text-dark mb-2 text-truncate" @click="goToDetail(product.id)">{{ product.productName }}</h6>
                               <div class="fw-black text-primary fs-5 mt-auto">{{ formatPrice(product.price) }}</div>
                            </CCardBody>
                         </CCol>
                      </CRow>
                   </CCard>
                </CCol>
             </CRow>
          </div>

          <!-- SECTION: RECOMMENDED (Middle 4 items) -->
          <div v-if="recommendedProducts.length > 0" class="mb-5 entry-fade" style="animation-delay: 0.3s">
             <div class="d-flex justify-content-between align-items-end mb-4">
               <div>
                 <h2 class="fw-black text-dark m-0"><span class="text-primary me-2">✨</span> Gợi ý cho bạn</h2>
                 <p class="text-muted small m-0 mt-1">Sản phẩm có thể bạn sẽ quan tâm</p>
               </div>
             </div>
             <CRow class="g-4">
                <CCol xs="12" sm="6" md="4" lg="3" v-for="product in recommendedProducts" :key="product.id">
                   <!-- Mini Product Card -->
                   <div class="bg-white p-3 rounded-5 shadow-sm border border-light transition-all cursor-pointer hover-shadow-premium text-center h-100 d-flex flex-column align-items-center" @click="goToDetail(product.id)">
                      <div class="mb-3 product-mini-img-box d-flex align-items-center justify-content-center">
                         <img :src="getImageUrl(product.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE" class="img-fluid" style="max-height: 80px" />
                      </div>
                      <div class="fw-bold small text-dark mb-2 text-truncate w-100">{{ product.productName }}</div>
                      <div class="fw-black text-primary small">{{ formatPrice(product.price) }}</div>
                   </div>
                </CCol>
             </CRow>
          </div>

          <!-- SECTION: MAIN GRID (Last 8 items from the fetch) -->
          <div class="mb-5 entry-fade" style="animation-delay: 0.4s">
             <div class="d-flex justify-content-between align-items-end mb-4 pt-4 border-top">
               <div>
                 <h2 class="fw-black text-dark m-0">Vừa cập nhật</h2>
                 <p class="text-muted small m-0 mt-1">Bộ sưu tập sản phẩm mới nhất</p>
               </div>
               <CButton color="primary" variant="ghost" class="rounded-pill fw-bold" @click="router.push('/search?q=')">Khám phá bộ sưu tập <CIcon :icon="cilArrowRight" class="ms-1"/></CButton>
             </div>
             <CRow class="g-4">
                <CCol xs="12" sm="6" md="4" v-for="product in mainDisplayProducts" :key="product.id">
                  <CCard class="h-100 premium-card p-0 border-0 shadow-premium card-hover-effect">
                    <div class="product-top position-relative p-4 text-center cursor-pointer overflow-hidden" @click="goToDetail(product.id)">
                      <div class="img-zoom-wrapper h-200">
                        <img :src="getImageUrl(product.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE" class="img-fluid rounded-3 product-main-img" />
                      </div>
                    </div>
                    <CCardBody class="p-4 pt-2">
                      <div class="extra-small text-primary-light fw-bold text-uppercase ls-1 mb-2">{{ product.category?.name || 'Electronic' }}</div>
                      <h6 class="fw-bold product-title text-dark mb-4 text-truncate-2" @click="goToDetail(product.id)">{{ product.productName }}</h6>
                      <div class="d-flex justify-content-between align-items-center mt-auto">
                        <div class="fw-black fs-5 text-dark">{{ formatPrice(product.price) }}</div>
                        <CButton class="add-cart-btn btn-gradient rounded-circle p-0 d-flex align-items-center justify-content-center border-0 shadow-sm"
                                 @click.stop="addToCart(product)">
                          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 512 512" fill="white">
                            <path d="M176,416a32,32,0,1,0,32,32A32,32,0,0,0,176,416Zm192,0a32,32,0,1,0,32,32A32,32,0,0,0,368,416ZM463.9,134.4a16,16,0,0,0-12.8-6.4H124.7L114.2,80.5A32,32,0,0,0,82.8,56H32V88H82.8l50.2,251.1A32,32,0,0,0,164.4,363.3L400,363.3a32,32,0,0,0,29.3-19.1l54.1-150.4A16,16,0,0,0,463.9,134.4Z"/>
                          </svg>
                        </CButton>
                      </div>
                    </CCardBody>
                  </CCard>
                </CCol>
             </CRow>
          </div>
        </CCol>
      </CRow>
    </CContainer>

    <!-- TRUST SECTION -->
    <div class="bg-light-subtle py-5 border-top border-bottom">
      <CContainer>
        <CRow class="g-4 text-center">
          <CCol md="3">
            <div class="trust-item"><CIcon :icon="cilTruck" size="xl" class="text-primary-light mb-2" /><h6 class="fw-black text-dark uppercase small ls-1">Freeship từ 1tr</h6></div>
          </CCol>
          <CCol md="3">
            <div class="trust-item"><CIcon :icon="cilShieldAlt" size="xl" class="text-primary-light mb-2" /><h6 class="fw-black text-dark uppercase small ls-1">Chính hãng 100%</h6></div>
          </CCol>
          <CCol md="3">
            <div class="trust-item"><CIcon :icon="cilHistory" size="xl" class="text-primary-light mb-2" /><h6 class="fw-black text-dark uppercase small ls-1">30 Ngày đổi trả</h6></div>
          </CCol>
          <CCol md="3">
            <div class="trust-item"><CIcon :icon="cilHeadphones" size="xl" class="text-primary-light mb-2" /><h6 class="fw-black text-dark uppercase small ls-1">Hỗ trợ 24/7</h6></div>
          </CCol>
        </CRow>
      </CContainer>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import apiClient from '../../services/api'
import { useRouter } from 'vue-router'
import { CIcon } from '@coreui/icons-vue'
import { 
  cilLaptop, cilDevices, cilWatch, cilHeadphones, cilApps, 
  cilCart, cilMagnifyingGlass, cilTruck, cilShieldAlt, 
  cilWallet, cilInbox, cilList, cilTags, cilChevronRight, cilArrowRight, cilHistory 
} from '@coreui/icons'

const router = useRouter()
const DEFAULT_IMAGE = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMDAiIGhlaWdodD0iMzAwIiB2aWV3Qm94PSIwIDAgMzAwIDMwMCI+PHJlY3Qgd2lkdGg9IjMwMCIgaGVpZ2h0PSIzMDAiIGZpbGw9IiNlZWUiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzk5OSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=="

const products = ref([])
const categories = ref([])
const brands = ref([])
const selectedCategory = ref(null)
const selectedBrand = ref(null)
const loadingCartId = ref(null)
const activeBanners = ref([])

// Logic chia nhóm sản phẩm
const hotProducts = computed(() => products.value.slice(0, 6))
const recommendedProducts = computed(() => products.value.slice(6, 12))
const mainDisplayProducts = computed(() => products.value.slice(12, 18)) // Hiển thị 6 cái tiếp theo

const getImageUrl = (path) => {
  if (!path) return DEFAULT_IMAGE;
  if (path.startsWith('http')) return path;
  let cleanPath = path.startsWith('/') ? path : '/' + path;
  if (!cleanPath.includes('/api/storage/images')) cleanPath = '/api/storage/images' + cleanPath;
  return `http://localhost:8900${cleanPath}`;
}

const formatPrice = (price) => {
  if (!price) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
}

const goToDetail = (id) => router.push(`/product/${id}`);

const loadCategories = async () => {
  try {
    const res = await apiClient.get('/categories');
    categories.value = res.data || [];
  } catch (err) { console.error(err); }
}

const loadBrands = async () => {
  try {
    const res = await apiClient.get('/brands');
    brands.value = res.data || [];
  } catch (err) { console.error(err); }
}

const loadProducts = async () => {
  try {
    let url = '/catalog/products';
    if (selectedCategory.value) url += `?categoryId=${selectedCategory.value}`;
    else if (selectedBrand.value) url += `?brandId=${selectedBrand.value}`;
    const res = await apiClient.get(url);
    products.value = res.data || [];
  } catch (err) { console.error(err); }
}

const loadActiveBanners = async () => {
  try {
    const res = await apiClient.get('/catalog/banners');
    activeBanners.value = res.data || [];
  } catch (err) { console.error("Lỗi lấy banner:", err); }
}

const filterByCategory = (id) => {
  selectedCategory.value = (selectedCategory.value === id) ? null : id;
  selectedBrand.value = null;
  loadProducts();
}

const filterByBrand = (id) => {
  selectedBrand.value = (selectedBrand.value === id) ? null : id;
  selectedCategory.value = null;
  loadProducts();
}

const addToCart = async (product) => {
  const savedUser = localStorage.getItem('user');
  if (!savedUser) {
    alert("Vui lòng đăng nhập để mua hàng.");
    router.push('/login');
    return;
  }
  loadingCartId.value = product.id;
  try {
    await apiClient.post('/shop/cart', null, { params: { productId: product.id, quantity: 1 } });
    window.dispatchEvent(new Event('cart-updated'));
    alert(`🛒 Đã thêm [${product.productName}] vào giỏ hàng!`);
  } catch (error) {
    console.error("Cart Error:", error);
    alert("Có lỗi xảy ra khi thêm vào giỏ hàng. Vui lòng thử lại sau.");
  } finally {
    loadingCartId.value = null;
  }
}

onMounted(() => {
  loadCategories();
  loadBrands();
  loadProducts();
  loadActiveBanners();
})
</script>

<style scoped>
.fw-black { font-weight: 950; }
.tracking-tight { letter-spacing: 0; }
.tracking-wider { letter-spacing: 0.15em; }
.uppercase { text-transform: uppercase; }
.ls-1 { letter-spacing: 0.1em; }
.text-primary-light { color: #818cf8; }

.hero-wrapper { border-radius: 40px; }
.hero-section { min-height: 520px; border-radius: 32px !important; }

.hero-image-box { width: 100%; height: 400px; transform: perspective(1000px) rotateY(-5deg); transition: 0.5s; }
.bg-glass { background: rgba(255,255,255,0.05); backdrop-filter: blur(10px); }
.border-glass { border: 1px solid rgba(255,255,255,0.1); }

/* Sidebar Premium */
.sidebar-widget { border: 1px solid rgba(0,0,0,0.02) !important; }
.sidebar-item { border: 1px solid transparent; }
.cat-dot { width: 6px; height: 6px; border-radius: 50%; background: #cbd5e1; transition: 0.3s; }
.sidebar-item:hover .cat-dot { background: var(--color-primary); transform: scale(1.5); }
.hover-bg-light:hover { background: #f8fafc; transform: translateX(5px); }
.active-sidebar-item { background: #eff6ff !important; color: var(--color-primary); border-color: rgba(99, 102, 241, 0.1) !important; }
.active-sidebar-item .cat-dot { background: var(--color-primary); transform: scale(1.5); }
.brand-pill { border: 1px solid rgba(0,0,0,0.05) !important; font-weight: 700; font-size: 0.75rem; }
.brand-pill:hover { transform: translateY(-2px); border-color: var(--color-primary) !important; color: var(--color-primary); }

/* Horizontal Card Horizontal Hover */
.horizontal-card-hover { transition: 0.4s; }
.horizontal-card-hover:hover { transform: scale(1.02); }

/* Mini Products */
.product-mini-img-box { width: 100px; height: 100px; background: #f8fafc; border-radius: 20px; transition: 0.3s; }
.hover-shadow-premium:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.05); }
.hover-shadow-premium:hover .product-mini-img-box { background: #eff6ff; }

/* Product Cards */
.img-zoom-wrapper { height: 220px; display: flex; align-items: center; justify-content: center; }
.product-main-img { max-height: 85%; transition: 0.6s cubic-bezier(0.16, 1, 0.3, 1); filter: drop-shadow(0 15px 25px rgba(0,0,0,0.1)); }
.card-hover-effect:hover .product-main-img { transform: scale(1.1) translateY(-10px); }

.product-title { font-size: 1rem; cursor: pointer; transition: 0.3s; line-height: 1.4; height: 2.8rem; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.product-title:hover { color: var(--color-primary) !important; }

.add-cart-btn { width: 44px; height: 44px; border: none; font-size: 1rem; }

/* Animations */
.anim-slide-in { animation: slideUp 0.8s ease-out forwards; opacity: 0; }
@keyframes slideUp { from { transform: translateY(30px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
.anim-float { animation: float 6s ease-in-out infinite; }
@keyframes float { 0% { transform: translateY(0px); } 50% { transform: translateY(-15px); } 100% { transform: translateY(0px); } }
</style>