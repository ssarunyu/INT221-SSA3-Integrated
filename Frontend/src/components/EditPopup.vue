<script setup>
import { getData, getDataById, updateData } from "@/lib/fetchMethod";
import { onMounted, ref, computed } from "vue"
import { useRoute } from 'vue-router'
import AppModal from "./AppModal.vue";
import StatusBadge from "./StatusBadge.vue";
import router from '@/router';
const route = useRoute()
const disabled = ref(true)
const itemData = ref()
const toastHandle = ref()
const emit = defineEmits(['updateTask', 'toastItem'])
const isTouched = ref(false)
const showErrors = ref(false)

const selectedStatus = computed(() => {
  if (!itemData.value || !statusData.value) return null
  const statusId = typeof itemData.value.status === 'object' ? itemData.value.status?.id : itemData.value.status
  return statusData.value.find(s => s.id === statusId) || null
})

const statusData = ref([])
onMounted(async () => {
  // Get task data first
  const response = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/tasks/${route.params.taskId}`)
  const statusResponse = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`)
  statusData.value = statusResponse
  if(statusData.value) {
    if(statusData.value[0].name === 'NO STATUS') {
      statusData.value[0].name = 'No Status'
    }
    if(statusData.value[1].name === 'TODO') {
      statusData.value[1].name = 'To Do'
    }
    if(statusData.value[2].name === 'DOING') {
      statusData.value[2].name = 'Doing'
    }
    if(statusData.value[3].name === 'DONE') {
      statusData.value[3].name = 'Done'
    }
  }

  if(response.status === 404) {
    // NOTE: Give data to variables cause need to show the popup
    itemData.value = await response
    toastHandle.value = { type: 'error', status: true, message: `An error has occurred, the status does not exist` }
    emit('toastItem', toastHandle.value)
  } else {
    itemData.value = await response
  }
})

const updateHandle = async () => {
  showErrors.value = true;
  if (!itemData.value || !itemData.value.title || !itemData.value.title.trim()) {
    return;
  }
  itemData.value.title = itemData.value.title ? itemData.value.title.trim() : itemData.value.title
  itemData.value.description = itemData.value.description ? itemData.value.description.trim() : null
  itemData.value.status = itemData.value.status.id
  console.log('new task add', itemData.value)
  // Fetch to Backend
  const response = await updateData(
    `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/tasks`,
    itemData.value,
    route.params.taskId
  )
  if(response.ok) {
    router.go(-1)
  }
}

const closeHandle = () => {
  router.go(-1)
}
</script>

<template>
  <AppModal v-if="itemData" title="Edit Task" size="lg" @close="closeHandle">
    <div class="itbkk-modal-task space-y-6">
      <form class="space-y-5" novalidate @submit.prevent="updateHandle">
        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Title</label>
          <input 
            @input="disabled = false; isTouched = true" 
            class="itbkk-title w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200" 
            :class="((isTouched || showErrors) && !itemData.title) ? 'border-red-500' : 'border-[var(--color-border)]'"
            type="text" 
            v-model="itemData.title" 
            required
            maxlength="100"
          />
          <p v-if="((isTouched || showErrors) && !itemData.title)" class="text-xs text-red-600 mt-1.5 font-medium">
            This field is required
          </p>
        </div>

        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Description</label>
          <textarea 
            @input="disabled = false" 
            class="itbkk-description w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 h-28 resize-y" 
            v-model="itemData.description" 
            :placeholder="itemData.description === null ? 'No Description Provided' : 'Provide task details...'"
            maxlength="500"
          ></textarea>
        </div>

        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Assignees</label>
          <input 
            @input="disabled = false" 
            class="itbkk-assignees w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200" 
            type="text" 
            v-model="itemData.assignees" 
            :placeholder="itemData.assignees === null ? 'Unassigned' : 'Assignee name...'"
            maxlength="45"
          />
        </div>

        <div class="flex flex-col md:flex-row md:items-center gap-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] p-4 rounded-2xl">
          <label class="text-sm font-semibold text-[var(--color-text)]">Task Status</label>
          <select 
            @change="disabled = false" 
            class="itbkk-status px-4 py-2.5 bg-[var(--color-surface)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 w-full md:w-48" 
            v-model="itemData.status"
          >
            <option v-for="status in statusData" :key="status.id" :value="status.id">{{ status.name }}</option>
          </select>
          <StatusBadge v-if="selectedStatus" :name="selectedStatus.name" :color="selectedStatus.color" compact />
        </div>

        <div class="p-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-2xl space-y-2 text-xs text-[var(--color-text-muted)]">
          <p class="flex justify-between"><strong>Timezone:</strong> <span>{{ Intl.DateTimeFormat().resolvedOptions().timeZone }}</span></p>
          <p class="flex justify-between"><strong>Created On:</strong> <span>{{ itemData.createdOn }}</span></p>
          <p class="flex justify-between"><strong>Updated On:</strong> <span>{{ itemData.updatedOn }}</span></p>
        </div>
      </form>
    </div>

    <template #footer>
      <div class="itbkk-button-action flex justify-end gap-3 w-full">
        <button 
          :disabled="disabled || !itemData.title" 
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