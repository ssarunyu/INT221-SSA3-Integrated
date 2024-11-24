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
  import { styleStatus } from "@/lib/styleStatus"
  import UserInfoPopup from "@/components/UserInfoPopup.vue"

  // Components
  import DeletePopup from "@/components/DeletePopup.vue"
  import VisibilityBoardPopup from "@/components/VisibilityBoardPopup.vue"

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

  const showUserInfoPopup = ref(false)

  const openUserInfoPopup = () => {
    if(userAuthItem.name !== 'Unauthenticate user') {
      showUserInfoPopup.value = true
    } else {
      showUserInfoPopup.value = false
    }
  }

  const closeUserInfoPopup = () => {
    showUserInfoPopup.value = false
  }

  const handleLogout = () => {
    localStorage.removeItem("payload")
    router.push("/login")
  }

  const canEditBoard = computed(() => {
    // owner, write access can CRUD in board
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
  <div class="w-full min-h-screen bg-gradient-to-r from-[#ffffff] to-[#bbe6ff]">
    <!-- Nav -->
    <div
      class="flex items-center justify-between p-5 bg-gradient-to-r from-[#4195CC] to-[#155a88] text-white rounded-b-lg shadow-lg"
    >
      <h1
        class="text-3xl font-bold transition-transform cursor-pointer hover:scale-105"
        @click="router.push({ name: 'Board' })"
      >
        ITBKK-SSA3 Taskboard
      </h1>
      <div class="flex items-center gap-4">
        <span class="text-sm text-right">
          <div class="font-semibold">{{ userAuthItem.name }}</div>
          <div>{{ userAuthItem.email }}</div>
        </span>
        <img
          src="@/assets/profile-user.svg"
          alt="User Profile"
          class="w-12 h-12 border-2 border-white rounded-full cursor-pointer hover:bg-[#17415e] transition-transform hover:scale-105"
          @click="openUserInfoPopup"
        />
      </div>
    </div>
    <div class="flex flex-col px-5 space-y-4">
      <!-- Filter -->
      <!-- <div class="flex">
                <div class="itbkk-status-filter dropdown dropdown-bottom">
                    <div tabindex="0" role="button" class="m-1 btn">Filter Tasks</div>
                    <ul tabindex="0" class="dropdown-content z-[1] menu p-2 shadow bg-white rounded-box w-52">
                        <div class="flex justify-end w-full my-2 text-blue-500 underline">
                            <p class="cursor-pointer" @click="clearFilter">Clear all</p>
                        </div>
                        <div v-for="status in allStatusArr" class="flex justify-between p-2 duration-300 rounded hover:bg-gray-100 ">
                            <button class="itbkk-status-choice" @click="submitFilter(status.name)">{{ status.name }}</button> 
                        </div>
                    </ul>
                </div>
                <div class="flex items-center ml-4 space-x-3">
                    <div v-for="status in filterSelect" class="px-5 py-2 bg-blue-200 rounded">
                        {{ status }}
                        <font-awesome-icon class="cursor-pointer" @click="removeFilter(status)" icon="fa-solid fa-xmark" />
                    </div>
                </div>
            </div> -->
      <!-- Status Page button and Toggle visibility button on the same line -->
      <div class="flex items-center justify-end px-20">
        <!-- Collab manage -->
        <button
          class="itbkk-manage-collaborator px-5 py-3 rounded-b-lg cursor-pointer itbkk-manage-status duration-300 bg-[#63BAC4] hover:bg-[#5cadb6] text-white transition-transform hover:scale-95"
          @click="router.push({ name: 'Collab' })"
        >
          <p>Manage Collaborator</p>
        </button>
        <!-- Status Setting Button -->
        <div
          class="px-5 py-3 rounded-b-lg cursor-pointer itbkk-manage-status duration-300 bg-[#63BAC4] hover:bg-[#5cadb6] text-white transition-transform hover:scale-95 mx-5"
          @click="router.push({ name: 'StatusView' })"
        >
          Status Setting
        </div>

        <!-- Toggle visibility button -->
        <div
          v-if="boardDetail"
          class="relative flex items-center space-x-2 bg-[#63BAC4] px-5 py-3 rounded-b-lg duration-300 transition-transform hover:scale-95 text-white"
        >
          <button
            class="w-12 h-6 transition duration-200 bg-gray-300 rounded-full cursor-pointer itbkk-board-visibility disabled disabled:cursor-not-allowed"
            :class="{ 'bg-green-500': !isPrivate }"
            :disabled="!canEditBoard"
            @click="changeVisi"
          >
            <div
              class="w-6 h-6 transition duration-200 transform bg-white rounded-full shadow-md"
              :style="
                isPrivate
                  ? 'transform: translateX(0)'
                  : 'transform: translateX(100%)'
              "
            ></div>
          </button>
          <p class="ml-3">{{ isPrivate ? "Private" : "Public" }} Board</p>
        </div>
      </div>
      <!-- Head of table -->
      <div
        class="flex items-center justify-between px-4 py-3 bg-[#FFE4EB] rounded-full shadow-sm border border-[#17415e] mx-20"
      >
        <p class="flex-1 text-center">Title</p>
        <p class="flex-1 text-center">Assignees</p>
        <div class="flex items-center justify-center flex-1 space-x-1">
          <p>Status</p>
          <!-- Icon for sorting (ถ้าจำเป็น) -->
          <!-- <div @click="changeSortStage()" class="p-2 transition duration-300 cursor-pointer"> -->
          <!-- <font-awesome-icon class="itbkk-status-sort" v-if="sortIcon" :icon="sortIcon" /> -->
          <!-- </div> -->
        </div>
      </div>
      <!-- Add task button -->
      <div class="flex flex-col items-center justify-center w-full space-y-5">
        <button
          @click="router.push({ name: 'AddTask' })"
          class="w-1/2 p-2 duration-300 rounded-lg cursor-pointer itbkk-button-add disabled disabled:cursor-not-allowed bg-[#FFE4EB] text-[#17415e] hover:bg-[#3b7fb3] hover:text-white shadow-inner"
          :disabled="!canEditBoard"
        >
          + Add New Task
        </button>
        <Toast :toastObject="toastHandle" @close="toastHandle.status = false" />
        <div
          v-if="allTasks && allTasks.length > 0"
          class="flex flex-col items-center w-full space-y-5"
        >
          <!-- Each element -->
          <div
            v-for="item in allTasks"
            :key="item.id"
            class="relative flex items-center justify-between w-[90%] max-w-[1400px] p-3 rounded-md shadow-md itbkk-item bg-[#FFE4EB]"
          >
            <div
              class="absolute left-0 w-1 h-10"
              :class="`bg-[${item.status.statusColor}]`"
            ></div>
            <div class="flex items-center space-x-3">
              <div>
                <div class="dropdown itbkk-button-action">
                  <p
                    tabindex="0"
                    role="button"
                    class="m-1 text-2xl font-bold border-none shadow-md btn"
                  >
                    :
                  </p>
                  <ul
                    tabindex="0"
                    class="dropdown-content z-[1] menu p-2 shadow bg-[#ffe9ee] rounded-box w-40"
                  >
                    <!-- NOTE: Edit must send params -->
                    <li>
                      <button
                        class="px-2 py-1 text-sm text-white bg-blue-400 rounded-md shadow-xs itbkk-button-edit disabled disabled:cursor-not-allowed hover:bg-blue-700"
                        @click="
                          router.push({
                            name: 'EditTask',
                            params: { taskId: item.id },
                          })
                        "
                        :disabled="!canEditBoard"
                      >
                        Edit
                      </button>
                    </li>
                    <li>
                      <button
                        class="px-2 py-1 mt-2 text-sm text-white bg-red-400 rounded-md shadow-xs itbkk-button-delete disabled disabled:cursor-not-allowed hover:bg-red-700"
                        @click="openDeletePopup(item.id)"
                        :disabled="!canEditBoard"
                      >
                        Delete
                      </button>
                    </li>
                  </ul>
                </div>
              </div>
              <p class="text-xl font-bold">
                {{ item.id }}
              </p>
              <div class="w-full">
                <p
                  @click="
                    router.push({
                      name: 'TaskDetail',
                      params: { detailId: item.id },
                    })
                  "
                  class="text-xl font-bold break-all duration-200 cursor-pointer itbkk-title hover:text-gray-700"
                >
                  {{ item.title }}
                </p>
                <p
                  class="text-sm text-gray-500 itbkk-assignees"
                  :class="item.assignees === null ? 'italic text-gray-500' : ''"
                >
                  Assignees :
                  {{ item.assignees === null ? "Unassigned" : item.assignees }}
                </p>
              </div>
            </div>
            <div>
              <p
                class="px-4 py-2 rounded shadow-md itbkk-status"
                :style="{ backgroundColor: item.status.statusColor }"
              >
                {{ item.status.name }}
              </p>
            </div>
          </div>
        </div>
        <div
          v-else
          class="w-3/4 px-20 py-6 text-center text-gray-500 border-gray-500 rounded-lg bg-gray-300/30"
        >
          No Task
        </div>
      </div>
    </div>

    <!-- User Info Popup -->
    <UserInfoPopup
      v-if="showUserInfoPopup"
      @close="closeUserInfoPopup"
      @logout="handleLogout"
    />
  </div>
</template>

<style scoped>
  .itbkk-item {
    margin-bottom: 0.75rem
  }
</style>
