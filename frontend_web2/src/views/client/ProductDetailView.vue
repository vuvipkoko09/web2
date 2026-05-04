<template>
  <div class="product-detail-page pb-5 bg-white">
    <CContainer class="py-5">
      <!-- LOADING STATE -->
      <CRow v-if="loading" class="text-center py-5 my-5">
        <CCol>
           <CSpinner color="primary" size="xl" />
           <h4 class="mt-4 text-muted fw-bold">Đang tải tuyệt tác công nghệ...</h4>
        </CCol>
      </CRow>
      
      <!-- PRODUCT CONTENT -->
      <template v-else-if="product">
         <!-- BREADCRUMB (Optional Luxury Touch) -->
         <div class="mb-4 extra-small uppercase ls-1 fw-bold text-muted entry-fade">
            Trang chủ / {{ product.category?.name }} / <span class="text-dark">{{ product.productName }}</span>
         </div>

         <CRow class="align-items-start g-lg-5 entry-fade" style="animation-delay: 0.1s">
            <!-- LEFT: IMAGE SHOWCASE -->
            <CCol lg="6" class="mb-5 mb-lg-0">
               <div class="product-gallery premium-card p-5 bg-light-subtle d-flex align-items-center justify-content-center border-0 overflow-hidden shadow-premium">
                  <img :src="getImageUrl(product.imagePath)" 
                       @error="(e) => e.target.src = DEFAULT_IMAGE" 
                       class="img-fluid anim-float main-product-img" alt="product-image" />
               </div>
            </CCol>
            
            <!-- RIGHT: PRODUCT INFO -->
            <CCol lg="6">
               <div class="ps-lg-4">
                  <div class="d-flex align-items-center gap-2 mb-3">
                     <CBadge color="primary" class="badge-premium-2 bg-indigo">{{ product.brand?.name }}</CBadge>
                     <CBadge color="dark" class="badge-premium-2 opacity-50">{{ product.category?.name }}</CBadge>
                  </div>
                  
                  <h1 class="display-5 fw-black text-dark mb-3 tracking-tight">{{ product.productName }}</h1>
                  
                  <div class="d-flex align-items-center gap-3 mb-4">
                     <div class="fs-1 fw-black text-primary">{{ formatPrice(product.price) }}</div>
                     <div v-if="product.availability > 0" class="text-success small fw-bold">
                        <CIcon icon="cil-check-circle" class="me-1" /> Còn {{ product.availability }} trong kho
                     </div>
                     <div v-else class="text-danger small fw-bold">
                        <CIcon icon="cil-circle" class="me-1" /> Hết hàng
                     </div>
                  </div>

                  <hr class="opacity-5 my-4">

                  <!-- ACTIONS -->
                  <div class="row g-3 mb-5">
                     <CCol sm="4">
                        <div class="quantity-picker p-2 rounded-pill border d-flex align-items-center justify-content-between bg-white shadow-sm">
                           <CButton color="light" class="rounded-circle p-0 d-flex align-items-center justify-content-center" style="width: 36px; height: 36px;" @click="quantity > 1 ? quantity-- : null" :disabled="product.availability <= 0">-</CButton>
                           <input type="number" v-model.number="quantity" class="form-control border-0 text-center fw-black fs-5 p-0 bg-transparent" style="width: 40px" readonly />
                           <CButton color="light" class="rounded-circle p-0 d-flex align-items-center justify-content-center" style="width: 36px; height: 36px;" @click="quantity < product.availability ? quantity++ : null" :disabled="product.availability <= 0">+</CButton>
                        </div>
                     </CCol>
                     <CCol sm="8">
                         <CButton class="w-100 h-100 btn-gradient rounded-pill fw-black fs-5 shadow-lg d-flex align-items-center justify-content-center"
                                  :disabled="product.availability <= 0 || adding"
                                  @click="addToCart">
                            <CSpinner v-if="adding" size="sm" class="me-2" />
                            <svg v-else xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 512 512" fill="white" class="me-2">
                               <path d="M176,416a32,32,0,1,0,32,32A32,32,0,0,0,176,416Zm192,0a32,32,0,1,0,32,32A32,32,0,0,0,368,416ZM463.9,134.4a16,16,0,0,0-12.8-6.4H124.7L114.2,80.5A32,32,0,0,0,82.8,56H32V88H82.8l50.2,251.1A32,32,0,0,0,164.4,363.3L400,363.3a32,32,0,0,0,29.3-19.1l54.1-150.4A16,16,0,0,0,463.9,134.4Z"/>
                            </svg>
                            {{ product.availability > 0 ? 'THÊM VÀO GIỎ' : 'HẾT HÀNG' }}
                         </CButton>
                     </CCol>
                  </div>

                  <!-- DETAILS TABS (Simplified for Luxury look) -->
                  <div class="product-description">
                     <h6 class="fw-black uppercase ls-1 small mb-3 text-dark">Mô tả sản phẩm</h6>
                     <p class="text-secondary lh-lg mb-4">
                       {{ product.description || 'Sản phẩm cao cấp mang lại trải nghiệm tuyệt vời cho người dùng. Thiết kế tinh tế, hiệu năng mạnh mẽ chuẩn flagship.' }}
                     </p>
                  </div>

                  <!-- TRUST INDICATORS -->
                  <div class="bg-light p-4 rounded-4 d-flex justify-content-between shadow-sm">
                     <div class="text-center">
                        <CIcon icon="cil-truck" size="xl" class="text-primary mb-1" />
                        <div class="extra-small fw-bold">Siêu tốc</div>
                     </div>
                     <div class="text-center border-start border-end px-4">
                        <CIcon icon="cil-shield-alt" size="xl" class="text-primary mb-1" />
                        <div class="extra-small fw-bold">Chính hãng</div>
                     </div>
                     <div class="text-center">
                        <CIcon icon="cil-history" size="xl" class="text-primary mb-1" />
                        <div class="extra-small fw-bold">30 Ngày đổi trả</div>
                     </div>
                  </div>
               </div>
            </CCol>
         </CRow>

         <!-- SECTION: SAME CATEGORY (Related) -->
         <div v-if="relatedProducts.length > 0" class="mt-5 pt-5 entry-fade" style="animation-delay: 0.3s">
            <div class="d-flex justify-content-between align-items-end mb-4">
               <h2 class="fw-black text-dark m-0 tracking-tight">Sản Phẩm Tương Tự</h2>
               <router-link to="/search?q=" class="text-primary-light small fw-bold text-decoration-none">Khám phá tất cả</router-link>
            </div>
            <CRow class="g-4">
               <CCol xs="12" sm="6" md="4" lg="3" v-for="related in relatedProducts.slice(0, 4)" :key="related.id">
                  <CCard class="h-100 premium-card p-0 border-0 shadow-premium card-hover-effect">
                     <div class="p-4 text-center cursor-pointer" @click="changeProduct(related.id)">
                        <img :src="getImageUrl(related.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE" class="img-fluid rounded-3" style="max-height: 150px" />
                     </div>
                     <CCardBody class="p-4 pt-0">
                        <h6 class="fw-bold product-title text-dark mb-2 text-truncate" @click="changeProduct(related.id)">{{ related.productName }}</h6>
                        <div class="fw-black text-primary">{{ formatPrice(related.price) }}</div>
                     </CCardBody>
                  </CCard>
               </CCol>
            </CRow>
         </div>

         <!-- SECTION: SAME BRAND -->
         <div v-if="brandProducts.length > 0" class="mt-5 pt-5 entry-fade" style="animation-delay: 0.4s">
            <div class="d-flex justify-content-between align-items-end mb-4">
               <h2 class="fw-black text-dark m-0 tracking-tight">Cùng Thương Hiệu <span class="text-primary">{{ product.brand?.name }}</span></h2>
            </div>
            <CRow class="g-4">
               <CCol xs="12" sm="6" md="4" lg="3" v-for="bProd in brandProducts.slice(0, 4)" :key="bProd.id">
                  <CCard class="h-100 premium-card p-0 border-0 shadow-premium card-hover-effect">
                     <div class="p-4 text-center cursor-pointer" @click="changeProduct(bProd.id)">
                        <img :src="getImageUrl(bProd.imagePath)" @error="(e) => e.target.src = DEFAULT_IMAGE" class="img-fluid rounded-3" style="max-height: 150px" />
                     </div>
                     <CCardBody class="p-4 pt-0">
                        <h6 class="fw-bold product-title text-dark mb-2 text-truncate" @click="changeProduct(bProd.id)">{{ bProd.productName }}</h6>
                        <div class="fw-black text-primary">{{ formatPrice(bProd.price) }}</div>
                     </CCardBody>
                  </CCard>
               </CCol>
            </CRow>
         </div>

         <!-- SECTION: REVIEWS & RECOMMENDATIONS -->
         <div class="mt-5 pt-5 border-top entry-fade" style="animation-delay: 0.5s">
            <CRow>
               <CCol lg="8">
                  <h2 class="fw-black text-dark mb-4 tracking-tight">Đánh giá từ khách hàng</h2>
                  
                  <div v-if="recommendations.length > 0" class="reviews-list mb-5">
                     <div v-for="rev in recommendations" :key="rev.id" class="review-item p-4 rounded-4 bg-light mb-3 shadow-sm border-0">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                           <div class="fw-bold text-dark">{{ rev.user?.userName || 'Khách hàng' }}</div>
                           <div class="d-flex text-warning">
                              <CIcon v-for="i in 5" :key="i" :icon="cilStar" size="sm" :class="i <= rev.rating ? '' : 'opacity-25'" />
                           </div>
                        </div>
                        <p class="text-secondary m-0">{{ rev.comment || 'Không có bình luận.' }}</p>
                     </div>
                  </div>
                  <div v-else class="text-center py-5 bg-light rounded-5 mb-5 opacity-50">
                     <CIcon icon="cil-star" size="3xl" class="mb-3" />
                     <p class="fw-bold">Chưa có đánh giá nào cho sản phẩm này.</p>
                  </div>
               </CCol>
               
               <CCol lg="4">
                  <div class="sticky-top" style="top: 100px">
                     <div class="bg-white p-4 rounded-5 shadow-premium border">
                        <h5 class="fw-black text-dark mb-4 uppercase small ls-1">Viết đánh giá của bạn</h5>
                        <div class="mb-3">
                           <label class="small fw-bold mb-2">Số sao</label>
                           <div class="d-flex gap-2">
                              <CIcon v-for="i in 5" :key="i" :icon="cilStar" size="xl" 
                                    class="cursor-pointer transition-all"
                                    :class="i <= newReview.rating ? 'text-warning' : 'text-secondary opacity-25'"
                                    @click="newReview.rating = i" />
                           </div>
                        </div>
                        <div class="mb-4">
                           <label class="small fw-bold mb-2">Bình luận</label>
                           <textarea v-model="newReview.comment" class="form-control rounded-4 border-light-subtle bg-light" rows="4" placeholder="Chia sẻ trải nghiệm của bạn..."></textarea>
                        </div>
                        <CButton class="w-100 btn-gradient rounded-pill fw-bold py-2 shadow" 
                                 :disabled="submittingReview"
                                 @click="submitReview">
                           <CSpinner v-if="submittingReview" size="sm" class="me-2" />
                           Gửi đánh giá
                        </CButton>
                     </div>
                  </div>
               </CCol>
            </CRow>
         </div>
      </template>

      <!-- NOT FOUND -->
      <CRow v-else class="text-center py-5 my-5">
         <CCol>
            <CIcon icon="cil-find-in-page" size="5xl" class="text-muted opacity-25 mb-4" />
            <h2 class="fw-black text-dark mb-4">Không tìm thấy kiệt tác này!</h2>
            <CButton color="primary" class="btn-gradient rounded-pill px-5 py-3" @click="router.push('/')">Quay lại trang chủ</CButton>
         </CCol>
      </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import apiClient from '../../services/api'
import { CIcon } from '@coreui/icons-vue'
import { cilCart, cilCheckCircle, cilHistory, cilShieldAlt, cilTruck, cilCircle, cilFindInPage, cilStar } from '@coreui/icons'

const route = useRoute()
const router = useRouter()

const product = ref(null)
const loading = ref(true)
const adding = ref(false)
const quantity = ref(1)

// Related collections
const relatedProducts = ref([])
const brandProducts = ref([])
const recommendations = ref([])
const newReview = ref({
   rating: 5,
   comment: ''
})
const submittingReview = ref(false)
const user = JSON.parse(localStorage.getItem('user') || 'null')

const DEFAULT_IMAGE = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMDAiIGhlaWdodD0iMzAwIiB2aWV3Qm94PSIwIDAgMzAwIDMwMCI+PHJlY3Qgd2lkdGg9IjMwMCIgaGVpZ2h0PSIzMDAiIGZpbGw9IiNlZWUiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzk5OSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=="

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

const loadProductDetail = async (id) => {
  loading.value = true;
  try {
    const res = await apiClient.get(`/catalog/products/${id}`);
    product.value = res.data;
    
    // Sau khi có thông tin sản phẩm, lấy thêm dữ liệu liên quan
    if (product.value) {
       loadRelatedProducts(product.value.category?.id, id);
       loadBrandProducts(product.value.brand?.id, id);
       loadRecommendations(product.value.productName);
    }
  } catch (err) {
    console.error("Lỗi lấy chi tiết sản phẩm:", err);
  } finally {
    loading.value = false;
  }
}

const loadRelatedProducts = async (catId, currentId) => {
   if (!catId) return;
   try {
      const res = await apiClient.get(`/catalog/products?categoryId=${catId}&size=10`);
      relatedProducts.value = (res.data.content || res.data || []).filter(p => p.id !== currentId);
   } catch (err) { console.error(err); }
}

const loadBrandProducts = async (brandId, currentId) => {
   if (!brandId) return;
   try {
      const res = await apiClient.get(`/catalog/products?brandId=${brandId}&size=10`);
      brandProducts.value = (res.data.content || res.data || []).filter(p => p.id !== currentId);
   } catch (err) { console.error(err); }
}
const loadRecommendations = async (productName) => {
   if (!productName) return;
   try {
      const res = await apiClient.get(`/recommendations?name=${productName}`);
      recommendations.value = res.data || [];
   } catch (err) { console.error("Lỗi lấy đánh giá:", err); }
}

const submitReview = async () => {
   if (!user) {
      alert("Vui lòng đăng nhập để đánh giá!");
      return;
   }
   if (!newReview.value.comment.trim()) {
      alert("Vui lòng nhập bình luận!");
      return;
   }
   
   submittingReview.value = true;
   try {
      await apiClient.post(`/${user.id}/recommendations/${product.value.id}`, null, {
         params: {
            rating: newReview.value.rating,
            comment: newReview.value.comment
         }
      });
      alert("Cảm ơn bạn đã đánh giá sản phẩm!");
      newReview.value.comment = '';
      loadRecommendations(product.value.productName);
   } catch (err) {
      console.error("Lỗi gửi đánh giá:", err);
      alert("Không thể gửi đánh giá lúc này.");
   } finally {
      submittingReview.value = false;
   }
}

const addToCart = async () => {
  const savedUser = localStorage.getItem('user');
  if (!savedUser) {
    alert("Vui lòng đăng nhập để mua hàng.");
    router.push('/login');
    return;
  }
  if (!product.value || quantity.value < 1) return;
  adding.value = true;
  try {
    await apiClient.post('/shop/cart', null, { params: { productId: product.value.id, quantity: quantity.value } });
    window.dispatchEvent(new Event('cart-updated'));
    alert(`🛒 Đã thêm ${quantity.value} sản phẩm vào giỏ hàng!`);
  } catch (error) {
    console.error("Cart Error:", error);
    alert("Có lỗi xảy ra khi thêm vào giỏ hàng. Vui lòng thử lại sau.");
  } finally {
    adding.value = false;
  }
}

const changeProduct = (id) => {
   router.push(`/product/${id}`);
   window.scrollTo({ top: 0, behavior: 'smooth' });
}

watch(() => route.params.id, (newId) => {
   if (newId) loadProductDetail(newId);
});

onMounted(() => {
  loadProductDetail(route.params.id);
})
</script>

<style scoped>
.fw-black { font-weight: 950; }
.tracking-tight { letter-spacing: 0; }
.ls-1 { letter-spacing: 0.1em; }
.uppercase { text-transform: uppercase; }
.extra-small { font-size: 0.75rem; }

.main-product-img { max-height: 480px; object-fit: contain; filter: drop-shadow(0 20px 40px rgba(0,0,0,0.15)); }

.badge-premium-2 { border-radius: 6px; padding: 0.6rem 1rem; font-weight: 800; font-size: 0.7rem; letter-spacing: 1px; text-transform: uppercase; }
.bg-indigo { background-color: #6366f1 !important; color: white; }

.quantity-picker { min-width: 140px; }
input[type=number]::-webkit-inner-spin-button, input[type=number]::-webkit-outer-spin-button { -webkit-appearance: none; margin: 0; }

.shadow-premium { box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.08) !important; }

.anim-float { animation: float 5s ease-in-out infinite; }
@keyframes float { 0% { transform: translateY(0px); } 50% { transform: translateY(-15px); } 100% { transform: translateY(0px); } }

.product-title { cursor: pointer; transition: 0.3s; font-size: 0.95rem; }
.product-title:hover { color: var(--color-primary) !important; }

.product-detail { min-height: 60vh; }
.custom-img {
  max-height: 400px;
  object-fit: contain;
  filter: drop-shadow(0 15px 25px rgba(0,0,0,0.1));
  transition: transform 0.4s ease;
}
.custom-img:hover { transform: scale(1.05); }
</style>
