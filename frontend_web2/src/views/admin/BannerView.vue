<template>
  <div class="banner-admin">
    <CRow class="mb-4 align-items-center">
      <CCol>
        <h2 class="fw-black text-dark mb-1">QUẢN LÝ BANNER</h2>
        <p class="text-muted small">Tùy chỉnh các chiến dịch quảng cáo hiển thị tại trang chủ</p>
      </CCol>
      <CCol xs="auto">
        <CButton color="primary" class="btn-gradient rounded-pill px-4 fw-bold shadow-sm" @click="openCreateModal">
          <CIcon icon="cil-plus" class="me-2" /> Thêm Banner mới
        </CButton>
      </CCol>
    </CRow>

    <!-- BANNERS TABLE -->
    <CCard class="border-0 shadow-premium rounded-4 overflow-hidden">
      <CCardBody class="p-0">
        <CTable align="middle" class="mb-0 table-hover border-light" hover responsive>
          <CTableHead color="light">
            <CTableRow class="text-uppercase extra-small fw-black ls-1">
              <CTableHeaderCell class="ps-4">Hình ảnh</CTableHeaderCell>
              <CTableHeaderCell>Tiêu đề & Phụ đề</CTableHeaderCell>
              <CTableHeaderCell>Vị trí</CTableHeaderCell>
              <CTableHeaderCell>Trạng thái</CTableHeaderCell>
              <CTableHeaderCell class="text-end pe-4">Thao tác</CTableHeaderCell>
            </CTableRow>
          </CTableHead>
          <CTableBody>
            <CTableRow v-for="banner in banners" :key="banner.id">
              <CTableDataCell class="ps-4 py-3">
                <div class="banner-img-box rounded-3 overflow-hidden shadow-sm" style="width: 120px; height: 60px;">
                  <img :src="getImageUrl(banner.imageUrl)" class="w-100 h-100 object-fit-cover" />
                </div>
              </CTableDataCell>
              <CTableDataCell>
                <div class="fw-bold text-dark">{{ banner.title }}</div>
                <div class="small text-muted text-truncate" style="max-width: 250px;">{{ banner.subtitle }}</div>
              </CTableDataCell>
              <CTableDataCell>
                <CBadge color="light" class="text-dark">{{ banner.position }}</CBadge>
              </CTableDataCell>
              <CTableDataCell>
                <CBadge :color="banner.active ? 'success' : 'danger'" shape="rounded-pill">
                  {{ banner.active ? 'Đang hiển thị' : 'Đang ẩn' }}
                </CBadge>
              </CTableDataCell>
              <CTableDataCell class="text-end pe-4">
                <CButton color="light" size="sm" class="me-2 rounded-circle shadow-sm p-2" @click="openEditModal(banner)">
                  <CIcon icon="cil-pencil" class="text-primary" />
                </CButton>
                <CButton color="light" size="sm" class="rounded-circle shadow-sm p-2" @click="deleteBanner(banner.id)">
                  <CIcon icon="cil-trash" class="text-danger" />
                </CButton>
              </CTableDataCell>
            </CTableRow>
            <CTableRow v-if="banners.length === 0">
              <CTableDataCell colspan="5" class="text-center py-5 text-muted">
                Dữ liệu trống. Hãy thêm banner đầu tiên!
              </CTableDataCell>
            </CTableRow>
          </CTableBody>
        </CTable>
      </CCardBody>
    </CCard>

    <!-- MODAL ADD/EDIT -->
    <CModal :visible="showModal" @close="showModal = false" size="lg" backdrop="static" class="modal-premium">
      <CModalHeader>
        <CModalTitle class="fw-black">{{ isEdit ? 'CẬP NHẬT BANNER' : 'THÊM BANNER MỚI' }}</CModalTitle>
      </CModalHeader>
      <CModalBody class="p-4">
        <CForm class="row g-3">
          <CCol md="12">
            <CFormLabel class="fw-bold extra-small uppercase ls-1">Tiêu đề Banner</CFormLabel>
            <CFormInput v-model="form.title" placeholder="Ví dụ: NEW COLLECTION 2026" class="rounded-3 shadow-none border-light-emphasis" />
          </CCol>
          <CCol md="12">
            <CFormLabel class="fw-bold extra-small uppercase ls-1">Phụ đề / Nội dung ngắn</CFormLabel>
            <CFormTextarea v-model="form.subtitle" rows="2" placeholder="Nội dung hiển thị trên banner..." class="rounded-3 shadow-none border-light-emphasis" />
          </CCol>
          <CCol md="12">
            <div class="upload-zone text-center p-4 rounded-4 border-2 border-dashed bg-light-subtle transition-all cursor-pointer" @click="$refs.fileInput.click()">
              <input type="file" ref="fileInput" @change="onFileChange" accept="image/*" class="d-none" />
              <div v-if="imagePreview || form.imageUrl" class="position-relative d-inline-block">
                <img :src="getImageUrlPreview()" class="img-fluid rounded-4 shadow border" style="max-height: 180px; min-width: 150px; object-fit: contain;" />
                <div class="upload-overlay rounded-4"> Cập nhật Hình Ảnh </div>
              </div>
              <div v-else class="py-4">
                <CIcon :icon="cilImagePlus" size="3xl" class="text-primary opacity-50 mb-3" />
                <h6 class="fw-bold mb-1">Hình ảnh Banner</h6>
                <p class="text-muted small mb-0">Hỗ trợ các file định dạng ảnh (Khuyên dùng tỷ lệ 16:9)</p>
              </div>
            </div>
          </CCol>
          <CCol md="8">
            <CFormLabel class="fw-bold extra-small uppercase ls-1">Đường dẫn khi click (Link)</CFormLabel>
            <CFormInput v-model="form.link" list="linkOptions" placeholder="VD: /products, /search?q=apple..." class="rounded-3 shadow-none border-light-emphasis" />
            <datalist id="linkOptions">
              <option value="/">Trang chủ</option>
              <option value="/products">Tất cả sản phẩm</option>
              <option value="/search?q=hot">Sản phẩm nổi bật</option>
              <option value="/search?q=sale">Sản phẩm khuyến mãi</option>
            </datalist>
          </CCol>
          <CCol md="4">
            <CFormLabel class="fw-bold extra-small uppercase ls-1">Vị trí hiển thị</CFormLabel>
            <CFormInput type="number" v-model="form.position" class="rounded-3 shadow-none border-light-emphasis" />
          </CCol>
          <CCol md="12">
            <div class="form-check form-switch mt-2">
              <input class="form-check-input" type="checkbox" id="activeSwitch" v-model="form.active" />
              <label class="form-check-label fw-bold" for="activeSwitch">Kích hoạt hiển thị</label>
            </div>
          </CCol>
        </CForm>
      </CModalBody>
      <CModalFooter class="border-0 p-4">
        <CButton color="light" class="rounded-pill px-4 fw-bold" @click="showModal = false">Hủy</CButton>
        <CButton color="primary" class="btn-gradient rounded-pill px-4 fw-bold" @click="handleSubmit" :disabled="submitting">
          <CSpinner v-if="submitting" size="sm" class="me-2" />
          {{ isEdit ? 'Lưu thay đổi' : 'Tạo Poster' }}
        </CButton>
      </CModalFooter>
    </CModal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import apiClient from '../../services/api'
import { cilPlus, cilPencil, cilTrash, cilImagePlus } from '@coreui/icons'
import { CIcon } from '@coreui/icons-vue'

const banners = ref([])
const showModal = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const selectedFile = ref(null)
const imagePreview = ref(null)

const form = ref({
  id: null,
  title: '',
  subtitle: '',
  imageUrl: '',
  link: '',
  position: 0,
  active: true
})

const getImageUrl = (path) => {
  if (!path) return 'https://via.placeholder.com/800x400?text=No+Image';
  if (path.startsWith('http')) return path;
  return `http://localhost:8900${path}`;
}

const getImageUrlPreview = () => imagePreview.value ? imagePreview.value : getImageUrl(form.value.imageUrl);

const onFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    selectedFile.value = file
    imagePreview.value = URL.createObjectURL(file)
  }
}

const loadBanners = async () => {
  try {
    const res = await apiClient.get('/catalog/banners/admin');
    banners.value = res.data || [];
  } catch (err) {
    console.error("Lỗi lấy danh sách banner:", err);
  }
}

const openCreateModal = () => {
  isEdit.value = false;
  form.value = { id: null, title: '', subtitle: '', imageUrl: '', link: '', position: 0, active: true };
  selectedFile.value = null;
  imagePreview.value = null;
  showModal.value = true;
}

const openEditModal = (banner) => {
  isEdit.value = true;
  form.value = { ...banner };
  selectedFile.value = null;
  imagePreview.value = null;
  showModal.value = true;
}

const handleSubmit = async () => {
  if (!form.value.title || (!form.value.imageUrl && !selectedFile.value)) {
    alert("Vui lòng nhập đầy đủ Tiêu đề và Hình ảnh!");
    return;
  }

  submitting.value = true;
  try {
    let finalPath = form.value.imageUrl;
    if (selectedFile.value) {
      const storageFormData = new FormData();
      storageFormData.append('file', selectedFile.value);
      const refId = isEdit.value ? form.value.id : 0;
      const resStorage = await apiClient.post(`/storage/upload/banners/${refId}`, storageFormData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      finalPath = resStorage.data;
    }

    const bannerData = { ...form.value, imageUrl: finalPath };
    if (isEdit.value) {
      await apiClient.put(`/catalog/banners/${bannerData.id}`, bannerData);
    } else {
      await apiClient.post('/catalog/banners', bannerData);
    }
    showModal.value = false;
    loadBanners();
  } catch (err) {
    alert("Không thể lưu banner. Vui lòng thử lại!");
  } finally {
    submitting.value = false;
  }
}

const deleteBanner = async (id) => {
  if (confirm("Bạn có chắc chắn muốn xóa banner này?")) {
    try {
      await apiClient.delete(`/catalog/banners/${id}`);
      loadBanners();
    } catch (err) {
      alert("Xóa thất bại!");
    }
  }
}

onMounted(loadBanners)
</script>

<style scoped>
.fw-black { font-weight: 950; }
.uppercase { text-transform: uppercase; }
.ls-1 { letter-spacing: 0.1em; }
.extra-small { font-size: 0.7rem; }

.shadow-premium { box-shadow: 0 10px 30px rgba(0,0,0,0.05) !important; }
.modal-premium { border-radius: 20px; }

.upload-zone { position: relative; overflow: hidden; border-color: #cbd5e1 !important; }
.upload-zone:hover { background-color: #f1f5f9 !important; border-color: #0d6efd !important; }
.upload-overlay {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.4); color: white; display: flex; align-items: center; justify-content: center;
  opacity: 0; transition: 0.3s; font-weight: 700; font-size: 0.8rem;
}
.upload-zone:hover .upload-overlay { opacity: 1; }
</style>
