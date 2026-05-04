<template>
  <div class="cart-client animate__animated animate__fadeIn">
    <CContainer class="py-4">
      <h2 class="fw-bold mb-4 brand-text" style="font-size: 2.2rem;">🛒 Giỏ hàng của bạn</h2>

      <CRow v-if="loading" class="text-center py-5">
        <CSpinner color="primary" />
        <h5 class="mt-3 text-muted">Đang tải giỏ hàng...</h5>
      </CRow>

      <CRow v-else-if="cartItems.length === 0" class="text-center py-5 bg-white rounded shadow-sm">
        <h4 class="text-muted">Giỏ hàng đang trống</h4>
        <div class="mt-3">
          <CButton color="primary" @click="router.push('/')">Tiếp tục mua sắm</CButton>
        </div>
      </CRow>

      <CRow v-else class="g-4">
        <!-- Danh sách sản phẩm -->
        <CCol lg="8">
          <CCard class="premium-card mb-4" v-for="item in cartItems" :key="item.product?.id || Math.random()">
            <CCardBody class="d-flex align-items-center p-4">
              <img :src="getImageUrl(item.product?.imagePath)" 
                   @error="(e) => e.target.src = DEFAULT_IMAGE" 
                   class="rounded-4 img-thumbnail me-4 shadow-sm border-0" style="width: 120px; height: 120px; object-fit: contain; background: #f8fafc" />
              
              <div class="flex-grow-1">
                <h4 class="fw-bold text-dark mb-2">{{ item.product?.productName || item.product?.name || 'Sản phẩm' }}</h4>
                <h5 class="text-danger fw-bold mb-3" style="color: var(--color-primary) !important;">{{ formatPrice(item.product?.price) }}</h5>
                <div class="p-2 rounded-3 bg-light d-inline-block">
                  <span class="text-muted small">Tạm tính: </span>
                  <span class="fw-bold text-dark">{{ formatPrice(item.subTotal || (item.product?.price * item.quantity)) }}</span>
                </div>
              </div>

              <div class="d-flex flex-column align-items-end ms-3 border-start ps-4">
                <div class="d-inline-flex align-items-center mb-3 bg-white rounded-pill px-2 py-1 shadow-sm border">
                  <span class="me-2 fw-semibold text-muted ps-2">K.Lượng:</span>
                  <input type="number" v-model.number="item.quantity" @change="updateQuantity(item.product?.id, item.quantity)" class="form-control text-center shadow-none form-control-sm border-0 fw-bold" style="width: 60px" min="1" >
                </div>
                <CButton color="danger" variant="ghost" class="rounded-pill fw-bold" size="sm" @click="removeFromCart(item.product?.id)">
                  <CIcon icon="cil-trash" class="me-1" /> Xóa
                </CButton>
              </div>
            </CCardBody>
          </CCard>
        </CCol>

        <!-- Tổng kết Order -->
        <CCol lg="4">
          <CCard class="premium-card sticky-top" style="top: 100px;">
            <div class="bg-gradient text-white p-4" style="background: linear-gradient(135deg, var(--color-dark), #1e293b);">
              <h5 class="fw-bold m-0"><CIcon icon="cil-credit-card" class="me-2" /> Thanh toán</h5>
            </div>
            <CCardBody class="p-4">
              <div class="d-flex justify-content-between mb-3">
                <span class="text-muted fw-semibold">Tổng phụ:</span>
                <span class="fw-bold fs-5">{{ formatPrice(totalPrice) }}</span>
              </div>
              <div class="d-flex justify-content-between border-bottom pb-3 mb-4">
                <span class="text-muted fw-semibold">Phí giao hàng:</span>
                <span class="text-success fw-bold badge bg-success bg-opacity-10 px-2 py-1 rounded-pill">Miễn phí</span>
              </div>
              <div class="d-flex justify-content-between mb-4 align-items-center">
                <span class="fw-bold fs-5">Thành tiền:</span>
                <span class="fw-bold fs-3" style="color: var(--color-secondary);">{{ formatPrice(totalPrice) }}</span>
              </div>
              
              <CButton class="btn-gradient w-100 fw-bold rounded-pill shadow px-4 py-3 text-uppercase fs-6" @click="goToCheckout">
                Tiến hành thanh toán <CIcon icon="cil-arrow-right" class="ms-2" />
              </CButton>
            </CCardBody>
          </CCard>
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
const loading = ref(true)
const cartItems = ref([])

const DEFAULT_IMAGE = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIzMDAiIGhlaWdodD0iMzAwIiB2aWV3Qm94PSIwIDAgMzAwIDMwMCI+PHJlY3Qgd2lkdGg9IjMwMCIgaGVpZ2h0PSIzMDAiIGZpbGw9IiNlZWUiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZm9udC1zaXplPSIyMCIgZmlsbD0iIzk5OSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPkNo4bupYSBDw7Mg4bqibmg8L3RleHQ+PC9zdmc+"

const getImageUrl = (path) => {
  if (!path) return DEFAULT_IMAGE;
  return path.startsWith('http') ? path : `http://localhost:8900${path}`;
}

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
  } catch (err) {
    if (err.response && err.response.status === 404) {
      cartItems.value = [];
    } else {
      console.error("Lỗi lấy giỏ hàng:", err);
    }
  } finally {
    loading.value = false;
  }
}

const updateQuantity = async (productId, quantity) => {
  try {
    await apiClient.post('/shop/cart', null, {
      params: { productId, quantity }
    });
    loadCart(); // Reload to sync totals
  } catch (e) {
    console.error("Lỗi cập nhật số lượng:", e);
  }
}

const removeFromCart = async (productId) => {
  if (!productId) return;
  if (!confirm("Bạn có chắc chắn muốn xóa sản phẩm này?")) return;
  try {
    await apiClient.delete('/shop/cart', {
      params: { productId }
    });
    loadCart();
  } catch (e) {
    console.error("Lỗi xóa sản phẩm khỏi giỏ:", e);
  }
}

const goToCheckout = () => {
  const user = localStorage.getItem('user');
  if (!user) {
    alert("⚠️ Vui lòng đăng nhập để có thể thanh toán!");
    router.push('/login');
    return;
  }
  router.push('/checkout');
}

onMounted(() => {
  loadCart();
})
</script>

<style scoped>
.cart-client {
  min-height: 70vh;
}
</style>
