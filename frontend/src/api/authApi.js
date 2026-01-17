import { postJson } from './index'

// 后端：POST /kmall/user/login
export function loginByRequest(username, password, captcha, captchaId) {
  return postJson('/kmall/user/login', {
    username: (username || '').trim(),
    password: (password || '').trim(),
    captcha: (captcha || '').trim(),
    captchaId: (captchaId || '').trim()
  })
}

