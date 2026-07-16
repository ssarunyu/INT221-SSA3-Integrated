<script setup>
import { onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { updateAccessRight } from '@/lib/fetchMethod';
import AppModal from "./AppModal.vue";

const route = useRoute()

const props = defineProps({
    data: {
        required: true
    },
    newAccessRight: {
        required: true
    }
})
const emit = defineEmits(['close'])

// onMounted(() => console.log(props.data))

const changeCollaboratorRights = async (collaboratorOid, newAccessRight) => {
    const url = `${import.meta.env.VITE_BASE_URL}/v3/boards/${
      route.params.boardId
    }/collabs/${collaboratorOid}`
    const response = await updateAccessRight(
      url,
      collaboratorOid,
      newAccessRight
    )
    if(response) {
        emit('close', response)
    }
  }
  const handleClose = () => {
    // Forced to reload page to fix ui problem (dead)
    emit('close', props.data)
  }

</script>
<template>
  <AppModal title="Change Access Rights" size="sm" @close="handleClose(props.data)">
    <div class="space-y-4">
      <p class="text-sm text-[var(--color-text-muted)]">
        Do you want to change the access rights of <strong class="text-[var(--color-text)]">"{{ props.data.name }}"</strong> to <span class="px-2 py-0.5 bg-[var(--color-primary-soft)] text-[var(--color-primary-hover)] font-bold rounded text-xs">{{ props.data.newAccessRight }}</span>?
      </p>
    </div>
    
    <template #footer>
      <button 
        class="px-5 py-2.5 text-sm font-semibold text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] rounded-xl shadow-md hover:shadow-lg transition-all"
        @click="changeCollaboratorRights(props.data.oid, props.data.newAccessRight)"
      >
        Confirm
      </button>
      <button 
        class="px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
        @click="handleClose(props.data)"
      >
        Cancel
      </button>
    </template>
  </AppModal>
</template>