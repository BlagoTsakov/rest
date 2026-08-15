const API_BASE = '/api/v1';

function saveTokens(tokens) {
    localStorage.setItem('accessToken', tokens.accessToken);
    localStorage.setItem('refreshToken', tokens.refreshToken);
}

function clearTokens() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
}

function isLoggedIn() {
    return localStorage.getItem('accessToken') !== null;
}

async function postJson(path, body) {
    return fetch(API_BASE + path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });
}

async function refreshTokens() {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) {
        return false;
    }

    const response = await postJson('/auth/refresh', { refreshToken });
    if (!response.ok) {
        clearTokens();
        return false;
    }

    saveTokens(await response.json());
    return true;
}

// Authenticated fetch: attaches the access token and, on 401,
// refreshes once and retries the original request.
async function apiFetch(path, options = {}) {
    options.headers = Object.assign({}, options.headers, {
        'Authorization': 'Bearer ' + localStorage.getItem('accessToken')
    });

    let response = await fetch(API_BASE + path, options);

    if (response.status === 401 && await refreshTokens()) {
        options.headers['Authorization'] =
            'Bearer ' + localStorage.getItem('accessToken');
        response = await fetch(API_BASE + path, options);
    }

    return response;
}

async function logout() {
    const refreshToken = localStorage.getItem('refreshToken');
    if (refreshToken) {
        try {
            await postJson('/auth/logout', { refreshToken });
        } catch (ignored) {
            // Server unreachable - still clear local state.
        }
    }
    clearTokens();
    window.location.href = 'login.html';
}

// Renders ProblemDetail responses, including the validation errors map.
async function errorMessage(response) {
    try {
        const problem = await response.json();
        if (problem.errors) {
            return Object.entries(problem.errors)
                .map(([field, message]) => field + ': ' + message)
                .join('; ');
        }
        return problem.detail || ('Request failed (' + response.status + ')');
    } catch (ignored) {
        return 'Request failed (' + response.status + ')';
    }
}
