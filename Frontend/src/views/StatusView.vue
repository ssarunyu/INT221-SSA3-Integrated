<script setup>
  import { getData } from "@/lib/fetchMethod"
  import { useRoute } from "vue-router"
  import router from "@/router"
  import { ref, onMounted, computed } from "vue"
  import UserInfoPopup from "@/components/UserInfoPopup.vue"

  // Components
  import DeleteStatusPopup from "@/components/DeleteStatusPopup.vue"
  import TransferDeleteStatusPopup from "@/components/TransferDeleteStatusPopup.vue"

  // Payload
  let userAuthItem = JSON.parse(localStorage.getItem("payload"))
  // This is default for unauth kub
  if(userAuthItem === null || userAuthItem === undefined) {
    userAuthItem = {name: 'Unauthenticate user'}
  }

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

  onMounted(async () => {
    await fetchStatuses()
    await fetchBoardDetail()
    console.log(canEditStatus.value)
    // userAccessRight.value = boardDetail.value?.accessRight || ""
  })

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
</script>
<template>
  <router-view></router-view>
  <!-- User Info Popup -->
  <UserInfoPopup
    v-if="showUserInfoPopup"
    @close="closeUserInfoPopup"
    @logout="handleLogout"
  />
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
      <div class="flex items-center justify-end px-20">
        <div
          class="px-5 py-3 rounded-b-lg cursor-pointer itbkk-manage-status duration-300 bg-[#63BAC4] hover:bg-[#5cadb6] text-white transition-transform hover:scale-95 mx-5"
          @click="router.push({ name: 'Home' })"
        >
          Main Page
        </div>
      </div>
      <!-- Head of table -->
      <div
        class="flex items-center justify-between px-20 py-3 bg-[#FFE4EB] rounded-full shadow-sm border border-[#17415e] mx-20"
      >
        <p class="flex-1 text-end">Title</p>
        <p class="flex-1 text-end">Status</p>
      </div>
      <!-- Add Status -->
      <div class="flex flex-col items-center justify-center w-full space-y-5">
        <button
          @click="router.push({ name: 'AddStatus' })"
          class="w-1/2 p-2 duration-300 rounded-lg cursor-pointer itbkk-button-add disabled disabled:cursor-not-allowed bg-[#FFE4EB] text-[#17415e] hover:bg-[#3b7fb3] hover:text-white shadow-inner"
          :disabled="!canEditStatus"
        >
          + Add New Status
        </button>

        <!-- Card below head of table -->
        <div
          v-for="status in statusInBoard"
          :key="status.id"
          class="relative flex items-center justify-between w-[90%] max-w-[1400px] p-3 rounded-md shadow-md itbkk-item bg-[#FFE4EB]"
        >
          <!-- Dropdown for Edit and Delete -->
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
              <li>
                <button
                  class="px-2 py-1 text-sm text-white bg-blue-400 rounded-md shadow-xs itbkk-button-edit disabled disabled:cursor-not-allowed hover:bg-blue-700"
                  @click="
                    router.push({
                      name: 'EditStatusPopup',
                      params: { editStatusId: status.id },
                    })
                  "
                  :disabled="!canEditStatus"
                >
                  Edit
                </button>
              </li>
              <li>
                <button
                  class="px-2 py-1 mt-2 text-sm text-white bg-red-400 rounded-md shadow-xs itbkk-button-delete disabled disabled:cursor-not-allowed hover:bg-red-700"
                  @click="sendDeleteStatus(status)"
                  :disabled="!canEditStatus"
                >
                  Delete
                </button>
              </li>
            </ul>
          </div>

          <!-- Status Name -->
          <p
            class="px-5 py-2 text-lg font-bold rounded itbkk-status-name"
            :style="{ backgroundColor: status.color }"
          >
            {{ status.name }}
          </p>

          <!-- Status Description -->
          <p>{{ status.description }}</p>
        </div>
      </div>
    </div>
  </div>
</template>
