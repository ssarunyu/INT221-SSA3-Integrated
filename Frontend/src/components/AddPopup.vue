<script setup>
import { onMounted, ref, defineEmits, watch, computed } from 'vue';
import { getData, postData } from '@/lib/fetchMethod';
import router from '@/router';
import { useRoute } from 'vue-router';
import AppModal from "./AppModal.vue";
import StatusBadge from "./StatusBadge.vue";

// For send data back to parent
const emit = defineEmits(['taskAdded'])

const route = useRoute()

const addTitle = ref('');
const addDescription = ref('');
const addAssignees = ref('');
const addStatus = ref('');

const allStatus = ref([]);
const isTouched = ref(false);
const showErrors = ref(false);

const selectedStatus = computed(() => {
  return allStatus.value.find(s => s.id === addStatus.value) || null
});

const fetchStatus = async () => {
  const response = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`);
  allStatus.value = await response;
  if(allStatus.value) {
    if(allStatus.value[0].name === 'NO STATUS') {
      allStatus.value[0].name = 'No Status'
    }
    if(allStatus.value[1].name === 'TODO') {
      allStatus.value[1].name = 'To Do'
    }
    if(allStatus.value[2].name === 'DOING') {
      allStatus.value[2].name = 'Doing'
    }
    if(allStatus.value[3].name === 'DONE') {
      allStatus.value[3].name = 'Done'
    }
  }
};

onMounted(async () => {
  await fetchStatus();
});

const confirmHandle = async () => {
  showErrors.value = true;
  if (!addTitle.value || !addTitle.value.trim()) {
    return;
  }
  const newTask = {
    title: addTitle.value ? addTitle.value.trim() : null,
    description: addDescription.value ? addDescription.value.trim() : null,
    assignees: addAssignees.value ? addAssignees.value.trim() : null,
    status: addStatus.value,
  };

  try {
    const addNewTask = await postData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/tasks`, newTask)
    // Send task that just add to parent to resolve ref update
    emit('taskAdded', newTask)
    // Redirect when complete
    router.push({ name: 'Home', params: { boardId: route.params.boardId }})
  } catch (error) {
    console.error(error);
  }

  resetForm();
};

const resetForm = () => {
  addTitle.value = '';
  addDescription.value = '';
  addAssignees.value = '';
  addStatus.value = '';
  isTouched.value = false;
  showErrors.value = false;
};

const closeHandle = () => {
  resetForm();
  router.push({ name: 'Home', params: { boardId: route.params.boardId }})
};
</script>

<template>
  <AppModal title="Add Task" size="lg" @close="closeHandle">
    <div class="itbkk-modal-task space-y-6">
      <form class="space-y-5" novalidate @submit.prevent="confirmHandle">
        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Title</label>
          <input 
            v-model="addTitle" 
            @input="isTouched = true"
            class="itbkk-title w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200" 
            :class="(isTouched || showErrors) && !addTitle ? 'border-red-500' : 'border-[var(--color-border)]'"
            type="text" 
            required
            maxlength="100"
          />
          <p v-if="(isTouched || showErrors) && !addTitle" class="text-xs text-red-600 mt-1.5 font-medium">This field is required</p>
        </div>

        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Description</label>
          <textarea 
            v-model="addDescription" 
            class="itbkk-description w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 h-28 resize-y" 
            placeholder="Provide task details (optional)..."
            maxlength="500"
          ></textarea>
        </div>

        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Assignees</label>
          <input 
            v-model="addAssignees" 
            class="itbkk-assignees w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200" 
            type="text"
            placeholder="Assignee name (optional)..."
            maxlength="45"
          />
        </div>

        <div class="flex flex-col md:flex-row md:items-center gap-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] p-4 rounded-2xl">
          <label class="text-sm font-semibold text-[var(--color-text)]">Task Status</label>
          <select 
            v-model="addStatus" 
            class="itbkk-status px-4 py-2.5 bg-[var(--color-surface)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 w-full md:w-48"
          >
            <option v-for="status in allStatus" :key="status.id" :value="status.id">
              {{ status.name }}
            </option>
          </select>
          <StatusBadge v-if="selectedStatus" :name="selectedStatus.name" :color="selectedStatus.color" compact />
        </div>
      </form>
    </div>

    <template #footer>
      <button 
        @click="confirmHandle" 
        :disabled="!addTitle"
        class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] disabled:bg-[var(--color-primary-soft)] disabled:text-[var(--color-text-muted)]/50 disabled:cursor-not-allowed rounded-xl shadow-md hover:shadow-lg transition-all"
      >
        Save
      </button>
      <button 
        @click="closeHandle" 
        class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
      >
        Cancel
      </button>
    </template>
  </AppModal>
</template>
