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
  const collabToRemoveName = ref('')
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

  const openAddCollab = () => {
    showAddCollab.value = true
  }

  const alertMessage = ref("")
  const showAlert = ref(false)

  const openRemoveModal = (collaborator) => {
    collabToRemove.value = collaborator.oid
    collabToRemoveName.value = collaborator.name
    showRemoveModal.value = true
  }

  const closeRemoveModal = () => {
    showRemoveModal.value = false
  }

  const errorMessage = ref('')
  const confirmRemove = async () => {
    closeRemoveModal()
    const response = await deleteData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/collabs`,
      collabToRemove.value
    )
    if(response.status === 403) {
      errorMessage.value = 'You do not have permission to remove collaborator'
    }
    if(response.status === 404) {
      errorMessage.value = `${collabToRemoveName} is not a collaborator`
    }
    if(response.status === 500) {
      errorMessage.value = 'There is a problem. Please try again later'
    }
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
      router.push({ name: 'Board' })
    } else {
      console.error("Failed to leave board")
    }
  }

  const showChangeAccess = ref(false)
  const selectedCollab = ref(null)
  const openChangeAccess = async (userSelect) => {
    selectedCollab.value = userSelect
    showChangeAccess.value = true
    await loadCollabDetails()
  }

  const closeChangeAccess = (newUpdate) => {
    showChangeAccess.value = false
    const findIndex = collabDetail.value.findIndex(x => x.oid === newUpdate.oid)
    collabDetail.value[findIndex] = newUpdate
    collabDetail.value[findIndex].newAccessRight = newUpdate.accessRight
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

  // x is for in case future need value from child components (I already send back)
  const closeAddCollab = async (x) => {
    showAddCollab.value = false
    await loadCollabDetails()
  }
</script>

<template>
  <AddCollab
    v-if="showAddCollab"
    @open="showAddCollab = true"
    @close="closeAddCollab"
  />
  <div class="w-full min-h-screen bg-ocean-50/40 font-outfit pb-12">
    <!-- Header with Nav -->
    <Navbar />

    <div class="max-w-3xl mx-auto px-6 py-6">
      
      <!-- Back to Board button -->
      <button 
        @click="router.push({ name: 'Home', params: { boardId: route.params.boardId } })"
        class="flex items-center space-x-2 text-sm font-semibold text-ocean-700 hover:text-ocean-900 mb-6 transition-colors group"
      >
        <svg class="w-5 h-5 transform group-hover:-translate-x-1 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
        <span>Back to Board</span>
      </button>

      <!-- Main Card -->
      <div class="bg-white border border-ocean-100 rounded-3xl p-6 md:p-8 shadow-sm">
        
        <!-- Header -->
        <div class="flex items-start justify-between mb-6 pb-4 border-b border-gray-100">
          <div>
            <h1 class="text-2xl font-extrabold text-gray-900 tracking-tight itbkk-board-name">
              {{ boardDetail.boardName }}
            </h1>
            <p class="text-sm text-gray-500 mt-1">Manage collaborators and board access rights</p>
          </div>
        </div>

        <!-- Action Bar -->
        <div class="flex items-center justify-between mb-6">
          <button
            :disabled="!userIsOwner"
            class="itbkk-collaborator-add flex items-center space-x-2 px-4 py-2.5 bg-ocean-600 hover:bg-ocean-700 disabled:bg-ocean-200 text-white font-bold rounded-xl shadow-sm disabled:cursor-not-allowed transition-all duration-300 hover:-translate-y-0.5 active:translate-y-0"
            @click="openAddCollab"
          >
            <svg class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
            </svg>
            <span>Add Collaborator</span>
          </button>

          <button
            v-if="userIsCollaborator"
            class="itbkk-collab-leave px-4 py-2.5 border border-red-200 hover:bg-red-50 text-red-600 font-bold rounded-xl transition-all duration-300"
            @click="leaveBoard"
          >
            Leave Board
          </button>
        </div>

        <!-- Collaborators list -->
        <div v-if="collabDetail.length > 0" class="space-y-4">
          <div
            v-for="collaborator in collabDetail"
            :key="collaborator.email"
            class="itbkk-item flex flex-col sm:flex-row sm:items-center justify-between p-4 bg-white border border-ocean-100 hover:border-ocean-200 rounded-2xl shadow-xs transition-colors gap-4"
          >
            <div class="flex-1 flex justify-between items-center">
              <div>
                <p class="font-bold text-gray-900 itbkk-name flex items-center gap-2">
                  {{ collaborator.name }} 
                  <span
                    v-if="collaborator.status"
                    class="text-[11px] px-2 py-0.5 rounded-full font-bold uppercase tracking-wider"
                    :class="collaborator.status === 'PENDING_INVITE' ? 'bg-amber-50 text-amber-700 border border-amber-200' : 'bg-teal-50 text-teal-700 border border-teal-200'"
                  >
                    {{ collaborator.status === 'ACTIVE' ? 'Collaborator' : 'Pending' }}
                  </span>
                </p>
                <p class="text-sm text-gray-500 mt-0.5">
                  {{ collaborator.email }}
                </p>
              </div>
              
              <!-- Access display (for Non-owners) -->
              <div v-if="!userIsOwner" class="px-2.5 py-1 bg-ocean-50 text-ocean-700 rounded-lg text-xs font-bold tracking-wide">
                {{ collaborator.accessRight }}
              </div>
            </div>

            <!-- Access Selection (for Owners) -->
            <div v-if="userIsOwner" class="flex items-center space-x-3">
              <div class="itbkk-access-right">
                <select
                  v-model="collaborator.newAccessRight"
                  @change="openChangeAccess(collaborator)"
                  class="select select-sm select-bordered w-28 bg-white text-sm font-semibold rounded-lg focus:outline-none focus:border-ocean-500"
                >
                  <option value="READ">READ</option>
                  <option value="WRITE">WRITE</option>
                </select>
              </div>

              <button
                class="itbkk-collab-remove btn btn-ghost btn-sm text-red-500 hover:bg-red-50 hover:text-red-700 rounded-lg"
                @click="openRemoveModal(collaborator)"
              >
                Remove
              </button>
            </div>

            <ChangePermission
              v-if="showChangeAccess"
              :data="selectedCollab"
              :newAccessRight="collaborator.newAccessRight"
              @close="closeChangeAccess"
            />
          </div>
        </div>

        <div
          v-else
          class="itbkk-item flex flex-col items-center justify-center p-8 bg-gray-50 border border-dashed border-gray-200 rounded-2xl text-center"
        >
          <div class="p-3 bg-gray-100 rounded-full text-gray-400 mb-3">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
            </svg>
          </div>
          <p class="text-sm font-medium text-gray-500">No collaborators added yet.</p>
        </div>

      </div>
    </div>

    <!-- Remove Modal -->
    <div
      v-if="showRemoveModal"
      class="fixed inset-0 flex items-center justify-center bg-gray-900/60 backdrop-blur-xs z-50 p-4"
    >
      <div class="w-full max-w-md p-6 bg-white border border-gray-100 rounded-3xl shadow-2xl animate-fade-in">
        <div class="flex items-center space-x-3 mb-4">
          <div class="p-2 bg-red-50 text-red-600 rounded-full">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>
          <h2 class="text-xl font-bold text-gray-900">Remove Collaborator</h2>
        </div>
        <p v-if="errorMessage" class="text-sm text-red-600 mb-4 bg-red-50 p-2.5 rounded-lg">{{ errorMessage }}</p>
        <p class="text-gray-600 text-sm mb-6 itbkk-message leading-relaxed">
          Are you sure you want to remove <strong class="text-gray-900">{{ collabToRemoveName }}</strong> from this board?
        </p>
        <div class="flex justify-end space-x-3">
          <button
            class="px-4 py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold rounded-xl transition-all"
            @click="closeRemoveModal"
          >
            Cancel
          </button>
          <button
            class="px-4 py-2.5 bg-red-600 hover:bg-red-700 text-white font-bold rounded-xl transition-all"
            @click="confirmRemove"
          >
            Confirm
          </button>
        </div>
      </div>
    </div>

  </div>
</template>
