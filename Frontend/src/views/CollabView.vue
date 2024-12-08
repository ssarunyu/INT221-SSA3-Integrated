<script setup>
  import { onMounted, ref } from "vue"
  import { useRoute, useRouter } from "vue-router"
  import {
    getData,
    deleteData,
    updateAccessRight,
    postData,
  } from "@/lib/fetchMethod.js"
  import AddCollab from "@/components/AddCollab.vue"
  import ChangePermission from "@/components/ChangePermission.vue"

  const route = useRoute()
  const router = useRouter()
  const boardDetail = ref({})
  const collabDetail = ref([])
  const showRemoveModal = ref(false)
  const showAddCollab = ref(false)
  const collabToRemove = ref("")
  const userIsOwner = ref(false)
  const userIsCollaborator = ref(false)
  const userAuthItem = JSON.parse(localStorage.getItem("payload"))
  const currentUser = userAuthItem

  onMounted(async () => {
    await loadCollabDetails()
  })

  const loadCollabDetails = async () => {
    const responseBoardDetail = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}`
    )
    const responseCollab = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`
    )

    if (responseBoardDetail && responseCollab) {
      boardDetail.value = responseBoardDetail

      // Add status for pending collaborators
      collabDetail.value = responseCollab.collaborators.map(collaborator => ({
      ...collaborator,
      newAccessRight: collaborator.accessRight, // Set initial accessRight
      status: collaborator.status === "PENDING" ? "(Pending Invite)" : "",
    }))

      // Check if current user is an owner or collaborator
      const isOwner = responseBoardDetail.owner?.userId === currentUser.oid
      userIsOwner.value = isOwner
      userIsCollaborator.value = responseCollab.collaborators.some(
        collaborator => collaborator.oid === currentUser.oid
      )
    } else {
      console.error("Error loading board or collaborator details.")
    }
  }

  const alertMessage = ref("")
  const showAlert = ref(false)

  // Add collaborator
  const addCollaborator = async (collaboratorEmail, accessRight) => {
    const response = await postData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`,
      { email: collaboratorEmail, accessRight }
    )

    if (response && response.ok) {
      loadCollabDetails()
      alertMessage.value = "Invitation sent successfully."
      showAlert.value = true
      setTimeout(() => {
        showAlert.value = false
      }, 3000)
    } else {
      console.error("Failed to add collaborator")
      alertMessage.value = "Failed to send invitation. Please try again later."
      showAlert.value = true
      setTimeout(() => {
        showAlert.value = false
      }, 3000)
    }
  }

  const openRemoveModal = collaborator => {
    collabToRemove.value = collaborator.oid
    showRemoveModal.value = true
  }

  const closeRemoveModal = () => {
    showRemoveModal.value = false
  }

  const openAddCollab = () => {
    showAddCollab.value = true
  }

  const confirmRemove = async () => {
    closeRemoveModal()
    const response = await deleteData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`,
      collabToRemove.value
    )
    if (response && response.ok) {
      loadCollabDetails()
    } else {
      console.error("Failed to remove collaborator")
    }
  }

  const leaveBoard = async () => {
    const response = await deleteData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`,
      currentUser.oid
    )
    if (response && response.ok) {
      router.push({ name: "Home" })
    } else {
      console.error("Failed to leave board")
    }
  }

  const showChangeAccess = ref(false)
  const selectedCollab = ref(null)
  const openChangeAccess = userSelect => {
    selectedCollab.value = userSelect
    showChangeAccess.value = true
  }

  const closeChangeAccess = newUpdate => {
    console.log(newUpdate)
    showChangeAccess.value = false
    const findIndex = collabDetail.value.findIndex(x => x.oid === newUpdate.oid)
    collabDetail.value[findIndex] = newUpdate
  }

  // Check invitation status
  const checkInvitationStatus = async () => {
    const response = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs/invitations`
    )
    if (response && response.active) {
      return response
    } else {
      return null
    }
  }
</script>

<template>
  <AddCollab
    v-if="showAddCollab"
    @open="showAddCollab = false"
    @addCollaborator="loadCollabDetails"
  />
  <div class="w-full h-screen bg-gradient-to-r from-[#ffffff] to-[#bbe6ff]">
    <div
      class="flex items-center justify-between p-5 mb-10 bg-gradient-to-r from-[#4195CC] to-[#155a88] text-white rounded-b-lg shadow-lg"
    >
      <router-link :to="{ name: 'Home' }">
        <div
          class="flex items-center space-x-2 font-mono text-xl font-bold transition-transform hover:scale-105"
        >
          <img
            src="../assets/back.svg"
            alt="back"
            class="w-12 h-12 transition-transform hover:scale-105"
          />
          &nbspBoard
        </div>
      </router-link>
    </div>

    <div
      class="w-full max-w-3xl p-6 mx-auto bg-white border border-gray-200 rounded-lg shadow-xl"
    >
      <h1 class="mb-6 text-2xl font-bold text-gray-800 itbkk-board-name">
        {{ boardDetail.boardName }}
      </h1>

      <button
        v-if="userIsOwner"
        class="px-4 py-2 mb-6 text-white transition bg-green-500 rounded-lg shadow-md itbkk-collaborator-add hover:bg-green-600"
        @click="openAddCollab"
      >
        Add Collaborator
      </button>

      <div v-if="collabDetail.length > 0">
        <div
          v-for="collaborator in collabDetail"
          :key="collaborator.email"
          class="flex items-center justify-between p-4 mb-4 bg-white border border-gray-300 rounded-lg shadow-sm itbkk-item"
        >
          <div>
            <p class="font-medium text-gray-800 itbkk-name">
              {{ collaborator.name }} 
              <span v-if="collaborator.status" class="text-yellow-500">{{ collaborator.status }}</span>
            </p>
            <p class="text-gray-600">
              {{ collaborator.email }}
            </p>
          </div>

          <div
            v-if="userIsOwner"
            class="px-3 py-1 mx-4 bg-white itbkk-access-right"
          >
            <select
              v-model="collaborator.newAccessRight"
              @change="openChangeAccess(collaborator)"
              class="p-1 pr-8 border border-gray-300 rounded-md"
            >
              <option value="READ">READ</option>
              <option value="WRITE">WRITE</option>
            </select>
          </div>

          <ChangePermission
            v-if="showChangeAccess"
            :data="selectedCollab"
            :newAccessRight="collaborator.newAccessRight"
            @close="closeChangeAccess"
          />

          <button
            v-if="userIsOwner"
            class="px-4 py-2 text-white transition bg-red-500 rounded-md shadow-sm itbkk-collab-remove hover:bg-red-600"
            @click="openRemoveModal(collaborator)"
          >
            Remove
          </button>
        </div>
      </div>

      <div
        v-else
        class="flex items-center justify-center p-6 mb-4 border border-gray-300 rounded-lg shadow-sm bg-gray-200/50 itbkk-item"
      >
        <p class="text-center text-gray-500">No Collaborator</p>
      </div>

      <button
        v-if="userIsCollaborator"
        class="px-4 py-2 text-white transition bg-yellow-500 rounded-md shadow-sm itbkk-collab-leave hover:bg-yellow-600"
        @click="leaveBoard"
      >
        Leave Board
      </button>

      <div
        v-if="showRemoveModal"
        class="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50"
      >
        <div class="w-full max-w-md p-6 bg-white rounded-lg shadow-lg">
          <h2 class="mb-4 text-lg font-bold">Remove Collaborator</h2>
          <p class="mb-6 itbkk-message">
            Do you want to remove {{ collabToRemove?.name }} from the board?
          </p>
          <div class="flex justify-end space-x-4">
            <button
              class="px-4 py-2 text-white transition bg-green-500 rounded-md hover:bg-green-600"
              @click="confirmRemove"
            >
              Confirm
            </button>
            <button
              class="px-4 py-2 text-white transition bg-red-500 rounded-md hover:bg-red-600"
              @click="closeRemoveModal"
            >
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
