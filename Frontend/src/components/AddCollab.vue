<script setup>
  import { onMounted, ref, watch } from "vue"
  import { useRoute } from "vue-router"
  import { postCollab, getData, postData } from "@/lib/fetchMethod.js"
  import AppModal from "./AppModal.vue";

  const errorMessage = ref("")
  const errorTimeout = ref(null)
  const showError = message => {
    errorMessage.value = message
    if (errorTimeout.value) {
      clearTimeout(errorTimeout.value)
    }
    errorTimeout.value = setTimeout(() => {
      errorMessage.value = ""
    }, 5000)
  }
  const closeErrorBox = () => {
    errorMessage.value = ""
  }

  const emit = defineEmits(["open", "close"])
  const route = useRoute()
  const newCollabEmail = ref("")
  const newAccessRight = ref("READ")
  const collabDetail = ref([])
  const isTouched = ref(false)
  const showErrors = ref(false)

  const closeModal = () => {
    emit('close')
  }

  onMounted(async () => {
    const responseCollab = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`
    )
    collabDetail.value = [...responseCollab.collaborators]
  })

const disabledAdd = ref(true)
const payload = JSON.parse(localStorage.getItem('payload'))

const isValidEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
};

const checkAlreadyCollab = () => {
  const findExist = collabDetail.value.find(x => x.email === newCollabEmail.value)
  return !!findExist;
}

watch(newCollabEmail, (newValue) => {
  disabledAdd.value = newValue === payload.email || newValue.length > 50  || !isValidEmail(newValue) || checkAlreadyCollab()
})

const handleEmailBlur = () => {
  isTouched.value = true;
}

  const alertMessage = ref('')

  // Add collaborator
  const addCollaborator = async (collaboratorEmail, accessRight) => {
    showErrors.value = true;
    if (!collaboratorEmail || !isValidEmail(collaboratorEmail) || disabledAdd.value) {
      return;
    }
    const response = await postData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`,
      { email: collaboratorEmail, accessRight }
    )

    if (response && response.ok) {
      const responseData = await response.json()
      emit('close', responseData.collaborators)
    } else {
      console.error("Failed to add collaborator")
    }

    if(response.status === 404) {
      errorMessage.value = 'This user does not exist'
    }
    if(response.status === 409) {
      errorMessage.value = 'The user is already the collaborator of this board'
    }
  }
</script>

<template>
  <AppModal title="Add Collaborator" size="md" @close="closeModal">
    <div class="itbkk-modal-alert space-y-5">
      <!-- Input field for email -->
      <div class="flex flex-col">
        <label
          for="collaborator-email"
          class="block text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider mb-1.5"
          >Collaborator Email</label
        >
        <input
          v-model="newCollabEmail"
          type="email"
          id="collaborator-email"
          @blur="handleEmailBlur"
          placeholder="Please enter email address."
          class="w-full px-4 py-2.5 bg-[var(--color-surface-muted)] border rounded-xl text-[var(--color-text)] placeholder:text-[var(--color-text-muted)] placeholder:opacity-60 focus:bg-[var(--color-surface)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 itbkk-collaborator-email"
          :class="((isTouched || showErrors) && (!newCollabEmail || !isValidEmail(newCollabEmail))) ? 'border-red-500' : 'border-[var(--color-border)]'"
        />
        <p v-if="(isTouched || showErrors) && !newCollabEmail" class="text-red-600 text-xs mt-1.5 font-medium">Email is required</p>
        <p v-else-if="(isTouched || showErrors) && !isValidEmail(newCollabEmail)" class="text-red-600 text-xs mt-1.5 font-medium">Invalid email format</p>
      </div>

      <!-- Error Message Box -->
      <div
        v-if="errorMessage"
        class="relative p-3.5 my-3 text-sm text-red-800 bg-red-50 border border-red-200 rounded-xl flex items-center justify-between animate-fade-in"
      >
        <span>{{ errorMessage }}</span>
        <button
          @click="closeErrorBox"
          class="text-red-600 hover:text-red-800 font-bold ml-2 focus:outline-none"
        >
          <img src="@/assets/close.svg" alt="close" class="w-4 h-4" />
        </button>
      </div>

      <!-- Access right section -->
      <div class="flex items-center space-x-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] p-4 rounded-2xl">
        <label
          for="access-right"
          class="text-sm font-semibold text-[var(--color-text)]"
          >Access Right</label
        >
        <select
          v-model="newAccessRight"
          id="access-right"
          class="px-4 py-2 bg-[var(--color-surface)] border border-[var(--color-border)] rounded-xl text-[var(--color-text)] focus:border-[var(--color-primary)] focus:ring-2 focus:ring-[var(--color-primary-soft)]/50 focus:outline-none transition-all duration-200 w-32 itbkk-access-right"
        >
          <option value="READ">READ</option>
          <option value="WRITE">WRITE</option>
        </select>
      </div>
    </div>

    <template #footer>
      <button
        @click="addCollaborator(newCollabEmail, newAccessRight)"
        :disabled="disabledAdd"
        class="itbkk-button-confirm px-5 py-2.5 text-sm font-semibold text-white bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] disabled:bg-[var(--color-primary-soft)] disabled:text-[var(--color-text-muted)]/50 disabled:cursor-not-allowed rounded-xl shadow-md hover:shadow-lg transition-all"
      >
        Add
      </button>
      <button
        @click="closeModal"
        class="itbkk-button-cancel px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
      >
        Cancel
      </button>
    </template>
  </AppModal>
</template>
