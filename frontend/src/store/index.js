import Vue from 'vue'
import Vuex from 'vuex'
import { getToken, setToken, removeToken, getUser, setUser } from '../utils/auth'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: getToken(),
    userInfo: getUser(),
    isLoggedIn: !!getToken()
  },

  mutations: {
    SET_TOKEN: function(state, token) {
      state.token = token
      state.isLoggedIn = !!token
      setToken(token)
    },

    SET_USER_INFO: function(state, userInfo) {
      state.userInfo = userInfo
      setUser(userInfo)
    },

    LOGOUT: function(state) {
      state.token = ''
      state.userInfo = {}
      state.isLoggedIn = false
      removeToken()
    }
  },

  actions: {
    login: function(context, payload) {
      var commit = context.commit
      var token = payload.token
      var userInfo = payload.userInfo
      commit('SET_TOKEN', token)
      commit('SET_USER_INFO', userInfo)
    },

    logout: function(context) {
      var commit = context.commit
      commit('LOGOUT')
    }
  },

  getters: {
    token: function(state) {
      return state.token
    },
    userInfo: function(state) {
      return state.userInfo
    },
    isLoggedIn: function(state) {
      return state.isLoggedIn
    }
  }
})
