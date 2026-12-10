import Keycloak from 'keycloak-js';

export const auth = new Keycloak({
  url: 'http://localhost:8081', realm: 'student-demo', clientId: 'student-ui'
});

export async function initializeAuth() {
  await auth.init({onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false,
    redirectUri: window.location.origin + '/'});
}

export async function request<T>(path = '', options: RequestInit = {}): Promise<T> {
  await auth.updateToken(30);
  const headers = new Headers(options.headers);
  headers.set('Authorization', 'Bearer ' + auth.token);
  if (options.body) headers.set('Content-Type', 'application/json');
  const response = await fetch('/api/v1/students' + path, {...options, headers});
  if (!response.ok) {
    if (response.status === 401) throw new Error('Your session expired. Sign in again.');
    if (response.status === 403) throw new Error('You do not have permission for this action.');
    if (response.status === 409) throw new Error('This email is already in use.');
    if (response.status === 400) throw new Error('Check the form fields.');
    if (response.status === 404) throw new Error('This student no longer exists.');
    throw new Error('Request failed (' + response.status + ').');
  }
  return response.status === 204 ? undefined as T : await response.json() as T;
}
