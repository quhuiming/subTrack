import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import UniIcon from './components/UniIcon.vue'
import './styles/theme.css'

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())
  app.component('uni-icons', UniIcon)
  return { app }
}
