async function selectToken() {
    const token = JSON.parse(localStorage.getItem('token'));
    const refreshToken = token ? token.refresh_token : null;

    if (refreshToken) {
        console.log('Refreshing token...');
        const newTokens = await fetchToken(import.meta.env.VITE_BASE_URL + '/token', refreshToken);
        if (newTokens) {
            localStorage.setItem('token', JSON.stringify(newTokens));
            return newTokens; // Return the new token
        } else {
            console.error('Failed to refresh token.');
        }
    } else {
        console.error('No refresh token found.');
    }
    return null; // Return null if no new token was obtained
}

async function fetchToken(url, refreshToken) {
    try {
        const res = await fetch(url, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${refreshToken}`,
                'Content-Type': 'application/json'
            }
        });

        if (res.ok) {
            const newTokens = await res.json();
            console.log('New tokens received:', newTokens);
            return newTokens;
        } else {
            console.error('Failed to fetch new token. Status:', res.status, res.statusText);
            return null;
        }
    } catch (error) {
        console.error('Error fetching token:', error);
        return null;
    }
}

export { selectToken };