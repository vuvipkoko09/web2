<template>
  <div class="dashboard-pro p-0 animate__animated animate__fadeIn">
    <!-- TIÊU ĐỀ & GREETING -->
    <div class="header-section mb-5 d-flex flex-column flex-md-row justify-content-between align-items-end align-items-md-center gap-3">
      <div class="greeting-box">
        <h5 class="text-primary fw-bold mb-1 opacity-75 text-uppercase tracking-widest" style="font-size: 0.75rem;">Workspace / Overview</h5>
        <h2 class="fw-bold text-dark m-0 tracking-tight">{{ getGreeting }}, <span class="text-primary">{{ userDisplayName }}</span>!</h2>
        <p class="text-muted small m-0 mt-1">Dưới đây là tóm tắt hoạt động kinh doanh của bạn hôm nay.</p>
      </div>
      <div class="action-buttons d-flex gap-2">
        <CButton color="light" class="rounded-3 border shadow-sm px-3 py-2 fw-semibold d-flex align-items-center bg-white" @click="loadDashboardData">
          <CIcon icon="cil-reload" class="me-2" :class="{'rotating': loading}" />
        </CButton>
        <CButton color="primary" class="rounded-3 shadow-sm px-4 py-2 fw-bold d-flex align-items-center" @click="router.push('/admin/products')">
          <CIcon icon="cil-plus" class="me-2" /> Thêm sản phẩm
        </CButton>
      </div>
    </div>

    <!-- BUSINESS METRICS GRID -->
    <CRow class="g-4 mb-5">
      <CCol sm="6" lg="3" v-for="(card, i) in metrics" :key="i">
        <CCard class="metric-card border-0 shadow-sm h-100 overflow-hidden">
          <CCardBody class="p-4 position-relative z-1">
            <div class="d-flex justify-content-between align-items-start mb-3">
              <div class="icon-sphere shadow-sm d-flex align-items-center justify-content-center" :style="{ background: card.bgGradient }">
                <CIcon :icon="card.icon" size="xl" :style="{ color: card.color }" />
              </div>
              <div class="trend-badge" :class="card.trendUp ? 'trend-up' : 'trend-down'">
                <CIcon :icon="card.trendUp ? 'cil-arrow-top' : 'cil-arrow-bottom'" size="sm" /> 
                {{ card.percentage }}%
              </div>
            </div>
            <div class="metric-info">
              <h3 class="fw-bold text-dark m-0 mb-1 fs-2">{{ card.value }}</h3>
              <p class="text-muted small fw-semibold text-uppercase m-0 tracking-wider">{{ card.label }}</p>
            </div>
            <!-- Sparkline Mockup -->
            <div class="sparkline-container mt-3">
              <svg viewBox="0 0 100 20" class="w-100" preserveAspectRatio="none">
                <path :d="card.sparkline" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
              </svg>
            </div>
          </CCardBody>
        </CCard>
      </CCol>
    </CRow>

    <CRow class="g-4">
      <!-- REVENUE CHART & RECENT ORDERS (MAIN CONTENT) -->
      <CCol lg="8">
        <!-- Chart Mockup -->
        <CCard class="border-0 shadow-sm rounded-4 mb-4 overflow-hidden">
          <CCardHeader class="bg-white border-0 p-4 pb-0 d-flex justify-content-between align-items-center">
            <div class="d-flex align-items-center">
              <div class="accent-line bg-primary me-3"></div>
              <h5 class="fw-bold m-0 text-dark">Phân tích doanh thu</h5>
            </div>
            <CFormSelect class="border-0 bg-light rounded-pill px-3 py-1 fw-bold small" style="width: auto;">
              <option>Tuần này</option>
              <option>Tháng này</option>
            </CFormSelect>
          </CCardHeader>
          <CCardBody class="p-0 position-relative" style="height: 250px;">
            <svg viewBox="0 0 1000 250" class="w-100 h-100" preserveAspectRatio="none">
              <defs>
                <linearGradient id="chartGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stop-color="#3b82f6" stop-opacity="0.4"/>
                  <stop offset="100%" stop-color="#3b82f6" stop-opacity="0.0"/>
                </linearGradient>
              </defs>
              <path d="M0 250 L0 150 C 100 120, 200 180, 300 100 C 400 20, 500 140, 600 90 C 700 40, 800 160, 900 60 C 950 10, 1000 80, 1000 80 L1000 250 Z" fill="url(#chartGrad)" />
              <path d="M0 150 C 100 120, 200 180, 300 100 C 400 20, 500 140, 600 90 C 700 40, 800 160, 900 60 C 950 10, 1000 80, 1000 80" fill="none" stroke="#2563eb" stroke-width="4" stroke-linecap="round" />
            </svg>
          </CCardBody>
        </CCard>

        <!-- Orders Table -->
        <CCard class="border-0 shadow-sm rounded-4 h-100">
          <CCardHeader class="bg-white border-0 p-4 d-flex align-items-center justify-content-between">
            <div class="d-flex align-items-center">
              <div class="accent-line bg-primary me-3"></div>
              <h5 class="fw-bold m-0 text-dark">Giao dịch gần đây</h5>
            </div>
            <CButton color="link" class="p-0 text-primary text-decoration-none fw-bold small" @click="router.push('/admin/orders')">
              Xem tất cả <CIcon icon="cil-arrow-right" class="ms-1" size="sm" />
            </CButton>
          </CCardHeader>
          <CCardBody class="p-0">
            <div class="table-responsive">
              <CTable hover align="middle" class="mb-0 pro-table">
                <CTableHead class="table-light-subtle">
                  <CTableRow>
                    <CTableHeaderCell class="ps-4">MÃ ĐƠN</CTableHeaderCell>
                    <CTableHeaderCell>KHÁCH HÀNG</CTableHeaderCell>
                    <CTableHeaderCell>NGÀY ĐẶT</CTableHeaderCell>
                    <CTableHeaderCell>TỔNG TIỀN</CTableHeaderCell>
                    <CTableHeaderCell class="text-center">TRẠNG THÁI</CTableHeaderCell>
                  </CTableRow>
                </CTableHead>
                <CTableBody>
                  <CTableRow v-for="order in recentOrders" :key="order.id">
                    <CTableDataCell class="ps-4 fw-bold text-muted">#ORD-{{ order.id }}</CTableDataCell>
                    <CTableDataCell>
                      <div class="fw-semibold text-dark">{{ order.user?.userName || 'Khách vãng lai' }}</div>
                      <div class="small text-muted">{{ order.user?.email || 'N/A' }}</div>
                    </CTableDataCell>
                    <CTableDataCell class="small text-muted">{{ formatDate(order.orderedDate) }}</CTableDataCell>
                    <CTableDataCell class="fw-bold text-primary">{{ formatPrice(order.total) }}</CTableDataCell>
                    <CTableDataCell class="text-center">
                      <CBadge :color="getStatusColor(order.status)" class="rounded-pill px-3 py-2 fw-bold badge-status">
                        {{ order.status }}
                      </CBadge>
                    </CTableDataCell>
                  </CTableRow>
                  <CTableRow v-if="recentOrders.length === 0">
                    <CTableDataCell colspan="5" class="text-center py-5 text-muted">
                      Chưa có giao dịch nào được ghi nhận.
                    </CTableDataCell>
                  </CTableRow>
                </CTableBody>
              </CTable>
            </div>
          </CCardBody>
        </CCard>
      </CCol>

      <!-- LOW STOCK ALERTS (SIDE CONTENT) -->
      <CCol lg="4">
        <CCard class="border-0 shadow-sm rounded-4 h-100">
          <CCardHeader class="bg-white border-0 p-4">
            <div class="d-flex align-items-center">
              <div class="accent-line bg-warning me-3"></div>
              <h5 class="fw-bold m-0 text-dark">Cảnh báo tồn kho</h5>
            </div>
          </CCardHeader>
          <CCardBody class="p-0">
            <div class="px-4 pb-4">
              <div v-for="p in lowStockProducts.slice(0, 5)" :key="p.id" class="stock-item d-flex align-items-center p-3 mb-3 rounded-3 border-start border-4 transition-all" :class="p.availability < 5 ? 'border-danger bg-danger-subtle' : 'border-warning bg-warning-subtle'">
                <div class="product-thumb me-3 rounded border bg-white p-1">
                  <img :src="getImageUrl(p.imagePath)" class="img-fluid" style="width: 40px; height: 40px; object-fit: contain;" />
                </div>
                <div class="flex-grow-1 overflow-hidden">
                  <div class="fw-bold text-dark text-truncate small">{{ p.productName }}</div>
                  <div class="small text-muted">Kho: <span class="fw-bold text-dark">{{ p.availability }}</span></div>
                </div>
                <CButton color="light" size="sm" class="ms-2 rounded-circle" @click="router.push('/admin/products')">
                  <CIcon icon="cil-pencil" size="sm" />
                </CButton>
              </div>
              <div v-if="lowStockProducts.length === 0" class="text-center py-4">
                <CIcon icon="cil-check-circle" class="text-success mb-2" size="3xl" />
                <p class="text-muted small fw-bold">Kho hàng ổn định</p>
              </div>
              <CButton v-if="lowStockProducts.length > 0" color="light" class="w-100 rounded-3 fw-bold small py-2 mt-2" @click="router.push('/admin/products')">
                Xem tất cả báo cáo kho
              </CButton>
            </div>
          </CCardBody>
        </CCard>
      </CCol>
    </CRow>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '../../services/api'
import { CIcon } from '@coreui/icons-vue'
import { 
  cilMoney, 
  cilCart, 
  cilDevices, 
  cilWarning, 
  cilReload, 
  cilPlus, 
  cilArrowTop, 
  cilArrowBottom, 
  cilArrowRight, 
  cilPencil,
  cilCheckCircle
} from '@coreui/icons'

const router = useRouter()
const loading = ref(false)
const userDisplayName = ref('Admin')

const stats = reactive({
  revenue: 0,
  orderCount: 0,
  productCount: 0,
  lowStockCount: 0
})

const recentOrders = ref([])
const lowStockProducts = ref([])

const metrics = computed(() => [
  { label: 'Doanh thu', value: formatPrice(stats.revenue), icon: cilMoney, color: '#fff', bgGradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)', trendUp: true, percentage: 12.5, sparkline: 'M0 15 L20 12 L40 14 L60 8 L80 10 L100 2' },
  { label: 'Đơn hàng', value: stats.orderCount, icon: cilCart, color: '#fff', bgGradient: 'linear-gradient(135deg, #3b82f6 0%, #2563eb 100%)', trendUp: true, percentage: 8.2, sparkline: 'M0 10 L20 15 L40 8 L60 12 L80 5 L100 10' },
  { label: 'Sản phẩm', value: stats.productCount, icon: cilDevices, color: '#fff', bgGradient: 'linear-gradient(135deg, #8b5cf6 0%, #6d28d9 100%)', trendUp: true, percentage: 4.1, sparkline: 'M0 18 L20 15 L40 16 L60 14 L80 15 L100 12' },
  { label: 'Sắp hết hàng', value: stats.lowStockCount, icon: cilWarning, color: '#fff', bgGradient: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)', trendUp: false, percentage: 2.3, sparkline: 'M0 5 L20 8 L40 12 L60 15 L80 18 L100 20' }
])

const getGreeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 12) return 'Chào buổi sáng';
  if (hour < 18) return 'Chào buổi chiều';
  return 'Chào buổi tối';
})

const loadDashboardData = async () => {
  loading.value = true;
  try {
    // Tải dữ liệu từ Catalog Service
    const resProducts = await apiClient.get('/catalog/products').catch(() => ({ data: [] }));
    const products = resProducts.data || [];
    stats.productCount = products.length;
    lowStockProducts.value = products.filter(p => p.availability < 10).sort((a,b) => a.availability - b.availability);
    stats.lowStockCount = lowStockProducts.value.length;

    // Tải dữ liệu từ Order Service
    const resOrders = await apiClient.get('/shop/orders').catch(() => ({ data: [] }));
    const orders = resOrders.data || [];
    stats.orderCount = orders.length;
    stats.revenue = orders.reduce((sum, ord) => sum + (Number(ord.total) || 0), 0);
    recentOrders.value = [...orders].sort((a,b) => b.id - a.id).slice(0, 6);

    // Cập nhật tên Admin
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
        const u = JSON.parse(savedUser);
        userDisplayName.value = u.userDetails?.lastName || u.userName || 'Admin';
    }
  } catch (error) {
    console.error("Dashboard primary error:", error);
  } finally {
    setTimeout(() => { loading.value = false }, 600);
  }
}

const formatPrice = (v) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v)
const formatDate = (d) => d ? new Date(d).toLocaleDateString('vi-VN') : '--/--/----'
const getImageUrl = (path) => path ? `http://localhost:8900${path}` : 'https://placehold.co/100x100?text=No+Img';
const getStatusColor = (s) => {
  const map = { 'Pending': 'warning', 'Processed': 'info', 'Shipped': 'primary', 'Delivered': 'success', 'Cancelled': 'danger' };
  return map[s] || 'secondary';
}

onMounted(loadDashboardData);
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&family=JetBrains+Mono&display=swap');

.dashboard-pro {
  font-family: 'Inter', sans-serif;
  background-color: transparent;
}

.tracking-tight { letter-spacing: -0.025em; }
.tracking-wider { letter-spacing: 0.05em; }
.tracking-widest { letter-spacing: 0.1em; }

/* Metrics */
.metric-card {
  border-radius: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.08) !important;
}

.icon-sphere {
  width: 50px;
  height: 50px;
  border-radius: 14px;
}

.trend-badge {
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 0.75rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 4px;
}
.trend-up { background-color: #ecfdf5; color: #10b981; }
.trend-down { background-color: #fef2f2; color: #ef4444; }

.sparkline-container { height: 25px; opacity: 0.6; }

/* Table */
.accent-line { width: 4px; height: 24px; border-radius: 4px; }
.pro-table thead th {
  font-size: 0.7rem;
  font-weight: 800;
  color: #94a3b8;
  letter-spacing: 0.05em;
  padding: 18px 12px;
  border-bottom: 2px solid #f1f5f9;
}
.pro-table tbody td { padding: 16px 12px; font-size: 0.85rem; }
.badge-status { font-size: 0.7rem; letter-spacing: 0.02em; }

/* Stock List */
.stock-item {
  border: 1px solid rgba(0,0,0,0.02);
  transition: all 0.2s;
}
.stock-item:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(0,0,0,0.04);
}
.product-thumb { width: 50px; height: 50px; flex-shrink: 0; }

.rotating { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

/* Transitions */
.animate__animated { --animate-duration: 0.6s; }
</style>