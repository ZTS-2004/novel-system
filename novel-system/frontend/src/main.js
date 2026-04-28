import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './styles/global.css'
import './styles/responsive.css'
import { setupPreventReClick } from './directives/preventReClick'
import { setupPermission } from './directives/permission'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
setupPreventReClick(app)
setupPermission(app)

app.mount('#app')
