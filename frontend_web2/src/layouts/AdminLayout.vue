<template>
  <div class="admin-layout">
    <!-- SIDEBAR HIỆN ĐẠI -->
    <CSidebar class="admin-sidebar shadow-lg border-0" 
              color-scheme="dark"
              position="fixed" 
              :unfoldable="false">
      <CSidebarBrand class="sidebar-logo d-flex align-items-center justify-content-center py-4">
        <div class="logo-icon bg-primary rounded-3 me-2 shadow-sm d-flex align-items-center justify-content-center" style="width: 35px; height: 35px;">
          <CIcon icon="cil-bolt" class="text-white" size="lg" />
        </div>
        <span class="fs-4 fw-bold tracking-tight text-white m-0">ADMIN<span class="text-primary">PRO</span></span>
      </CSidebarBrand>
      
      <CSidebarNav class="px-2 mt-3 flex-column d-flex gap-1" style="list-style: none;">
        <router-link to="/admin/dashboard" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-speedometer" class="nav-icon" /> Dashboard
        </router-link>
        
        <div class="text-uppercase small fw-bold opacity-50 px-3 mb-2 mt-3 text-white">Quản lý sản phẩm</div>
        <router-link to="/admin/products" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-basket" class="nav-icon" /> Sản phẩm
        </router-link>
        <router-link to="/admin/categories" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-folder-open" class="nav-icon" /> Danh mục
        </router-link>
        <router-link to="/admin/brands" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-tag" class="nav-icon" /> Thương hiệu
        </router-link>
        <router-link to="/admin/banners" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-image" class="nav-icon" /> Banner & QC
        </router-link>

        <div class="text-uppercase small fw-bold opacity-50 px-3 mb-2 mt-4 text-white">Giao dịch & User</div>
        <router-link to="/admin/orders" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-cart" class="nav-icon" /> Đơn hàng
        </router-link>
        <router-link to="/admin/users" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-people" class="nav-icon" /> Users
        </router-link>
        <router-link to="/admin/reviews" class="nav-item-premium d-flex align-items-center text-decoration-none mb-1" active-class="active">
          <CIcon icon="cil-star" class="nav-icon" /> Đánh giá
        </router-link>
      </CSidebarNav>
    </CSidebar>

    <div class="admin-main-wrapper">
      <!-- HEADER GLASSMORPHISM -->
      <CHeader position="sticky" class="admin-header border-0 px-4 py-2">
        <div class="d-flex align-items-center">
          <div class="breadcrumb-mini d-none d-md-flex align-items-center gap-2">
            <CIcon icon="cil-home" class="text-muted" size="sm" />
            <span class="text-muted small">/</span>
            <span class="fw-bold text-dark small text-uppercase tracking-wider">Trang quản trị</span>
          </div>
        </div>

        <div class="d-flex align-items-center gap-3">
          <router-link to="/" class="btn-home-back rounded-pill px-3 py-1 fw-bold text-decoration-none d-flex align-items-center">
            <CIcon icon="cil-external-link" class="me-2" /> <span class="d-none d-sm-inline">Xem cửa hàng</span>
          </router-link>

          <div class="v-divider mx-2"></div>

          <CDropdown variant="nav-item" placement="bottom-end">
            <CDropdownToggle :caret="false" class="profile-toggle border-0 p-0 bg-transparent">
              <div v-if="user" class="user-profile-box d-flex align-items-center gap-2 p-1 pe-3 rounded-pill bg-white shadow-sm border">
                <div class="avatar-box bg-primary-gradient text-white rounded-circle d-flex align-items-center justify-content-center">
                  {{ user.userName?.[0].toUpperCase() || 'A' }}
                </div>
                <div class="d-none d-md-block">
                  <div class="fw-bold text-dark lh-1" style="font-size: 0.85rem;">{{ user.userDetails?.lastName || user.userName }}</div>
                  <small class="text-muted" style="font-size: 0.7rem;">Admin Account</small>
                </div>
              </div>
            </CDropdownToggle>
            <CDropdownMenu class="border-0 shadow-lg p-2 mt-2 rounded-4">
              <CDropdownItem @click="handleLogout" class="rounded-pill px-4 text-danger fw-bold d-flex align-items-center" style="cursor: pointer;">
                <CIcon icon="cil-account-logout" class="me-2" /> Đăng xuất
              </CDropdownItem>
            </CDropdownMenu>
          </CDropdown>
        </div>
      </CHeader>
      
      <CContainer fluid class="p-4 content-animate">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </CContainer>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { CIcon } from '@coreui/icons-vue'

const router = useRouter()
const user = ref(null)

onMounted(() => {
  const savedUser = localStorage.getItem('user')
  if (savedUser) user.value = JSON.parse(savedUser)
})

const handleLogout = () => {
  if(confirm("Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?")) {
    localStorage.removeItem('user');
    router.push('/login');
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.admin-layout {
  font-family: 'Inter', sans-serif;
  min-height: 100vh;
  background-color: #f8fafc;
}

.admin-sidebar {
  width: 280px;
  background-color: #0f172a !important;
  border-right: 0 !important;
}

.sidebar-logo {
  border-bottom: 1px solid rgba(255,255,255,0.05);
}

.logo-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.nav-item-premium {
  border-radius: 8px !important;
  color: #94a3b8 !important; /* Muted slate for non-active */
  padding: 10px 16px !important;
  transition: all 0.2s ease;
  font-weight: 500;
}

.nav-item-premium:hover {
  color: #f8fafc !important;
  background-color: rgba(255,255,255,0.05) !important;
  transform: translateX(4px);
}

.nav-item-premium.active {
  background: linear-gradient(90deg, #3b82f6 0%, #2563eb 100%) !important;
  color: #fff !important;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.nav-icon {
  width: 20px;
  height: 20px;
  margin-right: 12px;
  transition: transform 0.2s;
}

.nav-item-premium:hover .nav-icon {
  transform: scale(1.1);
}

.admin-main-wrapper {
  margin-left: 280px;
  min-height: 100vh;
}

.admin-header {
  background-color: rgba(255, 255, 255, 0.8) !important;
  backdrop-filter: blur(12px) !important;
  height: 70px;
  display: flex !important;
  align-items: center !important;
  justify-content: space-between !important;
  border-bottom: 1px solid rgba(0,0,0,0.05) !important;
  z-index: 1000;
}

.btn-home-back {
  background-color: #eff6ff;
  color: #2563eb;
  font-size: 0.85rem;
  transition: all 0.2s ease;
}

.btn-home-back:hover {
  background-color: #dbeafe;
  color: #1d4ed8;
  transform: translateY(-1px);
}

.user-profile-box {
  cursor: pointer;
  transition: all 0.2s;
}

.user-profile-box:hover {
  background-color: #f1f5f9 !important;
  border-color: #cbd5e1 !important;
}

.avatar-box {
  width: 32px;
  height: 32px;
  font-size: 0.8rem;
  font-weight: bold;
}

.bg-primary-gradient {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.v-divider {
  width: 1px;
  height: 24px;
  background-color: #e2e8f0;
}

/* Transitions */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

/* Tracking Tight */
.tracking-tight { letter-spacing: -0.025em; }
.tracking-wider { letter-spacing: 0.05em; }

@media (max-width: 991.98px) {
  .admin-sidebar {
    width: 0;
    transform: translateX(-100%);
  }
  .admin-main-wrapper {
    margin-left: 0;
  }
}
</style>