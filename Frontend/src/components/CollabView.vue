<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getData } from '@/lib/fetchMethod.js'
import AddCollab from '@/components/AddCollab.vue'

const route = useRoute()

const boardDetail = ref({})
const showAddCollab = ref(false)
const showRemoveModal = ref(false)

onMounted(async () => {
    const responseBoardDetail = await getData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}`
    )
    boardDetail.value = responseBoardDetail
})

const openAddCollab = () => {
    showAddCollab.value = true
}

const openRemoveModal = () => {
    showRemoveModal.value = true
}

const closeRemoveModal = () => {
    showRemoveModal.value = false
}

const confirmRemove = () => {
    closeRemoveModal()
}
</script>

<template>
    <div class="w-full h-screen bg-gradient-to-r from-[#ffffff] to-[#bbe6ff] ">

        <div
            class="flex items-center justify-between p-5 mb-10 bg-gradient-to-r from-[#4195CC] to-[#155a88] text-white rounded-b-lg shadow-lg">
            <h1 class=""> Board </h1>
        </div>
        
        <div class="p-6 bg-white rounded-lg max-w-3xl w-full mx-auto shadow-xl border border-gray-200">

            <!-- Collaborator Management Title -->
            <h1 class="itbkk-board-name font-bold text-2xl mb-6 text-gray-800">{{ boardDetail.boardName }}</h1>

            <!-- Horizontal Line -->
            <hr class="border-t border-gray-300 mb-6">

            <!-- Add Collaborator Button -->
            <button
                class="itbkk-collaborator-add bg-green-500 text-white px-4 py-2 rounded-lg mb-6 hover:bg-green-600 transition shadow-md"
                @click="openAddCollab">
                Add Collaborator
            </button>

            <!-- Collaborator Section with Border -->
            <div class="border border-gray-300 rounded-lg p-6 bg-gray-50 shadow-md">
                <!-- Check if there are collaborators -->
                <div v-if="boardDetail.collaborators && boardDetail.collaborators.length > 0">
                    <!-- Collaborator List -->
                    <div v-for="collaborator in boardDetail.collaborators" :key="collaborator.id"
                        class="itbkk-item flex items-center p-4 border border-gray-300 rounded-lg mb-4 bg-white shadow-sm">
                        <p class="itbkk-name flex-1 text-gray-800 font-medium">{{ collaborator.name }}</p>
                        <p class="itbkk-email flex-1 text-gray-600">{{ collaborator.email }}</p>

                        <!-- Access Rights Dropdown -->
                        <select class="itbkk-access-right bg-white border border-gray-300 rounded-md px-3 py-1 mr-4">
                            <option value="read" :selected="collaborator.access === 'read'">READ</option>
                            <option value="write" :selected="collaborator.access === 'write'">WRITE</option>
                        </select>

                        <!-- Remove Button -->
                        <button
                            class="itbkk-collab-remove bg-red-500 text-white px-4 py-2 rounded-md hover:bg-red-600 transition shadow-sm"
                            @click="openRemoveModal">
                            Remove
                        </button>
                    </div>
                </div>

                <!-- No Collaborator Message -->
                <div v-else class="text-center text-gray-500 ">
                    No Collaborator
                </div>
            </div>

            <!-- Add Collaborator Modal -->
            <AddCollab v-if="showAddCollab" @open="showAddCollab = false" />

            <!-- Remove Collaborator Confirmation Modal -->
            <div v-if="showRemoveModal" class="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50">
                <div class="bg-white rounded-lg shadow-lg p-6 max-w-md w-full">
                    <h2 class="text-lg font-bold mb-4">Remove Collaborator</h2>
                    <p class="itbkk-message mb-6">Do you want to remove {{ boardDetail.boardName }} from the board?</p>
                    <div class="flex justify-end space-x-4">
                        <button class="bg-green-500 text-white px-4 py-2 rounded-md hover:bg-green-600 transition"
                            @click="confirmRemove">
                            Confirm
                        </button>
                        <button class="bg-red-500 text-white px-4 py-2 rounded-md hover:bg-red-600 transition"
                            @click="closeRemoveModal">
                            Cancel
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>