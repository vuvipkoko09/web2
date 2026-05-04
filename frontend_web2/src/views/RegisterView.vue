<template>
  <div class="ambient-bg min-vh-100 d-flex flex-row align-items-center py-5 animate__animated animate__fadeIn">
    <CContainer>
      <CRow class="justify-content-center">
        <CCol md="10" lg="8" xl="7">
          <CCard class="shadow-lg border-0 rounded-4 overflow-hidden glass-panel">
            <CCardBody class="p-4 p-md-5">
              <div class="text-center mb-5">
                <h2 class="fw-bold brand-text fs-1">TẠO TÀI KHOẢN</h2>
                <p class="text-dark opacity-75">Gia nhập cộng đồng mua sắm đẳng cấp ngay hôm nay</p>
              </div>

              <CForm @submit.prevent="handleRegister" class="row g-4">
                <div class="col-md-12">
                  <CInputGroup>
                    <CInputGroupText class="bg-white text-primary"><CIcon :icon="cilUser" /></CInputGroupText>
                    <CFormInput v-model="form.userName" placeholder="Tên đăng nhập (Username)" required />
                  </CInputGroup>
                </div>
                <div class="col-md-12">
                  <CInputGroup>
                    <CInputGroupText class="bg-white text-primary"><CIcon :icon="cilLockLocked" /></CInputGroupText>
                    <CFormInput type="password" v-model="form.userPassword" placeholder="Mật khẩu" required />
                  </CInputGroup>
                </div>

                <hr class="mt-4 mb-2 opacity-25">

                <div class="col-md-6">
                  <CFormInput v-model="form.userDetails.firstName" placeholder="Họ (First Name)" required />
                </div>
                <div class="col-md-6">
                  <CFormInput v-model="form.userDetails.lastName" placeholder="Tên (Last Name)" required />
                </div>
                <div class="col-md-12">
                  <CInputGroup>
                    <CInputGroupText class="bg-white text-primary"><CIcon :icon="cilEnvelopeClosed" /></CInputGroupText>
                    <CFormInput type="email" v-model="form.userDetails.email" placeholder="Địa chỉ Email" required />
                  </CInputGroup>
                </div>

                <div class="col-12 mt-5">
                  <CButton type="submit" class="btn-gradient w-100 py-3 fs-5 shadow-lg">
                    ĐĂNG KÝ NGAY
                  </CButton>
                </div>
              </CForm>

              <div class="text-center mt-5 pt-4 border-top border-light">
                <span class="text-dark opacity-75">Đã có tài khoản? </span>
                <router-link to="/login" class="text-decoration-none fw-bold text-primary" style="color: var(--color-primary) !important;">Đăng nhập tại đây</router-link>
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
import apiClient from '../services/api'
import { cilUser, cilLockLocked, cilEnvelopeClosed } from '@coreui/icons'

const router = useRouter()

const form = reactive({
  userName: '',
  userPassword: '',
  userDetails: {
    firstName: '',
    lastName: '',
    email: ''
  }
})

const handleRegister = async () => {
  try {
    // Gọi API POST /accounts (như bạn đã setup ở Gateway)
    await apiClient.post('/accounts', form);
    alert("🎉 Đăng ký thành công! Vui lòng đăng nhập.");
    router.push('/login');
  } catch (error) {
    alert("❌ Lỗi đăng ký: " + (error.response?.data || "Vui lòng kiểm tra lại thông tin (Username hoặc Email có thể đã tồn tại)."));
  }
}
</script>

<style scoped>
.btn-hover:hover { transform: translateY(-2px); box-shadow: 0 5px 15px rgba(13, 110, 253, 0.3) !important; }
</style>