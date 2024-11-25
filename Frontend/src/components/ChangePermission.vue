<script setup>
import { onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { updateAccessRight } from '@/lib/fetchMethod';

const route = useRoute()

const props = defineProps({
    data: {
        required: true
    },
    newAccessRight: {
        required: true
    }
})
const emit = defineEmits(['close'])

onMounted(() => console.log(props.data))

const changeCollaboratorRights = async (collaboratorOid, newAccessRight) => {
    const url = `${import.meta.env.VITE_BASE_URL}/v3/boards/${
      route.params.boardId
    }/collabs/${collaboratorOid}`
    const response = await updateAccessRight(
      url,
      collaboratorOid,
      newAccessRight
    )
    if(response) {
        emit('close', response)
        window.location.reload()
    }
  }
  const handleClose = () => {
    // Forced to reload page to fix ui problem (dead)
    window.location.reload()
    emit('close', props.data)
  }

</script>
<template>
          <!-- Confirm change permission -->
          <div class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
            <div class="bg-white rounded-lg shadow-lg w-96">
              <div class="p-6">
                <h2 class="text-lg font-semibold text-gray-800">Change Access Rights</h2>
                <p class="mt-4 text-sm text-gray-600">
                  Do you want to change access right of "{{ props.data.name }}" to "{{ props.newAccessRight }}"
                </p>
                <div class="flex items-center justify-end mt-6 gap-3">
                  <button 
                    class="px-4 py-2 text-sm font-medium text-gray-600 bg-gray-200 rounded-lg hover:bg-gray-300"
                    @click="handleClose(props.data)">
                    Cancel
                  </button>
                  <button 
                    class="px-4 py-2 text-sm font-medium text-white bg-blue-500 rounded-lg hover:bg-blue-600"
                    @click="changeCollaboratorRights(props.data.oid, props.newAccessRight)">
                    Confirm
                  </button>
                </div>
              </div>
            </div>
          </div>
</template>