<template>
  <div class="review-admin animate__animated animate__fadeIn">
    <!-- PAGE HEADER -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 mt-2 gap-3">
      <div>
        <h3 class="fw-bold text-dark m-0 tracking-tight">Quản lý Đánh giá</h3>
        <p class="text-muted small m-0 mt-1">Xem và quản lý tất cả các phản hồi, đánh giá từ khách hàng trên toàn bộ sản phẩm.</p>
      </div>
      <div class="d-flex gap-2">
        <CButton color="light" class="premium-card text-dark border-0 px-3 shadow-sm d-flex align-items-center fw-semibold" @click="fetchReviews">
          <CIcon icon="cil-reload" class="me-2" :class="{'rotating': loading}" /> Làm mới
        </CButton>
      </div>
    </div>

    <!-- DATA TABLE -->
    <CCard class="premium-card border-0">
      <CCardBody class="p-0">
        <div class="table-responsive">
          <CTable align="middle" hover class="mb-0 premium-table">
            <CTableHead>
              <CTableRow>
                <CTableHeaderCell class="ps-4">MÃ ID</CTableHeaderCell>
                <CTableHeaderCell>SẢN PHẨM</CTableHeaderCell>
                <CTableHeaderCell>KHÁCH HÀNG</CTableHeaderCell>
                <CTableHeaderCell>SỐ SAO</CTableHeaderCell>
                <CTableHeaderCell>BÌNH LUẬN</CTableHeaderCell>
                <CTableHeaderCell class="text-center pe-4">THAO TÁC</CTableHeaderCell>
              </CTableRow>
            </CTableHead>
            <CTableBody>
              <CTableRow v-for="rev in reviews" :key="rev.id">
                <CTableDataCell class="ps-4 fw-bold text-muted small">#R-{{ rev.id }}</CTableDataCell>
                <CTableDataCell>
                  <div class="fw-bold text-dark">{{ rev.product?.productName || 'N/A' }}</div>
                  <div class="extra-small text-muted">ID: {{ rev.product?.id }}</div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="d-flex align-items-center">
                    <div class="avatar-sm me-2 rounded-circle bg-light text-dark fw-bold d-flex align-items-center justify-content-center border">
                      {{ rev.user?.userName?.charAt(0).toUpperCase() || '?' }}
                    </div>
                    <span class="small fw-semibold">{{ rev.user?.userName || 'Ẩn danh' }}</span>
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="d-flex text-warning">
                    <CIcon v-for="i in 5" :key="i" :icon="cilStar" size="sm" :class="i <= rev.rating ? '' : 'opacity-25'" />
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="small text-muted text-truncate" style="max-width: 300px;" :title="rev.comment">
                    {{ rev.comment || '(Không có bình luận)' }}
                  </div>
                </CTableDataCell>
                <CTableDataCell class="text-center pe-4">
                  <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2 text-danger" @click="handleDelete(rev.id)">
                    <CIcon icon="cil-trash" size="sm" />
                  </CButton>
                </CTableDataCell>
              </CTableRow>

              <CTableRow v-if="reviews.length === 0 && !loading">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CIcon icon="cil-inbox" size="3xl" class="text-muted mb-3 opacity-25" />
                  <p class="text-muted fw-bold">Chưa có đánh giá nào được ghi nhận.</p>
                </CTableDataCell>
              </CTableRow>

              <CTableRow v-if="loading">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CSpinner color="primary" variant="grow" size="sm" class="me-2" />
                  <span class="text-muted small fw-bold">Đang tải danh sách đánh giá...</span>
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
import { cilReload, cilTrash, cilStar, cilInbox } from '@coreui/icons'
import { CIcon } from '@coreui/icons-vue'

const reviews = ref([])
const loading = ref(false)

const fetchReviews = async () => {
  loading.value = true;
  try {
    const res = await apiClient.get('/recommendations/all');
    reviews.value = res.data || [];
  } catch (err) { 
    console.error("Lỗi lấy đánh giá:", err);
    reviews.value = []; 
  }
  finally { setTimeout(() => { loading.value = false; }, 400); }
}

const handleDelete = async (id) => {
  if (confirm("Bạn có chắc chắn muốn xóa đánh giá này không? Hành động này không thể hoàn tác.")) {
    try {
      await apiClient.delete(`/recommendations/${id}`);
      fetchReviews();
    } catch(err) { 
      console.error(err);
      alert("Lỗi khi xóa đánh giá."); 
    }
  }
}

onMounted(fetchReviews)
</script>

<style scoped>
.tracking-tight { letter-spacing: -0.025em; }
.avatar-sm { width: 24px; height: 24px; font-size: 0.7rem; flex-shrink: 0; }
.rotating { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

.premium-table thead th {
  background-color: #f8fafc;
  color: #64748b;
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding: 1rem;
  border-bottom: 1px solid #e2e8f0;
}

.premium-table tbody td {
  padding: 1rem;
  border-bottom: 1px solid #f1f5f9;
}
</style>
