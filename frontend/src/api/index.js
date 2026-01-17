import axios from 'axios'
import qs from 'qs'
import { getToken } from '@/utils/auth'

axios.defaults.baseURL = '/api'

// http request 拦截器：统一带token
axios.interceptors.request.use(
  function (config) {
    var token = getToken()
    if (token) {
      config.headers = config.headers || {}
      config.headers.token = token
    }
    return config
  },
  function (err) {
    return Promise.reject(err)
  }
)

// http response 拦截器：结合后端Result的statusCode做resolve/reject
axios.interceptors.response.use(
  function (res) {
    var data = res.data
    var code = data && data.statusCode

    if (code === 200 || code === '200') {
      return Promise.resolve(data)
    } else if (code === 600 || code === '600') {
      return Promise.reject('请先登录')
    } else {
      return Promise.reject((data && data.message) || 'error')
    }
  },
  function (err) {
    return Promise.reject(err)
  }
)


export function get(url, params) {
  return axios({
    method: 'get',
    url: '' + url,
    params: params
  })
}

export function post(url, params) {
  return axios({
    method: 'post',
    url: '' + url,
    data: params,
    transformRequest: [
      function (data) {
        return qs.stringify(data, { allowDots: true })
      }
    ],
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

export function postJson(url, params) {
  return axios({
    method: 'post',
    url: '' + url,
    data: params,
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

