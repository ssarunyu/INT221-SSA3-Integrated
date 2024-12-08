<template>
    <div class="flex items-center justify-center p-8">
      <div v-if="invitation" class="w-full max-w-md p-6 bg-white rounded-lg shadow-md">
        <h2 class="mb-6 text-xl font-semibold text-center">
          {{ invitation.inviterName }} has invited you to collaborate with
          <span class="font-bold">{{ invitation.accessRight }}</span> access right on
          <span class="font-bold">{{ invitation.boardName }}</span> board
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
  
  <script>
  export default {
    data() {
      return {
        invitation: null,
        errorMessage: null,
      };
    },
    mounted() {
      this.fetchInvitation();
    },
    methods: {
      // Fetch invitation details based on the board ID and user ID
      async fetchInvitation() {
        try {
          const boardId = this.$route.params.boardId;
          const token = localStorage.getItem('token');
          const response = await fetch(`/api/board/${boardId}/collab/invitations`, {
            method: 'GET',
            headers: {
              'Authorization': `Bearer ${token}`,
            },
          });
  
          if (!response.ok) {
            throw new Error('Failed to fetch invitation');
          }
  
          const data = await response.json();
          this.invitation = data; // Store invitation details
        } catch (error) {
          this.errorMessage = error.message || "An error occurred while fetching the invitation.";
        }
      },
  
      // Handle acceptance of invitation
      async acceptInvitation() {
        try {
          const boardId = this.$route.params.boardId;
          const token = localStorage.getItem('token');
          const response = await fetch(`/api/board/${boardId}/collab/invitations/accept`, {
            method: 'POST',
            headers: {
              'Authorization': `Bearer ${token}`,
            },
          });
  
          if (!response.ok) {
            throw new Error('Failed to accept invitation');
          }
  
          this.$router.push(`/board/${boardId}/collab`); // Redirect to the board's collaboration page after accepting the invitation
        } catch (error) {
          this.errorMessage = error.message || "An error occurred while accepting the invitation.";
        }
      },
  
      // Handle declining the invitation
      async declineInvitation() {
        try {
          const boardId = this.$route.params.boardId;
          const token = localStorage.getItem('token');
          const response = await fetch(`/api/board/${boardId}/collab/invitations/decline`, {
            method: 'POST',
            headers: {
              'Authorization': `Bearer ${token}`,
            },
          });
  
          if (!response.ok) {
            throw new Error('Failed to decline invitation');
          }
  
          this.$router.push('/dashboard'); // Redirect to the user's dashboard after declining
        } catch (error) {
          this.errorMessage = error.message || "An error occurred while declining the invitation.";
        }
      },
    },
  };
  </script>
  