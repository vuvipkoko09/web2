<template>
  <div class="brand-admin animate__animated animate__fadeIn">
    <!-- PAGE HEADER -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 mt-2 gap-3">
      <div>
        <h3 class="fw-bold text-dark m-0 tracking-tight">Quản lý Thương hiệu</h3>
        <p class="text-muted small m-0 mt-1">Quản lý các đối tác và thương hiệu liên kết trong hệ thống của bạn.</p>
      </div>
      <div class="d-flex gap-2">
        <CButton color="light" class="premium-card text-dark border-0 px-3 shadow-sm d-flex align-items-center fw-semibold" @click="loadBrands">
          <CIcon :icon="cilReload" class="me-2" :class="{'rotating': loading}" /> Làm mới
        </CButton>
        <CButton color="primary" class="rounded-3 px-4 shadow-sm fw-bold d-flex align-items-center" @click="openAddModal">
          <CIcon :icon="cilPlus" class="me-2" /> Thêm thương hiệu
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
              <CFormInput v-model="filters.name" placeholder="Tìm tên thương hiệu (Apple, Samsung...)" @input="handleSearch"
                class="search-input ps-5 border-light-subtle bg-light-subtle rounded-3" />
            </div>
          </div>
          <div class="col-md-6 text-end">
             <div class="text-muted small fw-bold text-uppercase opacity-50">
               Thống kê: {{ brands.length }} thương hiệu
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
                <CTableHeaderCell class="ps-4">ID</CTableHeaderCell>
                <CTableHeaderCell>LOGO</CTableHeaderCell>
                <CTableHeaderCell>THƯƠNG HIỆU</CTableHeaderCell>
                <CTableHeaderCell>THÔNG TIN CHI TIẾT</CTableHeaderCell>
                <CTableHeaderCell class="text-center pe-4">THAO TÁC</CTableHeaderCell>
              </CTableRow>
            </CTableHead>
            <CTableBody>
              <CTableRow v-for="b in brands" :key="b.id">
                <CTableDataCell class="ps-4 fw-bold text-muted small">#{{ b.id }}</CTableDataCell>
                <CTableDataCell>
                  <div class="product-img-box shadow-sm rounded border bg-white p-1">
                    <img :src="getImageUrl(b.logoUrl)" 
                         @error="(e) => e.target.src = DEFAULT_IMAGE" 
                         class="img-fluid rounded" />
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="fw-bold text-dark">{{ b.name }}</div>
                  <div class="extra-small text-primary fw-bold text-uppercase ls-1">Verified Partner</div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="small text-muted text-truncate" style="max-width: 320px;">{{ b.description || 'Đối tác chiến lược của hệ thống.' }}</div>
                </CTableDataCell>
                <CTableDataCell class="text-center pe-4">
                  <div class="d-flex justify-content-center gap-2">
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2" @click="openEditModal(b)">
                      <CIcon :icon="cilPencil" size="sm" />
                    </CButton>
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2 text-danger" @click="handleDelete(b.id)">
                      <CIcon :icon="cilTrash" size="sm" />
                    </CButton>
                  </div>
                </CTableDataCell>
              </CTableRow>
              <CTableRow v-if="brands.length === 0">
                <CTableDataCell colspan="5" class="text-center py-5">
                  <CIcon :icon="cilInbox" size="3xl" class="text-muted mb-3 opacity-25" />
                  <p class="text-muted fw-bold">Không có dữ liệu thương hiệu.</p>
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
          {{ isEdit ? 'Tùy chỉnh Thương hiệu' : 'Khởi tạo Thương hiệu' }}
        </CModalTitle>
      </CModalHeader>
      <CModalBody class="p-4">
        <CForm class="row g-4">
          <div class="col-md-12">
            <div class="upload-zone text-center p-4 rounded-4 border-2 border-dashed bg-light-subtle transition-all cursor-pointer" @click="$refs.fileInput.click()">
              <input type="file" ref="fileInput" @change="onFileChange" accept="image/*" class="d-none" />
              <div v-if="imagePreview || formData.logoUrl" class="position-relative d-inline-block">
                <img :src="getImageUrlPreview()" class="img-fluid rounded-4 shadow border" style="max-height: 180px; min-width: 150px; object-fit: contain;" />
                <div class="upload-overlay rounded-4"> Cập nhật Logo </div>
              </div>
              <div v-else class="py-4">
                <CIcon :icon="cilImagePlus" size="3xl" class="text-primary opacity-50 mb-3" />
                <h6 class="fw-bold mb-1">Logo Thương hiệu</h6>
                <p class="text-muted small mb-0">Hỗ trợ các file định dạng ảnh (PNG chuyên dụng)</p>
              </div>
            </div>
          </div>

          <div class="col-md-12">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Tên thương hiệu *</CFormLabel>
            <CFormInput v-model="formData.name" placeholder="Ví dụ: Apple, Sony, LG..." class="rounded-3 py-2" :invalid="!!errors.name" />
          </div>

          <div class="col-md-12">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Thông tin bổ sung</CFormLabel>
            <CFormTextarea v-model="formData.description" rows="3" placeholder="Quốc gia, năm thành lập hoặc ghi chú đối tác..." class="rounded-3 py-2"></CFormTextarea>
          </div>
        </CForm>
      </CModalBody>
      <CModalFooter class="border-0 p-4 pt-0">
        <CButton color="light" class="rounded-pill px-4 fw-bold" @click="showModal = false">Đóng</CButton>
        <CButton color="primary" class="rounded-pill px-5 fw-bold shadow-sm" @click="handleSubmit">
           {{ isEdit ? 'Lưu cập nhật' : 'Hoàn tất thêm' }}
        </CButton>
      </CModalFooter>
    </CModal>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import apiClient from '../../services/api'
import { cilSearch, cilReload, cilPlus, cilPencil, cilTrash, cilSave, cilImagePlus, cilInbox } from '@coreui/icons'
import { CIcon } from '@coreui/icons-vue'

const DEFAULT_IMAGE = "data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIiB2aWV3Qm94PSIwIDAgMTAwIDEwMCI+PHJlY3Qgd2lkdGg9IjEwMCIgaGVpZ2h0PSIxMDAiIGZpbGw9IiNlZWUiLz48dGV4dCB4PSI1MCUiIHk9IjUwJSIgZm9udC1zaXplPSIxMCIgZmlsbD0iIzk5OSIgZG9taW5hbnQtYmFzZWxpbmU9Im1pZGRsZSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPk5vIExvZ288L3RleHQ+PC9zdmc+"

const brands = ref([])
const showModal = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const selectedFile = ref(null)
const imagePreview = ref(null)
let timeout = null

const filters = reactive({ name: '' })
const errors = reactive({ name: '' })
const initForm = { id: null, name: '', description: '', logoUrl: '' }
const formData = ref({ ...initForm })

const loadBrands = async () => {
  loading.value = true;
  try {
    let params = filters.name ? { name: filters.name } : {};
    const res = await apiClient.get('/catalog/brands', { params });
    brands.value = res.data || [];
  } catch (err) { brands.value = []; }
  finally { setTimeout(() => { loading.value = false }, 500); }
}

const onFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    selectedFile.value = file
    imagePreview.value = URL.createObjectURL(file)
  }
}

const validateForm = () => {
  let isValid = true
  errors.name = ''
  if (!formData.value.name?.trim()) { errors.name = 'Tên không để trống'; isValid = false }
  return isValid
}

const handleSubmit = async () => {
  if (!validateForm()) return;
  try {
    let finalPath = formData.value.logoUrl;
    if (selectedFile.value) {
      const storageFormData = new FormData();
      storageFormData.append('file', selectedFile.value);
      const refId = isEdit.value ? formData.value.id : 0;
      const resStorage = await apiClient.post(`/storage/upload/brands/${refId}`, storageFormData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      finalPath = resStorage.data;
    }

    const brandData = { ...formData.value, logoUrl: finalPath };
    if (isEdit.value) await apiClient.put(`/catalog/brands/${brandData.id}`, brandData);
    else await apiClient.post(`/catalog/brands`, brandData);

    showModal.value = false; loadBrands();
  } catch (err) { alert("Lỗi: " + (err.response?.data || err.message)); }
};

const openAddModal = () => {
  isEdit.value = false; formData.value = { ...initForm };
  selectedFile.value = null; imagePreview.value = null;
  showModal.value = true;
}

const openEditModal = (b) => {
  isEdit.value = true; formData.value = { ...b };
  selectedFile.value = null; imagePreview.value = null;
  showModal.value = true;
}

const handleDelete = async (id) => {
  if (confirm("Xóa thương hiệu này?")) {
    try {
      await apiClient.delete(`/catalog/brands/${id}`)
      loadBrands()
    } catch(err) { alert("Lỗi: " + err.message) }
  }
}

const handleSearch = () => { clearTimeout(timeout); timeout = setTimeout(loadBrands, 500); }
const getImageUrl = (path) => path ? (path.startsWith('http') ? path : `http://localhost:8900${path}`) : DEFAULT_IMAGE;
const getImageUrlPreview = () => imagePreview.value ? imagePreview.value : getImageUrl(formData.value.logoUrl);

onMounted(loadBrands);
</script>

<style scoped>
.tracking-tight { letter-spacing: -0.025em; }
.ls-1 { letter-spacing: 0.05em; }
.search-box { width: 100%; }
.search-icon { position: absolute; left: 16px; top: 50%; transform: translateY(-50%); color: var(--text-muted); opacity: 0.5; }
.product-img-box { width: 50px; height: 50px; flex-shrink: 0; }
.product-img-box img { max-width: 100%; height: 100%; object-fit: contain; }

.upload-zone { position: relative; overflow: hidden; border-color: #cbd5e1 !important; }
.upload-zone:hover { background-color: #f1f5f9 !important; border-color: var(--admin-primary) !important; }
.upload-overlay {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.4); color: white; display: flex; align-items: center; justify-content: center;
  opacity: 0; transition: 0.3s; font-weight: 700; font-size: 0.8rem;
}
.upload-zone:hover .upload-overlay { opacity: 1; }

.rotating { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
</style>