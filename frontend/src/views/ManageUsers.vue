<template>
  <div class="manage-users">
    <div class="page-header">
      <div class="page-title">用户管理</div>
      <el-button type="primary" @click="showAddDialog">添加用户</el-button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="users.length === 0" class="empty">暂无用户</div>

    <div v-else class="user-list">
      <div
        v-for="user in users"
        :key="user.id"
        class="user-card"
      >
        <div class="user-header">
          <div class="user-name">{{ user.username }}</div>
          <div class="user-type">{{ getTypeText(user.type) }}</div>
          <div class="user-actions">
            <el-button v-if="user.type === 2" size="small" type="primary" @click="showEditDialog(user)">编辑</el-button>
            <el-button v-if="user.type === 2" size="small" type="danger" @click="handleDelete(user)">删除</el-button>
            <el-button v-if="user.type === 2" size="small" :type="user.useful === 1 ? 'warning' : 'success'" @click="handleToggleUseful(user)">
              {{ user.useful === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button v-if="user.type === 3" size="small" :type="user.useful === 1 ? 'warning' : 'success'" @click="handleToggleUseful(user)">
              {{ user.useful === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button v-if="user.type === 3" size="small" type="info" @click="showResetPasswordDialog(user)">重置密码</el-button>
          </div>
        </div>

        <div class="user-body">
          <div class="user-info">
            <div class="info-item">
              <span class="label">昵称：</span>
              <span class="value">{{ user.nickname || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">电话：</span>
              <span class="value">{{ user.telephone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">手机号：</span>
              <span class="value">{{ user.mobile || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱：</span>
              <span class="value">{{ user.email || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">性别：</span>
              <span class="value">{{ getSexText(user.sex) }}</span>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ user.createTime }}</span>
            </div>
            <div class="info-item">
              <span class="label">状态：</span>
              <span class="value" :class="{ 'status-enabled': user.useful === 1, 'status-disabled': user.useful === 0 }">
                {{ user.useful === 1 ? '可用' : '禁用' }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      @close="resetForm"
    >
      <el-form
        ref="userForm"
        :model="formData"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item v-if="!formData.id" label="密码" prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="电话" prop="telephone">
          <el-input v-model="formData.telephone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="formData.mobile" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-select v-model="formData.sex" placeholder="请选择性别">
            <el-option label="保密" :value="0" />
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择用户类型">
            <el-option label="信息管理员" :value="2" />
            <el-option label="前端用户" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="重置密码"
      :visible.sync="resetPasswordVisible"
      width="400px"
      @close="resetPasswordForm"
    >
      <el-form
        ref="resetPasswordForm"
        :model="resetPasswordData"
        :rules="resetPasswordRules"
        label-width="80px"
      >
        <el-form-item label="新密码" prop="password">
          <el-input v-model="resetPasswordData.password" type="password" placeholder="请输入新密码" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="resetPasswordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPassword">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listUsersRequest, addUserRequest, updateUserRequest, deleteUserRequest, enableUserRequest, disableUserRequest, resetPasswordRequest } from '@/api/userApi'

export default {
  name: 'ManageUsers',
  data: function () {
    return {
      users: [],
      loading: false,
      dialogVisible: false,
      dialogTitle: '添加用户',
      formData: {
        id: '',
        username: '',
        password: '',
        nickname: '',
        telephone: '',
        mobile: '',
        email: '',
        sex: 0,
        type: 2
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ],
        mobile: [
          {
            validator: function (rule, value, callback) {
              if (!value) {
                callback()
              } else if (!/^1[3-9]\d{9}$/.test(value)) {
                callback(new Error('手机号格式不正确'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        email: [
          {
            validator: function (rule, value, callback) {
              if (!value) {
                callback()
              } else if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
                callback(new Error('邮箱格式不正确'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        sex: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        type: [
          { required: true, message: '请选择用户类型', trigger: 'change' }
        ]
      },
      resetPasswordVisible: false,
      resetPasswordData: {
        id: '',
        password: ''
      },
      resetPasswordRules: {
        password: [
          { required: true, message: '请输入新密码', trigger: 'blur' }
        ]
      }
    }
  },

  created: function () {
    this.fetchUsers()
  },

  methods: {
    fetchUsers: function () {
      var self = this
      listUsersRequest().then(function (res) {
        if (res && res.data) {
          self.users = res.data
        }
      }).catch(function (err) {
        console.error('获取用户列表失败:', err)
        self.$message.error('获取用户列表失败')
      })
    },

    showAddDialog: function () {
      this.dialogTitle = '添加用户'
      this.resetForm()
      this.dialogVisible = true
    },

    showEditDialog: function (user) {
      this.dialogTitle = '编辑用户'
      this.formData = {
        id: user.id,
        username: user.username,
        nickname: user.nickname,
        telephone: user.telephone,
        mobile: user.mobile,
        email: user.email,
        sex: user.sex,
        type: user.type
      }
      this.dialogVisible = true
    },

    showResetPasswordDialog: function (user) {
      this.resetPasswordData = {
        id: user.id,
        password: ''
      }
      this.resetPasswordVisible = true
    },

    resetForm: function () {
      this.formData = {
        id: '',
        username: '',
        password: '',
        nickname: '',
        telephone: '',
        mobile: '',
        email: '',
        sex: 0,
        type: 2
      }
    },

    resetPasswordForm: function () {
      this.resetPasswordData = {
        id: '',
        password: ''
      }
    },

    handleSubmit: function () {
      var self = this
      self.$refs.userForm.validate(function (valid) {
        if (!valid) {
          return
        }

        var submitData = {
          id: self.formData.id,
          username: self.formData.username,
          password: self.formData.password,
          nickname: self.formData.nickname,
          telephone: self.formData.telephone,
          mobile: self.formData.mobile,
          email: self.formData.email,
          sex: self.formData.sex,
          type: self.formData.type
        }

        if (!submitData.nickname) {
          submitData.nickname = null
        }
        if (!submitData.telephone) {
          submitData.telephone = null
        }
        if (!submitData.mobile) {
          submitData.mobile = null
        }
        if (!submitData.email) {
          submitData.email = null
        }

        var isEdit = !!self.formData.id
        var request = isEdit ? updateUserRequest : addUserRequest

        request(submitData).then(function (result) {
          if (result && result.statusCode === '200') {
            self.$message.success((isEdit ? '修改成功' : '添加成功'))
            self.dialogVisible = false
            self.fetchUsers()
          } else {
            self.$message.error(result && result.message || '操作失败')
          }
        }).catch(function (err) {
          self.$message.error('操作失败：' + err)
        })
      })
    },

    handleDelete: function (user) {
      var self = this
      self.$confirm('确定要删除该用户吗？注意：如果该用户已有商店或订单，则无法删除。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        deleteUserRequest(user.id).then(function (result) {
          if (result && result.statusCode === '200') {
            self.$message.success('删除成功')
            self.fetchUsers()
          } else {
            self.$message.error(result && result.message || '删除失败')
          }
        }).catch(function (err) {
          self.$message.error('删除失败：' + err)
        })
      }).catch(function () {})
    },

    handleToggleUseful: function (user) {
      var self = this
      var isEnable = user.useful === 0
      var request = isEnable ? enableUserRequest : disableUserRequest

      request(user.id).then(function (result) {
        if (result && result.statusCode === '200') {
          self.$message.success((isEnable ? '启用成功' : '禁用成功'))
          self.fetchUsers() // 重新获取用户列表
        } else {
          self.$message.error(result && result.message || '操作失败')
        }
      }).catch(function (err) {
        self.$message.error('操作失败：' + err)
      })
    },

    handleResetPassword: function () {
      var self = this
      self.$refs.resetPasswordForm.validate(function (valid) {
        if (!valid) {
          return
        }

        resetPasswordRequest(self.resetPasswordData).then(function (result) {
          if (result && result.statusCode === '200') {
            self.$message.success('重置密码成功')
            self.resetPasswordVisible = false
          } else {
            self.$message.error(result && result.message || '重置失败')
          }
        }).catch(function (err) {
          self.$message.error('重置失败：' + err)
        })
      })
    },

    getTypeText: function (type) {
      if (type === 1) return '超级管理员'
      if (type === 2) return '信息管理员'
      if (type === 3) return '前端用户'
      return '未知'
    },

    getSexText: function (sex) {
      if (sex === 0) return '保密'
      if (sex === 1) return '男'
      if (sex === 2) return '女'
      return '未知'
    }
  }
}
</script>

<style scoped>
.manage-users {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
}

.loading {
  text-align: center;
  padding: 20px;
  color: #999;
}

.empty {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.user-list {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -10px;
}

.user-card {
  width: calc(33.33% - 20px);
  border: 1px solid #eee;
  background: #fff;
  margin: 0 10px 20px;
  padding: 15px;
  box-sizing: border-box;
}

.user-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.user-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.user-type {
  font-size: 12px;
  color: #999;
  background: #f5f5f5;
  padding: 2px 8px;
  border-radius: 4px;
}

.user-actions {
  display: flex;
  gap: 5px;
}

.user-body {
  border-top: 1px solid #eee;
  padding-top: 10px;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item {
  display: flex;
  font-size: 13px;
}

.info-item .label {
  color: #666;
  min-width: 80px;
}

.info-item .value {
  color: #333;
}

.status-enabled {
  color: #67c23a;
}

.status-disabled {
  color: #f56c6c;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
