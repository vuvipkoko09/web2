import axios from 'axios'

// Tạo hoặc lấy cartId: Ưu tiên dùng userId nếu đã đăng nhập để giỏ hàng không bị dùng chung
export function getOrCreateCartId() {
  const savedUser = localStorage.getItem('user');
  let cartId = "";
  
  if (savedUser) {
    const user = JSON.parse(savedUser);
    if (user && user.id) {
      cartId = "user_" + user.id; // Dùng userId làm cartId
    }
  }
  
  if (!cartId || cartId === "undefined" || cartId === "null") {
    const match = document.cookie.match(new RegExp('(^| )cartId=([^;]+)'));
    if (match && match[2] && match[2] !== "undefined" && match[2] !== "null") {
       cartId = match[2];
    } else {
       cartId = "guest_" + Math.random().toString(36).substring(2, 15);
    }
  }
  
  
  
  // Lưu/Cập nhật cookie
  document.cookie = `cartId=${cartId}; path=/; max-age=86400; SameSite=Lax`;
  return cartId;
}

export function clearCartId() {
  document.cookie = "cartId=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT";
}

// Gọi hàm để đảm bảo cookie luôn sẵn sàng khi apiClient gửi request
getOrCreateCartId();

// Tạo một instance (bản sao) của axios với cấu hình mặc định
const apiClient = axios.create({
  // Trỏ thẳng vào cổng 8900 của Zuul Gateway, kèm prefix /api
  baseURL: 'http://localhost:8900/api', 
  timeout: 10000, // Đợi tối đa 10 giây
  withCredentials: true, // Quan trọng: Gửi kèm Cookie (VD: cartId)
  headers: {
    'Content-Type': 'application/json'
  }
})

// Thêm Interceptor để tự động đính kèm cartId vào Header cho mọi request
// Điều này giúp tránh lỗi 400 nếu Cookie không được trình duyệt gửi đi
apiClient.interceptors.request.use(config => {
  const cartId = getOrCreateCartId();
  if (cartId) {
    config.headers['X-Cart-Id'] = cartId;
  }
  return config;
}, error => {
  return Promise.reject(error);
});

export default apiClient