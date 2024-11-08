<script setup>
  import router from "@/router"
  import { ref, onMounted } from "vue"
  import { getData } from "@/lib/fetchMethod"
  import AddBoardPopup from "@/components/AddBoardPopup.vue"
  import UserInfoPopup from "@/components/UserInfoPopup.vue"

  const boards = ref([])
  const showAddBoardPopup = ref(false)
  const showUserInfoPopup = ref(false)
  const userAuthItem = JSON.parse(localStorage.getItem("payload"))

  const fetchBoards = async () => {
    if (!userAuthItem) {
      router.push({ name: "Login" })
      return
    }

    try {
      boards.value = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards`)
      // Debug data type
      console.log("board.value", typeof boards.value, boards.value)
    } catch (error) {
      console.error("Error fetching boards:", error)
    }
  }

  onMounted(async () => {
    if (router.name !== "Home") {
      fetchBoards()
    }
  })

  const openAddBoardPopup = () => {
    showAddBoardPopup.value = true
  }

  const closeAddBoardPopup = () => {
    showAddBoardPopup.value = false
  }

  const refreshBoards = async () => {
    await fetchBoards()
  }

  const openUserInfoPopup = () => {
    showUserInfoPopup.value = true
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
  <div class="w-full h-screen bg-gradient-to-r from-[#C1F2F4] to-[#ffffff]">
    <!-- TITLE -->
    <div
      class="flex items-center justify-between p-5 text-[#ffffff] rounded-b-lg shadow-lg bg-gradient-to-r from-[#4195CC] to-[#C1F2F4]"
    >
      <h1 class="py-5 text-2xl font-bold">ITBKK-SSA3 Board</h1>

      <!-- User Profile Section -->
      <div
        v-if="userAuthItem"
        class="flex items-center justify-end gap-4 p-4 bg-[#FFE4EB] rounded-lg shadow-md"
      >
        <span
          class="flex items-center h-12 text-sm font-bold tracking-wide text-[#4195CC]"
        >
          {{ userAuthItem.name }}
        </span>
        <img
          src="@/assets/profile-user.svg"
          alt="User Profile"
          class="object-cover w-12 h-12 transition duration-200 bg-[#4195CC] border-2 border-[#FFE4EB] rounded-full cursor-pointer hover:border-[#4195CC]"
          @click="openUserInfoPopup"
        />
      </div>
    </div>

    <!-- Main Content -->
    <div class="flex flex-col items-center justify-between w-full space-y-5">
      <div
        @click="openAddBoardPopup"
        class="p-5 text-[#FFE4EB] font-bold duration-300 bg-[#63BAC4] rounded-b-lg cursor-pointer hover:bg-[#63BAC4] hover:text-white"
      >
        <img
          src="@/assets/plus-circle.svg"
          alt="Create board button."
          class="object-cover w-12 h-12 transition duration-200 rounded-full cursor-pointer hover:bg-[#226870]"
        />
      </div>
    </div>

    <!-- CARDS SECTION -->
    <div class="flex flex-wrap items-center justify-center gap-5 mt-5">
  <template v-for="board in boards.personalBoards" :key="board.id">
    <div
      class="w-full sm:w-1/2 md:w-1/3 lg:w-1/4 xl:w-1/5 duration-300 bg-[#FFE4EB] rounded-lg shadow-lg cursor-pointer hover:bg-[#C1F2F4]">
      <div
        @click="router.push({ name: 'Home', params: { boardId: board.id } })"
        class="flex flex-col justify-between h-full p-6"
      >
        <!-- Board Name and Status -->
        <div class="mb-4">
          <h5 class="text-xl font-semibold text-[#000000]">
            {{ board.boardName }}
          </h5>
          <p class="text-sm font-medium text-[#63BAC4]">
            Status: <span class="font-bold text-[#4195CC]">{{ board.visibility }}</span>
          </p>
        </div>

        <!-- Access Rights Information -->
        <div class="flex flex-row items-center justify-between mt-auto">
          <div class="flex flex-row">
            <h5 class="my-1 text-sm font-semibold text-[#63BAC4]">Access rights : 
              &nbsp;</h5>
            <h5 class="text-lg font-bold text-[#4195CC]">
              {{ board.accessRight }}
            </h5>
          </div>
        </div>
      </div>
    </div>
  </template>
</div>

    <!-- Add Board Popup -->
    <AddBoardPopup
      v-if="showAddBoardPopup"
      @close="closeAddBoardPopup"
      @createNewBoard="refreshBoards"
    />

    <!-- User Info Popup -->
    <UserInfoPopup
      v-if="showUserInfoPopup"
      @close="closeUserInfoPopup"
      @logout="handleLogout"
    />
  </div>
</template>

<style scoped>
  /* Optional: Add a subtle text shadow effect */
  .text-shadow-md {
    text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
  }
</style>
