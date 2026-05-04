<template>
  <div class="contact-view bg-light-subtle pb-5 pt-4">
    <CContainer>
      <!-- HEADER -->
      <div class="text-center mb-5 entry-fade">
        <h1 class="display-5 fw-black text-dark mb-3 tracking-tight">Liên hệ với <span class="text-primary">E-SHOP</span></h1>
        <p class="lead text-muted mx-auto" style="max-width: 600px;">
          Chúng tôi luôn sẵn sàng lắng nghe và hỗ trợ bạn. Hãy gửi tin nhắn hoặc ghé thăm trực tiếp cửa hàng của chúng tôi.
        </p>
      </div>

      <CRow class="gx-lg-5 gy-5">
        <!-- THÔNG TIN LIÊN HỆ & BẢN ĐỒ -->
        <CCol lg="5" class="entry-fade" style="animation-delay: 0.1s">
          <div class="bg-white p-5 rounded-5 shadow-premium border-0 h-100 d-flex flex-column">
            <h4 class="fw-black text-dark mb-4 uppercase ls-1">Thông tin liên hệ</h4>
            
            <div class="d-flex align-items-center mb-4">
              <div class="icon-box bg-primary-subtle text-primary rounded-circle d-flex align-items-center justify-content-center me-3 flex-shrink-0" style="width: 50px; height: 50px;">
                <CIcon icon="cil-location-pin" size="lg" />
              </div>
              <div>
                <h6 class="fw-bold mb-1">Trụ sở chính</h6>
                <p class="text-muted small mb-0">123 Đường Công Nghệ, Quận 1, TP. Hồ Chí Minh, Việt Nam</p>
              </div>
            </div>

            <div class="d-flex align-items-center mb-4">
              <div class="icon-box bg-success-subtle text-success rounded-circle d-flex align-items-center justify-content-center me-3 flex-shrink-0" style="width: 50px; height: 50px;">
                <CIcon icon="cil-phone" size="lg" />
              </div>
              <div>
                <h6 class="fw-bold mb-1">Hotline Hỗ trợ</h6>
                <p class="text-muted small mb-0">1900 8888 (24/7)</p>
              </div>
            </div>

            <div class="d-flex align-items-center mb-5">
              <div class="icon-box bg-danger-subtle text-danger rounded-circle d-flex align-items-center justify-content-center me-3 flex-shrink-0" style="width: 50px; height: 50px;">
                <CIcon icon="cil-envelope-closed" size="lg" />
              </div>
              <div>
                <h6 class="fw-bold mb-1">Email</h6>
                <p class="text-muted small mb-0">support@eshop-pro.vn</p>
              </div>
            </div>

            <h5 class="fw-bold text-dark mb-3">Kết nối với chúng tôi</h5>
            <div class="d-flex gap-3 mt-auto">
              <div class="social-btn facebook"><CIcon icon="cib-facebook" /></div>
              <div class="social-btn twitter"><CIcon icon="cib-twitter" /></div>
              <div class="social-btn instagram"><CIcon icon="cib-instagram" /></div>
            </div>
          </div>
        </CCol>

        <!-- FORM LIÊN HỆ -->
        <CCol lg="7" class="entry-fade" style="animation-delay: 0.2s">
          <div class="bg-white p-5 rounded-5 shadow-premium border-0 h-100">
            <h4 class="fw-black text-dark mb-4 uppercase ls-1">Gửi tin nhắn</h4>
            <CForm @submit.prevent="submitForm">
              <CRow class="g-4">
                <CCol md="6">
                  <div class="form-floating">
                    <CFormInput type="text" id="nameInput" placeholder="Họ và tên" required class="bg-light border-0 px-4" />
                    <label for="nameInput">Họ và tên</label>
                  </div>
                </CCol>
                <CCol md="6">
                  <div class="form-floating">
                    <CFormInput type="email" id="emailInput" placeholder="Email" required class="bg-light border-0 px-4" />
                    <label for="emailInput">Địa chỉ Email</label>
                  </div>
                </CCol>
                <CCol md="12">
                  <div class="form-floating">
                    <CFormInput type="text" id="subjectInput" placeholder="Chủ đề" required class="bg-light border-0 px-4" />
                    <label for="subjectInput">Chủ đề</label>
                  </div>
                </CCol>
                <CCol md="12">
                  <div class="form-floating">
                    <CFormTextarea id="messageInput" placeholder="Nội dung" style="height: 150px" required class="bg-light border-0 px-4 py-3"></CFormTextarea>
                    <label for="messageInput">Nội dung tin nhắn...</label>
                  </div>
                </CCol>
                <CCol md="12" class="mt-4">
                  <CButton type="submit" color="primary" class="btn-gradient w-100 py-3 rounded-pill fw-bold fs-5 shadow-sm">
                    GỬI TIN NHẮN <CIcon icon="cil-send" class="ms-2" />
                  </CButton>
                </CCol>
              </CRow>
            </CForm>
          </div>
        </CCol>
      </CRow>

      <!-- MAP SECTION -->
      <CRow class="mt-5 pt-4 entry-fade" style="animation-delay: 0.3s">
        <CCol xs="12">
          <div class="bg-white p-2 rounded-5 shadow-premium border-0 overflow-hidden position-relative" style="height: 400px;">
            <!-- Placeholder Map Box -->
            <div class="w-100 h-100 bg-light rounded-4 d-flex flex-column align-items-center justify-content-center text-muted" style="background-image: url('https://via.placeholder.com/1200x400/f1f5f9/cbd5e1?text=Google+Maps+Integration'); background-size: cover; background-position: center;">
               <div class="bg-white p-4 rounded-4 shadow-lg text-center d-none d-md-block" style="opacity: 0.95">
                 <CIcon icon="cil-map" size="3xl" class="text-primary mb-2" />
                 <h5 class="fw-bold text-dark">E-SHOP PRO Store</h5>
                 <p class="mb-0 small">Bản đồ tương tác sẽ hiển thị ở đây trên môi trường thực tế.</p>
               </div>
            </div>
          </div>
        </CCol>
      </CRow>
    </CContainer>
  </div>
</template>

<script setup>
import { CIcon } from '@coreui/icons-vue'

const submitForm = () => {
  alert("Cảm ơn bạn đã liên hệ! Chúng tôi sẽ phản hồi trong thời gian sớm nhất.");
  // Tích hợp logic gửi API tại đây nếu cần
}
</script>

<style scoped>
.fw-black { font-weight: 950; }
.tracking-tight { letter-spacing: -0.05em; }
.uppercase { text-transform: uppercase; }
.ls-1 { letter-spacing: 0.1em; }

.shadow-premium { box-shadow: 0 15px 35px rgba(0,0,0,0.05); }

.form-floating > .form-control { border-radius: 12px; transition: 0.3s; }
.form-floating > .form-control:focus { background: white !important; box-shadow: 0 0 0 4px rgba(13, 110, 253, 0.15); }
.form-floating > label { padding-left: 1.5rem; color: #64748b; }

.social-btn {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}
.social-btn:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
.social-btn.facebook { background: #1877f2; }
.social-btn.twitter { background: #1da1f2; }
.social-btn.instagram { background: linear-gradient(45deg, #f09433 0%, #e6683c 25%, #dc2743 50%, #cc2366 75%, #bc1888 100%); }

.btn-gradient { background: linear-gradient(135deg, #0d6efd, #6610f2); border: none; }
.btn-gradient:hover { background: linear-gradient(135deg, #0b5ed7, #520dc2); transform: translateY(-2px); }

.entry-fade { animation: slideUp 0.8s ease-out forwards; opacity: 0; }
@keyframes slideUp { from { transform: translateY(30px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
</style>
