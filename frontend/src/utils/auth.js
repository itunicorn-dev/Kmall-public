var TOKEN_KEY = 'kmall_token'
var USER_KEY = 'kmall_user'

export function setToken(token) {
  window.localStorage.setItem(TOKEN_KEY, token || '')
}

export function getToken() {
  return window.localStorage.getItem(TOKEN_KEY) || ''
}

export function removeToken() {
  window.localStorage.removeItem(TOKEN_KEY)
}

export function setUser(user) {
  try {
    window.localStorage.setItem(USER_KEY, JSON.stringify(user || {}))
  } catch (e) {
    window.localStorage.setItem(USER_KEY, '{}')
  }
}

export function getUser() {
  try {
    var raw = window.localStorage.getItem(USER_KEY)
    if (!raw || raw === '{}') {
      return null
    }
    return JSON.parse(raw)
  } catch (e) {
    return null
  }
}

export function removeUser() {
  window.localStorage.removeItem(USER_KEY)
}
