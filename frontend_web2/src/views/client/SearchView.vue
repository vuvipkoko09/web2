<template>
  <div class="search-client pb-5 bg-white min-vh-100">
    <!-- SEARCH HEADER PREMIUM -->
    <div class="search-header bg-dark text-white py-5 mb-5 overflow-hidden position-relative">
       <div class="hero-overlay opacity-50"></div>
       <CContainer class="position-relative z-index-2 py-4">
          <div class="entry-fade">
             <div class="badge-premium mb-3 d-inline-block px-3 py-1 fw-bold uppercase ls-1 extra-small">Kết quả tìm kiếm</div>
             <h1 class="display-4 fw-black tracking-tight mb-2">
                "{{ searchQuery || 'Tất cả sản phẩm' }}"
             </h1>
             <p class="text-white-50 fs-5">Tìm thấy {{ totalProducts }} sản phẩm đẳng cấp phù hợp với bạn</p>
          </div>
       </CContainer>
    </div>

    <CContainer>
       <CRow>
          <!-- SIDEBAR FILTERS -->
          <CCol lg="3" class="mb-5 mb-lg-0">
             <div class="sticky-top" style="top: 100px; z-index: 10;">
                <div class="sidebar-widget bg-white p-4 rounded-5 shadow-premium border-0 mb-4">
                   <h5 class="fw-black text-dark mb-4 d-flex align-items-center uppercase small ls-1">
                      <CIcon icon="cil-list" class="me-2 text-primary" /> Danh mục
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
                         <CIcon icon="cil-chevron-right" size="sm" class="opacity-25" />
                      </div>
                   </div>
                </div>

                <div class="sidebar-widget bg-white p-4 rounded-5 shadow-premium border-0">
                   <h5 class="fw-black text-dark mb-4 d-flex align-items-center uppercase small ls-1">
                      <CIcon icon="cil-tags" class="me-2 text-primary" /> Thương hiệu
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

          <!-- MAIN CONTENT -->
          <CCol lg="9">
             <!-- LOADING STATE -->
             <div v-if="loading" class="text-center py-5 my-5">
                <CSpinner color="primary" size="xl" />
                <h4 class="mt-4 text-muted fw-bold">Đang tìm kiếm sản phẩm...</h4>
             </div>

             <!-- RESULTS GRID -->
             <div v-else class="entry-fade" style="animation-delay: 0.2s">
                <CRow class="g-4 mb-5">
                   <CCol xs="12" sm="6" md="4" v-for="product in products" :key="product.id">
                      <CCard class="h-100 premium-card p-0 border-0 shadow-premium card-hover-effect">
                         <div class="product-top position-relative p-4 text-center cursor-pointer overflow-hidden" @click="goToDetail(product.id)">
                            <div class="img-zoom-wrapper h-200">
                               <img :src="getImageUrl(product.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE" class="img-fluid rounded-3 product-main-img" />
                            </div>
                         </div>
                         <CCardBody class="p-4 pt-2">
                            <div class="extra-small text-primary-light fw-bold text-uppercase ls-1 mb-2">{{ product.category?.name || 'Electronics' }}</div>
                            <h6 class="fw-bold product-title text-dark mb-4 text-truncate-2" @click="goToDetail(product.id)">{{ product.productName }}</h6>
                            <div class="d-flex justify-content-between align-items-center mt-auto">
                               <div class="fw-black fs-5 text-dark">{{ formatPrice(product.price) }}</div>
                               <CButton class="add-cart-btn btn-gradient rounded-circle p-0 d-flex align-items-center justify-content-center"
                                        :disabled="loadingCartId === product.id"
                                        @click.stop="addToCart(product)">
                                  <CSpinner v-if="loadingCartId === product.id" size="sm" />
                                  <CIcon v-else icon="cil-cart" />
                               </CButton>
                            </div>
                         </CCardBody>
                      </CCard>
                   </CCol>

                   <!-- NO RESULTS -->
                   <CCol v-if="products.length === 0" cols="12" class="text-center py-5 my-5">
                      <CIcon icon="cil-find-in-page" size="5xl" class="text-muted mb-4 opacity-25" />
                      <h3 class="fw-black text-dark mb-3">Rất tiếc, không tìm thấy kết quả!</h3>
                      <p class="text-muted mb-4">Bạn hãy thử tìm kiếm với từ khóa khác nhé.</p>
                      <CButton color="primary" class="btn-gradient rounded-pill px-5 py-3" @click="router.push('/')">Về trang chủ</CButton>
                   </CCol>
                </CRow>

                <!-- PAGINATION AREA -->
                <div v-if="totalProducts > 0" class="d-flex justify-content-center pt-4 border-top">
                   <CPagination aria-label="Product pagination" class="shadow-sm rounded-pill overflow-hidden">
                      <CPaginationItem :disabled="currentPage === 0" href="#" @click.prevent="changePage(currentPage - 1)">Trước</CPaginationItem>
                      <CPaginationItem v-for="page in totalPages" :key="page" 
                                      :active="page - 1 === currentPage"
                                      href="#" 
                                      @click.prevent="changePage(page - 1)">
                         {{ page }}
                      </CPaginationItem>
                      <CPaginationItem :disabled="currentPage === totalPages - 1" href="#" @click.prevent="changePage(currentPage + 1)">Sau</CPaginationItem>
                   </CPagination>
                </div>
             </div>
          </CCol>
       </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import apiClient from '../../services/api'
import { CIcon } from '@coreui/icons-vue'
import { cilCart, cilFindInPage, cilList, cilTags, cilChevronRight } from '@coreui/icons'

const route = useRoute()
const router = useRouter()

const DEFAULT_IMAGE = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMDAiIGhlaWdodD0iMzAwIiB2aWV3Qm94PSIwIDAgMzAwIDMwMCI+PHJlY3Qgd2lkdGg9IjMwMCIgaGVpZ2h0PSIzMDAiIGZpbGw9IiNlZWUiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzk5OSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=="

const products = ref([])
const loading = ref(true)
const searchQuery = ref('')
const loadingCartId = ref(null)

const categories = ref([])
const brands = ref([])
const selectedCategory = ref(null)
const selectedBrand = ref(null)

// Pagination state
const currentPage = ref(0)
const pageSize = ref(12)
const totalProducts = ref(0)

const totalPages = computed(() => {
  return Math.ceil(totalProducts.value / pageSize.value)
})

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

const loadProducts = async () => {
  loading.value = true;
  searchQuery.value = route.query.q || '';
  
  try {
    let url = '/catalog/products';
    // Logic tìm kiếm: Nếu có query q, tìm theo tên, ngược lại lấy tất cả có phân trang
    const params = {
      page: currentPage.value,
      size: pageSize.value
    };
    
    if (searchQuery.value) {
      params.name = searchQuery.value;
    } else if (selectedCategory.value) {
      params.categoryId = selectedCategory.value;
    } else if (selectedBrand.value) {
      params.brandId = selectedBrand.value;
    }

    const res = await apiClient.get(url, { params });
    
    // Xử lý dữ liệu trả về từ Spring Page object hoặc list
    if (res.data.content) {
       products.value = res.data.content;
       totalProducts.value = res.data.totalElements;
    } else {
       // Fallback nếu API không trả về Page object
       products.value = res.data || [];
       totalProducts.value = products.value.length;
    }
  } catch (err) {
    console.error("Lỗi tìm kiếm sản phẩm:", err);
    products.value = [];
    totalProducts.value = 0;
  } finally {
    loading.value = false;
  }
}

const changePage = (page) => {
  currentPage.value = page;
  loadProducts();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

const addToCart = async (product) => {
  loadingCartId.value = product.id;
  try {
    await apiClient.post('/shop/cart', null, { params: { productId: product.id, quantity: 1 } });
    alert(`🛒 Đã thêm [${product.productName}] vào giỏ hàng!`);
  } catch (error) {
    alert("Vui lòng đăng nhập để mua hàng.");
  } finally {
    loadingCartId.value = null;
  }
}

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

const filterByCategory = (id) => {
  selectedCategory.value = (selectedCategory.value === id) ? null : id;
  selectedBrand.value = null;
  searchQuery.value = '';
  currentPage.value = 0;
  loadProducts();
}

const filterByBrand = (id) => {
  selectedBrand.value = (selectedBrand.value === id) ? null : id;
  selectedCategory.value = null;
  searchQuery.value = '';
  currentPage.value = 0;
  loadProducts();
}

watch(() => route.query.q, () => {
  currentPage.value = 0;
  selectedCategory.value = null;
  selectedBrand.value = null;
  loadProducts();
});

onMounted(() => {
  loadCategories();
  loadBrands();
  loadProducts();
})
</script>

<style scoped>
.fw-black { font-weight: 950; }
.tracking-tight { letter-spacing: -0.05em; }
.ls-1 { letter-spacing: 0.1em; }
.uppercase { text-transform: uppercase; }
.extra-small { font-size: 0.75rem; }
.z-index-2 { z-index: 2; }

.search-header { min-height: 250px; background: #0f172a; border-radius: 0 0 40px 40px; }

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

.img-zoom-wrapper { height: 220px; display: flex; align-items: center; justify-content: center; }
.product-main-img { max-height: 85%; transition: 0.6s cubic-bezier(0.16, 1, 0.3, 1); filter: drop-shadow(0 15px 25px rgba(0,0,0,0.1)); }
.card-hover-effect:hover .product-main-img { transform: scale(1.1) translateY(-10px); }

.product-title { font-size: 1rem; cursor: pointer; transition: 0.3s; line-height: 1.4; height: 2.8rem; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.product-title:hover { color: var(--color-primary) !important; }

.add-cart-btn { width: 44px; height: 44px; border: none; font-size: 1rem; }

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;  
  overflow: hidden;
  height: 2.8rem;
}

.product-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  overflow: hidden;
}
.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.1) !important;
}
.product-img-wrapper {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.custom-img {
  max-height: 100%;
  object-fit: contain;
}
.btn-buy:hover {
  background-color: #0b5ed7;
  transform: scale(1.02);
}
</style>
