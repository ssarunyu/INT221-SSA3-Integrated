<script setup>
  import router from "@/router"
  import { ref, onMounted } from "vue"
  import { getData } from "@/lib/fetchMethod"
  import AddBoardPopup from "@/components/AddBoardPopup.vue"
  import Navbar from "@/components/Navbar.vue"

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
      console.log("board.value", boards.value)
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
</script>

<template>
  <div class="w-full min-h-screen bg-ocean-50/40 font-outfit">
    <!-- Navigation -->
    <Navbar />

    <!-- Main Content Container -->
    <div class="max-w-7xl mx-auto px-6 py-8">
      
      <!-- Section Header -->
      <div class="flex flex-col md:flex-row md:items-center md:justify-between mb-8 pb-6 border-b border-ocean-100">
        <div>
          <h2 class="text-3xl font-extrabold text-ocean-950 tracking-tight">Project Boards</h2>
          <p class="text-sm text-ocean-600 mt-1">Manage and access all your Kanban workspace boards</p>
        </div>
        <button
          @click="openAddBoardPopup"
          class="itbkk-button-create-board mt-4 md:mt-0 flex items-center justify-center space-x-2 px-5 py-3 bg-ocean-600 hover:bg-ocean-700 text-white font-bold rounded-xl shadow-md hover:shadow-lg transition-all duration-300 hover:-translate-y-0.5 active:translate-y-0"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
          </svg>
          <span>Create New Board</span>
        </button>
      </div>

      <!-- PERSONAL BOARD AREA -->
      <div class="itbkk-personalBoards mb-12">
        <div class="flex items-center space-x-2 mb-6">
          <div class="p-2 bg-ocean-100 rounded-lg text-ocean-700">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
          </div>
          <h3 class="text-xl font-bold text-ocean-950 tracking-wide">
            Your Personal Boards
          </h3>
          <span class="px-2 py-0.5 bg-ocean-100 text-ocean-700 rounded-full text-xs font-semibold" v-if="boards.personalBoards">
            {{ boards.personalBoards.length }}
          </span>
        </div>

        <!-- CARDS SECTION -->
        <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
          <template v-for="board in boards.personalBoards" :key="board.id">
            <div
              @click="router.push({ name: 'Home', params: { boardId: board.id } })"
              class="group flex flex-col justify-between h-48 p-6 bg-white border border-ocean-100 hover:border-ocean-300 rounded-2xl shadow-sm hover:shadow-md cursor-pointer transition-all duration-300 hover:-translate-y-1"
            >
              <div>
                <div class="flex justify-between items-start mb-3">
                  <h5 class="text-lg font-bold text-gray-900 group-hover:text-ocean-600 transition-colors line-clamp-2">
                    {{ board.boardName }}
                  </h5>
                </div>
                <div class="flex items-center space-x-1.5 mt-2">
                  <span class="w-2 h-2 rounded-full" :class="board.visibility === 'PRIVATE' ? 'bg-amber-500' : 'bg-green-500'"></span>
                  <p class="text-xs font-medium text-gray-500">
                    {{ board.visibility }}
                  </p>
                </div>
              </div>

              <!-- Footer info -->
              <div class="flex items-center justify-between mt-6 pt-4 border-t border-gray-50">
                <div class="text-[11px] font-bold text-gray-400 uppercase tracking-wider">Access Right</div>
                <div class="px-2.5 py-1 bg-ocean-50 text-ocean-700 rounded-lg text-xs font-bold tracking-wide">
                  {{ board.accessRight }}
                </div>
              </div>
            </div>
          </template>
          <div v-if="!boards.personalBoards || boards.personalBoards.length === 0" class="col-span-full py-12 text-center text-gray-400 bg-white border border-dashed border-gray-200 rounded-2xl">
            No personal boards yet. Create one to get started!
          </div>
        </div>
      </div>

      <!-- COLLABORATOR BOARD AREA -->
      <div class="itbkk-collaboratorBoards">
        <div class="flex items-center space-x-2 mb-6">
          <div class="p-2 bg-teal-50 text-teal-700 rounded-lg">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
            </svg>
          </div>
          <h3 class="text-xl font-bold text-ocean-950 tracking-wide">
            Shared Collaboration Boards
          </h3>
          <span class="px-2 py-0.5 bg-teal-100 text-teal-700 rounded-full text-xs font-semibold" v-if="boards.collabBoards">
            {{ boards.collabBoards.length }}
          </span>
        </div>

        <!-- CARDS SECTION -->
        <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
          <template v-for="board in boards.collabBoards" :key="board.id">
            <div
              @click="router.push({ name: 'Home', params: { boardId: board.id } })"
              class="group flex flex-col justify-between h-48 p-6 bg-white border border-teal-100 hover:border-teal-300 rounded-2xl shadow-sm hover:shadow-md cursor-pointer transition-all duration-300 hover:-translate-y-1"
            >
              <div>
                <div class="flex justify-between items-start mb-3">
                  <h5 class="text-lg font-bold text-gray-900 group-hover:text-teal-600 transition-colors line-clamp-2">
                    {{ board.boardName }}
                  </h5>
                </div>
                <div class="flex items-center space-x-1.5 mt-2">
                  <span class="w-2 h-2 rounded-full" :class="board.visibility === 'PRIVATE' ? 'bg-amber-500' : 'bg-green-500'"></span>
                  <p class="text-xs font-medium text-gray-500">
                    {{ board.visibility }}
                  </p>
                </div>
              </div>

              <!-- Footer info -->
              <div class="flex items-center justify-between mt-6 pt-4 border-t border-gray-50">
                <div class="text-[11px] font-bold text-gray-400 uppercase tracking-wider">Access Right</div>
                <div class="px-2.5 py-1 bg-teal-50 text-teal-700 rounded-lg text-xs font-bold tracking-wide">
                  {{ board.accessRight }}
                </div>
              </div>
            </div>
          </template>
          <div v-if="!boards.collabBoards || boards.collabBoards.length === 0" class="col-span-full py-12 text-center text-gray-400 bg-white border border-dashed border-gray-200 rounded-2xl">
            No shared collaborator boards yet.
          </div>
        </div>
      </div>

    </div>

    <!-- Add Board Popup -->
    <AddBoardPopup
      v-if="showAddBoardPopup"
      @close="closeAddBoardPopup"
      @createNewBoard="refreshBoards"
    />
  </div>
</template>

<style scoped>
  .line-clamp-2 {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
</style>
