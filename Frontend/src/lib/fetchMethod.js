import router from '@/router';
import { jwtDecode } from "jwt-decode";
import { selectToken } from './selectToken';

async function postBoard(url, newBoard) {
    const token = JSON.parse(localStorage.getItem('token'))
    if (token) {
        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token.access_token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(newBoard)
            })
            if (response.status === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('payload')
                router.push({ name: 'Login' })
            }

            const result = await response.json();
            return { status: response.status, data: result };
        } catch (error) {
            console.error('Error in postBoard:', error);
            throw error;
        }
    } else {
        router.push({ name: 'Login' })
    }
}

async function postBoardId(url, boardId, id) {
    const finalURL = `${url}/${id}`
    const token = JSON.parse(localStorage.getItem('token'))
    try {
        const response = await fetch(finalURL, {
            method: "GET",
            headers: {
                'Authorization': `Bearer ${token.access_token}`
            }
        })
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        const result = await response.json()
        return result
    } catch (error) {
        console.log(error)
    }
}

async function getBoardId(url, id) {
    const finalURL = `${url}/${id}`
    const token = JSON.parse(localStorage.getItem('token'))
    try {
        const response = await fetch(finalURL, {
            method: "GET",
            headers: {
                'Authorization': `Bearer ${token.access_token}`
            }
        })
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        const result = await response.json()
        return result
    } catch (error) {
        console.log(error)
    }
}

async function getData(url) {
    const token = JSON.parse(localStorage.getItem('token'))
    const tokenHeader = new Headers()

    // Auth user use for owner go into own private board
    if (token) {
        tokenHeader.append('Authorization', `Bearer ${token.access_token}`)
    }

    try {
        const response = await fetch(url, {
            method: "GET",
            headers: tokenHeader
        })
        // TODO: Refresh token
        if (response.status === 401) {
            console.log('401 from get');
            const newToken = await selectToken();
            if (newToken) {
                return getData(url); // Retry with new token
            } else {
                localStorage.removeItem('token');
                localStorage.removeItem('payload');
                localStorage.removeItem('accessToken');
                localStorage.removeItem('refreshToken');
                router.push({ name: 'Login' });
            }
        }
        // Auth but not owner of that board
        if (response.status === 403) {
            window.alert('Access denied, you do not have permission to view this page.')
            router.push({ name: 'Login' })
        }
        const result = await response.json()
        return result
    } catch (error) {
        console.log(error)
    }
}

async function deleteBoardId(url, id) {
    const finalURL = `${url}/${id}`
    try {
        const response = await fetch(finalURL, {
            method: "DELETE",
        })
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        return response
    } catch (error) {
        console.log(error)
    }
}

async function updateBoardId(url, task, id) {
    const finalURL = `${url}/${id}`
    try {
        const response = await fetch(finalURL, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(task)
        })
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        return response
    } catch (error) {
        console.log(error)
    }
}

async function getDataById(url, id) {
    const finalURL = `${url}/${id}`
    const token = JSON.parse(localStorage.getItem('token'))
    try {
        const response = await fetch(finalURL, {
            method: "GET",
            headers: {
                'Authorization': `Bearer ${token.access_token}`
            }
        })
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        const result = await response.json()
        return result
    } catch (error) {
        console.log(error)
    }
}

async function postData(url, task) {
    const token = JSON.parse(localStorage.getItem('token'))
    console.log('token in post med', token)
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                'Authorization': `Bearer ${token.access_token}`,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(task)
        })
        if (response.status === 401) {
            if (token.refresh_token) {
                localStorage.setItem('token', JSON.stringify({ access_token: token.refresh_token }))
            } else {
                router.push({ name: 'Login' })
            }
        }
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        return response
    } catch (error) {
        console.log(error)
    }
}

async function updateData(url, task, id) {
    const token = JSON.parse(localStorage.getItem('token'))
    const finalURL = `${url}/${id}`
    if (token) {
        try {
            const response = await fetch(finalURL, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    'Authorization': `Bearer ${token.access_token}`
                },
                body: JSON.stringify(task)
            })
            if (response.status === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('payload')
                router.push({ name: 'Login' })
            }
            return response
        } catch (error) {
            console.log(error)
        }
    } else {
        router.push({ name: 'Login' })
    }
}

async function deleteData(url, id) {
    const token = JSON.parse(localStorage.getItem('token'))
    const finalURL = `${url}/${id}`
    try {
        const response = await fetch(finalURL, {
            method: "DELETE",
            headers: {
                'Authorization': `Bearer ${token.access_token}`
            }
        })
        if (response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('payload')
            router.push({ name: 'Login' })
        }
        return response
    } catch (error) {
        console.log(error)
    }
}

async function transferData(url, oldId, newId) {
    const token = JSON.parse(localStorage.getItem('token'))
    const finalURL = `${url}/${oldId}/${newId}`
    if (token) {
        try {
            const response = await fetch(finalURL, {
                method: "DELETE",
                headers: {
                    'Authorization': `Bearer ${token.access_token}`
                }
            })
            if (response.status === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('payload')
                router.push({ name: 'Login' })
            }
            return response
        } catch (error) {
            console.log(error)
        }
    } else {
        router.push({ name: 'Login' })
    }
}

async function patchVisi(url, boardId, type) {
    const token = JSON.parse(localStorage.getItem('token'))
    const finalURL = `${url}/v3/boards/${boardId}`
    if (token) {
        try {
            const response = await fetch(finalURL, {
                method: "PATCH",
                headers: {
                    'Authorization': `Bearer ${token.access_token}`,
                    "Content-Type": "application/json"
                },
                // Type is plain text 'public' and 'private' control in child element
                body: JSON.stringify({ visibility: type })
            })
            if (response.status === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('payload')
                router.push({ name: 'Login' })
            }
            console.log(await response.json())
            return response
        } catch (error) {
            console.log(error)
        }
    } else {
        router.push({ name: 'Login' })
    }
}

// NOTE: Change to use user stores
import { useUserStore } from "@/stores/UserStore"
import { useAuthStore } from '@/stores/authStore';

async function postLogin(url, obj) {
    const authStore = useAuthStore();
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(
                { userName: obj.username, password: obj.password }
            )
        });

        if (response.status === 200) {
            const token = await response.json();
            // NOTE: Set to localstorage
            authStore.setTokens(token.access_token, token.refresh_token, token);
            authStore.setPayload(jwtDecode(token.access_token));

            // Fetch user's boards after login
            const userBoardsResponse = await fetch(`${import.meta.env.VITE_BASE_URL}/v3/boards`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token.access_token}`
                }
            });
            
            if (userBoardsResponse.ok) {
                const { personalBoards, collabBoards } = await userBoardsResponse.json();
                console.log('Personal Boards:', personalBoards); 
                console.log('Collaborative Boards:', collabBoards);

                if (personalBoards.length === 1) {
                    router.push({ name: 'Home', params: { boardId: personalBoards[0].id } });
                } else {
                    router.push({ name: 'Board' });
                }
            } else {
                console.error('Error fetching user boards:', userBoardsResponse.statusText);
                router.push({ name: 'Board' });
            }

            return response;
        } else {
            throw new Error('Login failed: ' + response.statusText);
        }
    } catch (error) {
        console.log(error);
    }
}

export { getData, getDataById, postData, updateData, deleteData, transferData, postLogin, postBoard, postBoardId, getBoardId, deleteBoardId, patchVisi }
