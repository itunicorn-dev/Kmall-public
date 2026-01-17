<template>
  <div class="manage-shops">
    <div class="page-header">
      <div class="page-title">商店管理</div>
      <el-button type="primary" @click="showAddDialog">添加商店</el-button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="shops.length === 0" class="empty">暂无商店</div>

    <div v-else class="shop-list">
      <div
        v-for="shop in shops"
        :key="shop.id"
        class="shop-card"
      >
        <div class="shop-header">
          <div class="shop-name">{{ shop.shopname }}</div>
          <div class="shop-actions">
            <el-button size="small" type="primary" @click="showEditDialog(shop)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(shop)">删除</el-button>
          </div>
        </div>

        <div class="shop-body">
          <div class="shop-info">
            <div class="info-item">
              <span class="label">地址：</span>
              <span class="value">{{ shop.address }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系电话：</span>
              <span class="value">{{ shop.telephone }}</span>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ shop.createTime }}</span>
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
        ref="shopForm"
        :model="formData"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="商店名称" prop="shopname">
          <el-input v-model="formData.shopname" placeholder="请输入商店名称" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="联系电话" prop="telephone">
          <el-input v-model="formData.telephone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listShopsRequest, addShopRequest, updateShopRequest, deleteShopRequest } from '@/api/shopApi'

export default {
  name: 'ManageShops',
  data: function () {
    return {
      shops: [],
      loading: false,
      dialogVisible: false,
      dialogTitle: '添加商店',
      formData: {
        id: '',
        shopname: '',
        address: '',
        telephone: ''
      },
      rules: {
        shopname: [
          { required: true, message: '请输入商店名称', trigger: 'blur' }
        ],
        address: [
          { required: true, message: '请输入地址', trigger: 'blur' }
        ],
        telephone: [
          { required: true, message: '请输入联系电话', trigger: 'blur' }
        ]
      }
    }
  },

  created: function () {
    this.fetchShops()
  },

  methods: {
    /**
     * 获取商店列表
     */
    fetchShops: function () {
      var self = this
      self.loading = true

      listShopsRequest()
        .then(function (res) {
          if (res && res.data) {
            self.shops = res.data
          }
        })
        .catch(function (err) {
          console.error('获取商店列表失败:', err)
          self.$message.error('获取商店列表失败')
        })
        .finally(function () {
          self.loading = false
        })
    },

    /**
     * 显示添加对话框
     */
    showAddDialog: function () {
      this.dialogTitle = '添加商店'
      this.dialogVisible = true
      this.formData = {
        id: '',
        shopname: '',
        address: '',
        telephone: ''
      }
    },

    /**
     * 显示编辑对话框
     */
    showEditDialog: function (shop) {
      this.dialogTitle = '编辑商店'
      this.dialogVisible = true
      this.formData = {
        id: shop.id,
        shopname: shop.shopname,
        address: shop.address,
        telephone: shop.telephone
      }
    },

    /**
     * 提交表单
     */
    handleSubmit: function () {
      var self = this

      self.$refs.shopForm.validate(function (valid) {
        if (valid) {
          if (self.formData.id) {
            self.updateShop()
          } else {
            self.addShop()
          }
        }
      })
    },

    /**
     * 添加商店
     */
    addShop: function () {
      var self = this

      addShopRequest(self.formData)
        .then(function (res) {
          if (res && res.statusCode === '200') {
            self.$message.success('添加成功')
            self.dialogVisible = false
            self.fetchShops()
          } else {
            self.$message.error(res && res.message || '添加失败')
          }
        })
        .catch(function (err) {
          console.error('添加商店失败:', err)
          self.$message.error('添加商店失败')
        })
    },

    /**
     * 更新商店
     */
    updateShop: function () {
      var self = this

      updateShopRequest(self.formData)
        .then(function (res) {
          if (res && res.statusCode === '200') {
            self.$message.success('更新成功')
            self.dialogVisible = false
            self.fetchShops()
          } else {
            self.$message.error(res && res.message || '更新失败')
          }
        })
        .catch(function (err) {
          console.error('更新商店失败:', err)
          self.$message.error('更新商店失败')
        })
    },

    /**
     * 删除商店
     */
    handleDelete: function (shop) {
      var self = this

      self.$confirm('确定要删除该商店吗？注意：如果该商店已有商品或订单，则无法删除。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(function () {
          deleteShopRequest(shop.id)
            .then(function (res) {
              if (res && res.statusCode === '200') {
                self.$message.success('删除成功')
                self.fetchShops()
              } else {
                self.$message.error(res && res.message || '删除失败')
              }
            })
            .catch(function (err) {
              console.error('删除商店失败:', err)
              self.$message.error('删除商店失败')
            })
        })
        .catch(function () {})
    },

    /**
     * 重置表单
     */
    resetForm: function () {
      this.$refs.shopForm.resetFields()
    }
  }
}
</script>

<style scoped>
.manage-shops {
  background: #fff;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
}

.loading {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.empty {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.shop-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.shop-card {
  border: 1px solid #eee;
  border-radius: 4px;
  overflow: hidden;
}

.shop-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8f8f8;
  border-bottom: 1px solid #eee;
}

.shop-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.shop-actions {
  display: flex;
  gap: 8px;
}

.shop-body {
  padding: 16px;
}

.shop-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item {
  display: flex;
}

.label {
  color: #999;
  margin-right: 8px;
  min-width: 80px;
}

.value {
  color: #333;
}

.dialog-footer {
  text-align: right;
}
</style>
