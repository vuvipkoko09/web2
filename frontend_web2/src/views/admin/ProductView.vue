<template>
  <div class="product-admin animate__animated animate__fadeIn">
    <!-- PAGE HEADER -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 mt-2 gap-3">
      <div>
        <h3 class="fw-bold text-dark m-0 tracking-tight">Quản lý Sản phẩm</h3>
        <p class="text-muted small m-0 mt-1">Xem, thêm mới và tinh chỉnh danh mục sản phẩm của bạn.</p>
      </div>
      <div class="d-flex gap-2">
        <CButton color="light" class="premium-card text-dark border-0 px-3 shadow-sm d-flex align-items-center fw-semibold" @click="loadProducts">
          <CIcon :icon="cilReload" class="me-2" :class="{'rotating': loading}" /> Làm mới
        </CButton>
        <CButton color="primary" class="rounded-3 px-4 shadow-sm fw-bold d-flex align-items-center" @click="openAddModal">
          <CIcon :icon="cilPlus" class="me-2" /> Thêm sản phẩm
        </CButton>
      </div>
    </div>

    <!-- FILTERS -->
    <CCard class="premium-card border-0 mb-4">
      <CCardBody class="p-4">
        <div class="row g-3 align-items-center">
          <div class="col-md-5">
            <div class="search-box position-relative">
              <CIcon :icon="cilSearch" class="search-icon" />
              <CFormInput v-model="filters.name" placeholder="Tìm kiếm theo tên sản phẩm..." @input="handleSearch"
                class="search-input ps-5 border-light-subtle bg-light-subtle rounded-3" />
            </div>
          </div>
          <div class="col-md-4">
            <CFormSelect v-model="filters.categoryId" @change="handleSearch" class="border-light-subtle bg-light-subtle rounded-3">
              <option value="">Tất cả danh mục</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </CFormSelect>
          </div>
          <div class="col-md-3">
             <div class="text-muted small fw-bold text-uppercase opacity-50 text-end">
               Tổng số: {{ products.length }} SP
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
                <CTableHeaderCell>SẢN PHẨM</CTableHeaderCell>
                <CTableHeaderCell>GIÁ NIÊM YẾT</CTableHeaderCell>
                <CTableHeaderCell>KHO HÀNG</CTableHeaderCell>
                <CTableHeaderCell>DANH MỤC / HÃNG</CTableHeaderCell>
                <CTableHeaderCell class="text-center pe-4">THAO TÁC</CTableHeaderCell>
              </CTableRow>
            </CTableHead>
            <CTableBody>
              <CTableRow v-for="p in products" :key="p.id">
                <CTableDataCell class="ps-4 fw-bold text-muted small">#{{ p.id }}</CTableDataCell>
                <CTableDataCell>
                  <div class="d-flex align-items-center">
                    <div class="product-img-box me-3 shadow-sm rounded border bg-white p-1">
                      <img :src="getImageUrl(p.imagePath)" 
                           @error="(e) => e.target.src = 'https://placehold.co/100x100?text=No+Img'" 
                           class="img-fluid rounded" />
                    </div>
                    <div>
                      <div class="fw-bold text-dark">{{ p.productName }}</div>
                      <div class="small text-muted italic text-truncate" style="max-width: 200px;">{{ p.description || 'Chưa có mô tả' }}</div>
                    </div>
                  </div>
                </CTableDataCell>
                <CTableDataCell>
                  <span class="fw-bold text-primary">{{ formatPrice(p.price) }}</span>
                </CTableDataCell>
                <CTableDataCell>
                  <CBadge :color="p.availability > 5 ? 'success' : 'danger'" class="badge-premium d-inline-flex align-items-center">
                    <div class="status-dot me-2" :style="{ backgroundColor: p.availability > 5 ? '#fff' : '#fff' }"></div>
                    {{ p.availability }} SP
                  </CBadge>
                </CTableDataCell>
                <CTableDataCell>
                  <div class="d-flex flex-column gap-1">
                    <span class="text-dark small fw-semibold">{{ p.category?.name || 'N/A' }}</span>
                    <span class="text-muted extra-small opacity-75">{{ p.brand?.name || 'N/A' }}</span>
                  </div>
                </CTableDataCell>
                <CTableDataCell class="text-center pe-4">
                  <div class="d-flex justify-content-center gap-2">
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2" @click="openEditModal(p)">
                      <CIcon :icon="cilPencil" size="sm" />
                    </CButton>
                    <CButton color="light" size="sm" class="rounded-circle shadow-sm border p-2 text-danger" @click="handleDelete(p.id)">
                      <CIcon :icon="cilTrash" size="sm" />
                    </CButton>
                  </div>
                </CTableDataCell>
              </CTableRow>
              <CTableRow v-if="products.length === 0">
                <CTableDataCell colspan="6" class="text-center py-5">
                  <CIcon :icon="cilInbox" size="3xl" class="text-muted mb-3 opacity-25" />
                  <p class="text-muted fw-bold">Không tìm thấy sản phẩm nào khớp với tìm kiếm.</p>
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
          {{ isEdit ? 'Cập nhật thông tin Sản phẩm' : 'Đăng ký Sản phẩm mới' }}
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
                <h6 class="fw-bold mb-1">Click để tải ảnh lên</h6>
                <p class="text-muted small mb-0">Hỗ trợ JPG, PNG (Tối đa 5MB)</p>
              </div>
            </div>
          </div>

          <div class="col-md-8">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Tên sản phẩm *</CFormLabel>
            <CFormInput v-model="formData.productName" placeholder="Nhập tên sản phẩm..." class="rounded-3 py-2" :invalid="!!errors.productName" />
          </div>
          <div class="col-md-4">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Giá bán (VNĐ) *</CFormLabel>
            <CFormInput type="number" v-model="formData.price" class="rounded-3 py-2 fw-bold text-primary" :invalid="!!errors.price" />
          </div>

          <div class="col-md-12">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Mô tả sản phẩm</CFormLabel>
            <CFormTextarea v-model="formData.description" rows="3" placeholder="Thông số kỹ thuật, tính năng nổi bật..." class="rounded-3 py-2"></CFormTextarea>
          </div>

          <div class="col-md-4">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Tồn kho</CFormLabel>
            <CFormInput type="number" v-model="formData.availability" class="rounded-3 py-2" />
          </div>
          <div class="col-md-4">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Danh mục *</CFormLabel>
            <CFormSelect v-model="formData.category.id" class="rounded-3 py-2" :invalid="!!errors.categoryId">
              <option value="">Chọn danh mục...</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </CFormSelect>
          </div>
          <div class="col-md-4">
            <CFormLabel class="fw-bold small text-muted text-uppercase">Thương hiệu</CFormLabel>
            <CFormSelect v-model="formData.brand.id" class="rounded-3 py-2">
              <option value="">Chọn thương hiệu...</option>
              <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
            </CFormSelect>
          </div>
        </CForm>
      </CModalBody>
      <CModalFooter class="border-0 p-4 pt-0">
        <CButton color="light" class="rounded-pill px-4 fw-bold" @click="showModal = false">Đóng</CButton>
        <CButton color="primary" class="rounded-pill px-5 fw-bold shadow-sm" @click="handleSubmit">
           {{ isEdit ? 'Lưu thay đổi' : 'Tạo sản phẩm' }}
        </CButton>
      </CModalFooter>
    </CModal>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import apiClient from '../../services/api'
import {
  cilSearch, cilReload, cilPlus, cilPencil, cilTrash, cilSave, cilImagePlus, cilInbox
} from '@coreui/icons'
import { CIcon } from '@coreui/icons-vue'

const products = ref([])
const categories = ref([])
const brands = ref([])
const showModal = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const selectedFile = ref(null)
const imagePreview = ref(null)
let timeout = null

const filters = reactive({ name: '', categoryId: '' })
const errors = reactive({ productName: '', price: '', categoryId: '' })

const initForm = {
  id: null,
  productName: '',
  price: 0,
  availability: 0,
  description: '',
  imagePath: '',
  category: { id: '' },
  brand: { id: '' } 
}
const formData = ref({ ...initForm })

const loadProducts = async () => {
  loading.value = true;
  try {
    let params = filters.categoryId ? { categoryId: filters.categoryId } : (filters.name ? { name: filters.name } : {});
    const res = await apiClient.get('/catalog/products', { params });
    products.value = res.data || [];
  } catch (err) { products.value = []; }
  finally { setTimeout(() => { loading.value = false }, 500); }
}

const loadMetadata = async () => {
  try {
    const [resC, resB] = await Promise.all([apiClient.get('/catalog/categories'), apiClient.get('/catalog/brands')]);
    categories.value = resC.data || [];
    brands.value = resB.data || [];
  } catch (err) { console.error("Metadata error:", err) }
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
  errors.productName = ''
  errors.price = ''
  errors.categoryId = ''

  if (!formData.value.productName?.trim()) { errors.productName = 'Tên không để trống'; isValid = false }
  if (formData.value.price < 0) { errors.price = 'Giá không hợp lệ'; isValid = false }
  if (!formData.value.category.id) { errors.categoryId = 'Chọn danh mục'; isValid = false }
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
      const resStorage = await apiClient.post(`/storage/upload/products/${refId}`, storageFormData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      finalPath = resStorage.data;
    }

    const productData = { ...formData.value, imagePath: finalPath };
    if (isEdit.value) await apiClient.put(`/catalog/products/${productData.id}`, productData);
    else await apiClient.post(`/catalog/products`, productData);

    showModal.value = false;
    loadProducts();
  } catch (err) { alert("Lỗi: " + (err.response?.data || err.message)); }
};

const openAddModal = () => {
  isEdit.value = false;
  formData.value = { ...initForm, category: { id: '' }, brand: { id: '' } };
  selectedFile.value = null; imagePreview.value = null;
  showModal.value = true;
}

const openEditModal = (p) => {
  isEdit.value = true;
  formData.value = { ...p, category: { id: String(p.category?.id || '') }, brand: { id: String(p.brand?.id || '') } };
  selectedFile.value = null; imagePreview.value = null;
  showModal.value = true;
}

const handleDelete = async (id) => {
  if (confirm("Xóa sản phẩm này?")) {
    try {
      await apiClient.delete(`/catalog/products/${id}`)
      loadProducts()
    } catch(err) { alert("Lỗi: " + err.message) }
  }
}

const handleSearch = () => { clearTimeout(timeout); timeout = setTimeout(loadProducts, 500); }
const getImageUrl = (path) => {
  if (!path) return 'https://placehold.co/100x100?text=No+Img';
  if (path.startsWith('http')) return path;
  return `http://localhost:8900${path}`;
}
const getImageUrlPreview = () => imagePreview.value ? imagePreview.value : getImageUrl(formData.value.imagePath);
const formatPrice = (v) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v)

onMounted(() => { loadProducts(); loadMetadata(); })
</script>

<style scoped>
.tracking-tight { letter-spacing: -0.025em; }
.extra-small { font-size: 0.65rem; }

.search-box { width: 100%; }
.search-icon { position: absolute; left: 16px; top: 50%; transform: translateY(-50%); color: var(--text-muted); opacity: 0.5; }
.search-input:focus { border-color: var(--admin-primary) !important; box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1) !important; }

.product-img-box { width: 48px; height: 48px; flex-shrink: 0; }
.product-img-box img { max-width: 100%; height: 100%; object-fit: contain; }

.status-dot { width: 6px; height: 6px; border-radius: 50%; }

/* Modal & Upload */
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