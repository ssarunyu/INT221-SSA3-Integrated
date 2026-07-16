<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router';

import { defineEmits, defineProps } from 'vue'
import AppModal from "./AppModal.vue";

const props = defineProps({
    isPrivate: Boolean // fix type
})
// Emit confirm and cancel events
const emit = defineEmits(['confirm', 'cancel'])

const confirmBoard = async () => {
    emit('confirm', !props.isPrivate)
}

const cancelBoard = () => {
    emit('cancel')
}

</script>

<template>
  <AppModal title="Confirm Visibility Change" size="sm" @close="cancelBoard">
    <div class="itbkk-modal-alert space-y-4">
      <p class="itbkk-message text-sm text-[var(--color-text-muted)] leading-relaxed">
        Do you want to change the board visibility to <strong class="text-[var(--color-text)]">{{ isPrivate ? 'public' : 'private' }}</strong>?
      </p>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3 w-full">
        <button 
          @click="confirmBoard"
          class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] rounded-xl shadow-md hover:shadow-lg transition-all"
        >
          Confirm
        </button>
        <button 
          @click="cancelBoard"
          class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
        >
          Cancel
        </button>
      </div>
    </template>
  </AppModal>
</template>
