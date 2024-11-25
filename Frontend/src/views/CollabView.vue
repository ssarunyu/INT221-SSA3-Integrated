<script setup>
  import { onMounted, ref } from "vue"
  import { useRoute, useRouter } from "vue-router"
  import { getData, deleteData, updateAccessRight } from "@/lib/fetchMethod.js"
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

      // เพิ่มการตั้งค่า newAccessRight สำหรับแต่ละ collaborator
      collabDetail.value = responseCollab.collaborators.map(collaborator => ({
        ...collaborator,
        newAccessRight: collaborator.accessRight, // ตั้งค่าเริ่มต้นตรงกับ accessRight ปัจจุบัน
      }))

      // เช็คว่า user ที่ login อยู่เป็น owner หรือ collaborator
      const isOwner = responseBoardDetail.owner?.userId === currentUser.oid
      userIsOwner.value = isOwner
      userIsCollaborator.value = responseCollab.collaborators.some(
        collaborator => collaborator.oid === currentUser.oid
      )
    } else {
      console.error("Error loading board or collaborator details.")
    }
  }
  const alertMessage = ref("") // ข้อความแจ้งเตือน
  const showAlert = ref(false)

  // ใช้ updateAccessRight ที่คุณมีอยู่แล้ว
  // const changeCollaboratorRights = async (collaboratorOid, newAccessRight) => {
  //   const url = `${import.meta.env.VITE_BASE_URL}/v3/boards/${
  //     route.params.boardId
  //   }/collabs/${collaboratorOid}`
  //   const response = await updateAccessRight(
  //     url,
  //     collaboratorOid,
  //     newAccessRight
  //   )
  //   if (response.ok) {
  //     loadCollabDetails()
  //     alertMessage.value = "Access rights updated successfully."
  //     showAlert.value = true
  //     setTimeout(() => {
  //       showAlert.value = false
  //     }, 3000)
  //   }
  // }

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
  const openChangeAccess = (userSelect) => {
    selectedCollab.value = userSelect
    showChangeAccess.value = true
  }

  const closeChangeAccess = (newUpdate) => {
    console.log(newUpdate)
    showChangeAccess.value = false
    const findIndex = collabDetail.value.findIndex(x => x.oid === newUpdate.oid)
    collabDetail.value[findIndex] = newUpdate
  }
</script>

<template>
  <AddCollab
    v-if="showAddCollab"
    @open="showAddCollab = false"
    @addCollaborator="loadCollabDetails"
  />
  <div class="w-full h-screen bg-gradient-to-r from-[#ffffff] to-[#bbe6ff]">
    <!-- Board Information Section -->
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
    
    <!-- Board and Collaborators -->
    <div
      class="w-full max-w-3xl p-6 mx-auto bg-white border border-gray-200 rounded-lg shadow-xl"
    >
      <!-- Collaborator Management Title -->
      <h1 class="mb-6 text-2xl font-bold text-gray-800 itbkk-board-name">
        {{ boardDetail.boardName }}
      </h1>

      <!-- Add Collaborator Button -->
      <button
        v-if="userIsOwner"
        class="px-4 py-2 mb-6 text-white transition bg-green-500 rounded-lg shadow-md itbkk-collaborator-add hover:bg-green-600"
        @click="openAddCollab"
      >
        Add Collaborator
      </button>

      <!-- Collaborator List -->
      <div v-if="collabDetail.length > 0">
        <div
          v-for="collaborator in collabDetail"
          :key="collaborator.email"
          class="flex items-center justify-between p-4 mb-4 bg-white border border-gray-300 rounded-lg shadow-sm itbkk-item"
        >
          <p class="font-medium text-gray-800 itbkk-name">
            {{ collaborator.name }}
          </p>
          <p class="text-gray-600">
            {{ collaborator.email }}
          </p>
          <p class="text-gray-600">
            {{ collaborator.accessRight }}
          </p>

          <!-- Permission Dropdown -->
          <div
            v-if="userIsOwner"
            class="px-3 py-1 mx-4 bg-white itbkk-access-right"
          >
            <!-- แสดงค่า accessRight ปัจจุบันใน select box -->
            <select
              v-model="collaborator.newAccessRight"
              @change="openChangeAccess(collaborator)"
              class="p-1 pr-8 border border-gray-300 rounded-md"
            >
              <option value="READ">READ</option>
              <option value="WRITE">WRITE</option>
            </select>
          </div>

          <ChangePermission v-if="showChangeAccess" :data="selectedCollab" :newAccessRight="collaborator.newAccessRight" @close="closeChangeAccess" />

          <button
            v-if="userIsOwner"
            class="px-4 py-2 text-white transition bg-red-500 rounded-md shadow-sm itbkk-collab-remove hover:bg-red-600"
            @click="openRemoveModal(collaborator)"
          >
            Remove
          </button>
        </div>
      </div>

      <!-- No Collaborator Message -->
      <div
        v-else
        class="flex items-center justify-center p-6 mb-4 border border-gray-300 rounded-lg shadow-sm bg-gray-200/50 itbkk-item"
      >
        <p class="text-center text-gray-500">No Collaborator</p>
      </div>

      <!-- Leave Board Button (สำหรับ Collaborator) -->
      <button
        v-if="userIsCollaborator"
        class="px-4 py-2 text-white transition bg-yellow-500 rounded-md shadow-sm itbkk-collab-leave hover:bg-yellow-600"
        @click="leaveBoard"
      >
        Leave Board
      </button>

      <!-- Remove Collaborator Modal -->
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
