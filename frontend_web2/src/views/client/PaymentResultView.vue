<template>
  <div class="payment-result-container animate__animated animate__fadeIn">
    <CContainer class="py-5 d-flex justify-content-center">
      <CCard class="premium-card text-center p-5 shadow-lg border-0" style="max-width: 600px; width: 100%; border-radius: 20px;">
        <div v-if="success" class="result-content success-state">
          <div class="icon-wrapper bg-success bg-opacity-10 rounded-circle d-inline-flex p-4 mb-4">
            <CIcon icon="cil-check-circle" size="4xl" class="text-success animate__animated animate__bounceIn" />
          </div>
          <h2 class="fw-bold text-success mb-3">Thanh toán thành công!</h2>
          <p class="text-muted fs-5 mb-4">Cảm ơn bạn đã mua sắm tại E-SHOP PRO.</p>
          
          <div class="order-details bg-light p-4 rounded-4 mb-4 text-start">
            <div class="d-flex justify-content-between border-bottom pb-2 mb-2">
              <span class="text-muted fw-semibold">Mã đơn hàng:</span>
              <span class="fw-bold text-primary">#{{ orderId }}</span>
            </div>
            <div class="d-flex justify-content-between border-bottom pb-2 mb-2">
              <span class="text-muted fw-semibold">Phương thức:</span>
              <span class="fw-bold">{{ method === 'cod' ? 'Thanh toán khi nhận hàng (COD)' : 'Thanh toán trực tuyến (VNPAY)' }}</span>
            </div>
            <div v-if="amount" class="d-flex justify-content-between border-bottom pb-2 mb-2">
              <span class="text-muted fw-semibold">Số tiền:</span>
              <span class="fw-bold text-danger">{{ formatPrice(amount) }}</span>
            </div>
            <div v-if="bankCode" class="d-flex justify-content-between border-bottom pb-2 mb-2">
              <span class="text-muted fw-semibold">Ngân hàng:</span>
              <span class="fw-bold">{{ bankCode }}</span>
            </div>
            <div v-if="transactionNo" class="d-flex justify-content-between border-bottom pb-2 mb-2">
              <span class="text-muted fw-semibold">Mã giao dịch:</span>
              <span class="fw-bold text-dark">{{ transactionNo }}</span>
            </div>
            <div class="d-flex justify-content-between">
              <span class="text-muted fw-semibold">Trạng thái:</span>
              <span class="badge bg-success">Đã xác nhận</span>
            </div>
          </div>
          
          <CButton color="primary" class="btn-gradient rounded-pill px-5 py-3 fw-bold shadow-sm w-100 text-white mb-3" @click="goHome">
            TIẾP TỤC MUA SẮM <CIcon icon="cil-arrow-right" class="ms-2" />
          </CButton>
          <p class="text-muted small">Tự động chuyển về trang chủ sau <span class="fw-bold text-primary">{{ countdown }}s</span></p>
        </div>
        
        <div v-else class="result-content error-state">
          <div class="icon-wrapper bg-danger bg-opacity-10 rounded-circle d-inline-flex p-4 mb-4">
            <CIcon icon="cil-x-circle" size="4xl" class="text-danger animate__animated animate__shakeX" />
          </div>
          <h2 class="fw-bold text-danger mb-3">Giao dịch không thành công</h2>
          <p class="text-muted fs-5 mb-4">Quá trình thanh toán đã bị hủy hoặc xảy ra lỗi.</p>
          
          <div class="order-details bg-light p-4 rounded-4 mb-4 text-start">
            <div class="d-flex justify-content-between border-bottom pb-2 mb-2">
              <span class="text-muted fw-semibold">Mã đơn hàng:</span>
              <span class="fw-bold text-secondary">#{{ orderId }}</span>
            </div>
            <div class="d-flex justify-content-between">
              <span class="text-muted fw-semibold">Trạng thái:</span>
              <span class="badge bg-danger">Chưa thanh toán / Hủy</span>
            </div>
          </div>
          
          <div class="d-grid gap-3">
            <CButton color="danger" class="rounded-pill px-5 py-3 fw-bold shadow-sm text-white" @click="retryPayment">
              <CIcon icon="cil-reload" class="me-2" /> THỬ LẠI THANH TOÁN
            </CButton>
            <CButton color="light" class="rounded-pill px-5 py-3 fw-bold text-muted" @click="goHome">
              Về trang chủ
            </CButton>
          </div>
        </div>
      </CCard>
    </CContainer>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CIcon } from '@coreui/icons-vue'

const route = useRoute()
const router = useRouter()

const orderId = ref('')
const success = ref(false)
const method = ref('')
const amount = ref('')
const bankCode = ref('')
const transactionNo = ref('')
const countdown = ref(10)
let timer = null

const formatPrice = (price) => {
  if (!price) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
}

onMounted(() => {
  orderId.value = route.query.orderId || 'UNKNOWN'
  success.value = route.query.success === 'true'
  method.value = route.query.method || 'vnpay'
  amount.value = route.query.amount || ''
  bankCode.value = route.query.bankCode || ''
  transactionNo.value = route.query.transactionNo || ''

  if (success.value) {
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        goHome()
      }
    }, 1000)
  }
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const goHome = () => {
  router.push('/')
}

const retryPayment = () => {
  router.push('/checkout')
}
</script>

<style scoped>
.payment-result-container {
  min-height: 80vh;
  display: flex;
  align-items: center;
  background: #f8f9fa;
}

.premium-card {
  transition: all 0.3s ease;
}

.premium-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 1rem 3rem rgba(0,0,0,.175)!important;
}

.icon-wrapper {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}

.btn-gradient {
  background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
  border: none;
}
.btn-gradient:hover {
  filter: brightness(1.1);
}
</style>
