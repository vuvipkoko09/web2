<template>
  <div class="profile-container animate__animated animate__fadeIn py-5">
    <CContainer>
      <CRow class="justify-content-center">
        <CCol md="10" lg="8">
          <CCard class="shadow border-0 rounded-4 overflow-hidden">
            <!-- Header with Avatar -->
            <div class="profile-header p-5 text-center text-white position-relative">
              <div class="avatar-wrapper mx-auto mb-3 shadow-lg position-relative">
                <img v-if="previewAvatar || user.userDetails?.avatarUrl" 
                     :src="previewAvatar || user.userDetails?.avatarUrl" 
                     class="avatar-img" />
                <div v-else class="avatar-placeholder">
                  <CIcon :icon="cilUser" size="3xl" />
                </div>
                
                <!-- Overlay button to change avatar -->
                <label v-if="isEditing" class="avatar-edit-badge" for="avatar-input">
                  <CIcon :icon="cilCamera" />
                  <input type="file" id="avatar-input" hidden @change="handleAvatarChange" accept="image/*" />
                </label>
              </div>
              
              <h3 class="fw-bold mb-0">
                {{ user.userDetails?.lastName || '' }} {{ user.userDetails?.firstName || 'Người dùng' }}
              </h3>
              <p class="mb-0 opacity-75">@{{ user.userName }}</p>
              
              <div class="header-wave">
                <svg viewBox="0 0 500 150" preserveAspectRatio="none" style="height: 100%; width: 100%;">
                  <path d="M0.00,49.98 C149.99,150.00 349.20,-49.98 500.00,49.98 L500.00,150.00 L0.00,150.00 Z" style="stroke: none; fill: white;"></path>
                </svg>
              </div>
            </div>
            
            <CCardBody class="p-4 p-md-5 mt-n4">
              <div class="d-flex justify-content-between align-items-center mb-4">
                <h5 class="fw-bold m-0 text-primary">
                  <CIcon :icon="cilUser" class="me-2" />
                  Thông tin cá nhân
                </h5>
                <CButton v-if="!isEditing" color="primary" variant="ghost" size="sm" class="rounded-pill" @click="startEditing">
                  <CIcon :icon="cilPencil" class="me-1" /> Chỉnh sửa
                </CButton>
              </div>
              
              <CForm class="row g-4">
                <!-- View Mode -->
                <template v-if="!isEditing">
                  <div class="col-md-6">
                    <label class="text-muted small fw-bold text-uppercase d-block mb-1">Họ & Tên đệm</label>
                    <p class="fw-semibold border-bottom pb-2">{{ user.userDetails?.lastName || '---' }}</p>
                  </div>
                  <div class="col-md-6">
                    <label class="text-muted small fw-bold text-uppercase d-block mb-1">Tên</label>
                    <p class="fw-semibold border-bottom pb-2">{{ user.userDetails?.firstName || '---' }}</p>
                  </div>
                  <div class="col-md-6">
                    <label class="text-muted small fw-bold text-uppercase d-block mb-1">Email</label>
                    <p class="fw-semibold border-bottom pb-2">{{ user.userDetails?.email || '---' }}</p>
                  </div>
                  <div class="col-md-6">
                    <label class="text-muted small fw-bold text-uppercase d-block mb-1">Số điện thoại</label>
                    <p class="fw-semibold border-bottom pb-2">{{ user.userDetails?.phoneNumber || '---' }}</p>
                  </div>
                  
                  <div class="col-12 mt-4">
                    <label class="text-muted small fw-bold text-uppercase d-block mb-2">Địa chỉ giao hàng</label>
                    <div class="p-3 bg-light rounded-3 border-start border-primary border-4 shadow-sm">
                      <div v-if="user.userDetails?.street" class="d-flex align-items-start">
                        <CIcon :icon="cilLocationPin" class="text-danger me-3 mt-1" size="xl" />
                        <div>
                          <p class="mb-1 fw-bold">{{ user.userDetails.streetNumber }} {{ user.userDetails.street }}</p>
                          <p class="mb-0 text-muted">{{ user.userDetails.locality }}, {{ user.userDetails.country }}</p>
                          <p class="mb-0 small text-muted">Mã bưu điện: {{ user.userDetails.zipCode }}</p>
                        </div>
                      </div>
                      <div v-else class="text-muted fst-italic py-2 px-3 text-center">
                        Bạn chưa cập nhật địa chỉ giao hàng.
                      </div>
                    </div>
                  </div>
                </template>

                <!-- Edit Mode -->
                <template v-else>
                  <div class="col-md-6">
                    <CFormLabel class="small fw-bold text-uppercase">Họ & Tên đệm</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.lastName" placeholder="Nhập họ..." />
                  </div>
                  <div class="col-md-6">
                    <CFormLabel class="small fw-bold text-uppercase">Tên</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.firstName" placeholder="Nhập tên..." />
                  </div>
                  <div class="col-md-6">
                    <CFormLabel class="small fw-bold text-uppercase">Email</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.email" type="email" placeholder="email@example.com" />
                  </div>
                  <div class="col-md-6">
                    <CFormLabel class="small fw-bold text-uppercase">Số điện thoại</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.phoneNumber" placeholder="09xxxx..." />
                  </div>
                  
                  <hr class="my-4 opacity-10" />
                  <h6 class="fw-bold mb-0">Địa chỉ</h6>
                  
                  <div class="col-md-4">
                    <CFormLabel class="small fw-bold text-uppercase">Số nhà</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.streetNumber" placeholder="Số..." />
                  </div>
                  <div class="col-md-8">
                    <CFormLabel class="small fw-bold text-uppercase">Đường</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.street" placeholder="Tên đường..." />
                  </div>
                  <div class="col-md-6">
                    <CFormLabel class="small fw-bold text-uppercase">Thành phố / Quận huyện</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.locality" placeholder="Vd: Quận 1, TPHCM" />
                  </div>
                  <div class="col-md-3">
                    <CFormLabel class="small fw-bold text-uppercase">Quốc gia</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.country" placeholder="Vd: Việt Nam" />
                  </div>
                  <div class="col-md-3">
                    <CFormLabel class="small fw-bold text-uppercase">Mã bưu điện</CFormLabel>
                    <CFormInput v-model="editUser.userDetails.zipCode" placeholder="Vd: 700000" />
                  </div>

                  <div class="col-12 mt-5 d-flex gap-2">
                    <CButton color="primary" class="rounded-pill px-5 shadow-sm" @click="saveProfile" :disabled="loading">
                      <CSpinner v-if="loading" size="sm" class="me-2" />
                      Lưu thay đổi
                    </CButton>
                    <CButton color="secondary" variant="ghost" class="rounded-pill px-4" @click="cancelEditing" :disabled="loading">
                      Hủy bỏ
                    </CButton>
                  </div>
                </template>
              </CForm>
            </CCardBody>
          </CCard>
        </CCol>
      </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { 
  cilUser, cilLocationPin, cilPencil, 
  cilCamera, cilCheckCircle, cilWarning 
} from '@coreui/icons'
import apiClient from '../../services/api'

const user = ref({ userDetails: {} })
const editUser = ref({ userDetails: {} })
const isEditing = ref(false)
const loading = ref(false)
const avatarFile = ref(null)
const previewAvatar = ref(null)

onMounted(() => {
  loadUserData()
})

const loadUserData = () => {
  const savedUser = localStorage.getItem('user')
  if (savedUser) {
    user.value = JSON.parse(savedUser)
    // Đảm bảo userDetails ko null
    if (!user.value.userDetails) user.value.userDetails = {}
  }
}

const startEditing = () => {
  // Clone sâu để tránh binding trực tiếp
  editUser.value = JSON.parse(JSON.stringify(user.value))
  isEditing.value = true
}

const cancelEditing = () => {
  isEditing.value = false
  avatarFile.value = null
  previewAvatar.value = null
}

const handleAvatarChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    avatarFile.value = file
    previewAvatar.value = URL.createObjectURL(file)
  }
}

const saveProfile = async () => {
  loading.value = true
  try {
    // 1. Upload avatar trước nếu có
    if (avatarFile.value) {
      const formData = new FormData()
      formData.append('file', avatarFile.value)
      
      const uploadRes = await apiClient.post(`/storage/upload/avatars/${user.value.id}`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      
      if (uploadRes.data) {
        editUser.value.userDetails.avatarUrl = uploadRes.data
      }
    }

    // 2. Cập nhật thông tin User
    const response = await apiClient.put(`/accounts/${user.value.id}`, editUser.value)
    
    if (response.data) {
      // Lưu lại local
      localStorage.setItem('user', JSON.stringify(response.data))
      user.value = response.data
      alert("✅ Cập nhật thông tin thành công!")
      isEditing.value = false
      previewAvatar.value = null
      avatarFile.value = null
    }
  } catch (error) {
    console.error("Lỗi cập nhật profile:", error)
    alert("❌ Có lỗi xảy ra khi lưu thông tin. Vui lòng thử lại!")
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.profile-header {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  min-height: 220px;
}

.avatar-wrapper {
  width: 130px;
  height: 130px;
  background-color: white;
  border: 4px solid white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  z-index: 10;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  color: #ccc;
}

.avatar-edit-badge {
  position: absolute;
  bottom: 5px;
  right: 5px;
  background: white;
  color: #4f46e5;
  width: 35px;
  height: 35px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  transition: all 0.2s;
}

.avatar-edit-badge:hover {
  transform: scale(1.1);
  background: #f8fafc;
}

.header-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 60px;
  line-height: 0;
}

.mt-n4 {
  margin-top: -1.5rem !important;
}

.premium-card {
  transition: transform 0.3s ease;
}

/* Custom shadow */
.shadow-lg {
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05) !important;
}
</style>