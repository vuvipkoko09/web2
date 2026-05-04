<template>
  <div class="client-layout d-flex flex-column min-vh-100 bg-white">

    <!-- MAIN NAVBAR -->
    <nav class="navbar navbar-expand-lg glass-nav sticky-top py-3">
      <CContainer>
        <router-link class="navbar-brand fs-2 brand-text me-lg-5 fw-black" to="/">
          E-SHOP<span class="text-dark opacity-25">.</span>
        </router-link>
        
        <button class="navbar-toggler border-0 shadow-none" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent">
          <CIcon icon="cil-menu" size="xl" />
        </button>

        <div class="collapse navbar-collapse" id="navbarContent">
          <ul class="navbar-nav me-auto mb-2 mb-lg-0 fw-bold extra-small uppercase ls-1">
            <li class="nav-item me-4"><router-link class="nav-link text-dark nav-link-custom" to="/">Trang chủ</router-link></li>
            <li class="nav-item me-4"><router-link class="nav-link text-dark nav-link-custom" to="/products">Sản phẩm</router-link></li>
            <li class="nav-item me-4"><router-link class="nav-link text-dark nav-link-custom" to="/contact">Liên hệ</router-link></li>
          </ul>
          
          <!-- REFINED SEARCH BAR -->
          <form class="search-form mx-auto position-relative" @submit.prevent="handleSearch">
            <CFormInput type="search" v-model="searchQuery" 
                        class="search-input rounded-pill border-0 ps-4 pe-5" 
                        placeholder="Tìm kiếm cảm hứng mua sắm..." />
            <CButton type="submit" class="search-btn position-absolute end-0 top-0 bottom-0 m-1 rounded-circle p-0 d-flex align-items-center justify-content-center">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 512 512" fill="white">
                <path d="M456.69,421.39,362.6,327.3a173.81,173.81,0,1,0-35.31,35.31L421.39,456.69a25,25,0,0,0,35.3-35.3ZM101.7,301.69a141.42,141.42,0,1,1,141.42,141.42A141.58,141.58,0,0,1,101.7,301.69Z"/>
              </svg>
            </CButton>
          </form>

          <div class="d-flex align-items-center ms-auto mt-3 mt-lg-0">
            <!-- CART ICON -->
            <div class="position-relative me-4 cursor-pointer cart-trigger" @click="router.push('/cart')">
               <CIcon icon="cil-cart" size="xl" class="text-dark" />
               <span v-if="cartItemCount > 0" class="cart-badge position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                 {{ cartItemCount }}
               </span>
               <span v-else class="badge-dot position-absolute top-0 start-100 translate-middle"></span>
            </div>
            
            <!-- USER ACTIONS -->
            <CDropdown variant="nav-item" v-if="user" class="ms-2">
              <CDropdownToggle :caret="false" color="light" class="user-pill rounded-pill border-0 px-4 fw-bold">
                <div class="d-flex align-items-center">
                   <div class="user-avatar-mini me-2 rounded-circle bg-primary text-white d-flex align-items-center justify-content-center">
                      {{ user.userName.charAt(0).toUpperCase() }}
                   </div>
                   {{ user.userDetails?.lastName || user.userName }}
                </div>
              </CDropdownToggle>
              <CDropdownMenu class="border-0 shadow-premium rounded-4 mt-3 dropdown-menu-end p-2 anim-scale">
                <CDropdownItem @click="router.push('/my-profile')" class="py-2 px-3 fw-bold rounded-3">
                  <CIcon icon="cil-user" class="me-3 opacity-50"/> Tài khoản của tôi
                </CDropdownItem>
                
                <CDropdownItem v-if="user.role?.roleName === 'ROLE_ADMIN'" @click="router.push('/admin/dashboard')" class="py-2 px-3 fw-bold rounded-3 text-primary">
                  <CIcon icon="cil-speedometer" class="me-3 opacity-50"/> Bảng quản trị
                </CDropdownItem>
                
                <CDropdownDivider class="opacity-5" />
                
                <CDropdownItem @click="handleLogout" class="py-2 px-3 fw-bold text-danger rounded-3">
                  <CIcon icon="cil-account-logout" class="me-3"/> Đăng xuất
                </CDropdownItem>
              </CDropdownMenu>
            </CDropdown>
            
            <CButton v-else color="primary" class="btn-gradient rounded-pill px-4 fw-bold shadow-sm" @click="router.push('/login')">
              Đăng nhập
            </CButton>
          </div>
        </div>
      </CContainer>
    </nav>

    <!-- MAIN CONTENT -->
    <main class="flex-grow-1">
      <router-view />
    </main>

    <!-- PREMIUM FOOTER -->
    <footer class="premium-footer bg-dark text-white pt-5 pb-4">
      <CContainer>
        <CRow class="gy-5">
          <CCol lg="4" md="12">
             <h3 class="brand-text-footer mb-4 fw-black">E-SHOP<span class="text-white opacity-25">.</span></h3>
             <p class="text-white-50 lh-lg pe-lg-5">
               Nâng tầm nghệ thuật mua sắm với những bộ sưu tập công nghệ tinh tuyển, giao diện hiện đại và dịch vụ tận tâm. Khám phá phong cách sống tương lai ngay hôm nay.
             </p>
             <div class="d-flex gap-3 mt-4">
                <div class="social-icon"><CIcon icon="cib-facebook" /></div>
                <div class="social-icon"><CIcon icon="cib-instagram" /></div>
                <div class="social-icon"><CIcon icon="cib-youtube" /></div>
             </div>
          </CCol>
          
          <CCol lg="2" md="4" xs="6">
             <h6 class="fw-bold uppercase ls-1 mb-4 text-white">Khám phá</h6>
             <ul class="list-unstyled footer-links">
               <li><router-link to="/">Trang chủ</router-link></li>
               <li><router-link to="/search?q=">Sản phẩm mới</router-link></li>
               <li><router-link to="/search?q=">Bán chạy nhất</router-link></li>
               <li><router-link to="/search?q=">Ưu đãi Flash</router-link></li>
             </ul>
          </CCol>
          
          <CCol lg="2" md="4" xs="6">
             <h6 class="fw-bold uppercase ls-1 mb-4 text-white">Hỗ trợ</h6>
             <ul class="list-unstyled footer-links">
               <li><a href="#">Trung tâm trợ giúp</a></li>
               <li><a href="#">Chính sách bảo mật</a></li>
               <li><a href="#">Vận chuyển & Trả hàng</a></li>
               <li><a href="#">Liên hệ chúng tôi</a></li>
             </ul>
          </CCol>
          
          <CCol lg="4" md="4" class="text-lg-end">
             <h6 class="fw-bold uppercase ls-1 mb-4 text-white">Đăng ký bản tin</h6>
             <p class="text-white-50 small mb-4">Nhận cập nhật về các bộ sưu tập mới nhất và ưu đãi độc quyền.</p>
             <div class="newsletter-form position-relative ms-lg-auto">
               <CFormInput placeholder="Email của bạn..." class="bg-dark-light border-0 py-3 rounded-pill text-white ps-4 pe-5" />
               <CButton color="primary" class="position-absolute end-0 top-0 bottom-0 m-1 rounded-pill px-4 btn-gradient">Gửi</CButton>
             </div>
          </CCol>
        </CRow>
        
        <hr class="my-5 border-secondary opacity-25">
        
        <div class="d-flex flex-column flex-md-row justify-content-between align-items-center gap-3 text-white-50 small">
          <div>© 2026 E-SHOP Global Pro. All Rights Reserved.</div>
          <div class="d-flex gap-4">
             <a href="#" class="text-link">Điều khoản sử dụng</a>
             <a href="#" class="text-link">Cookie Policy</a>
          </div>
        </div>
      </CContainer>
    </footer>
    <!-- AI CHATBOX -->
    <AIChatbox />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { CIcon } from '@coreui/icons-vue'
import AIChatbox from '../components/AIChatbox.vue'
import apiClient, { getOrCreateCartId, clearCartId } from '../services/api'

const router = useRouter()
const user = ref(null)
const searchQuery = ref('')
const cartItemCount = ref(0)

const fetchCartCount = async () => {
  try {
    const res = await apiClient.get('/shop/cart')
    if (res.data && res.data.items) {
      cartItemCount.value = res.data.items.length
    }
  } catch (error) {
    console.error("Lỗi lấy giỏ hàng:", error)
  }
}

onMounted(() => {
  const savedUser = localStorage.getItem('user')
  if (savedUser) user.value = JSON.parse(savedUser)
  fetchCartCount()
  window.addEventListener('cart-updated', fetchCartCount)
})

const handleLogout = () => {
  window.removeEventListener('cart-updated', fetchCartCount)
  localStorage.removeItem('user')
  clearCartId() // Xóa cookie cartId hiện tại
  getOrCreateCartId() // Tạo cartId mới (Guest) cho phiên làm việc tiếp theo
  window.location.href = '/login'
}

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push(`/search?q=${encodeURIComponent(searchQuery.value.trim())}`)
  }
}
</script>

<style scoped>
.top-bar { background: var(--color-dark); font-size: 0.7rem; letter-spacing: 0.05em; }
.fw-black { font-weight: 900; }
.extra-small { font-size: 0.75rem; }
.uppercase { text-transform: uppercase; }
.ls-1 { letter-spacing: 0.1em; }

.nav-link-custom { position: relative; padding: 0.5rem 0 !important; transition: 0.3s; text-decoration: none !important; }
.nav-link-custom::after {
  content: ''; position: absolute; bottom: 0; left: 0; width: 0; height: 2px;
  background: var(--color-primary); transition: 0.3s ease;
}
.nav-link-custom:hover::after, .router-link-exact-active.nav-link-custom::after { width: 100%; }

.search-form { width: 100%; max-width: 400px; }
.search-input { background: #f1f5f9; border: 1px solid transparent !important; transition: 0.3s; }
.search-input:focus { background: white; border-color: var(--color-primary) !important; box-shadow: 0 0 0 10px rgba(99, 102, 241, 0.05) !important; }
.search-btn { background: var(--color-primary); color: white; width: 32px; height: 32px; }

.badge-dot { width: 8px; height: 8px; background: var(--color-secondary); border-radius: 50%; border: 2px solid white; box-shadow: 0 0 10px rgba(244, 63, 94, 0.5); }
.cart-badge { font-size: 0.65rem; padding: 0.4em 0.6em; border: 2px solid white; box-shadow: 0 4px 10px rgba(244, 63, 94, 0.3); }
.cart-trigger { transition: transform 0.3s; }
.cart-trigger:hover { transform: translateY(-2px); }

.user-pill { background: #f8fafc !important; }
.user-avatar-mini { width: 24px; height: 24px; font-size: 0.7rem; }

.anim-scale { animation: scaleIn 0.3s ease; transform-origin: top right; }
@keyframes scaleIn { from { opacity: 0; transform: scale(0.95); } to { opacity: 1; transform: scale(1); } }

.premium-footer { background-color: #0c0f16 !important; }
.brand-text-footer { font-size: 1.8rem; letter-spacing: -0.05em; }
.footer-links li { margin-bottom: 0.8rem; }
.footer-links a { color: rgba(255,255,255,0.5); text-decoration: none; transition: 0.3s; font-size: 0.9rem; }
.footer-links a:hover { color: white; padding-left: 5px; }

.social-icon {
  width: 40px; height: 40px; border-radius: 50%; background: rgba(255,255,255,0.05);
  display: flex; align-items: center; justify-content: center; cursor: pointer; transition: 0.3s;
}
.social-icon:hover { background: var(--color-primary); color: white; transform: translateY(-3px); }

.bg-dark-light { background: rgba(255,255,255,0.08); }
.text-link { color: inherit; text-decoration: none; }
.text-link:hover { color: white; }

.text-hover-primary { transition: color 0.3s ease; }
.text-hover-primary:hover { color: var(--color-primary) !important; }
</style>