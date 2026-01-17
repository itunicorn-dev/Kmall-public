<template>
  <div class="page">
    <!-- 顶部导航 -->
    <div class="top-bar">
      <div class="container top-bar-inner">
        <div class="top-left">
          <span class="muted">欢迎来到 Kmall！</span>
          <template v-if="!isLoggedIn">
            <span class="sep">|</span>
            <a class="link" href="javascript:;" @click="openLogin">请登录</a>
          </template>
          <template v-else>
            <span class="sep">|</span>
            <span class="muted">你好，{{ userInfo.username || '用户' }}</span>
            <span class="sep">|</span>
            <a class="link" href="javascript:;" @click="doLogout">退出</a>
          </template>
        </div>
        <div class="top-right">
          <a class="link" href="javascript:;" @click="openOrders"><i class="el-icon-tickets" /> 我的订单</a>
          <span class="sep">|</span>
          <a v-if="isAdmin" class="link" href="javascript:;" @click="openManageOrders"><i class="el-icon-s-tools" /> 订单管理</a>
          <span v-if="isAdmin" class="sep">|</span>
          <a v-if="isSuperAdmin" class="link" href="javascript:;" @click="openAdminViewShops"><i class="el-icon-s-shop" /> 查看商店</a>
          <span v-if="isSuperAdmin" class="sep">|</span>
          <a v-if="isSuperAdmin" class="link" href="javascript:;" @click="openManageUsers"><i class="el-icon-user" /> 用户管理</a>
          <span v-if="isSuperAdmin" class="sep">|</span>
          <a v-if="isInfoAdmin" class="link" href="javascript:;" @click="openManageShops"><i class="el-icon-s-shop" /> 商店管理</a>
          <span v-if="isInfoAdmin" class="sep">|</span>
          <a v-if="isInfoAdmin" class="link" href="javascript:;" @click="openManageGoods"><i class="el-icon-goods" /> 商品管理</a>
          <span v-if="isInfoAdmin" class="sep">|</span>
          <a class="link" href="javascript:;" @click="openCart"><i class="el-icon-shopping-cart-2" /> 购物车</a>
          <span class="sep">|</span>
          <a class="link" href="javascript:;" @click="openService"><i class="el-icon-service" /> 客户服务</a>
        </div>

      </div>
    </div>

    <!-- Logo + 搜索 + 购物车 -->
    <div class="header">
      <div class="container header-inner">
        <div class="logo" @click="goHome">Kmall</div>

        <div class="search-area">
          <div class="search-box">
            <el-select v-model="searchType" class="search-type-select" placeholder="请选择搜索类型">
              <el-option label="商品" value="goods" />
              <el-option label="商店" value="shop" />
            </el-select>
            <el-input
              v-model.trim="searchText"
              class="search-input"
              :placeholder="searchType === 'goods' ? '搜索商品' : '搜索商店'"
              clearable
              @keyup.enter.native="onSearch"
            />
            <el-button class="search-btn" type="primary" @click="onSearch">搜索</el-button>
          </div>
        </div>

        <div class="cart-area">
          <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
            <el-button class="cart-btn" @click="goCart">
              <i class="el-icon-shopping-cart-2" /> 购物车
            </el-button>
          </el-badge>
        </div>
      </div>
    </div>

    <!-- 登录弹窗 -->
    <el-dialog title="登录" :visible.sync="loginVisible" width="360px">

      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" label-width="70px">
        <el-form-item label="账号" prop="username">
          <el-input v-model.trim="loginForm.username" placeholder="请输入账号" autocomplete="off" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model.trim="loginForm.password" type="password" placeholder="请输入密码" autocomplete="off" />
        </el-form-item>
        <el-form-item label="验证码" prop="captcha">
          <div style="display: flex; align-items: center;">
            <el-input v-model.trim="loginForm.captcha" placeholder="请输入验证码" autocomplete="off" style="width: 180px;" />
            <img :src="captchaUrl" @click="refreshCaptcha" style="cursor: pointer; height: 32px; margin-left: 10px;" />
          </div>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="loginVisible = false">取消</el-button>
        <el-button type="primary" :loading="loginLoading" @click="handleLogin">登录</el-button>
      </div>
    </el-dialog>

    <!-- 内容区 -->
    <div class="content">

      <div class="container">
        <HomeView v-if="page === 'home'" :keyword="keyword" :token="token" :searchType="searchType" :searchCount="searchCount" @need-login="openLogin" />

        <OrdersView v-else-if="page === 'orders'" />

        <CartView v-else-if="page === 'cart'" />

        <ManageOrdersView v-else-if="page === 'manage-orders'" />

        <AdminViewShops v-else-if="page === 'admin-view-shops'" />

        <ManageShops v-else-if="page === 'manage-shops'" />

        <ManageGoods v-else-if="page === 'manage-goods'" />

        <ManageUsers v-else-if="page === 'manage-users'" />



      </div>
    </div>
  </div>
</template>


<script>
import HomeView from '@/views/HomeView.vue'
import OrdersView from '@/views/OrdersView.vue'
import CartView from '@/views/CartView.vue'
import ManageOrdersView from '@/views/ManageOrdersView.vue'
import AdminViewShops from '@/views/AdminViewShops.vue'
import ManageShops from '@/views/ManageShops.vue'
import ManageGoods from '@/views/ManageGoods.vue'
import ManageUsers from '@/views/ManageUsers.vue'
import { loginByRequest } from '@/api/authApi'
import { myGet, myPost, myPostJson } from '@/api/helloApi'
import { loginRequest } from '@/api/userApi'
import { get } from '@/api/index'




export default {
  name: 'AppLayout',
  components: {
    HomeView: HomeView,
    OrdersView: OrdersView,
    CartView: CartView,
    ManageOrdersView: ManageOrdersView,
    AdminViewShops: AdminViewShops,
    ManageShops: ManageShops,
    ManageGoods: ManageGoods,
    ManageUsers: ManageUsers
  },
  data: function () {
    return {
      // ====== 顶部搜索 ======
      // searchText：输入框里正在输入的内容
      searchText: '',
      // keyword：点击"搜索"后真正生效的关键字（用于筛选商品）
      keyword: '',
      // searchType：搜索类型（goods/shop）
      searchType: 'goods',
      // searchCount：搜索次数，用于触发HomeView的搜索
      searchCount: 0,

      // ====== 登录态（使用VuX管理） ======
      loginVisible: false,
      loginLoading: false,

      loginForm: {

        username: '',
        password: '',
        captcha: '',
        captchaId: ''
      },

      captchaUrl: '',

      // 登录表单验证规则
      loginRules: {
        username: [
          { required: true, message: '请输入账号', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ],
        captcha: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { pattern: /^\d{4}$/, message: '验证码必须是4位数字', trigger: 'blur' }
        ]
      },


      // ====== 其他UI ======
      cartCount: 0,

      // ====== axios联调测试 ======
      testId: '123',
      testName: 'abc',
      testUsername: 'admin',
      testPassword: '123456',
      lastResultText: ''

    }
  },

  computed: {
    // 用 vue-router 的 path 作为"当前页面"
    page: function () {
      var p = this.$route && this.$route.path
      if (p === '/orders') return 'orders'
      if (p === '/cart') return 'cart'
      if (p === '/manage-orders') return 'manage-orders'
      if (p === '/admin-view-shops') return 'admin-view-shops'
      if (p === '/manage-shops') return 'manage-shops'
      if (p === '/manage-goods') return 'manage-goods'
      if (p === '/manage-users') return 'manage-users'
      return 'home'
    },
    // 从VuX获取状态
    token: function () {
      return this.$store.getters.token
    },
    userInfo: function () {
      return this.$store.getters.userInfo
    },
    isLoggedIn: function () {
      return this.$store.getters.isLoggedIn
    },
    // 判断是否是管理员（超级管理员或信息管理员）
    isAdmin: function () {
      var user = this.userInfo
      if (!user) return false
      return user.type === 1 || user.type === 2
    },
    // 判断是否是超级管理员
    isSuperAdmin: function () {
      var user = this.userInfo
      if (!user) return false
      return user.type === 1
    },
    // 判断是否是信息管理员
    isInfoAdmin: function () {
      var user = this.userInfo
      if (!user) return false
      return user.type === 2
    }
  },
  created: function () {
    
  },

  methods: {
    openLogin: function () {
      this.loginVisible = true
      this.refreshCaptcha()
    },

    refreshCaptcha: function () {
      var self = this
      get('/kmall/captcha/generate').then(function (res) {
        // 后端现在返回：{ captchaId, img }
        var d = res && res.data
        self.captchaUrl = d && d.img
        self.loginForm.captchaId = d && d.captchaId
        // 换验证码时，把输入框清一下（避免用户拿旧验证码提交）
        self.loginForm.captcha = ''
      }).catch(function () {
        self.$message.error('获取验证码失败')
      })
    },


    openRegister: function () {
      this.$message.info('注册后续再做')
    },
    openOrders: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/orders').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },
    openManageOrders: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/manage-orders').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },
    openAdminViewShops: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/admin-view-shops').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },
    openManageShops: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/manage-shops').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },
    openManageGoods: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/manage-goods').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },
    openManageUsers: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/manage-users').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },
    openCart: function () {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.openLogin()
        return
      }
      self.$router.push('/cart').catch(function (err) {
        if (err.name !== 'NavigationDuplicated') {
          console.error(err)
        }
      })
    },


    openService: function () {
      window.location.href = 'mailto:2960507087@qq.com'
    },

    handleLogin: function () {
      var self = this
      // 表单验证 ：自动执行所有验证规则
      self.$refs.loginForm.validate(function (valid) {
        if (!valid) {
          return
        }

        var u = (self.loginForm.username || '').trim()
        var p = (self.loginForm.password || '').trim()
        var c = (self.loginForm.captcha || '').trim()
        var t = self.loginForm.captchaId

        self.loginLoading = true
        loginByRequest(u, p, c, t)
          .then(function (result) {
            var data = result && result.data
            if (data) {
              // 使用VueX的action来登录，保存token和用户信息
              self.$store.dispatch('login', { 
                token: data.token, 
                userInfo: { 
                  id: data.userId,
                  username: data.username,
                  type: data.type
                } 
              })

              self.loginVisible = false
              self.$message.success((result && result.message) || '登录成功')

            } else {
              self.$message.error((result && result.message) || '登录失败')
              self.refreshCaptcha()
            }
          })
          .catch(function (err) {
            self.$message.error(String(err || '登录失败'))
            self.refreshCaptcha()
          })
          .finally(function () {
            self.loginLoading = false
          })
      })
    },
    doLogout: function () {
      // 退出：使用VueX的action来退出
      this.$store.dispatch('logout')

      // 避免重复跳转到当前路由导致 NavigationDuplicated
      var cur = this.$route && this.$route.path
      if (cur !== '/') {
        this.$router.push('/')
      }

      this.$message.success('已退出')
    },
    goHome: function () {
      // 避免重复跳转到当前路由导致 NavigationDuplicated
      var cur = this.$route && this.$route.path
      if (cur !== '/') {
        this.$router.push('/')
      }
    },



    goCart: function () {
      this.openCart()
    },

    onSearch: function () {
      // 核心逻辑：把输入框内容同步到keyword。
      // keyword 变化后，会作为prop传给HomeView，HomeView的computed会自动重新过滤商品。
      var q = (this.searchText || '').trim()
      if (!q) {
        this.keyword = ''
        this.$message.warning('请输入关键字')
        return
      }
      this.keyword = q
      // 增加搜索计数，触发HomeView的搜索
      this.searchCount++
    },

    // ====== axios联调测试按钮 ======
    testGetRequest: function () {
      var self = this
      myGet({ type: 'ttyy' })
        .then(function (result) {
          self.handleApiResult(result)
        })
        .catch(function (error) {
          self.lastResultText = 'error: ' + error
          console.log('error:' + error)
        })
    },
    testPostRequest: function () {
      var self = this
      var id = (self.testId || '').trim() || '123'
      myPost({ id: id })
        .then(function (result) {
          self.handleApiResult(result)
        })
        .catch(function (error) {
          self.lastResultText = 'error: ' + error
          console.log('error:' + error)
        })
    },
    testPostJsonRequest: function () {
      var self = this
      var name = (self.testName || '').trim() || 'abc'
      myPostJson({ name: name })
        .then(function (result) {
          self.handleApiResult(result)
        })
        .catch(function (error) {
          self.lastResultText = 'error: ' + error
          console.log('error:' + error)
        })
    },
    testLoginRequest: function () {
      var self = this
      var u = (self.testUsername || '').trim()
      var p = (self.testPassword || '').trim()
      loginRequest(u, p)
        .then(function (result) {
          self.handleApiResult(result)
        })
        .catch(function (error) {
          self.lastResultText = 'error: ' + error
          console.log('error:' + error)
        })
    },
    handleApiResult: function (result) {

      // 打印到页面上
      try {
        this.lastResultText = JSON.stringify(result, null, 2)
      } catch (e) {
        this.lastResultText = String(result)
      }

      // 根据statusCode分支处理
      var code = result && result.statusCode
      switch (code) {
        case '200': {
          this.$message.success('操作成功')
          console.log(result)
          break
        }
        case '400': {
          this.$message.error('操作失败')
          console.log('操作失败')
          break
        }
        case '401': {
          this.$message.warning('权限不足/未登录')
          console.log('权限不足')
          break
        }
        case '404': {
          this.$message.error('接口不存在')
          console.log('接口不存在')
          break
        }
        default: {
          this.$message.info('default')
          console.log('default')
          console.log(result)
          break
        }
      }
    }
  }
}
</script>


<style scoped>
.page { background: #f5f5f5; min-height: 100vh; }
.container { width: 1200px; margin: 0 auto; }

.top-bar {
  background: #f8f8f8;
  border-bottom: 1px solid #eee;
  font-size: 12px;
  color: #999;
}
.top-bar-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}
.top-left, .top-right { display: flex; align-items: center; }
.link { cursor: pointer; color: #999; text-decoration: none; }
.link:hover { color: #409eff; }
.sep { margin: 0 10px; color: #ddd; }
.muted { color: #999; }

.header { background: #fff; }
.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 0;
}
.logo {
  font-size: 34px;
  font-weight: 800;
  color: #409eff;
  cursor: pointer;
}

.search-area { flex: 1; margin: 0 40px; }
.search-box { display: flex; }
.search-type-select { width: 100px; margin-right: 10px; }
.search-input { flex: 1; }
.search-btn { border-radius: 0; }

.cart-area { width: 140px; display: flex; justify-content: flex-end; }
.cart-btn { width: 120px; }

.content { padding: 10px 0; }

/* axios联调测试区（故意写得朴素一点） */
.api-test {
  background: #fff;
  border: 1px solid #eee;
  padding: 10px;
  margin-bottom: 12px;
}
.api-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.api-input {
  width: 160px;
}
.api-result {
  margin-top: 10px;
  background: #fafafa;
  border: 1px dashed #eee;
  padding: 8px;
  font-size: 12px;
  color: #444;
  overflow: auto;
}

.biz-page {
  background: #fff;
  border: 1px solid #eee;
  padding: 12px;
  margin-bottom: 12px;
}

.biz-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.biz-title {
  font-weight: bold;
  color: #333;
}

.biz-empty {
  color: #666;
  line-height: 22px;
  padding: 10px 0 4px;
}



.placeholder {
  background: #fff;
  border: 1px solid #eee;
  padding: 16px;
  color: #666;
}
</style>

