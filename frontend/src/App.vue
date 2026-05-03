<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { useAuthStore } from './store/auth'

onLaunch(() => {
  useAuthStore().loadFromStorage()
})
</script>

<style>
page {
  background: #f7f9fb;
  color: #101828;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
}
</style>
