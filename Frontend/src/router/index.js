import { createRouter, createWebHistory } from 'vue-router';
import { getData } from '@/lib/fetchMethod';
import HomeView from '@/views/HomeView.vue';
import TaskDetail from '@/components/TaskDetail.vue';
import AddPopup from '@/components/AddPopup.vue';
import EditPopup from '@/components/EditPopup.vue';
import AddStatusPopup from '@/components/AddStatusPopup.vue';
import EditStatusPopup from '@/components/EditStatusPopup.vue';
import Notfound from '@/views/Notfound.vue';
import StatusView from '@/views/StatusView.vue';
import LoginView from '@/views/LoginView.vue';
import BoardView from '@/views/BoardView.vue';
import AddBoardPopup from '@/components/AddBoardPopup.vue';
import { useAuthStore } from '@/stores/authStore';

// Lib
import { selectToken } from '@/lib/selectToken';
import CollabView from '@/components/CollabView.vue';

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
      component: CollabView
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
  ],
});

// Utility function to check board access
// async function checkBoardAccess(to, from, next) {
//   try {
//     const token = JSON.parse(localStorage.getItem('token'));
//     const responseBoardDetail = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${to.params.boardId}`)
//     const userPayload = JSON.parse(localStorage.getItem('payload'));

//     // Function select to use access token or refresh token 
//     selectToken()

//     // console.log('payload', userPayload)
//     // console.log('from fetch', responseBoardDetail)

//     const allowRoute = ['Home', 'StatusView', 'TaskDetail']

//     // Auth user owner that board permission
//     // If mean auth and owner
//     // Else mean auth but not the owner
//     if(token && userPayload) {
//       if(responseBoardDetail.owner.userId === userPayload.oid) {
//         to.meta.isOwner = true
//         return next()
//       } else {
//         if(allowRoute.includes(to.name)) {
//           to.meta.isOwner = false
//           return next()
//         } else {
//             window.alert('Access denied, you do not have permission to view this page.')
//             router.push({ name: 'Login' })
//             return;
//         }
//       }
      
//     }

//     // Un-auth user control
//     if(!userPayload || !token) {
//       if(responseBoardDetail.visibility === 'PUBLIC') {
//         to.meta.isOwner = false
//         // Check path first
//         if(allowRoute.includes(to.name)) {
//           return next()
//         } 
//         else {
//           window.alert('Access denied, you do not have permission to view this page.')
//           router.push({ name: 'Login' })
//           return;
//         }
//       }
//     }

//     return next()
    
//   } catch (error) {
//     console.error('Error fetching board details:', error);
//     // Control yellow error
//     return next()
//   }
// }

// Navigation Guard
// router.beforeEach((to, from, next) => {
//   const token = JSON.parse(localStorage.getItem('token'));
//   const payload = JSON.parse(localStorage.getItem('payload'));

//   // Check if user is logged in
//   if (token && payload) {
//     // Check if token has expired
//     if (isTokenExpired(payload)) {
//       console.log('use refresh')
//       // Set refresh to access when token expired
//       localStorage.setItem('token', JSON.stringify(
//         {
//           access_token: token.refresh_token
//         }
//       ))
//       // localStorage.removeItem('token');
//       // localStorage.removeItem('payload');
//       // next({ name: 'Login' }); // If token expired, go to login
//       // return;
//     }
//   }

//   // Allow public routes and existing logic for authentication checks
//   if (to.name === 'Login' || to.name === 'Notfound') {
//     next(); // Allow access
//   } else {
//     // If it's a board-related route, additional checks are already handled in beforeEnter
//     next();
//   }
// });

// Utility function to check board access
async function checkBoardAccess(to, from, next) {
  try {
    const token = JSON.parse(localStorage.getItem('token'));
    const userPayload = JSON.parse(localStorage.getItem('payload'));
    const boardId = to.params.boardId;

    const responseBoardDetail = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}`);
    // const responseBoardCollab = await getData(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardId}/collabs`)


    const allowRoute = ['Home', 'StatusView', 'TaskDetail'];

    // Authenticated user with token
    if (token && userPayload) {

      if (responseBoardDetail.owner.userId === userPayload.oid) {
        to.meta.isOwner = true;
        return next(); // Owner can access all routes
      } else {
        if (allowRoute.includes(to.name)) {
          to.meta.isOwner = false;
          return next(); // Non-owner access to allowed routes
        } else {
          alert('Access denied, you do not have permission to view this page.');
          return next({ name: 'Login' }); // Redirect to login if not allowed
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
    console.error('Error fetching board details:', error);
    alert('An error occurred while checking board access.');
    return next(); // Proceed to next route despite error
  }
}

// Navigation Guard for authentication and token management
router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore();
  const token = JSON.parse(localStorage.getItem('token'));
  const payload = JSON.parse(localStorage.getItem('payload'));

  // ถ้าไม่มี tokens ให้เปลี่ยนเส้นทางไปที่ล็อกอิน
  if (!token || !payload) {
    return to.name !== 'Login' ? next('/login') : next(); // อนุญาตให้เข้าสู่หน้าล็อกอิน
  } 

  // ตรวจสอบว่า access token หมดอายุหรือไม่
  if (isTokenExpired(payload)) {
    console.log('Access token expired. Attempting to refresh...');

    try {
      const response = await fetch(`${import.meta.env.VITE_BASE_URL}/token`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token.refresh_token}`
        },
      });

      if (response.ok) {
        const newTokens = await response.json();
        authStore.setTokens(newTokens.access_token, newTokens.refresh_token, newTokens);
        return next(); // ดำเนินการต่อไปยังเส้นทางที่ร้องขอ
      } else if (response.status === 401) {
        // Refresh token ไม่ถูกต้อง เปลี่ยนเส้นทางไปที่ล็อกอิน
        authStore.clearTokens();
        return next('/login');
      } else {
        console.error('Failed to refresh token:', response.statusText);
        window.alert('There was a problem refreshing your token. Please try again later.');
        return next(false); // ยกเลิกการนำทาง
      }
    } catch (error) {
      console.error('Error during token refresh:', error);
      window.alert('An error occurred while trying to refresh your token. Please log in again.');
      return next('/login'); // เปลี่ยนเส้นทางไปที่ล็อกอินเมื่อเกิดข้อผิดพลาด
    }
  } 

  // หาก token ถูกต้อง ให้ดำเนินการต่อไป
  return next();
});


// Check token expired
function isTokenExpired(payload) {
  const currentTime = Math.floor(Date.now() / 1000);
  return payload.exp < currentTime;
}

export default router;