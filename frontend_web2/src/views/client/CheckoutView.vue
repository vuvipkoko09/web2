<template>
  <div class="checkout-client animate__animated animate__fadeIn">
    <CContainer class="py-4">
      <h2 class="fw-bold mb-4 brand-text" style="font-size: 2.2rem;">💳 Thanh toán đơn hàng</h2>

      <CRow v-if="loading" class="text-center py-5">
        <CSpinner color="primary" />
        <h5 class="mt-3 text-muted">Đang xử lý...</h5>
      </CRow>

      <CRow v-else class="g-4">
        <!-- Form thông tin -->
        <CCol lg="8">
          <CCard class="premium-card mb-4 border-0">
            <CCardHeader class="bg-transparent fw-bold border-bottom py-3 fs-5">1. Thông tin giao hàng</CCardHeader>
            <CCardBody class="p-4">
              <CForm class="row g-4">
                <CCol md="6">
                  <CFormLabel class="fw-semibold text-muted">Họ và tên</CFormLabel>
                  <CFormInput v-model="deliveryInfo.name" placeholder="Ví dụ: Nguyễn Văn A" class="bg-light" />
                </CCol>
                <CCol md="6">
                  <CFormLabel class="fw-semibold text-muted">Số điện thoại</CFormLabel>
                  <CFormInput v-model="deliveryInfo.phone" placeholder="09xxxxxxxxx" class="bg-light"/>
                </CCol>
                <CCol md="12">
                  <CFormLabel class="fw-semibold text-muted">Địa chỉ giao hàng</CFormLabel>
                  <CFormInput v-model="deliveryInfo.address" placeholder="Sẽ giao đến địa chỉ này" class="bg-light"/>
                </CCol>
                <CCol md="12">
                  <CFormLabel class="fw-semibold text-muted">Ghi chú</CFormLabel>
                  <CFormTextarea v-model="deliveryInfo.note" rows="3" placeholder="Ghi chú cho shipper..." class="bg-light"></CFormTextarea>
                </CCol>
              </CForm>
            </CCardBody>
          </CCard>

          <CCard class="premium-card border-0">
            <CCardHeader class="bg-transparent fw-bold border-bottom py-3 fs-5">2. Phương thức thanh toán</CCardHeader>
            <CCardBody class="p-4">
              <div class="form-check mb-3 bg-light p-3 rounded-3 border" :class="{ 'border-primary shadow-sm': paymentMethod === 'cod' }">
                <input class="form-check-input ms-1" type="radio" name="paymentMethod" id="cod" value="cod" v-model="paymentMethod">
                <label class="form-check-label fw-bold ms-2 mt-1" for="cod">
                  Thanh toán khi nhận hàng (COD)
                </label>
                <p class="text-muted small mb-0 ms-2 mt-2">Thanh toán trực tiếp bằng tiền mặt khi nhận hàng tại nhà.</p>
              </div>

              <div class="form-check mb-2 bg-light p-3 rounded-3 border" :class="{ 'border-primary shadow-sm': paymentMethod === 'vnpay' }">
                <input class="form-check-input ms-1" type="radio" name="paymentMethod" id="vnpay" value="vnpay" v-model="paymentMethod">
                <label class="form-check-label fw-bold ms-2 mt-1 text-primary" for="vnpay">
                  Thanh toán trực tuyến bằng VNPAY
                </label>
                <p class="text-muted small mb-0 ms-2 mt-2">Thanh toán an toàn, tiện lợi qua thẻ ATM, Visa, MasterCard hoặc ứng dụng ngân hàng.</p>
                <div v-if="paymentMethod === 'vnpay'" class="ms-2 mt-3 animate__animated animate__fadeIn">
                  <img src="https://vnpay.vn/s1/statics.vnpay.vn/2023/6/0oxhzjmxbksr1686814746087.png" alt="VNPAY" height="30" class="me-2 rounded shadow-sm bg-white p-1">
                </div>
              </div>
            </CCardBody>
          </CCard>
        </CCol>

        <!-- Tổng kết Order -->
        <CCol lg="4">
          <CCard class="premium-card sticky-top" style="top: 100px;">
            <div class="bg-gradient text-white p-4" style="background: linear-gradient(135deg, var(--color-dark), #1e293b);">
              <h5 class="fw-bold m-0"><CIcon icon="cil-basket" class="me-2" /> Tóm tắt đơn hàng</h5>
            </div>
            <CCardBody class="p-4">
              <div class="mb-3" v-for="item in cartItems" :key="item.product?.id">
                <div class="d-flex justify-content-between small align-items-center mb-2">
                  <span class="text-truncate fw-semibold" style="max-width: 180px;">{{ item.quantity }}x {{ item.product?.productName || item.product?.name }}</span>
                  <span class="fw-bold">{{ formatPrice(item.subTotal || (item.product?.price * item.quantity)) }}</span>
                </div>
              </div>
              
              <hr class="opacity-10 my-4" />

              <div class="d-flex justify-content-between mb-3">
                <span class="text-muted fw-semibold">Tổng phụ:</span>
                <span class="fw-bold fs-6">{{ formatPrice(totalPrice) }}</span>
              </div>
              <div class="d-flex justify-content-between border-bottom pb-4 mb-4">
                <span class="text-muted fw-semibold">Phí giao hàng:</span>
                <span class="text-success fw-bold badge bg-success bg-opacity-10 px-2 py-1 rounded-pill">Miễn phí</span>
              </div>
              <div class="d-flex justify-content-between mb-5 align-items-center">
                <span class="fw-bold fs-5">Thành tiền:</span>
                <span class="fw-bold fs-3" style="color: var(--color-secondary);">{{ formatPrice(totalPrice) }}</span>
              </div>
              
              <CButton class="btn-gradient w-100 fw-bold rounded-pill shadow px-4 py-3 text-uppercase fs-6" @click="submitOrder" :disabled="cartItems.length === 0">
                XÁC NHẬN ĐẶT HÀNG <CIcon icon="cil-check" class="ms-1" />
              </CButton>
            </CCardBody>
          </CCard>
        </CCol>
      </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '../../services/api'
import { CIcon } from '@coreui/icons-vue'

const router = useRouter()
const loading = ref(true)
const paymentMethod = ref('cod')
const cartItems = ref([])
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const deliveryInfo = reactive({
  name: user.value.userDetails?.firstName ? `${user.value.userDetails.firstName} ${user.value.userDetails.lastName}` : user.value.userName,
  phone: '0901234567', // Mặc định do backend api-gateway ko cấp đủ
  address: '123 Đường E-Shop, TPHCM',
  note: ''
})

const formatPrice = (price) => {
  if (!price) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
}

const totalPrice = computed(() => {
  return cartItems.value.reduce((acc, item) => {
    return acc + (item.subTotal || (item.product?.price * item.quantity) || 0);
  }, 0);
})

const loadCart = async () => {
  try {
    const res = await apiClient.get('/shop/cart');
    cartItems.value = res.data || [];
    if (cartItems.value.length === 0) {
      alert("Giỏ hàng của bạn đang trống!");
      router.push('/cart');
    }
  } catch (err) {
    if (err.response && err.response.status === 404) {
      router.push('/cart');
    }
    console.error("Lỗi lấy giỏ hàng:", err);
  } finally {
    loading.value = false;
  }
}

const submitOrder = async () => {
  if (!user.value || !user.value.id) {
    alert("⚠️ Lỗi xác thực người dùng. Vui lòng đăng nhập lại!");
    router.push('/login');
    return;
  }
  
  if (!deliveryInfo.name || !deliveryInfo.phone || !deliveryInfo.address) {
    alert("⚠️ Vui lòng điền đầy đủ thông tin giao hàng!");
    return;
  }

  loading.value = true;
  try {
    // 1. Create order in order-service
    // Note: The order-service uses @PathVariable("userId") and expects Cookie header for cartId
    // Our apiClient (Axios) should handle cookies if configured, or we might need to pass it.
    const orderRes = await apiClient.post(`/shop/order/${user.value.id}`);
    const newOrder = orderRes.data;
    const newOrderId = newOrder.id;
    const orderTotal = Number(totalPrice.value); // Ensure it's a number
    
    // 2. Handle Payment logic
    if (paymentMethod.value === 'vnpay') {
      // Call payment-service API Gateway
      const paymentPayload = {
        userId: user.value.id,
        orderId: newOrderId.toString(), // payment-service expects string orderId
        orderInfo: "Thanh toan don hang " + newOrderId,
        amount: orderTotal
      };
      
      const paymentRes = await apiClient.post('/payment/create', paymentPayload);
      if (paymentRes.data && paymentRes.data.paymentUrl) {
        // Redirect to VNPAY sandbox checkout page
        console.log("Redirecting to VNPay...");
        window.location.href = paymentRes.data.paymentUrl;
      } else {
        throw new Error("Không lấy được URL thanh toán VNPAY");
      }
    } else {
      // COD success: Redirect to PaymentResultView with cod method
      router.push(`/payment/result?orderId=${newOrderId}&success=true&method=cod`);
    }
  } catch (error) {
    console.error("Order error:", error);
    alert(error.response?.data?.message || "Có lỗi xảy ra khi tạo đơn hàng. Vui lòng thử lại sau.");
    loading.value = false;
  }
}

onMounted(() => {
  if (!user.value || !user.value.id) {
    router.push('/login');
    return;
  }
  loadCart();
})
</script>

<style scoped>
.checkout-client {
  min-height: 70vh;
}
</style>
