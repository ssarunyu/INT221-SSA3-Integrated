<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getData } from '@/lib/fetchMethod.js'
import AddCollab from '@/components/AddCollab.vue'

const route = useRoute()

const boardDetail = ref({})
onMounted(async () => {
    const responseBoardDetail = await getData(
        `${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}`
    )
    boardDetail.value = responseBoardDetail
})

const showAddCollab = ref(false)
const openAddCollab = () => {
    showAddCollab.value = true
}
</script>

<template>
    <div>
        <!-- Add Collab button -->
        <AddCollab v-if="showAddCollab" @open="showAddCollab = false" />
        <h1 class="itbkk-board-name font-bold text-xl">{{ boardDetail.boardName }}</h1>
        <button class="itbkk-collaborator-add"
        @click="openAddCollab">
            Add new collaborator
        </button>
        <div class="itbkk-item">
            <p class="itbkk-name"></p>
            <p class="itbkk-email"></p>
            <select class="itbkk-access-right">
                <option value="">READ</option>
                <option value="">WRITE</option>
            </select>
            <button class="itbkk-collab-remove">Remove</button>
        </div>
    </div>
</template>