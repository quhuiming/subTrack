<script setup lang="ts">
const props = withDefaults(defineProps<{
  type: string
  size?: number | string
  color?: string
}>(), {
  size: 16,
  color: '#333333'
})

const icons: Record<string, string> = {
  'calendar-filled': '\ue6c0',
  checkmarkempty: '\ue65c',
  compose: '\ue67f',
  down: '\ue6b8',
  left: '\ue6b7',
  list: '\ue644',
  'minus-filled': '\ue67d',
  notification: '\ue6a6',
  'paperplane-filled': '\ue675',
  plus: '\ue676',
  right: '\ue6b5',
  search: '\ue654',
  'tune-filled': '\ue6ca',
  'wallet-filled': '\ue6c2',
  trash: '\ue687'
}

const iconSize = () => typeof props.size === 'number' || /^[0-9]+$/.test(String(props.size))
  ? `${props.size}px`
  : String(props.size)
</script>

<template>
  <text class="uni-icons" :style="{ color, fontSize: iconSize() }">{{ icons[type] || '' }}</text>
</template>

<style scoped>
@font-face {
  font-family: uniicons;
  src: url('../../node_modules/@dcloudio/uni-ui/lib/uni-icons/uniicons.ttf');
}

.uni-icons {
  font-family: uniicons;
  text-align: center;
  line-height: 1;
}
</style>
