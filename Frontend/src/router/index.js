import { createRouter, createWebHistory } from 'vue-router'
import { getData } from '@/lib/fetchMethod'
import HomeView from '@/views/HomeView.vue'
import TaskDetail from '@/components/TaskDetail.vue'
import AddPopup from '@/components/AddPopup.vue'
import EditPopup from '@/components/EditPopup.vue'
import AddStatusPopup from '@/components/AddStatusPopup.vue'
import EditStatusPopup from '@/components/EditStatusPopup.vue'
import Notfound from '@/views/Notfound.vue'
import StatusView from '@/views/StatusView.vue'
import LoginView from '@/views/LoginView.vue'
import BoardView from '@/views/BoardView.vue'
import AddBoardPopup from '@/components/AddBoardPopup.vue'
import { useAuthStore } from '@/stores/authStore'
import { hasPermission } from "@/utils/permission"
// Lib
import { selectToken } from '@/lib/selectToken'
import CollabView from '@/views/CollabView.vue'
import InvitationView from '@/views/InvitationView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', name: 'Login', component: LoginView },
    { path: '/', name: 'RootPath', redirect: { name: 'Login' } },
    { path: '/board', name: 'Board', component: BoardView },
    { path: '/404', name: 'Notfound', component: Notfound },
    {
      path: '/board/:boardId',
      name: 'Home',
      component: HomeView,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/collab',
      name: 'Collab',
      component: CollabView,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/add',
      name: 'AddBoard',
      component: AddBoardPopup,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/task/:detailId',
      name: 'TaskDetail',
      component: TaskDetail,
      beforeEnter: checkBoardAccess 
    },
    {
      path: '/board/:boardId/task/add',
      name: 'AddTask',
      component: AddPopup,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/task/:taskId/edit',
      name: 'EditTask',
      component: EditPopup,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/status',
      name: 'StatusView',
      component: StatusView,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/status/add',
      name: 'AddStatus',
      component: AddStatusPopup,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/status/:editStatusId/edit',
      name: 'EditStatusPopup',
      component: EditStatusPopup,
      beforeEnter: checkBoardAccess,
    },
    {
      path: '/board/:boardId/collabs/invitations',
      name: 'InvitationView',
      component: InvitationView,
    }
  ],
})

// Utility function to check board access
async function checkBoardAccess(to, from, next) {
  try {
    const token = JSON.parse(localStorage.getItem('token'));
    const userPayload = JSON.parse(localStorage.getItem('payload'));
    const boardId = to.params.boardId;

    const responseBoardDetail = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}`);
    const responseBoardCollab = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}/collabs`)

    const allowRoute = ['Home', 'StatusView', 'TaskDetail', 'Collab'];

    // Authenticated user with token
    if (token && userPayload) {
      // Else mean not owner but authen
      if (responseBoardDetail.owner.userId === userPayload.oid) {
        to.meta.isOwner = true;
        return next(); // Owner can access all routes
      } else {
        const findAccess = responseBoardCollab.collaborators.find(collab => collab.oid === userPayload.oid)
        console.log(findAccess)
        if(findAccess.accessRight === 'READ' && allowRoute.includes(to.name)) {
          to.meta.isOwner = false
          return next()
        }
        else if(findAccess.accessRight === 'WRITE') {
          to.meta.isOwner = true
          return next()
        }
        else if (allowRoute.includes(to.name)) {
          to.meta.isOwner = false;
          return next() // Non-owner access to allowed routes
        }
        else {
          alert('Access denied, you do not have permission to view this page.');
          return next({ name: 'Login' })
        }
      }
    }

    // Unauthenticated user control
    if (!userPayload || !token) {
      if (responseBoardDetail.visibility === 'PUBLIC') {
        to.meta.isOwner = false;
        if (allowRoute.includes(to.name)) {
          return next(); // Allow public access to certain routes
        } else {
          alert('Access denied, you do not have permission to view this page.');
          return next({ name: 'Login' }); // Redirect to login if not allowed
        }
      }
    }

    return next(); // Proceed if no conditions are met
  } catch (error) {
    console.error(error);
    alert('An error occurred while checking board access.');
    return next(); // Proceed to next route despite error
  }
}

// Navigation Guard for authentication and token management
// router.beforeEach(async (to, from, next) => {
//   const authStore = useAuthStore()
//   const token = JSON.parse(localStorage.getItem('token'))
//   const payload = JSON.parse(localStorage.getItem('payload'))

//   // if (!token || !payload) {
//   //   // ไม่มี token หรือ payload -> ส่งไปหน้าล็อกอิน
//   //   return to.name !== 'Login' ? next('/login') : next()
//   // }

//   // ตรวจสอบสถานะ token หมดอายุ
//   if (isTokenExpired(payload)) {
//     console.log('Access token expired.')
//     // รอจนกว่าผู้ใช้จะทำการ action ก่อนจึงจะขอ access token ใหม่
//   }

//   next()
// })

// ตัวช่วยสำหรับการจัดการ request
export const apiRequest = async (url, options = {}) => {
  const authStore = useAuthStore()
  const token = JSON.parse(localStorage.getItem('token'))
  const headers = options.headers || {}
  headers['Authorization'] = `Bearer ${token.access_token}`

  try {
    const response = await fetch(url, { ...options, headers })
    if (response.status === 401) {
      console.log('Access token is invalid, attempting to refresh...')
      // ใช้ refresh token เพื่อขอ access token ใหม่
      const refreshResponse = await fetch(`${import.meta.env.VITE_BASE_URL}/token`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token.refresh_token}`,
        },
      })

      if (refreshResponse.ok) {
        const newTokens = await refreshResponse.json()
        authStore.setTokens(newTokens.access_token, newTokens.refresh_token, newTokens)
        // ลองทำ request เดิมอีกครั้ง
        headers['Authorization'] = `Bearer ${newTokens.access_token}`
        return await fetch(url, { ...options, headers })
      } else {
        console.error('Failed to refresh token, redirecting to login...')
        authStore.clearTokens()
        router.push('/login')
        throw new Error('Session expired. Please log in again.')
      }
    }
    return response
  } catch (error) {
    console.error('Request error:', error)
    throw error
  }
}

// Utility function to check token expiration
function isTokenExpired(payload) {
  const currentTime = Math.floor(Date.now() / 1000)
  return payload.exp < currentTime
}

export default router