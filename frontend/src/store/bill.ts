import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useBillStore = defineStore('bill', () => {
  const filterSubscriptionId = ref<number | null>(null)

  function setFilterSubscriptionId(id: number | null) {
    filterSubscriptionId.value = id
  }

  return { filterSubscriptionId, setFilterSubscriptionId }
})
