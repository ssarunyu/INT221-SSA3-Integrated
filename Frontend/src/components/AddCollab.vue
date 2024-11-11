<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'
const emit = defineEmits(['open', 'add'])

const route = useRoute()

const closeModal = () => {
    emit('open')
}

const addHandle = () => {
    emit('add')
}

const newCollabEmail = ref('')
const newAccessRight = ref('')
const confirmAdd = async () => {
    const token = JSON.parse(localStorage.getItem('token'))
    try {
        const res = await fetch(`${import.meta.env.VITE_BASE_URL}/v3/boards/${route.params.boardId}/collabs`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${token.access_token}`,
            "Content-Type": "application/json"
        },
            body: JSON.stringify({ email: newCollabEmail.value, accessRight: newAccessRight.value })
        })
        if(res.status === 401) {

        }
        if(res.status === 403) {
            alert('You do not have permission to add board collaborator.')
        }
        if(res.status === 404) {
            alert('The user does not exists.')
        }
        if(res.status === 409) {
            alert('The user is already the collaborator of this board')
        }
    } catch (error) {
        console.log(error)
        alert('There is a problem please try again later')
    }

}
</script>

<template>
    <div class="itbkk-modal-alert fixed inset-0 flex items-center justify-center bg-black bg-opacity-50">
        <div class="bg-white rounded-lg w-96 p-6 relative">
            <!-- Close button -->
            <button @click="closeModal" class="absolute top-2 right-2 text-gray-400 hover:text-gray-600">
            &times;
            </button>
            <h2 class="text-xl font-bold mb-4">Add Collaborator</h2>
            <!-- Input field -->
            <div>
                <p>Collaborator Email</p>
                <input v-model="newCollabEmail" type="email" placeholder="Type here" class="itbkk-collaborator-email input input-bordered w-full max-w-xs" />
            </div>
            <select v-model="newAccessRight" class="itbkk-access-right" name="" id="">
                <option value="READ">READ</option>
                <option value="WRITE">WRITE</option>
            </select>
            <!-- Button Section -->
            <div>
                <button @click="confirmAdd" class="itbkk-button-confirm">Add</button>
                <button class="itbkk-button-cancel">Cancel</button>
            </div>
        </div>
    </div>
</template>