<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

const invitation = ref(null);
const errorMessage = ref(null);

const fetchInvitation = async () => {
  try {
    const boardId = route.params.boardId;
    const token = JSON.parse(localStorage.getItem("token"))

    if(!token) {
      router.push({ name: 'Login' })
    }

    const response = await fetch(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}/collabs/invitations`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token.access_token}`,
      },
    });

    if (response.status === 401) {
      router.push({ name: 'Login' });
      return;
    }

    // NOTE: Need fix because when go to login it's redirect to homepage not invite page
    if (response.status === 404) {
      router.push({ name: 'Login' })
    }

    invitation.value = await response.json();
  } catch (error) {
    errorMessage.value = error.message || "An error occurred while fetching the invitation.";
  }
};

const acceptInvitation = async () => {
  try {
    const boardId = route.params.boardId;
    const token = JSON.parse(localStorage.getItem("token"))
    const response = await fetch(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}/collabs/invitations/accept`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token.access_token}`,
      },
    });

    if (response.status === 401) {
      router.push({ name: 'Login' });
      return;
    }

    if (!response.ok) {
      throw new Error('Failed to accept invitation');
    }

    router.push({ name: 'Collab' });
  } catch (error) {
    errorMessage.value = error.message || "An error occurred while accepting the invitation.";
  }
};

const declineInvitation = async () => {
  try {
    const boardId = route.params.boardId;
    const token = JSON.parse(localStorage.getItem("token"))
    const response = await fetch(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}/collabs/invitations/decline`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token.access_token}`,
      },
    });

    if (response.status === 401) {
      router.push({ name: 'Login' });
      return;
    }

    if (!response.ok) {
      throw new Error('Failed to decline invitation');
    }
    
    router.push({ name: 'Collab' });
  } catch (error) {
    errorMessage.value = error.message || "An error occurred while declining the invitation.";
  }
};

onMounted(() => {
  fetchInvitation();
});
</script>

<template>
  <div class="flex items-center justify-center min-h-screen p-8 bg-blue-200">
    <div v-if="invitation" class="w-full max-w-md p-6 bg-white rounded-lg shadow-md">
      <h2 class="mb-6 text-xl font-semibold text-center">
        {{ invitation.invitationMessage }}
      </h2>

      <div class="flex justify-center space-x-4">
        <button @click="acceptInvitation" class="px-4 py-2 text-white bg-green-500 rounded-md hover:bg-green-600 focus:outline-none">
          Accept invitation
        </button>
        <button @click="declineInvitation" class="px-4 py-2 text-white bg-red-500 rounded-md hover:bg-red-600 focus:outline-none">
          Decline
        </button>
      </div>
    </div>

    <div v-else>
      <p v-if="errorMessage" class="text-lg text-center text-red-500">{{ errorMessage }}</p>
      <p v-else class="text-lg text-center">Sorry, we couldn't find your active invitation to this board.</p>
    </div>
  </div>
</template>

