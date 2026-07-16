<script setup>
import StatusBadge from '@/components/StatusBadge.vue';
import { getData } from '@/lib/fetchMethod';
import { ref, onMounted, watch } from 'vue';
import router from '@/router';
import { useRoute } from 'vue-router';
import AppModal from "./AppModal.vue";

const route = useRoute()

const options = {
    timeZoneName: "short",
    hour12: false,
}
const item = ref()
onMounted(async () => {
  const fetch = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/tasks/${route.params.detailId}`)
  console.log(fetch)
  fetch.createdOn = new Date(fetch.createdOn).toLocaleString('en-AU', options)
  fetch.updatedOn = new Date(fetch.updatedOn).toLocaleString('en-AU', options)
  item.value = await fetch

  if(item.value) {
    if(item.value.status.name === 'NO STATUS') {
      item.value.status.name = 'No Status'
    }
    if(item.value.status.name === 'TO DO') {
      item.value.status.name = 'To Do'
    }
    if(item.value.status.name === 'DOING') {
      item.value.status.name = 'Doing'
    }
    if(item.value.status.name === 'DONE') {
      item.value.status.name = 'Done'
    }
  }
})
</script>

<template>
  <AppModal v-if="item" title="Task Details" size="lg" @close="router.push({ name : 'Home' })">
    <div class="itbkk-modal-task space-y-6">
      <div>
        <h1 class="itbkk-title text-2xl font-extrabold text-[var(--color-text)] break-all leading-tight">
          {{ item.title }}
        </h1>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div class="space-y-4">
          <div>
            <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1">Description</label>
            <p class="itbkk-description text-sm text-[var(--color-text)] bg-[var(--color-surface-muted)] p-4 rounded-xl border border-[var(--color-border)] min-h-24 break-all" :class="item.description === null ? 'text-[var(--color-text-muted)] italic' : ''">
              {{ item.description === null ? 'No Description Provided' : item.description }}
            </p>
          </div>
          <div>
            <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1">Assignees</label>
            <p class="itbkk-assignees text-sm text-[var(--color-text)] bg-[var(--color-surface-muted)] px-4 py-3 rounded-xl border border-[var(--color-border)]" :class="item.assignees === null ? 'text-[var(--color-text-muted)] italic' : ''">
              {{ item.assignees === null ? 'Unassigned' : item.assignees }}
            </p>
          </div>
        </div>

        <div class="space-y-4">
          <div>
            <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1">Status</label>
            <div class="inline-flex">
              <StatusBadge :status="item.status" class="itbkk-status" />
            </div>
          </div>

          <div class="p-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl space-y-2 text-xs text-[var(--color-text-muted)]">
            <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1">Time Details</label>
            <p class="itbkk-timezone flex justify-between"><strong>Timezone:</strong> <span>{{ Intl.DateTimeFormat().resolvedOptions().timeZone }}</span></p>
            <p class="itbkk-created-on flex justify-between"><strong>Created on:</strong> <span>{{ item.createdOn }}</span></p>
            <p class="itbkk-updated-on flex justify-between"><strong>Updated on:</strong> <span>{{ item.updatedOn }}</span></p>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <button 
        class="px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
        @click="router.push({ name : 'Home' })"
      >
        Close
      </button>
    </template>
  </AppModal>
</template>