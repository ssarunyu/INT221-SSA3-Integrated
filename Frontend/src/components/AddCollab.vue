<script setup>
  import { onMounted, ref, watch } from "vue"
  import { useRoute } from "vue-router"
  import { postCollab, getData } from "@/lib/fetchMethod.js"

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

  const emit = defineEmits(["open", "addCollaborator"])
  const route = useRoute()
  const newCollabEmail = ref("")
  const newAccessRight = ref("READ")
  const collabDetail = ref([])

  const closeModal = () => {
    emit("open")
  }

  onMounted(async () => {
    const responseCollab = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`
    )
    collabDetail.value = [...responseCollab.collaborators]
  })

  const addNewCollaborator = async () => {
    const responseCollab = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`
    )
    collabDetail.value = [...responseCollab.collaborators]
    emit("addCollaborator")
  }

  const confirmAdd = async () => {
    const url = `${import.meta.env.VITE_BASE_URL}/v3/boards/${
      route.params.boardId
    }/collabs`
    const res = await postCollab(
      url,
      newCollabEmail.value,
      newAccessRight.value
    )
    if (res.status === 200 || res.status === 201) {
      addNewCollaborator()
      emit("addCollaborator")
      closeModal()
    } else if (res.status === 400) {
      showError("Email address cannot be empty!")
    } else if (res.status === 403) {
      showError('You do not have permission to add board collaborator')
    } else if (res.status === 409) {
      showError("The user is already a collaborator of this board.")
    } else {
      console.log(res)
        showError("There is a problem. Please try again later.")
    }
}

const disabledAdd = ref(false)
const payload = JSON.parse(localStorage.getItem('payload'))

const isValidEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
};

const checkAlreadyCollab = () => {
  const findExist = collabDetail.value.find(x => x.email === newCollabEmail.value)
}

watch(newCollabEmail, (newValue) => {
  disabledAdd.value = newValue === payload.email || newValue.length > 50  || !isValidEmail(newValue) || checkAlreadyCollab()
})
</script>

<template>
  <div
    class="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50 itbkk-modal-alert"
  >
    <div class="relative p-6 bg-white rounded-lg w-96">
      <!-- Close button -->
      <button
        @click="closeModal"
        class="absolute text-xl font-bold text-gray-400 top-1 right-1.5 pr-1.5 hover:text-gray-600 transition-transform hover:scale-105"
      >
        &times
      </button>
      <h2 class="mb-4 text-xl font-bold">Add Collaborator</h2>

      <!-- Input field for email -->
      <div class="mb-4">
        <label
          for="collaborator-email"
          class="block mb-1 font-medium text-gray-700"
          >Collaborator Email</label
        >
        <input
          v-model="newCollabEmail"
          type="email"
          id="collaborator-email"
          placeholder="Please enter email address."
          class="w-full max-w-xs px-4 py-2 text-gray-700 border border-gray-300 rounded-lg shadow-sm itbkk-collaborator-email bg-gray-50 focus:ring-2 focus:ring-blue-500 focus:outline-none"
        />
      </div>

      <!-- Error Message Box -->
      <div
        v-if="errorMessage"
        class="relative p-2.5 my-3 text-red-800 bg-red-100 border border-red-300 rounded-lg"
      >
        {{ errorMessage }}
        <button
          @click="closeErrorBox"
          class="absolute p-0 transform -translate-y-1/2 border-none cursor-pointer top-1/2 right-2 bg-none"
        >
          <img src="@/assets/close.svg" alt="close" class="w-4 h-4" />
        </button>
      </div>

      <!-- Access right section -->
      <div class="flex items-center mb-4">
        <label
          for="access-right"
          class="block mb-0 mr-4 font-medium text-gray-700"
          >Access Right</label
        >
        <select
          v-model="newAccessRight"
          id="access-right"
          class="max-w-xs px-4 py-2 text-gray-700 bg-white border border-gray-300 rounded-lg shadow-sm w-30 itbkk-access-right focus:ring-2 focus:ring-blue-500 focus:outline-none"
        >
          <option value="READ">READ</option>
          <option value="WRITE">WRITE</option>
        </select>
      </div>

      <!-- Button Section -->
      <div class="flex justify-between mt-4">
        <button
          @click="confirmAdd"
          :disabled="disabledAdd"
          class="px-4 py-2 font-semibold text-white transition-all bg-blue-500 rounded disabled:bg-blue-200 disabled:cursor-not-allowed itbkk-button-confirm hover:bg-blue-600"
        >
          Add
        </button>
        <button
          @click="closeModal"
          class="px-4 py-2 font-semibold text-gray-800 transition-all bg-gray-300 rounded itbkk-button-cancel hover:bg-gray-400"
        >
          Cancel
        </button>
      </div>
    </div>
  </div>
</template>
