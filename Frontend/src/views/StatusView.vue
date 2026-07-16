<script setup>
  import { getData } from "@/lib/fetchMethod"
  import { useRoute } from "vue-router"
  import router from "@/router"
  import { ref, onMounted, computed, watch } from "vue"

  // Components
  import DeleteStatusPopup from "@/components/DeleteStatusPopup.vue"
  import TransferDeleteStatusPopup from "@/components/TransferDeleteStatusPopup.vue"
  import Navbar from "@/components/Navbar.vue"
  import StatusBadge from "@/components/StatusBadge.vue"

  const route = useRoute()
  
  const statusInBoard = ref({})
  const boardDetail = ref()

  const fetchStatuses = async () => {
    const response = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/statuses`
    )

    if (response != null) {
      statusInBoard.value = response
      if (statusInBoard.value) {
        if (statusInBoard.value[0].name === "NO STATUS") {
          statusInBoard.value[0].name = "No Status"
        }
        if (statusInBoard.value[1].name === "TODO") {
          statusInBoard.value[1].name = "To Do"
        }
        if (statusInBoard.value[2].name === "DOING") {
          statusInBoard.value[2].name = "Doing"
        }
        if (statusInBoard.value[3].name === "DONE") {
          statusInBoard.value[3].name = "Done"
        }
      }
    } else {
      console.error(
        "Failed to fetch statuses or unexpected response format",
        response
      )
    }
  }
  // User permission
  const isOwner = ref(route.meta.isOwner)
  const userAccessRight = ref("")

  const fetchBoardDetail = async () => {
    const response = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}`
    )

    console.log(response)

    if (response) {
      boardDetail.value = response
      userAccessRight.value = response.accessRight || ""
      isOwner.value = response.isOwner
    } else {
      console.error("Failed to fetch board details")
    }
  }

  const canEditStatus = computed(() => {
    return (userAccessRight.value === 'WRITE' || userAccessRight.value === 'OWNER')
  })
  // Delete
  const statuses = ref(statusInBoard.value)
  const normalDeleteStatusShow = ref(false)
  const transferDeleteStatusShow = ref(false)
  const deleteTarget = ref()

  const controlToast = newToast => {
    toastHandle.value = newToast
  }

  const sendDeleteStatus = async obj => {
    // Get all task already use that status
    const getAllTask = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/tasks`
    )
    const filterRepeatTask = getAllTask.filter(a => a.status.id === obj.id)
    if (filterRepeatTask.length > 0) {
      transferDeleteStatusShow.value = true
      // NOTE: Transfer
      deleteTarget.value = obj
    } else {
      // NOTE: Normal delete
      normalDeleteStatusShow.value = true
      deleteTarget.value = obj
    }
  }

  // Update FE when status deleted
  const controlDelete = async statusId => {
    const findStatusIndex = statusInBoard.value.findIndex(
      a => a.id === statusId.id
    )
    statusInBoard.value.splice(findStatusIndex, 1)
  }

  watch(
    () => route.path,
    async () => {
      if (route.name === "StatusView") {
        await fetchStatuses()
      }
    }
  )

  onMounted(async () => {
    await fetchStatuses()
    await fetchBoardDetail()
    console.log(canEditStatus.value)
    // userAccessRight.value = boardDetail.value?.accessRight || ""
  })
</script>
<template>
  <router-view></router-view>
  <DeleteStatusPopup
    v-if="normalDeleteStatusShow"
    :deleteItem="deleteTarget"
    @confirmDeleteStatus="controlDelete"
    @close="normalDeleteStatusShow = false"
    @toastItem="controlToast"
  />
  <TransferDeleteStatusPopup
    v-if="transferDeleteStatusShow"
    :deleteItem="deleteTarget"
    @confirmDeleteStatus="controlDelete"
    @close="transferDeleteStatusShow = false"
    @toastItem="controlToast"
  />
  <div class="w-full min-h-screen pb-12 bg-ocean-50/40 font-outfit">
    <!-- Nav -->
    <Navbar />

    <div class="px-6 py-6 mx-auto max-w-7xl">
      
      <!-- Back to Board button -->
      <button 
        @click="router.push({ name: 'Home', params: { boardId: route.params.boardId } })"
        class="flex items-center mb-6 space-x-2 text-sm font-semibold transition-colors text-ocean-700 hover:text-ocean-900 group"
      >
        <svg class="w-5 h-5 transition-transform transform group-hover:-translate-x-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
        <span>Back to Board</span>
      </button>

      <!-- Header Banner (Glassmorphic) -->
      <div class="flex flex-col gap-6 p-6 mb-8 bg-white border shadow-sm border-ocean-100 rounded-3xl md:p-8 md:flex-row md:items-center md:justify-between">
        <div>
          <div class="flex items-center space-x-2.5 mb-1.5">
            <span class="w-2.5 h-2.5 rounded-full bg-teal-500"></span>
            <span class="text-xs font-bold tracking-widest text-teal-600 uppercase">Board Settings</span>
          </div>
          <h1 v-if="boardDetail" class="text-3xl font-extrabold tracking-tight text-gray-900">
            {{ boardDetail.boardName }}
          </h1>
          <p class="mt-1 text-sm text-gray-500">Configure status columns and workflow definitions</p>
        </div>
      </div>

      <!-- Add Status Button and Title -->
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-xl font-bold text-gray-900">Task Statuses</h3>
        <button
          @click="router.push({ name: 'AddStatus' })"
          class="itbkk-button-add flex items-center space-x-2 px-5 py-3 bg-ocean-600 hover:bg-ocean-700 disabled:bg-ocean-200 disabled:cursor-not-allowed text-white font-bold rounded-xl shadow-md hover:shadow-lg transition-all duration-300 hover:-translate-y-0.5 active:translate-y-0"
          :disabled="!canEditStatus"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
          </svg>
          <span>Add New Status</span>
        </button>
      </div>

      <!-- Head of table / Table Header -->
      <div class="items-center justify-between hidden px-6 py-4 text-xs font-bold tracking-wider text-gray-400 uppercase bg-white border shadow-xs md:flex border-ocean-100 rounded-t-2xl">
        <div class="w-48">Status Name</div>
        <div class="flex-1 pl-6">Description</div>
        <div class="w-24 text-center">Action</div>
      </div>

      <!-- Status list -->
      <div v-if="statusInBoard && statusInBoard.length > 0" class="overflow-hidden bg-white border border-t-0 divide-y divide-gray-100 shadow-sm md:border-t border-ocean-100 rounded-b-2xl md:rounded-t-none rounded-2xl">
        <div
          v-for="status in statusInBoard"
          :key="status.id"
          class="flex flex-col justify-between gap-4 p-6 transition-colors itbkk-item group md:flex-row md:items-center md:px-6 md:py-4 hover:bg-ocean-50/20"
        >
          <!-- Status Pill -->
          <div class="flex items-center md:w-48">
            <StatusBadge
              :name="status.name"
              :color="status.color"
              class="itbkk-status-name"
            />
          </div>

          <!-- Description -->
          <div class="flex-1 text-sm text-gray-600 md:pl-6">
            <span :class="!status.description ? 'italic text-gray-400' : 'text-gray-700'">
              {{ status.description || "No description provided." }}
            </span>
          </div>

          <!-- Action Dropdown -->
          <div class="flex justify-end md:w-24 md:justify-center">
            <div class="dropdown dropdown-left md:dropdown-end itbkk-button-action">
              <label tabindex="0" class="btn btn-ghost btn-circle btn-sm hover:bg-ocean-50">
                <svg class="w-5 h-5 text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 5v.01M12 12v.01M12 19v.01M12 6a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2z" />
                </svg>
              </label>
              <ul
                tabindex="0"
                class="dropdown-content menu p-1.5 shadow-lg bg-white border border-gray-100 rounded-xl w-32 z-10"
              >
                <li>
                  <button
                    class="flex items-center px-3 py-2 space-x-2 text-sm text-gray-700 rounded-lg itbkk-button-edit hover:bg-ocean-50 disabled:opacity-50 disabled:cursor-not-allowed"
                    @click="
                      router.push({
                        name: 'EditStatusPopup',
                        params: { editStatusId: status.id },
                      })
                    "
                    :disabled="!canEditStatus"
                  >
                    <span>Edit</span>
                  </button>
                </li>
                <li>
                  <button
                    class="flex items-center px-3 py-2 space-x-2 text-sm text-red-600 rounded-lg itbkk-button-delete hover:bg-red-50 disabled:opacity-50 disabled:cursor-not-allowed"
                    @click="sendDeleteStatus(status)"
                    :disabled="!canEditStatus"
                  >
                    <span>Delete</span>
                  </button>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>
