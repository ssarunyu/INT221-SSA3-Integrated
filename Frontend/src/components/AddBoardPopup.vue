<script setup>
import router from "@/router";
import { postBoard } from "@/lib/fetchMethod";
import { ref } from "vue";
import AppModal from "./AppModal.vue";

// Get payload from localstorage
const payload = JSON.parse(localStorage.getItem('payload'))

const emit = defineEmits(["createNewBoard", "close", "toastItem"]);
const closeHandle = () => {
  emit("close");
};

const addName = ref(`${payload.name} personal board`);
const isPrivate = ref(true);
const isTouched = ref(false);
const showErrors = ref(false);

const createNewBoard = async () => {
  showErrors.value = true;
  if (!addName.value.trim()) return;
  const newBoard = {
    name: addName.value.trim(),
    visibility: isPrivate.value ? 'PRIVATE' : 'PUBLIC'
  }

  try {
    const result = await postBoard(`${import.meta.env.VITE_BASE_URL}/v3/boards`, newBoard);
    
    if(result.status === 401) {
      router.push({ name: 'Login' })
    }
    if(result.status === 403) {
      window.alert('you do not have permission')
    }
    if(result.status === 500) {
      window.alert('There is a problem. Please try again later.')
    }
    if (result && result.status === 201) {
      closeHandle();
      router.push({ name: "Home", params: { boardId: result.data.id } });
    } else {
      if(result.status === 401) {
        router.push({ name: 'Login' })
      }
      console.error("Error creating board:", result);
    }
  } catch (error) {
    console.error("Error in creating new board:", error);
  }
}
</script>

<template>
  <AppModal title="Create New Board" size="md" @close="closeHandle">
    <div class="itbkk-modal-new space-y-6">
      <form class="space-y-5" novalidate @submit.prevent="createNewBoard">
        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Board Name</label>
          <input v-model="addName"
            @input="isTouched = true"
            class="itbkk-board-name w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200"
            :class="(isTouched || showErrors) && !addName ? 'border-red-500' : 'border-[var(--color-border)]'"
            type="text" required maxlength="120" />
          <p v-if="(isTouched || showErrors) && !addName" class="text-red-600 text-xs mt-1.5 font-medium">
            This field is required
          </p>
        </div>
        <div class="flex items-center space-x-3 bg-[var(--color-surface-muted)] border border-[var(--color-border)] p-4 rounded-2xl">
          <label class="text-sm font-semibold text-[var(--color-text)]">Visibility:</label>
          <!-- Toggle visibility button -->
          <div class="relative flex items-center">
            <input type="checkbox" v-model="isPrivate" class="absolute opacity-0 pointer-events-none" />
            <button
              type="button"
              class="w-12 h-6 bg-gray-300 rounded-full cursor-pointer transition duration-200 relative focus:outline-none focus:ring-2 focus:ring-[var(--color-primary-soft)]/50"
              :class="{'bg-[var(--color-primary)]': !isPrivate}"
              @click="isPrivate = !isPrivate"
            >
              <div class="w-5 h-5 bg-white rounded-full shadow-md transform transition duration-200 absolute top-0.5 left-0.5" :style="isPrivate ? 'transform: translateX(0)' : 'transform: translateX(24px);'"></div>
            </button>
            <p class="ml-3 text-sm font-medium text-[var(--color-text-muted)]">{{ isPrivate ? 'Private' : 'Public' }} Board</p>
          </div>
        </div>
      </form>
    </div>
    <template #footer>
      <button @click="createNewBoard()"
        :disabled="!addName"
        class="itbkk-button-ok px-5 py-2.5 text-sm font-semibold text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] disabled:bg-[var(--color-primary-soft)] disabled:text-[var(--color-text-muted)]/50 disabled:cursor-not-allowed rounded-xl shadow-md hover:shadow-lg transition-all">
        Create
      </button>
      <button @click="closeHandle()"
        class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all">
        Cancel
      </button>
    </template>
  </AppModal>
</template>