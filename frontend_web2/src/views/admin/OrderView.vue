<template>
  <div class="order-admin animate__animated animate__fadeIn">
    <!-- PAGE HEADER -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 mt-2 gap-3">
      <div>
        <h3 class="fw-bold text-dark m-0 tracking-tight">Quản lý Đơn hàng</h3>
        <p class="text-muted small m-0 mt-1">Theo dõi tiến độ giao hàng và quản lý trạng thái vận đơn của khách hàng.</p>
      </div>
      <div class="d-flex gap-2">
        <CButton color="light" class="premium-card text-dark border-0 px-3 shadow-sm d-flex align-items-center fw-semibold" @click="loadOrders">
          <CIcon :icon="cilReload" class="me-2" :class="{'rotating': loading}" /> Làm mới danh sách
        </CButton>
      </div>
    </div>

    <!-- SUMMARY MINI CARDS (Optional logic if needed later) -->

    <!-- DATA TABLE -->
    <CCard class="premium-card border-0">
      <CCardBody class="p-0">
        <div class="table-responsive">
          <CTable align="middle" hover class="mb-0 premium-table">
            <CTableHead>
              <CTableRow>
                <CTableHeaderCell class="ps-4">MÃ ĐƠN</CTableHeaderCell>
                <CTableHeaderCell>KHÁCH HÀNG</CTableHeaderCell>
                <CTableHeaderCell>THỜI GIAN ĐẶT</CTableHeaderCell>
                <CTableHeaderCell>TỔNG THANH TOÁN</CTableHeaderCell>
                <CTableHeaderCell>TRẠNG THÁI</CTableHeaderCell>
                <CTableHeaderCell class="text-center pe-4">QUY TRÌNH</CTableHeaderCell>
              </CTableRow>
            </CTableHead>
            <CTableBody>
              <CTableRow v-for="order in orders" :key="order.id">
                <CTableDataCell class="ps-4 fw-bold text-muted small">#ORD-{{ order.id }}</CTableDataCell>
                <CTableDataCell>
                  <div class="d-flex align-items-center">
                    <div class="avatar-box me-3 rounded-circle bg-primary-subtle text-primary fw-bold d-flex align-items-center justify-content-center">
                      {{ (order.user?.userName || 'A').charAt(0).toUpperCase() }}
                    </div>
                    <div>
                      <div class="fw-bold text-dark">{{ order.user?.userName || 'Khách vãng lai' }}</div>
                      <div class="extra-small text-muted">{{ order.user?.userDetails?.phoneNumber || 'Không có SDT' }}</div>
                    </div>
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="small text-dark">{{ formatDate(order.orderedDate) }}</div>
                </CTableDataCell>
                <CTableDataCell>
                  <span class="fw-bold text-danger fs-6">{{ formatPrice(order.total) }}</span>
                </CTableDataCell>
                <CTableDataCell>
                  <CBadge :color="getStatusColor(order.status)" class="badge-premium shadow-sm">
                    {{ translateStatus(order.status) }}
                  </CBadge>
                </CTableDataCell>
                <CTableDataCell class="text-center pe-4">
                  <CDropdown placement="bottom-end">
                    <CDropdownToggle color="light" size="sm" class="rounded-pill shadow-sm fw-bold border-0 px-3">
                      Xử lý đơn
                    </CDropdownToggle>
                    <CDropdownMenu class="border-0 shadow-lg rounded-3 mt-2">
                       <CDropdownHeader class="fw-bold extra-small text-uppercase opacity-50">Cập nhật trạng thái</CDropdownHeader>
                       <CDropdownItem @click="updateOrderStatus(order.id, 'SHIPPING')" class="fw-medium py-2">
                         <CIcon :icon="cilTruck" class="me-2 text-info" /> Đang giao hàng
                       </CDropdownItem>
                       <CDropdownItem @click="updateOrderStatus(order.id, 'DELIVERED')" class="fw-medium text-success py-2">
                         <CIcon :icon="cilCheckCircle" class="me-2 text-success" /> Hoàn thành đơn
                       </CDropdownItem>
                       <CDropdownDivider />
                       <CDropdownItem @click="updateOrderStatus(order.id, 'CANCELED')" class="fw-medium text-danger py-2">
                         <CIcon :icon="cilXCircle" class="me-2 text-danger" /> Hủy bỏ đơn hàng
                       </CDropdownItem>
                    </CDropdownMenu>
                  </CDropdown>
                </CTableDataCell>
              </CTableRow>

              <CTableRow v-if="orders.length === 0 && !loading">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CIcon :icon="cilInbox" size="3xl" class="text-muted mb-3 opacity-25" />
                  <p class="text-muted fw-bold">Hiện chưa có đơn hàng nào cần xử lý.</p>
                </CTableDataCell>
              </CTableRow>

              <CTableRow v-if="loading">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CSpinner color="primary" variant="grow" size="sm" class="me-2" />
                  <span class="text-muted small fw-bold">Đang đồng bộ dữ liệu vận đơn...</span>
                </CTableDataCell>
              </CTableRow>
            </CTableBody>
          </CTable>
        </div>
      </CCardBody>
    </CCard>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import apiClient from '../../services/api'
import { 
  cilReload, cilInbox, cilTruck, cilCheckCircle, cilXCircle, cilOptions 
} from '@coreui/icons'
import { CIcon } from '@coreui/icons-vue'

const orders = ref([])
const loading = ref(false)

const formatPrice = (price) => {
  if (!price) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
}

const formatDate = (dateStr) => {
  if (!dateStr) return 'N/A';
  return new Date(dateStr).toLocaleString('vi-VN');
}

const translateStatus = (status) => {
  switch(status?.toUpperCase()) {
    case 'PAYMENT_EXPECTED': return 'Chờ xử lý';
    case 'SHIPPING': return 'Đang giao';
    case 'DELIVERED': return 'Đã giao';
    case 'CANCELED': return 'Đã hủy';
    default: return status || 'N/A';
  }
}

const getStatusColor = (status) => {
  switch(status?.toUpperCase()) {
    case 'PAYMENT_EXPECTED': return 'warning';
    case 'SHIPPING': return 'info';
    case 'DELIVERED': return 'success';
    case 'CANCELED': return 'danger';
    default: return 'secondary';
  }
}

const loadOrders = async () => {
  loading.value = true;
  try {
    const response = await apiClient.get('/shop/orders');
    orders.value = (response.data || []).sort((a,b) => b.id - a.id);
  } catch (error) {
    console.error("Lỗi:", error);
  } finally {
    setTimeout(() => { loading.value = false; }, 400);
  }
}

const updateOrderStatus = async (id, status) => {
  if (!confirm(`Xác nhận chuyển trạng thái đơn hàng #${id} sang [${translateStatus(status)}]?`)) return;
  
  try {
    await apiClient.put(`/shop/orders/${id}/status`, null, {
      params: { status }
    });
    // Giao diện lạc quan (Optimistic UI)
    const o = orders.value.find(x => x.id === id);
    if (o) o.status = status;
  } catch (err) {
    alert("Không thể cập nhật trạng thái. Vui lòng thử lại.");
  }
}

onMounted(loadOrders)
</script>

<style scoped>
.tracking-tight { letter-spacing: -0.025em; }
.extra-small { font-size: 0.65rem; }
.avatar-box { width: 36px; height: 36px; font-size: 0.9rem; flex-shrink: 0; }

.rotating { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

/* Dropdown override */
:deep(.dropdown-toggle::after) { display: none; }
</style>
