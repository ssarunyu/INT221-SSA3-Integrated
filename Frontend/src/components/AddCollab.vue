<script setup>
const emit = defineEmits(['open', 'add'])

const closeModal = () => {
    emit('open')
}

const addHandle = () => {
    emit('add')
}

const newCollabEmail = ref('')
const accessSelected = ref()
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
            <select class="itbkk-access-right" name="" id="">
                <option value="">READ</option>
                <option value="">WRITE</option>
            </select>
            <!-- Button Section -->
            <div>
                <button class="itbkk-button-confirm">Add</button>
                <button class="itbkk-button-cancel">Cancel</button>
            </div>
        </div>
    </div>
</template>