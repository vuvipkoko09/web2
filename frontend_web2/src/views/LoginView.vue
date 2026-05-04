<template>
  <div class="ambient-bg min-vh-100 d-flex flex-row align-items-center animate__animated animate__fadeIn">
    <CContainer>
      <CRow class="justify-content-center">
        <CCol md="8" lg="6" xl="5">
          <CCard class="shadow-lg border-0 rounded-4 overflow-hidden glass-panel">
            <CCardBody class="p-5">
              <div class="text-center mb-4">
                <div class="bg-gradient text-white rounded-circle d-inline-flex align-items-center justify-content-center mb-3 shadow" style="width: 70px; height: 70px; background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));">
                  <CIcon :icon="cilUser" size="3xl" />
                </div>
                <h2 class="fw-bold brand-text">ĐĂNG NHẬP</h2>
                <p class="text-dark opacity-75">Chào mừng bạn quay trở lại nền tảng!</p>
              </div>

              <CForm @submit.prevent="handleLogin" class="d-grid gap-3">
                <CInputGroup class="mb-2 shadow-sm">
                  <CInputGroupText class="bg-white text-primary border-end-0">
                    <CIcon :icon="cilUser" />
                  </CInputGroupText>
                  <CFormInput v-model="credentials.userName" class="border-start-0 ps-0" placeholder="Tên đăng nhập" required />
                </CInputGroup>

                <CInputGroup class="mb-3 shadow-sm">
                  <CInputGroupText class="bg-white text-primary border-end-0">
                    <CIcon :icon="cilLockLocked" />
                  </CInputGroupText>
                  <CFormInput type="password" v-model="credentials.userPassword" class="border-start-0 ps-0" placeholder="Mật khẩu" required />
                </CInputGroup>

                <CButton type="submit" class="btn-gradient w-100 py-3 mt-2 fs-5">
                  ĐĂNG NHẬP
                </CButton>
              </CForm>

              <div class="text-center mt-4 pt-3 border-top border-light">
                <span class="text-dark opacity-75">Chưa có tài khoản? </span>
                <router-link to="/register" class="text-decoration-none fw-bold" style="color: var(--color-secondary);">Đăng ký ngay</router-link>
              </div>
            </CCardBody>
          </CCard>
        </CCol>
      </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import apiClient, { getOrCreateCartId } from '../services/api'
import { cilUser, cilLockLocked } from '@coreui/icons'

const router = useRouter()

const credentials = reactive({
  userName: '',
  userPassword: ''
})

const handleLogin = async () => {
  try {
    const res = await apiClient.post('/accounts/login', credentials);
    const userData = res.data;
    localStorage.setItem('user', JSON.stringify(userData));
    getOrCreateCartId(); // Cập nhật cartId theo userId mới ngay lập tức

    // ĐIỀU HƯỚNG DỰA TRÊN VAI TRÒ
    if (userData.role?.roleName === 'ROLE_ADMIN') {
      router.push('/admin/dashboard');
    } else {
      router.push('/'); // Khách hàng thì về trang chủ mua sắm
    }
  } catch (error) {
    alert("Sai tài khoản hoặc mật khẩu!");
  }
}
</script>

<style scoped>
.btn-hover:hover { transform: translateY(-2px); box-shadow: 0 5px 15px rgba(13, 110, 253, 0.3) !important; }
</style>