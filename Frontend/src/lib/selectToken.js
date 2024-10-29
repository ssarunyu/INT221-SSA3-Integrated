// Function control to use access token or refresh token
function selectToken() {
    const token = JSON.parse(localStorage.getItem('token'))
    const payload = JSON.parse(localStorage.getItem('payload'))
    // Time in select
    const nowTime = Math.floor(Date.now() / 1000)
    if(token) {
        // Expired
        if(payload.exp < nowTime) {
            // NOTE: Fetch /token to get refresh token
            const res = fetchToken(import.meta.env.VITE_BASE_URL + '/token')
            return res
        } else {
            // This else mean not expired yet
            console.log('not expired')
        }
    } else {
        console.error('401 doesnt have token BE error')
    }
}

// Function to fetch
async function fetchToken(url) {
    const token = JSON.parse(localStorage.getItem('token'))
    try {
        const res = await fetch(url, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token.access_token}`
            }
        })
        console.log(res)
    } catch (error) {
        console.log(error)
    }
}

export { selectToken }