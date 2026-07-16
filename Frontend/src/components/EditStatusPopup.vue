<script setup>
import { getData, getDataById, updateData } from "@/lib/fetchMethod";
import { onMounted, ref } from "vue"
import router from '@/router';
import { useRoute } from 'vue-router';
import AppModal from "./AppModal.vue";
import StatusBadge from "./StatusBadge.vue";
const route = useRoute()
const disabled = ref(true)
const itemData = ref()
const toastHandle = ref()
const emit = defineEmits(['updateStatus', 'toastItem'])
const isTouched = ref(false)
const showErrors = ref(false)

onMounted(async () => {
  const response = await getDataById(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`, route.params.editStatusId)
  console.log(response)
  if(!response) {
    toastHandle.value = { type: 'error', status: true, message: `An error has occurred, the status does not exist` }
    emit('toastItem', toastHandle.value)
  } else {
    itemData.value = await response
  }
})

const updateHandle = async () => {
  showErrors.value = true;
  if (!itemData.value || !itemData.value.name || !itemData.value.name.trim()) {
    return;
  }
  itemData.value.name = itemData.value.name ? itemData.value.name.trim() : itemData.value.name
  itemData.value.description = itemData.value.description ? itemData.value.description.trim() : null
  const response = await updateData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`, itemData.value, route.params.editStatusId)
  if(response.ok) {
    emit('updateStatus', itemData.value)
    router.push({ name : 'StatusView' })
  }
}

const closeHandle = () => {
  router.go(-1)
}
</script>

<template>
  <AppModal v-if="itemData" title="Edit Status" size="md" @close="closeHandle">
    <div class="itbkk-modal-status space-y-6">
      <form class="space-y-5" novalidate @submit.prevent="updateHandle">
        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Name</label>
          <input 
            v-model="itemData.name"  
            @input="disabled = false; isTouched = true" 
            class="itbkk-status-name w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200" 
            :class="((isTouched || showErrors) && !itemData.name) ? 'border-red-500' : 'border-[var(--color-border)]'"
            type="text" 
            required
            maxlength="50"
          />
          <p v-if="((isTouched || showErrors) && !itemData.name)" class="text-red-600 text-xs mt-1.5 font-medium">
            This field is required
          </p>
        </div>

        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Description</label>
          <textarea 
            v-model="itemData.description" 
            @input="disabled = false" 
            class="itbkk-status-description w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 h-24 resize-y" 
            :placeholder="itemData.description === null ? 'No Description Provided' : 'Provide status details...'"
            maxlength="200"
          ></textarea>
        </div>

        <div class="flex items-center space-x-3.5 p-3.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-2xl">
          <label for="editStatusColor" class="text-sm font-semibold text-[var(--color-text)]">Status Color</label>
          <input
            type="color"
            id="editStatusColor"
            v-model="itemData.statusColor"
            @input="disabled = false"
            class="w-10 h-10 border-0 rounded-lg cursor-pointer overflow-hidden p-0 bg-transparent"
          />
          <StatusBadge v-if="itemData.name" :name="itemData.name" :color="itemData.statusColor" compact />
        </div>
      </form>
    </div>

    <template #footer>
      <div class="itbkk-button-action flex justify-end gap-3 w-full">
        <button 
          :disabled="disabled || !itemData.name" 
          class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] disabled:bg-[var(--color-primary-soft)] disabled:text-[var(--color-text-muted)]/50 disabled:cursor-not-allowed rounded-xl shadow-md hover:shadow-lg transition-all"
          @click="updateHandle()"
        >
          Save
        </button>
        <button 
          class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
          @click="closeHandle()"
        >
          Cancel
        </button>
      </div>
    </template>
  </AppModal>
</template>