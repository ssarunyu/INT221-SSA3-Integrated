<script setup>
  import { ref, watch, onMounted, computed } from "vue"
  import {
    getData,
    getDataById,
    deleteData,
    postData,
    updateData,
    patchVisi,
  } from "@/lib/fetchMethod.js"
  import router from "@/router"
  import { useRoute } from "vue-router"
  import Toast from "@/components/Toast.vue"
  import StatusBadge from "@/components/StatusBadge.vue"

  // Components
  import DeletePopup from "@/components/DeletePopup.vue"
  import VisibilityBoardPopup from "@/components/VisibilityBoardPopup.vue"
import Navbar from "@/components/Navbar.vue"

  const route = useRoute()

  let userAuthItem = JSON.parse(localStorage.getItem("payload"))
  // This is default for unauth kub
  if(userAuthItem === null || userAuthItem === undefined) {
    userAuthItem = {name: 'Unauthenticate user'}
  }

  const allTasks = ref([])
  const allStatuses = ref([])
  const boardDetail = ref()
  const fetch = async () => {
    try {
      allTasks.value = []
      allStatuses.value = []
      // Fetch task
      const allTask = await getData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${
          route.params.boardId
        }/tasks`
      )
      if (allTask !== undefined) {
        allTasks.value.push(...allTask)
      }

      // Fetch status
      const allStatus = await getData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${
          route.params.boardId
        }/statuses`
      )
      if (allStatus !== undefined) {
        allStatuses.value.push(...allStatus)
      }

      // Fetch that board detail
      const responseBoardDetail = await getData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}`
      )
      boardDetail.value = responseBoardDetail
      console.log(responseBoardDetail)
    } catch (error) {
      console.error("Error fetching tasks:", error)
      toastHandle.value = {
        type: "error",
        status: true,
        message: "Failed to load tasks",
      }
    }
  }

  watch(
    () => route.path,
    async () => {
      if (route.name === "Home") {
        await fetch()
      }
    }
  )

  watch(allTasks.value, newItems => {
    newItems.forEach(item => {
      switch (item.status.name) {
        case "TODO":
          item.status.name = "To Do"
          break
        case "NO STATUS":
          item.status.name = "No Status"
          break
        case "DOING":
          item.status.name = "Doing"
          break
        case "DONE":
          item.status.name = "Done"
          break
        default:
          break
      }
    })
  })

  // Set the initial value for isPrivate base on boardDetail bisibility after fetch
  const isPrivate = ref()
  onMounted(async () => {
    await fetch()
    isPrivate.value = boardDetail.value.visibility === "PRIVATE" ? true : false
  })

  // Toast
  const toastHandle = ref()

  // Edit
  const options = {
    timeZoneName: "short",
    hour12: false,
  }

  // const tasks = ref(allTasks.value)
  // const sortStage = ref(0)
  // const changeSortStage = () => {
  //     sortStage.value = (sortStage.value + 1) % 3
  // }

  // const sortTask = computed(() => {
  //     const copyTask = [...tasks.value]

  //     const sortFunctions = {
  //         0: tasks => tasks,
  //         1: tasks => tasks.sort((a, b) => a.status.name.localeCompare(b.status.name)),
  //         2: tasks => tasks.sort((a, b) => b.status.name.localeCompare(a.status.name))
  //     }

  //     return sortFunctions[sortStage.value](copyTask)
  // })

  // const sortIcon = computed(() => {
  //     const icons = {
  //         0: 'fa-solid fa-sort',
  //         1: 'fa-solid fa-sort-down',
  //         2: 'fa-solid fa-sort-up'
  //     }

  //     return icons[sortStage.value]
  // })

  // const allStatusArr = allStatuses.value
  // const filterSelect = ref([])
  // const submitFilter = async (userClick) => {
  //     const findExist = filterSelect.value.indexOf(userClick)
  //     if (findExist !== -1) {
  //         filterSelect.value.splice(findExist, 1)
  //     } else {
  //         filterSelect.value.push(userClick)
  //     }
  //     await updateTasks()
  // }

  // const updateTasks = async () => {
  //     let userFilter = ''
  //     if (filterSelect.value.length) {
  //         userFilter = filterSelect.value.map(a => `filterStatuses=${a}`).join('&')
  //     }
  //     const response = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/tasks?${userFilter}`)
  //     tasks.value = response
  // }

  // const clearFilter = async () => {
  //     filterSelect.value = []
  //     const response = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/tasks`)
  //     tasks.value = response
  // }

  // const removeFilter = async (r) => {
  //     const findExist = filterSelect.value.indexOf(r)
  //     if (findExist !== -1) {
  //         filterSelect.value.splice(findExist, 1)
  //         await updateTasks()
  //     }
  // }

  // Delete
  const deletePopupStatus = ref(false)
  const deleteTarget = ref()
  const openDeletePopup = async id => {
    deletePopupStatus.value = true
    const result = await getData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/tasks/${id}`
    )
    deleteTarget.value = result
  }
  const deleteConfirm = async () => {
    // Back-end
    const response = await deleteData(
      `${import.meta.env.VITE_BASE_URL}/v3/boards/${
        route.params.boardId
      }/tasks`,
      deleteTarget.value.id
    )
    // Check Status
    if (response.ok) {
      toastHandle.value = {
        type: "success",
        status: true,
        message: `The task has been deleted`,
      }
      // Front-end
      const indexToDelete = allTasks.value.findIndex(
        a => a.id === deleteTarget.value.id
      )
      allTasks.value.splice(indexToDelete, 1)
      deletePopupStatus.value = false
    } else {
      toastHandle.value = {
        type: "error",
        status: true,
        message: `Task doesn't exist`,
      }
      deletePopupStatus.value = false
    }
  }

  // Visibility and modal
  // NOTE: True = private, False = public
  const showVisi = ref(false)
  // Open popup
  const changeVisi = () => {
    showVisi.value = true
  }
  // Handle confirm
  const confirmVisibilityChange = async confirmation => {
    console.log("confirm", confirmation)
    isPrivate.value = confirmation
    try {
      // Should couter with base because it's change opposite
      const response = await patchVisi(
        import.meta.env.VITE_BASE_URL,
        route.params.boardId,
        confirmation ? "PRIVATE" : "PUBLIC"
      )
      if (response.status === 500) {
        window.alert("There is a problem. Please try again later.")
      }
      if (response.status === 403) {
        window.alert("you do not have permission")
      }
      showVisi.value = false
    } catch (error) {
      console.error(error)
    }
  }
  // Handle cancel
  const cancelVisibilityChange = () => {
    showVisi.value = false
  }

  // User permission
  const isOwner = ref(route.meta.isOwner)
  console.log("is owner on homeview", isOwner.value)

  const canEditBoard = computed(() => {
    // owner, write access can CRUD in board
    if (!boardDetail.value) return false
    return (
      boardDetail.value === userAuthItem.id ||
      boardDetail.value.accessRight === "WRITE" ||
      boardDetail.value.accessRight === 'OWNER' ||
      isOwner.value
    )
  })
</script>

<template>
  <VisibilityBoardPopup
    v-if="showVisi"
    :isPrivate="isPrivate"
    @confirm="confirmVisibilityChange"
    @cancel="cancelVisibilityChange"
  />
  <router-view></router-view>
  <DeletePopup
    v-show="deletePopupStatus"
    v-if="deleteTarget"
    :deleteItem="deleteTarget"
    @close="deletePopupStatus = false"
    @confirm="deleteConfirm()"
  />

  <div class="w-full min-h-screen pb-12 bg-ocean-50/40 font-outfit">
    <!-- Nav -->
    <Navbar />

    <div class="px-6 py-6 mx-auto max-w-7xl">
      
      <!-- Back to boards button -->
      <button 
        @click="router.push({ name: 'Board' })"
        class="flex items-center mb-6 space-x-2 text-sm font-semibold transition-colors text-ocean-700 hover:text-ocean-900 group"
      >
        <svg class="w-5 h-5 transition-transform transform group-hover:-translate-x-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
        <span>Back to Boards</span>
      </button>

      <!-- Board Header Box (Glassmorphic) -->
      <div class="flex flex-col gap-6 p-6 mb-8 bg-white border shadow-sm border-ocean-100 rounded-3xl md:p-8 md:flex-row md:items-center md:justify-between">
        <div>
          <div class="flex items-center space-x-2.5 mb-1.5">
            <span class="w-2.5 h-2.5 rounded-full bg-ocean-500 animate-pulse"></span>
            <span class="text-xs font-bold tracking-widest uppercase text-ocean-600">Active Workspace</span>
          </div>
          <h1 v-if="boardDetail" class="text-3xl font-extrabold tracking-tight text-gray-900">
            {{ boardDetail.boardName }}
          </h1>
        </div>

        <!-- Management Buttons & Visibility Toggle -->
        <div class="flex flex-wrap items-center gap-4">
          <!-- Collab manage -->
          <button
            class="itbkk-manage-collaborator flex items-center space-x-2 px-4 py-2.5 bg-ocean-50 hover:bg-ocean-100 text-ocean-700 font-bold rounded-xl transition-all duration-300 hover:scale-[0.98]"
            @click="router.push({ name: 'Collab' })"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
            </svg>
            <span>Collaborators</span>
          </button>

          <!-- Status Setting Button -->
          <button
            class="itbkk-manage-status flex items-center space-x-2 px-4 py-2.5 bg-ocean-50 hover:bg-ocean-100 text-ocean-700 font-bold rounded-xl transition-all duration-300 hover:scale-[0.98]"
            @click="router.push({ name: 'StatusView' })"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            <span>Status Settings</span>
          </button>

          <!-- Toggle Board Visibility -->
          <div
            v-if="boardDetail"
            class="flex items-center px-4 py-2 space-x-3 border bg-ocean-50 border-ocean-100 rounded-xl"
          >
            <button
              class="relative w-10 h-5 transition duration-200 bg-gray-200 rounded-full cursor-pointer itbkk-board-visibility disabled:opacity-50 disabled:cursor-not-allowed"
              :class="{ 'bg-teal-500': !isPrivate }"
              :disabled="!canEditBoard"
              @click="changeVisi"
            >
              <div
                class="w-4 h-4 transition duration-200 transform bg-white rounded-full shadow-sm absolute top-0.5 left-0.5"
                :style="
                  isPrivate
                    ? 'transform: translateX(0)'
                    : 'transform: translateX(20px)'
                "
              ></div>
            </button>
            <span class="text-xs font-bold tracking-wide uppercase text-ocean-950">
              {{ isPrivate ? "Private" : "Public" }}
            </span>
          </div>
        </div>
      </div>

      <!-- Add Task Button -->
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-xl font-bold text-gray-900">Task Board</h3>
        <button
          @click="router.push({ name: 'AddTask' })"
          class="itbkk-button-add flex items-center space-x-2 px-5 py-3 bg-ocean-600 hover:bg-ocean-700 disabled:bg-ocean-200 disabled:cursor-not-allowed text-white font-bold rounded-xl shadow-md hover:shadow-lg transition-all duration-300 hover:-translate-y-0.5 active:translate-y-0"
          :disabled="!canEditBoard"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
          </svg>
          <span>Add New Task</span>
        </button>
      </div>

      <Toast :toastObject="toastHandle" @close="toastHandle.status = false" />

      <!-- Head of table / Table Header -->
      <div class="items-center justify-between hidden px-6 py-4 text-xs font-bold tracking-wider text-gray-400 uppercase bg-white border shadow-xs md:flex border-ocean-100 rounded-t-2xl">
        <div class="w-16 text-center">ID</div>
        <div class="flex-1 pl-4">Title</div>
        <div class="w-64 text-left">Assignee</div>
        <div class="w-48 text-center">Status</div>
        <div class="w-16 text-center">Action</div>
      </div>

      <!-- Task items list -->
      <div v-if="allTasks && allTasks.length > 0" class="overflow-hidden bg-white border border-t-0 divide-y divide-gray-100 shadow-sm md:border-t border-ocean-100 rounded-b-2xl md:rounded-t-none rounded-2xl">
        <div
          v-for="item in allTasks"
          :key="item.id"
          class="flex flex-col justify-between gap-4 p-6 transition-colors itbkk-item group md:flex-row md:items-center md:px-6 md:py-4 hover:bg-ocean-50/20"
        >
          <!-- Task ID (Visible on Mobile too) -->
          <div class="flex items-center justify-between md:justify-center md:w-16">
            <span class="text-sm font-bold text-ocean-700 bg-ocean-50 px-2.5 py-1 rounded-lg">
              #{{ item.id }}
            </span>
            <div class="md:hidden">
              <StatusBadge :status="item.status" compact />
            </div>
          </div>

          <!-- Title and Info -->
          <div class="flex-1 md:pl-4">
            <h4
              @click="router.push({ name: 'TaskDetail', params: { detailId: item.id } })"
              class="text-base font-bold text-gray-900 break-all transition-colors cursor-pointer itbkk-title hover:text-ocean-600"
            >
              {{ item.title }}
            </h4>
          </div>

          <!-- Assignee -->
          <div class="flex items-center space-x-2 text-sm text-gray-600 md:w-64">
            <svg class="w-4 h-4 text-gray-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
            <span class="font-medium itbkk-assignees" :class="item.assignees === null ? 'italic text-gray-400' : 'text-gray-700'">
              {{ item.assignees === null ? "Unassigned" : item.assignees }}
            </span>
          </div>

          <!-- Status (Desktop Only) -->
          <div class="justify-center hidden md:flex md:w-48">
            <StatusBadge :status="item.status" class="itbkk-status" />
          </div>

          <!-- Action Dropdown -->
          <div class="flex justify-end md:w-16 md:justify-center">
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
                    @click="router.push({ name: 'EditTask', params: { taskId: item.id } })"
                    :disabled="!canEditBoard"
                  >
                    <span>Edit</span>
                  </button>
                </li>
                <li>
                  <button
                    class="flex items-center px-3 py-2 space-x-2 text-sm text-red-600 rounded-lg itbkk-button-delete hover:bg-red-50 disabled:opacity-50 disabled:cursor-not-allowed"
                    @click="openDeletePopup(item.id)"
                    :disabled="!canEditBoard"
                  >
                    <span>Delete</span>
                  </button>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>

      <!-- No tasks empty state -->
      <div
        v-else
        class="flex flex-col items-center justify-center p-12 text-center bg-white border border-dashed shadow-xs border-ocean-200 rounded-2xl"
      >
        <div class="p-4 mb-4 rounded-full bg-ocean-50 text-ocean-600">
          <svg class="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
          </svg>
        </div>
        <h4 class="mb-1 text-lg font-bold text-gray-900">No Tasks Found</h4>
        <p class="max-w-sm mb-6 text-sm text-gray-500">This board doesn't have any tasks yet. Create one above to start tracking your work!</p>
      </div>

    </div>
  </div>
</template>

<style scoped>
  .itbkk-item {
    margin-bottom: 0.75rem
  }
</style>
