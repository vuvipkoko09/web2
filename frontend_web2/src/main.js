import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'

import '@coreui/coreui/dist/css/coreui.min.css'
import CoreuiVue from '@coreui/vue'
import './assets/main.css'

// --- THÊM IMPORT ICON ---
import { CIcon } from '@coreui/icons-vue'
import * as icons from '@coreui/icons'

const app = createApp(App)

// --- CUNG CẤP KHO ICON CHO TOÀN APP ĐỂ TẮT CẢNH BÁO ---
app.provide('icons', icons)
app.component('CIcon', CIcon)

app.use(createPinia())
app.use(router)
app.use(CoreuiVue)
app.mount('#app')