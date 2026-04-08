import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './styles/global.css'
import './styles/responsive.css'
import { setupPreventReClick } from './directives/preventReClick'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
setupPreventReClick(app)

app.mount('#app')