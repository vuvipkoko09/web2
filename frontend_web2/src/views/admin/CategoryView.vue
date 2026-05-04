<template>
  <div class="category-admin animate__animated animate__fadeIn">
    <!-- PAGE HEADER -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 mt-2 gap-3">
      <div>
        <h3 class="fw-bold text-dark m-0 tracking-tight">Quản lý Danh mục</h3>
        <p class="text-muted small m-0 mt-1">Phân loại sản phẩm của bạn một cách khoa học và chuyên nghiệp.</p>
      </div>
      <div class="d-flex gap-2">
        <CButton color="light" class="premium-card text-dark border-0 px-3 shadow-sm d-flex align-items-center fw-semibold" @click="loadCategories">
          <CIcon :icon="cilReload" class="me-2" :class="{'rotating': loading}" /> Làm mới
        </CButton>
        <CButton color="primary" class="rounded-3 px-4 shadow-sm fw-bold d-flex align-items-center" @click="openAddModal">
          <CIcon :icon="cilPlus" class="me-2" /> Thêm danh mục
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
              <CFormInput v-model="filters.name" placeholder="Tìm kiếm danh mục..." @input="handleSearch"
                class="search-input ps-5 border-light-subtle bg-light-subtle rounded-3" />
            </div>
          </div>
          <div class="col-md-6 text-end">
             <div class="text-muted small fw-bold text-uppercase opacity-50">
               Tổng số: {{ categories.length }} danh mục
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
                <CTableHeaderCell>HÌNH ẢNH</CTableHeaderCell>
                <CTableHeaderCell>TÊN DANH MỤC</CTableHeaderCell>
                <CTableHeaderCell>MÔ TẢ</CTableHeaderCell>
                <CTableHeaderCell class="text-center pe-4">THAO TÁC</CTableHeaderCell>
              </CTableRow>
            </CTableHead>
            <CTableBody>
              <CTableRow v-for="c in categories" :key="c.id">
                <CTableDataCell class="ps-4 fw-bold text-muted small">#{{ c.id }}</CTableDataCell>
                <CTableDataCell>
                  <div class="product-img-box shadow-sm rounded border bg-white p-1">
                    <img :src="getImageUrl(c.imagePath)" 
                         @error="(e) => e.target.src = 'https://placehold.co/100x100?text=No+Img'" 
                         class="img-fluid rounded" />
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="fw-bold text-dark">{{ c.name }}</div>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="small text-muted text-truncate" style="max-width: 300px;">{{ c.description || 'Chưa có mô tả chi tiết' }}</div>
                </CTableDataCell>
                <CTableDataCell class="text-center pe-4">
                  <div class="d-flex justify-content-center gap-2">
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2" @click="openEditModal(c)">
                      <CIcon :icon="cilPencil" size="sm" />
                    </CButton>
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2 text-danger" @click="handleDelete(c.id)">
                      <CIcon :icon="cilTrash" size="sm" />
                    </CButton>
                  </div>
                </CTableDataCell>
              </CTableRow>
              <CTableRow v-if="categories.length === 0">
                <CTableDataCell colspan="5" class="text-center py-5">
                  <CIcon :icon="cilInbox" size="3xl" class="text-muted mb-3 opacity-25" />
                  <p class="text-muted fw-bold">Không tìm thấy danh mục nào.</p>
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
          {{ isEdit ? 'Cập nhật Danh mục' : 'Thêm Danh mục mới' }}
        </CModalTitle>
      </CModalHeader>
      <CModalBody class="p-4">
        <CForm class="row g-4">
          <div class="col-md-12">
            <div class="upload-zone text-center p-4 rounded-4 border-2 border-dashed bg-light-subtle transition-all cursor-pointer" @click="$refs.fileInput.click()">
              <input type="file" ref="fileInput" @change="onFileChange" accept="image/*" class="d-none" />
              <div v-if="imagePreview || formData.imagePath" class="position-relative d-inline-block">
                <img :src="getImageUrlPreview()" class="img-fluid rounded-4 shadow border" style="max-height: 200px; min-width: 150px; object-fit: contain;" />
                <div class="upload-overlay rounded-4"> Thay đổi ảnh </div>
              </div>
              <div v-else class="py-4">
                <CIcon :icon="cilImagePlus" size="3xl" class="text-primary opacity-50 mb-3" />
                <h6 class="fw-bold mb-1">Ảnh đại diện danh mục</h6>
                <p class="text-muted small mb-0">Hỗ trợ định dạng hình ảnh (Tối đa 2MB)</p>
              </div>
            </div>
          </div>

          <div class="col-md-12">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Tên danh mục *</CFormLabel>
            <CFormInput v-model="formData.name" placeholder="Ví dụ: Đồ gia dụng, Điện tử..." class="rounded-3 py-2" :invalid="!!errors.name" />
          </div>

          <div class="col-md-12">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Mô tả ngắn</CFormLabel>
            <CFormTextarea v-model="formData.description" rows="3" placeholder="Mô tả tóm tắt về nhóm sản phẩm này..." class="rounded-3 py-2"></CFormTextarea>
          </div>
        </CForm>
      </CModalBody>
      <CModalFooter class="border-0 p-4 pt-0">
        <CButton color="light" class="rounded-pill px-4 fw-bold" @click="showModal = false">Hủy</CButton>
        <CButton color="primary" class="rounded-pill px-5 fw-bold shadow-sm" @click="handleSubmit">
           {{ isEdit ? 'Xác nhận sửa' : 'Tạo mới ngay' }}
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

const categories = ref([])
const showModal = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const selectedFile = ref(null)
const imagePreview = ref(null)
let timeout = null

const filters = reactive({ name: '' })
const errors = reactive({ name: '' })

const initForm = { id: null, name: '', description: '', imagePath: '' }
const formData = ref({ ...initForm })

const loadCategories = async () => {
  loading.value = true;
  try {
    let params = filters.name ? { name: filters.name } : {};
    const res = await apiClient.get('/catalog/categories', { params });
    categories.value = res.data || [];
  } catch (err) { categories.value = []; }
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
    let finalPath = formData.value.imagePath;
    if (selectedFile.value) {
      const storageFormData = new FormData();
      storageFormData.append('file', selectedFile.value);
      const refId = isEdit.value ? formData.value.id : 0;
      const resStorage = await apiClient.post(`/storage/upload/categories/${refId}`, storageFormData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      finalPath = resStorage.data;
    }

    const categoryData = { ...formData.value, imagePath: finalPath };
    if (isEdit.value) await apiClient.put(`/catalog/categories/${categoryData.id}`, categoryData);
    else await apiClient.post(`/catalog/categories`, categoryData);

    showModal.value = false; loadCategories();
  } catch (err) { alert("Lỗi: " + (err.response?.data || err.message)); }
};

const openAddModal = () => {
  isEdit.value = false; formData.value = { ...initForm };
  selectedFile.value = null; imagePreview.value = null;
  showModal.value = true;
}

const openEditModal = (c) => {
  isEdit.value = true; formData.value = { ...c };
  selectedFile.value = null; imagePreview.value = null;
  showModal.value = true;
}

const handleDelete = async (id) => {
  if (confirm("Xóa danh mục này?")) {
    try {
      await apiClient.delete(`/catalog/categories/${id}`)
      loadCategories()
    } catch(err) { alert("Lỗi: " + err.message) }
  }
}

const handleSearch = () => { clearTimeout(timeout); timeout = setTimeout(loadCategories, 500); }
const getImageUrl = (path) => path ? `http://localhost:8900${path}` : 'https://placehold.co/100x100?text=No+Img';
const getImageUrlPreview = () => imagePreview.value ? imagePreview.value : getImageUrl(formData.value.imagePath);

onMounted(loadCategories);
</script>

<style scoped>
.tracking-tight { letter-spacing: -0.025em; }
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