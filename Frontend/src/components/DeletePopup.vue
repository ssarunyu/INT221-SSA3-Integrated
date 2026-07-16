<script setup>
const props = defineProps({
    deleteItem: Object
})

const emit = defineEmits(['close', 'confirm'])
import AppModal from "./AppModal.vue";
const closeHandle = () => {
    emit('close')
}
const confirmHandle = () => {
    emit('confirm')
}
</script>

<template>
  <AppModal title="Warning!" size="sm" @close="closeHandle">
    <div class="confirm-dialog space-y-4">
      <div class="flex items-start space-x-4">
        <div class="w-12 h-12 rounded-full bg-red-50/50 border border-red-100 flex items-center justify-center flex-shrink-0 text-red-600 text-2xl font-bold">
          &#9888;
        </div>
        <div class="flex-1 min-w-0">
          <p class="itbkk-message text-sm text-[var(--color-text-muted)] leading-relaxed">
            Do you want to delete the task number <strong class="text-[var(--color-text)]">id: {{ deleteItem.id }} - Title: {{ deleteItem.title }}</strong>?
          </p>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="itbkk-button-action flex justify-end gap-3 w-full">
        <button 
          @click="confirmHandle()" 
          id="confirm-delete-btn" 
          class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-red-600 hover:bg-red-700 rounded-xl shadow-md hover:shadow-lg transition-all"
        >
          Confirm
        </button>
        <button 
          @click="closeHandle()" 
          id="confirm-cancel-btn" 
          class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
        >
          Cancel
        </button>
      </div>
    </template>
  </AppModal>
</template>