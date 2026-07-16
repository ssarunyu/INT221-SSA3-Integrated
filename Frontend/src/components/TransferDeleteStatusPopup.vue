<script setup>
import { ref, onMounted, computed } from 'vue'
import { getData, getDataById, deleteData, transferData } from '@/lib/fetchMethod'
import { useRoute } from 'vue-router';
import AppModal from "./AppModal.vue";
import StatusBadge from "./StatusBadge.vue";

const route = useRoute()

const toastHandle = ref()
const props = defineProps({
    deleteItem: Object
})

const emit = defineEmits(['confirmDeleteStatus', 'close', 'toastItem'])
const closeHandle = () => {
    emit('close')
}

const repeatItem = ref()
const allStatusExist = ref()
const userTransferSelect = ref()
onMounted(async () => {
    // Get all status that can select
    const getAllStatus = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`)
    const filterStatus = getAllStatus.filter((a) => a.id !== props.deleteItem.id)
    allStatusExist.value = filterStatus

    // Get all task already use that status
    // NOTE: should go to transfer
    const getAllTask = await getData(`${import.meta.env.VITE_BASE_URL}/v2/tasks`)
    const filterRepeatTask = getAllTask.filter((a) => a.status.id === props.deleteItem.id)
    repeatItem.value = filterRepeatTask
})

const confirmHandle = async () => {
    const response = await transferData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`,
        props.deleteItem.id,
        userTransferSelect.value
    )
    if(response.ok) {
        emit('confirmDeleteStatus', props.deleteItem)
        // toastHandle.value = { type: 'success', status: true, message: `${repeatItem.value.length} task have been transferred and the status has been deleted` }
        // emit('toastItem', toastHandle.value)
        emit('close')
    } else {
        // toastHandle.value = { type: 'error', status: true, message: `An error has occurred, the status does not exist` }
        // emit('toastItem', toastHandle.value)
        emit('close')
    }
}
</script>

<template>
  <AppModal v-if="deleteItem && repeatItem" title="Transfer Task Status" size="md" @close="closeHandle">
    <div class="confirm-dialog space-y-5">
      <div class="flex items-start space-x-4">
        <div class="w-12 h-12 rounded-full bg-red-50/50 border border-red-100 flex items-center justify-center flex-shrink-0 text-red-600 text-2xl font-bold">
          &#33;
        </div>
        <div class="flex-1 min-w-0 space-y-4">
          <p class="text-sm text-[var(--color-text-muted)] leading-relaxed">
            The status you delete is currently used in some tasks. Please transfer these tasks to another status before deleting.
          </p>
          <div class="p-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl space-y-2 text-xs text-[var(--color-text-muted)] max-h-36 overflow-y-auto">
            <p class="font-bold mb-1">{{ repeatItem.length }} Task(s) using this status:</p>
            <ul class="list-disc pl-4 space-y-1">
              <li v-for="r in repeatItem" :key="r.id">
                <strong class="text-[var(--color-text)]">ID: {{ r.id }}</strong> – {{ r.title }}
              </li>
            </ul>
          </div>
          <div class="flex flex-col md:flex-row md:items-center gap-3">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Transfer to:</label>
            <select v-model="userTransferSelect" class="px-4 py-2 bg-[var(--color-surface)] border border-[var(--color-border)] text-[var(--color-text)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all w-full md:w-48">
              <option v-for="s in allStatusExist" :key="s.id" :value="s.id">{{ s.name }}</option>
            </select>
            <StatusBadge
              v-if="allStatusExist && userTransferSelect"
              :name="allStatusExist.find(s => s.id === userTransferSelect)?.name"
              :color="allStatusExist.find(s => s.id === userTransferSelect)?.color || allStatusExist.find(s => s.id === userTransferSelect)?.statusColor"
              compact
            />
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="itbkk-button-action flex justify-end gap-3 w-full">
        <button 
          @click="confirmHandle" 
          id="confirm-delete-btn" 
          :disabled="!userTransferSelect"
          class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-red-600 hover:bg-red-700 disabled:bg-red-200 disabled:cursor-not-allowed rounded-xl shadow-md hover:shadow-lg transition-all"
        >
          Confirm
        </button>
        <button 
          @click="closeHandle" 
          id="confirm-cancel-btn" 
          class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
        >
          Cancel
        </button>
      </div>
    </template>
  </AppModal>
</template>