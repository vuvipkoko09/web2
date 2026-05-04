<template>
  <div class="user-admin animate__animated animate__fadeIn">
    <!-- PAGE HEADER -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 mt-2 gap-3">
      <div>
        <h3 class="fw-bold text-dark m-0 tracking-tight">Quản lý Tài khoản</h3>
        <p class="text-muted small m-0 mt-1">Kiểm soát phân quyền và thông tin định danh của toàn bộ người dùng hệ thống.</p>
      </div>
      <div class="d-flex gap-2">
        <CButton color="light" class="premium-card text-dark border-0 px-3 shadow-sm d-flex align-items-center fw-semibold" @click="fetchUsers">
          <CIcon :icon="cilReload" class="me-2" :class="{'rotating': loading}" /> Làm mới
        </CButton>
        <CButton color="primary" class="rounded-3 px-4 shadow-sm fw-bold d-flex align-items-center" @click="openAddModal">
          <CIcon :icon="cilUserPlus" class="me-2" /> Tạo người dùng
        </CButton>
      </div>
    </div>

    <!-- FILTERS -->
    <CCard class="premium-card border-0 mb-4">
      <CCardBody class="p-4">
        <div class="row g-3 align-items-center">
          <div class="col-md-6">
            <div class="search-box position-relative">
              <CIcon :icon="cilSearch" class="search-icon" />
              <CFormInput v-model="filters.userName" placeholder="Tìm theo tên đăng nhập hoặc email..." @input="handleSearch"
                class="search-input ps-5 border-light-subtle bg-light-subtle rounded-3" />
            </div>
          </div>
          <div class="col-md-6 text-end">
             <div class="text-muted small fw-bold text-uppercase opacity-50">
               Cơ sở dữ liệu: {{ users.length }} người dùng
             </div>
          </div>
        </div>
      </CCardBody>
    </CCard>

    <!-- DATA TABLE -->
    <CCard class="premium-card border-0">
      <CCardBody class="p-0">
        <div class="table-responsive">
          <CTable align="middle" hover class="mb-0 premium-table">
            <CTableHead>
              <CTableRow>
                <CTableHeaderCell class="ps-4">MÃ ID</CTableHeaderCell>
                <CTableHeaderCell>NGƯỜI DÙNG</CTableHeaderCell>
                <CTableHeaderCell>LIÊN LẠC</CTableHeaderCell>
                <CTableHeaderCell>VỊ TRÍ / ĐỊA CHỈ</CTableHeaderCell>
                <CTableHeaderCell>VAI TRÒ</CTableHeaderCell>
                <CTableHeaderCell class="text-center pe-4">THAO TÁC</CTableHeaderCell>
              </CTableRow>
            </CTableHead>
            <CTableBody>
              <CTableRow v-for="user in users" :key="user.id">
                <CTableDataCell class="ps-4 fw-bold text-muted small">#U-{{ user.id }}</CTableDataCell>
                <CTableDataCell>
                  <div class="d-flex align-items-center">
                    <div class="avatar-box me-3 rounded-circle bg-dark-subtle text-dark fw-bold d-flex align-items-center justify-content-center shadow-sm border">
                      {{ user.userName.charAt(0).toUpperCase() }}
                    </div>
                    <div>
                      <div class="fw-bold text-dark">{{ user.userName }}</div>
                      <div class="extra-small text-muted">{{ user.userDetails?.firstName || '' }} {{ user.userDetails?.lastName || '' }}</div>
                    </div>
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="small fw-semibold text-dark">{{ user.userDetails?.email || 'N/A' }}</div>
                  <div class="extra-small text-muted italic">{{ user.userDetails?.phoneNumber || 'Chưa cập nhật' }}</div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="small text-muted text-truncate" style="max-width: 200px;" :title="user.userDetails?.locality">
                    {{ user.userDetails?.locality || 'N/A' }}, Việt Nam
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <CBadge 
                    :color="user.role?.roleName === 'ROLE_ADMIN' ? 'danger' : 'success'" 
                    class="badge-premium d-inline-flex align-items-center border-0"
                  >
                    <div class="status-dot me-2 bg-white"></div>
                    {{ user.role?.roleName === 'ROLE_ADMIN' ? 'QUẢN TRỊ' : 'KHÁCH HÀNG' }}
                  </CBadge>
                </CTableDataCell>
                <CTableDataCell class="text-center pe-4">
                  <div class="d-flex justify-content-center gap-2">
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2" @click="openEditModal(user)">
                      <CIcon :icon="cilPencil" size="sm" />
                    </CButton>
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2 text-danger" @click="handleDelete(user.id)">
                      <CIcon :icon="cilTrash" size="sm" />
                    </CButton>
                  </div>
                </CTableDataCell>
              </CTableRow>

              <CTableRow v-if="users.length === 0 && !loading">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CIcon :icon="cilInbox" size="3xl" class="text-muted mb-3 opacity-25" />
                  <p class="text-muted fw-bold">Không tìm thấy người dùng phù hợp.</p>
                </CTableDataCell>
              </CTableRow>

              <CTableRow v-if="loading">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CSpinner color="primary" variant="grow" size="sm" class="me-2" />
                  <span class="text-muted small fw-bold">Đang tải danh sách tài khoản...</span>
                </CTableDataCell>
              </CTableRow>
            </CTableBody>
          </CTable>
        </div>
      </CCardBody>
    </CCard>

    <!-- MODAL THEME -->
    <CModal :visible="showModal" @close="showModal = false" size="lg" backdrop="static" class="premium-modal">
      <CModalHeader class="border-0 p-4 pb-0">
        <CModalTitle class="fw-bold text-dark">
          {{ isEdit ? 'Cập nhật tài khoản' : 'Khởi tạo tài khoản mới' }}
        </CModalTitle>
      </CModalHeader>
      <CModalBody class="p-4">
        <CForm class="row g-4">
          <!-- Auth Section -->
          <div class="col-12">
            <h6 class="fw-bold extra-small text-uppercase text-primary ls-1 mb-3 border-bottom pb-2">🔑 Định danh & Bảo mật</h6>
            <div class="row g-3">
              <div class="col-md-6">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Tên đăng nhập *</CFormLabel>
                <CFormInput v-model="formData.userName" :disabled="isEdit" placeholder="Ví dụ: admin_sa" class="rounded-3 py-2" />
              </div>
              <div class="col-md-6" v-if="!isEdit">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Mật khẩu *</CFormLabel>
                <CFormInput type="password" v-model="formData.password" placeholder="Tối thiểu 6 ký tự..." class="rounded-3 py-2" />
              </div>
              <div class="col-md-6">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Phân quyền</CFormLabel>
                <CFormSelect v-model="formData.role.id" class="rounded-3 py-2">
                  <option value="1">Khách hàng tiêu chuẩn</option>
                  <option value="2">Quản trị viên hệ thống</option>
                </CFormSelect>
              </div>
            </div>
          </div>

          <!-- Personal Section -->
          <div class="col-12 mt-4">
            <h6 class="fw-bold extra-small text-uppercase text-primary ls-1 mb-3 border-bottom pb-2">👤 Thông tin cá nhân</h6>
            <div class="row g-3">
              <div class="col-md-6">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Họ đệm</CFormLabel>
                <CFormInput v-model="formData.userDetails.firstName" placeholder="Nguyễn Văn" class="rounded-3 py-2" />
              </div>
              <div class="col-md-6">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Tên</CFormLabel>
                <CFormInput v-model="formData.userDetails.lastName" placeholder="An" class="rounded-3 py-2" />
              </div>
              <div class="col-md-6">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Địa chỉ Email</CFormLabel>
                <CFormInput type="email" v-model="formData.userDetails.email" placeholder="example@gmail.com" class="rounded-3 py-2" />
              </div>
              <div class="col-md-6">
                <CFormLabel class="fw-bold small text-muted text-uppercase">Số điện thoại</CFormLabel>
                <CFormInput v-model="formData.userDetails.phoneNumber" placeholder="09xx xxx xxx" class="rounded-3 py-2" />
              </div>
            </div>
          </div>

          <!-- Address Section -->
          <div class="col-12 mt-4">
             <h6 class="fw-bold extra-small text-uppercase text-primary ls-1 mb-3 border-bottom pb-2">📍 Địa chỉ nhận hàng</h6>
             <div class="row g-3">
                <div class="col-md-4">
                  <CFormLabel class="fw-bold small text-muted text-uppercase">Số nhà / Ngõ</CFormLabel>
                  <CFormInput v-model="formData.userDetails.street_number" placeholder="Số 12" class="rounded-3 py-2" />
                </div>
                <div class="col-md-4">
                  <CFormLabel class="fw-bold small text-muted text-uppercase">Tên đường</CFormLabel>
                  <CFormInput v-model="formData.userDetails.street" placeholder="Lê Duẩn" class="rounded-3 py-2" />
                </div>
                <div class="col-md-4">
                  <CFormLabel class="fw-bold small text-muted text-uppercase">Tỉnh / Thành phố</CFormLabel>
                  <CFormInput v-model="formData.userDetails.locality" placeholder="TP. Hồ Chí Minh" class="rounded-3 py-2" />
                </div>
             </div>
          </div>
        </CForm>
      </CModalBody>
      <CModalFooter class="border-0 p-4 pt-0">
        <CButton color="light" class="rounded-pill px-4 fw-bold" @click="showModal = false">Thoát</CButton>
        <CButton color="primary" class="rounded-pill px-5 fw-bold shadow-sm" @click="handleSubmit">
           {{ isEdit ? 'Lưu thông tin' : 'Tạo tài khoản' }}
        </CButton>
      </CModalFooter>
    </CModal>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import apiClient from '../../services/api'
import { cilSearch, cilReload, cilUserPlus, cilPencil, cilTrash, cilSave, cilInbox } from '@coreui/icons'
import { CIcon } from '@coreui/icons-vue'

const users = ref([])
const showModal = ref(false)
const isEdit = ref(false)
const loading = ref(false)
let timeout = null

const filters = reactive({ userName: '' })

const initForm = {
  id: null,
  userName: '',
  password: '',
  role: { id: 1 },
  userDetails: {
    id: null,
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    street_number: '',
    street: '',
    locality: ''
  }
}

const formData = ref(JSON.parse(JSON.stringify(initForm)))

const fetchUsers = async () => {
  loading.value = true;
  try {
    let params = filters.userName ? { userName: filters.userName } : {};
    const res = await apiClient.get('/accounts', { params });
    users.value = res.data || [];
  } catch (err) { users.value = []; }
  finally { setTimeout(() => { loading.value = false; }, 400); }
}

const handleSubmit = async () => {
  if (!formData.value.userName?.trim()) return alert("Tên đăng nhập bắt buộc!");

  try {
    if (isEdit.value) {
      await apiClient.put(`/accounts/${formData.value.id}`, formData.value);
    } else {
      if (!formData.value.password) return alert("Cần thiết lập mật khẩu!");
      await apiClient.post(`/accounts`, formData.value);
    }
    showModal.value = false;
    fetchUsers();
  } catch (err) {
    alert("Lỗi: " + (err.response?.data || err.message));
  }
}

const openAddModal = () => {
  isEdit.value = false;
  formData.value = JSON.parse(JSON.stringify(initForm));
  showModal.value = true;
}

const openEditModal = (u) => {
  isEdit.value = true;
  formData.value = {
    ...u,
    role: { id: u.role?.id || 1 },
    userDetails: u.userDetails ? { ...u.userDetails } : { ...initForm.userDetails }
  };
  showModal.value = true;
}

const handleDelete = async (id) => {
  if (confirm("Xóa tài khoản này kèm toàn bộ dữ liệu liên quan?")) {
    try {
      await apiClient.delete(`/accounts/${id}`);
      fetchUsers();
    } catch(err) { alert("Lỗi khi xóa tài khoản."); }
  }
}

const handleSearch = () => { clearTimeout(timeout); timeout = setTimeout(fetchUsers, 500); }

onMounted(fetchUsers)
</script>

<style scoped>
.tracking-tight { letter-spacing: -0.025em; }
.ls-1 { letter-spacing: 0.05em; }
.avatar-box { width: 38px; height: 38px; font-size: 1rem; flex-shrink: 0; }
.status-dot { width: 6px; height: 6px; border-radius: 50%; }

.search-box { width: 100%; }
.search-icon { position: absolute; left: 16px; top: 50%; transform: translateY(-50%); color: var(--text-muted); opacity: 0.5; }

.rotating { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
</style>