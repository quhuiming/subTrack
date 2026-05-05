<script setup lang="ts">
import { computed } from 'vue'
import { categoryIconColor, normalizeCategoryIcon } from '../utils/categoryIcon'

const props = withDefaults(defineProps<{
  type?: string
  color?: string
  size?: string
}>(), {
  type: 'grid',
  size: '64rpx'
})

const icon = computed(() => normalizeCategoryIcon(props.type))
const bgColor = computed(() => categoryIconColor(icon.value, props.color))
</script>

<template>
  <view class="category-icon-box" :style="{ width: size, height: size, background: bgColor }">
    <svg v-if="icon === 'cloud'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M7.8 18.5h9.1a4.1 4.1 0 0 0 .6-8.2 5.9 5.9 0 0 0-11.1-1.7A4.9 4.9 0 0 0 7.8 18.5Z" />
    </svg>
    <svg v-else-if="icon === 'domain'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <circle cx="12" cy="12" r="8.5" />
      <path d="M3.7 12h16.6M12 3.5c2.1 2.3 3.1 5.1 3.1 8.5s-1 6.2-3.1 8.5c-2.1-2.3-3.1-5.1-3.1-8.5s1-6.2 3.1-8.5Z" />
    </svg>
    <svg v-else-if="icon === 'ai'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <rect x="5" y="5" width="14" height="14" rx="4" />
      <path d="M9 11.2 10.3 8l1.3 3.2L15 12.5l-3.4 1.3L10.3 17 9 13.8l-3.3-1.3L9 11.2ZM16.5 6.5v3M15 8h3" />
    </svg>
    <svg v-else-if="icon === 'storage'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <ellipse cx="12" cy="6.4" rx="7" ry="3.2" />
      <path d="M5 6.4v10.8c0 1.8 3.1 3.2 7 3.2s7-1.4 7-3.2V6.4M5 11.8c0 1.8 3.1 3.2 7 3.2s7-1.4 7-3.2" />
    </svg>
    <svg v-else-if="icon === 'media'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <rect x="4" y="5" width="16" height="14" rx="4" />
      <path d="m10.5 9.3 5 2.7-5 2.7V9.3Z" />
    </svg>
    <svg v-else-if="icon === 'work'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <rect x="4" y="7.5" width="16" height="12" rx="3" />
      <path d="M9 7.5V6.2c0-1 .7-1.7 1.7-1.7h2.6c1 0 1.7.7 1.7 1.7v1.3M4 12h16M10.5 12v1.5h3V12" />
    </svg>
    <svg v-else-if="icon === 'book'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M5 5.8c0-1 .8-1.8 1.8-1.8H11v16H6.8A1.8 1.8 0 0 1 5 18.2V5.8ZM19 5.8c0-1-.8-1.8-1.8-1.8H13v16h4.2c1 0 1.8-.8 1.8-1.8V5.8Z" />
      <path d="M8 8h1.8M14.2 8H16" />
    </svg>
    <svg v-else-if="icon === 'home'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="m4.5 11 7.5-6.5 7.5 6.5" />
      <path d="M6.5 10v8.5h11V10M10 18.5v-5h4v5" />
    </svg>
    <svg v-else viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <rect x="5" y="5" width="5.5" height="5.5" rx="1.6" />
      <rect x="13.5" y="5" width="5.5" height="5.5" rx="1.6" />
      <rect x="5" y="13.5" width="5.5" height="5.5" rx="1.6" />
      <rect x="13.5" y="13.5" width="5.5" height="5.5" rx="1.6" />
    </svg>
  </view>
</template>

<style scoped>
.category-icon-box {
  flex: 0 0 auto;
  box-sizing: border-box;
  border-radius: 28%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 8rpx 16rpx rgba(18, 32, 56, 0.1);
  overflow: hidden;
}

.category-icon-box svg {
  width: 58%;
  height: 58%;
  stroke: currentColor;
  stroke-width: 1.9;
  stroke-linecap: round;
  stroke-linejoin: round;
}
</style>
