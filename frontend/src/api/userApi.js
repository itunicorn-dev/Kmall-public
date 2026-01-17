import { get, post, postJson } from './index'

/**
 * 用户登录
 */
export function loginRequest(username, password) {
  return postJson('/kmall/user/login', {
    username: (username || '').trim(),
    password: (password || '').trim()
  })
}

/**
 * 获取用户列表
 */
export function listUsersRequest() {
  return get('/kmall/user/list')
}

/**
 * 添加用户
 */
export function addUserRequest(user) {
  return postJson('/kmall/user/add', user)
}

/**
 * 更新用户
 */
export function updateUserRequest(user) {
  return postJson('/kmall/user/update', user)
}

/**
 * 删除用户
 */
export function deleteUserRequest(id) {
  return post('/kmall/user/delete/' + id)
}

/**
 * 启用用户
 */
export function enableUserRequest(id) {
  return post('/kmall/user/enable/' + id)
}

/**
 * 禁用用户
 */
export function disableUserRequest(id) {
  return post('/kmall/user/disable/' + id)
}

/**
 * 重置密码
 */
export function resetPasswordRequest(data) {
  return postJson('/kmall/user/resetPassword', data)
}
