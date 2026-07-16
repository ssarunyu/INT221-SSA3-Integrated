<script setup>
import { ref, onMounted } from 'vue'
import { getData, getDataById, deleteData, transferData } from '@/lib/fetchMethod'
import { useRoute } from 'vue-router';
import AppModal from "./AppModal.vue";

const route = useRoute()

const toastHandle = ref()

const props = defineProps({
    deleteItem: Object
})

const emit = defineEmits(['confirmDeleteStatus', 'close', 'toastItem'])
const closeHandle = () => {
    emit('close')
}

const confirmHandle = async () => {
    const response = await deleteData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`,
        props.deleteItem.id
    )
    console.log(response)
    if(response.ok) {
        emit('confirmDeleteStatus', await response.json())
        // toastHandle.value = { type: 'success', status: true, message: `The status has been deleted` }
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
  <AppModal v-if="deleteItem" title="Warning!" size="sm" @close="closeHandle">
    <div class="confirm-dialog space-y-4">
      <div class="flex items-start space-x-4">
        <div class="w-12 h-12 rounded-full bg-red-50/50 border border-red-100 flex items-center justify-center flex-shrink-0 text-red-600 text-2xl font-bold">
          &#9888;
        </div>
        <div class="flex-1 min-w-0">
          <p class="itbkk-message text-sm text-[var(--color-text-muted)] leading-relaxed">
            Do you want to delete the <strong class="text-[var(--color-text)]">{{ deleteItem.name }}</strong> status?
          </p>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="itbkk-button-action flex justify-end gap-3 w-full">
        <button 
          @click="confirmHandle" 
          id="confirm-delete-btn" 
          class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-red-600 hover:bg-red-700 rounded-xl shadow-md hover:shadow-lg transition-all"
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