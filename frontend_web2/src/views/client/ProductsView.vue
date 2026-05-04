<template>
  <div class="products-view bg-light-subtle pb-5 pt-4">
    <CContainer>
      <!-- HEADER BREADCRUMB -->
      <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 class="fw-bold text-dark m-0">Tất cả sản phẩm</h2>
          <p class="text-muted small m-0 mt-1">Khám phá bộ sưu tập đầy đủ của chúng tôi</p>
        </div>
        <div class="d-flex gap-2">
          <CFormSelect class="rounded-pill bg-white shadow-sm border-0" style="width: 200px" v-model="sortBy">
            <option value="new">Mới nhất</option>
            <option value="price_asc">Giá: Thấp đến Cao</option>
            <option value="price_desc">Giá: Cao đến Thấp</option>
          </CFormSelect>
        </div>
      </div>

      <CRow class="gx-lg-5">
        <!-- SIDEBAR -->
        <CCol lg="3" class="mb-5 mb-lg-0">
          <div class="sticky-top" style="top: 100px; z-index: 10;">
            <!-- Categories Widget -->
            <div class="sidebar-widget bg-white p-4 rounded-5 shadow-premium border-0 mb-4">
              <h5 class="fw-bold text-dark mb-4 d-flex align-items-center uppercase small ls-1">
                <!-- Icon List -->
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" class="me-2 text-primary"
                  viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                  stroke-linejoin="round">
                  <line x1="8" y1="6" x2="21" y2="6"></line>
                  <line x1="8" y1="12" x2="21" y2="12"></line>
                  <line x1="8" y1="18" x2="21" y2="18"></line>
                  <line x1="3" y1="6" x2="3.01" y2="6"></line>
                  <line x1="3" y1="12" x2="3.01" y2="12"></line>
                  <line x1="3" y1="18" x2="3.01" y2="18"></line>
                </svg>
                Danh mục
              </h5>
              <div class="d-flex flex-column gap-2">
                <div
                  class="sidebar-item p-3 rounded-4 transition-all cursor-pointer d-flex align-items-center justify-content-between"
                  :class="selectedCategory === null ? 'active-sidebar-item' : 'hover-bg-light'"
                  @click="filterByCategory(null)">
                  <span class="fw-bold small">Tất cả sản phẩm</span>
                </div>
                <div v-for="cat in categories" :key="cat.id"
                  class="sidebar-item p-3 rounded-4 transition-all cursor-pointer d-flex align-items-center justify-content-between"
                  :class="selectedCategory === cat.id ? 'active-sidebar-item' : 'hover-bg-light'"
                  @click="filterByCategory(cat.id)">
                  <div class="d-flex align-items-center">
                    <div class="cat-dot me-3"></div>
                    <span class="fw-bold small">{{ cat.name }}</span>
                  </div>
                  <!-- Icon Chevron Right -->
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" class="opacity-25" viewBox="0 0 24 24"
                    fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="9 18 15 12 9 6"></polyline>
                  </svg>
                </div>
              </div>
            </div>

            <!-- Brands Widget -->
            <div class="sidebar-widget bg-white p-4 rounded-5 shadow-premium border-0">
              <h5 class="fw-bold text-dark mb-4 d-flex align-items-center uppercase small ls-1">
                <!-- Icon Tags -->
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" class="me-2 text-primary"
                  viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                  stroke-linejoin="round">
                  <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                  <line x1="7" y1="7" x2="7.01" y2="7"></line>
                </svg>
                Thương hiệu
              </h5>
              <div class="d-flex flex-wrap gap-2">
                <CBadge v-for="brand in brands" :key="brand.id"
                  class="py-2 px-3 rounded-pill cursor-pointer transition-all brand-pill shadow-sm border-0"
                  :class="selectedBrand === brand.id ? 'bg-primary text-white shadow-premium' : 'bg-light text-dark'"
                  @click="filterByBrand(brand.id)">
                  {{ brand.name }}
                </CBadge>
              </div>
              <div v-if="selectedBrand" class="mt-3 text-center">
                <span class="text-primary small fw-bold cursor-pointer" @click="filterByBrand(null)">Xóa lọc thương
                  hiệu</span>
              </div>
            </div>
          </div>
        </CCol>

        <!-- MAIN PRODUCT GRID -->
        <CCol lg="9">
          <!-- SKELETON LOADING -->
          <CRow v-if="loading" class="g-4">
            <CCol xs="12" sm="6" md="4" v-for="n in 6" :key="n">
              <CCard class="h-100 p-0 border-0 shadow-sm">
                <div class="p-4" style="height: 200px; background: #f8fafc; animation: pulse 1.5s infinite;"></div>
                <CCardBody class="p-4">
                  <div
                    style="height: 15px; width: 40%; background: #e2e8f0; margin-bottom: 15px; animation: pulse 1.5s infinite;">
                  </div>
                  <div
                    style="height: 20px; width: 80%; background: #cbd5e1; margin-bottom: 20px; animation: pulse 1.5s infinite;">
                  </div>
                  <div style="height: 25px; width: 50%; background: #e2e8f0; animation: pulse 1.5s infinite;"></div>
                </CCardBody>
              </CCard>
            </CCol>
          </CRow>

          <!-- EMPTY STATE -->
          <div v-else-if="products.length === 0"
            class="text-center py-5 bg-white rounded-5 shadow-sm premium-card border-0">
            <!-- Icon Magnifying Glass -->
            <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" class="text-muted mb-3 opacity-25"
              viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
              stroke-linejoin="round">
              <circle cx="11" cy="11" r="8"></circle>
              <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
            </svg>
            <h4 class="fw-bold text-dark">Không tìm thấy sản phẩm nào!</h4>
            <p class="text-muted">Vui lòng thử bỏ chọn các bộ lọc hoặc tìm kiếm theo danh mục khác.</p>
            <CButton color="primary" variant="outline" class="mt-3 rounded-pill" @click="filterByCategory(null)">Xem tất
              cả sản phẩm</CButton>
          </div>

          <!-- PRODUCTS -->
          <CRow v-else class="g-4">
            <CCol xs="12" sm="6" md="4" v-for="product in sortedProducts" :key="product.id" class="entry-fade">
              <CCard class="h-100 premium-card p-0 border-0 shadow-premium card-hover-effect">
                <div class="product-top position-relative p-4 text-center cursor-pointer overflow-hidden"
                  @click="goToDetail(product.id)">
                  <div class="img-zoom-wrapper h-200">
                    <img :src="getImageUrl(product.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE"
                      class="img-fluid rounded-3 product-main-img" />
                  </div>
                </div>
                <CCardBody class="p-4 pt-2">
                  <div class="extra-small text-primary-light fw-bold text-uppercase ls-1 mb-2">{{ product.category?.name
                    || 'Sản phẩm' }}</div>
                  <h6 class="fw-bold product-title text-dark mb-4 text-truncate-2" @click="goToDetail(product.id)">{{
                    product.productName }}</h6>
                  <div class="d-flex justify-content-between align-items-center mt-auto">
                    <div class="fw-black fs-5 text-dark">{{ formatPrice(product.price) }}</div>

                    <!-- 🛑 CHỖ NÀY LÀ NÚT GIỎ HÀNG NÉT MẢNH 🛑 -->
                    <button
                      class="add-cart-btn btn-gradient rounded-circle p-0 d-flex align-items-center justify-content-center border-0 shadow-sm"
                      @click.stop="addToCart(product)" style="cursor: pointer; transition: 0.3s;">
                      <img
                        src="data:image/svg+xml;charset=UTF-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='20' height='20' viewBox='0 0 24 24' fill='none' stroke='%23ffffff' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Ccircle cx='9' cy='21' r='1'%3E%3C/circle%3E%3Ccircle cx='20' cy='21' r='1'%3E%3C/circle%3E%3Cpath d='M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6'%3E%3C/path%3E%3C/svg%3E"
                        alt="Cart" style="width: 20px; height: 20px; pointer-events: none;" />
                    </button>
                    <!-- 🛑 KẾT THÚC NÚT GIỎ HÀNG 🛑 -->

                  </div>
                </CCardBody>
              </CCard>
            </CCol>
          </CRow>
        </CCol>
      </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '../../services/api'

const router = useRouter()
const DEFAULT_IMAGE = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMDAiIGhlaWdodD0iMzAwIiB2aWV3Qm94PSIwIDAgMzAwIDMwMCI+PHJlY3Qgd2lkdGg9IjMwMCIgaGVpZ2h0PSIzMDAiIGZpbGw9IiNlZWUiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzk5OSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=="

const products = ref([])
const categories = ref([])
const brands = ref([])
const selectedCategory = ref(null)
const selectedBrand = ref(null)
const sortBy = ref('new')
const loading = ref(true)

const sortedProducts = computed(() => {
  let arr = [...products.value];
  if (sortBy.value === 'price_asc') arr.sort((a, b) => a.price - b.price);
  if (sortBy.value === 'price_desc') arr.sort((a, b) => b.price - a.price);
  return arr;
});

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
  loading.value = true;
  try {
    let url = '/catalog/products';
    if (selectedCategory.value) url += `?categoryId=${selectedCategory.value}`;
    else if (selectedBrand.value) url += `?brandId=${selectedBrand.value}`;
    const res = await apiClient.get(url);
    products.value = res.data || [];
  } catch (err) {
    console.error(err);
  } finally {
    loading.value = false;
  }
}

const filterByCategory = (id) => {
  selectedCategory.value = id;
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
  try {
    await apiClient.post('/shop/cart', null, { params: { productId: product.id, quantity: 1 } });
    window.dispatchEvent(new Event('cart-updated'));
    alert(`🛒 Đã thêm [${product.productName}] vào giỏ hàng!`);
  } catch (error) {
    console.error("Cart Error:", error);
    alert("Có lỗi xảy ra khi thêm vào giỏ hàng. Vui lòng thử lại sau.");
  }
}

onMounted(() => {
  loadCategories();
  loadBrands();
  loadProducts();
})
</script>

<style scoped>
.fw-black {
  font-weight: 950;
}

.tracking-tight {
  letter-spacing: 0;
}

.uppercase {
  text-transform: uppercase;
}

.ls-1 {
  letter-spacing: 0.1em;
}

.text-primary-light {
  color: #818cf8;
}

.sidebar-widget {
  border: 1px solid rgba(0, 0, 0, 0.02) !important;
}

.sidebar-item {
  border: 1px solid transparent;
}

.cat-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #cbd5e1;
  transition: 0.3s;
}

.sidebar-item:hover .cat-dot {
  background: var(--color-primary);
  transform: scale(1.5);
}

.hover-bg-light:hover {
  background: #f8fafc;
  transform: translateX(5px);
}

.active-sidebar-item {
  background: #eff6ff !important;
  color: var(--color-primary);
  border-color: rgba(99, 102, 241, 0.1) !important;
}

.active-sidebar-item .cat-dot {
  background: var(--color-primary);
  transform: scale(1.5);
}

.brand-pill {
  border: 1px solid rgba(0, 0, 0, 0.05) !important;
  font-weight: 700;
  font-size: 0.75rem;
}

.brand-pill:hover {
  transform: translateY(-2px);
  border-color: var(--color-primary) !important;
  color: var(--color-primary);
}

.img-zoom-wrapper {
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-main-img {
  max-height: 85%;
  transition: 0.6s cubic-bezier(0.16, 1, 0.3, 1);
  filter: drop-shadow(0 15px 25px rgba(0, 0, 0, 0.1));
}

.card-hover-effect:hover .product-main-img {
  transform: scale(1.1) translateY(-10px);
}

.product-title {
  font-size: 1rem;
  cursor: pointer;
  transition: 0.3s;
  line-height: 1.4;
  height: 2.8rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-title:hover {
  color: var(--color-primary) !important;
}

.add-cart-btn {
  width: 44px;
  height: 44px;
  border: none;
  font-size: 1rem;
}

@keyframes pulse {
  0% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }

  100% {
    opacity: 1;
  }
}

.entry-fade {
  animation: slideUp 0.6s ease-out forwards;
}

@keyframes slideUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }

  to {
    transform: translateY(0);
    opacity: 1;
  }
}
</style>