import { get, post, postJson } from './index'

// get -> 查询参数
// post -> x-www-form-urlencoded
// postJson -> application/json

export function myGet(params) {
  return get('/kmall/hello/get', params)
}

export function myPost(params) {
  return post('/kmall/hello/postTest', params)
}

export function myPostJson(params) {
  return postJson('/kmall/hello/postJson', params)
}
