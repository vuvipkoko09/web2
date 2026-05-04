<template>
  <div class="ai-chat-wrapper">
    <!-- Nút mở chat -->
    <button v-if="!isOpen" @click="isOpen = true" class="chat-toggle-btn shadow-lg animate__animated animate__bounceIn">
      <CIcon icon="cil-chat-bubble" size="xl" class="text-white" />
    </button>

    <!-- Khung chat -->
    <div v-else class="chat-container shadow-lg animate__animated animate__fadeInUp">
      <div class="chat-header bg-gradient text-white d-flex justify-content-between align-items-center p-3">
        <div class="d-flex align-items-center">
          <CIcon icon="cil-lightbulb" size="lg" class="me-2 text-warning animate__animated animate__flash animate__infinite" />
          <span class="fw-bold">Trợ lý AI E-SHOP</span>
        </div>
        <button @click="isOpen = false" class="btn-close btn-close-white"></button>
      </div>

      <div class="chat-messages p-3" ref="messagesContainer">
        <div v-for="(msg, index) in messages" :key="index" :class="['msg-wrapper mb-3', msg.sender === 'user' ? 'text-end' : 'text-start']">
          <div :class="['msg p-2 px-3 d-inline-block shadow-sm', msg.sender === 'user' ? 'msg-user' : 'msg-ai']">
            {{ msg.text }}
          </div>
          
          <!-- Render Product Cards nếu AI gợi ý -->
          <div v-if="msg.products && msg.products.length > 0" class="suggested-products mt-2 d-flex gap-2 overflow-auto pb-2">
            <div v-for="product in msg.products" :key="product.id" class="product-card card shadow-sm flex-shrink-0" style="width: 140px; cursor: pointer" @click="goToProduct(product.id)">
              <img :src="getImageUrl(product.imagePath)" @error="(e) => e.target.src = 'https://via.placeholder.com/150'" class="card-img-top" :alt="product.productName" style="height: 100px; object-fit: contain;">
              <div class="card-body p-2 text-center">
                <p class="card-title text-truncate small fw-bold mb-1" :title="product.productName">{{ product.productName }}</p>
                <p class="card-text text-danger small fw-bold mb-0">{{ formatPrice(product.price) }}</p>
              </div>
            </div>
          </div>
        </div>

        <div v-if="isLoading" class="text-start mb-3">
          <div class="msg msg-ai p-2 px-3 d-inline-block shadow-sm animate__animated animate__pulse animate__infinite">
            Đang phân tích...
          </div>
        </div>
      </div>

      <div class="chat-input-area p-3 bg-light border-top d-flex gap-2">
        <input 
          type="text" 
          v-model="inputText" 
          @keyup.enter="sendMessage"
          class="form-control rounded-pill border-0 shadow-sm" 
          placeholder="Bạn cần tìm gì? (VD: điện thoại pin trâu)" 
          :disabled="isLoading"
        />
        <button @click="sendMessage" class="btn btn-primary rounded-circle shadow-sm px-3" :disabled="isLoading || !inputText.trim()">
          <CIcon icon="cil-send" class="text-white" />
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { CIcon } from '@coreui/icons-vue'
import apiClient from '../services/api' // Đảm bảo apiClient gọi tới API Gateway

const router = useRouter()
const isOpen = ref(false)
const isLoading = ref(false)
const inputText = ref('')
const messages = ref([
  { sender: 'ai', text: 'Xin chào! Tôi là Trợ lý AI. Tôi có thể giúp bạn tìm kiếm và tư vấn cấu hình sản phẩm phù hợp. Bạn cần tìm gì?' }
])
const messagesContainer = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const getImageUrl = (path) => {
  if (!path) return 'https://via.placeholder.com/150';
  if (path.startsWith('http')) return path;
  return `http://localhost:8900${path}`;
}

const formatPrice = (price) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
}

const goToProduct = (id) => {
  router.push(`/product/${id}`)
  isOpen.value = false
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text) return

  // Thêm tin nhắn user
  messages.value.push({ sender: 'user', text })
  inputText.value = ''
  isLoading.value = true
  scrollToBottom()

  try {
    const res = await apiClient.post('/ai/chat', { message: text })
    
    // Thêm tin nhắn AI trả về kèm sản phẩm
    messages.value.push({ 
      sender: 'ai', 
      text: res.data.replyText || 'Xin lỗi, tôi không nhận được câu trả lời.',
      products: res.data.suggestedProducts || []
    })
  } catch (error) {
    console.error("Chat error:", error)
    messages.value.push({ sender: 'ai', text: 'Xin lỗi, hệ thống AI đang bảo trì hoặc có lỗi kết nối. Vui lòng thử lại sau.' })
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}
</script>

<style scoped>
.ai-chat-wrapper {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1050;
}

.chat-toggle-btn {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0d6efd, #6610f2);
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.3s ease;
}

.chat-toggle-btn:hover {
  transform: scale(1.1);
}

.chat-container {
  width: 380px;
  height: 550px;
  background: white;
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.bg-gradient {
  background: linear-gradient(135deg, #0d6efd, #6610f2) !important;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  background: #f8f9fa;
  scrollbar-width: thin;
}

.msg {
  max-width: 85%;
  font-size: 0.95rem;
  line-height: 1.4;
}

.msg-user {
  background: #0d6efd;
  color: white;
  border-radius: 15px 15px 0 15px;
}

.msg-ai {
  background: white;
  color: #333;
  border-radius: 15px 15px 15px 0;
  border: 1px solid #e9ecef;
}

.suggested-products::-webkit-scrollbar {
  height: 6px;
}
.suggested-products::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 10px;
}

.product-card:hover {
  border-color: #0d6efd;
  transform: translateY(-2px);
  transition: all 0.2s;
}
</style>
