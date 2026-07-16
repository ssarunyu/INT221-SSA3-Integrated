<script setup>
import { ref, watch } from "vue";
import { postData } from "@/lib/fetchMethod";
import router from "@/router";
import { useRoute } from "vue-router";
import AppModal from "./AppModal.vue";
import StatusBadge from "./StatusBadge.vue";

const route = useRoute()

const emit = defineEmits(["confirmAddStatus", "close", "toastItem"]);
const closeHandle = () => {
  router.go(-1)
};

const disabled = ref(false);
const uniqueAlert = ref(false);
const toastHandle = ref();
const addName = ref("");
const addDescription = ref(null);
const statusColor = ref('#000000')

const isTouched = ref(false);
const showErrors = ref(false);

watch(addName, (valName) => {
  console.log(statusColor.value)
  if (valName.length > 50 || valName === "") {
    disabled.value = false;
  } else {
    disabled.value = true;
  }
});
watch(addDescription, (valDesc) => {
  if (valDesc && (valDesc.length > 200 || valDesc === "")) {
    disabled.value = false;
  } else {
    disabled.value = true;
  }
});

const confirmHandle = async () => {
  showErrors.value = true;
  if (!addName.value || !addName.value.trim()) {
    return;
  }
  const statusToCreate = {
    name: addName.value ? addName.value.trim() : null,
    description: addDescription.value ? addDescription.value.trim() : null,
    statusColor: statusColor.value
  }
  console.log(statusToCreate)

  const response = await postData(
    `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/statuses`,
    statusToCreate
  );
  console.log(response)
  if (response.ok) {
    // Send to parent
    emit("confirmAddStatus", statusToCreate);
    // Toast
    toastHandle.value = {
      type: "success",
      status: true,
      message: `The status has been added`,
    };
    emit("toastItem", toastHandle.value);
    // Redirect
    router.go(-1)
  } else if (!response.ok) {
    uniqueAlert.value = true;
  } else {
    toastHandle.value = {
      type: "error",
      status: true,
      message: `Failed to add status`,
    };
    emit("toastItem", toastHandle.value);
    emit("close");
  }

  // Clear form when open again
  addName.value = "";
  addDescription.value = "";
  isTouched.value = false;
  showErrors.value = false;
};
</script>

<template>
  <AppModal title="Add Status" size="md" @close="closeHandle">
    <div class="itbkk-modal-status space-y-6">
      <div
        v-if="uniqueAlert"
        class="flex items-center p-3.5 text-sm text-red-800 bg-red-50 border border-red-200 rounded-xl"
        role="alert"
      >
        <svg
          class="flex-shrink-0 inline w-4 h-4 mr-2"
          aria-hidden="true"
          xmlns="http://www.w3.org/2000/svg"
          fill="currentColor"
          viewBox="0 0 20 20"
        >
          <path
            d="M10 .5a9.5 9.5 0 1 0 9.5 9.5A9.51 9.51 0 0 0 10 .5ZM9.5 4a1.5 1.5 0 1 1 0 3 1.5 1.5 0 0 1 0-3ZM12 15H8a1 1 0 0 1 0-2h1v-3H8a1 1 0 0 1 0-2h2a1 1 0 0 1 1 1v4h1a1 1 0 0 1 0 2Z"
          />
        </svg>
        <span class="font-semibold"
          >Status name must be unique. Please choose another name.</span
        >
      </div>

      <form class="space-y-5" novalidate @submit.prevent="confirmHandle">
        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Name</label>
          <input
            v-model="addName"
            @input="isTouched = true"
            class="itbkk-status-name w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200"
            :class="(isTouched || showErrors) && !addName ? 'border-red-500' : 'border-[var(--color-border)]'"
            type="text"
            required
            maxlength="50"
          />
          <p v-if="(isTouched || showErrors) && !addName" class="text-xs text-red-600 mt-1.5 font-medium">
            This field is required
          </p>
        </div>

        <div class="flex flex-col">
          <label class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5">Description</label>
          <textarea
            v-model="addDescription"
            class="itbkk-status-description w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 h-24 resize-y"
            placeholder="Provide status details (optional)..."
            maxlength="200"
          ></textarea>
        </div>

        <div class="flex items-center space-x-3.5 p-3.5 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-2xl">
          <label for="statusColor" class="text-sm font-semibold text-[var(--color-text)]">Choose Status Color</label>
          <input
            type="color"
            id="statusColor"
            v-model="statusColor"
            class="w-10 h-10 border-0 rounded-lg cursor-pointer overflow-hidden p-0 bg-transparent"
          />
          <StatusBadge v-if="addName" :name="addName" :color="statusColor" compact />
        </div>
      </form>
    </div>

    <template #footer>
      <button
        @click="confirmHandle"
        :disabled="!disabled"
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
