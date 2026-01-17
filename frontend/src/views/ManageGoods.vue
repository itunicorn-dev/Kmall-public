<template>
  <div class="manage-goods">
    <div class="page-header">
      <div class="page-title">商品管理</div>
      <el-button type="primary" @click="showAddDialog">添加商品</el-button>
    </div>

    <div class="shop-selector">
      <span class="label">选择商店：</span>
      <el-select v-model="selectedShopId" placeholder="请选择商店" @change="fetchGoods">
        <el-option
          v-for="shop in shops"
          :key="shop.id"
          :label="shop.shopname"
          :value="shop.id"
        />
      </el-select>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="!selectedShopId" class="empty">请先选择商店</div>

    <div v-else-if="goods.length === 0" class="empty">该商店暂无商品</div>

    <div v-else class="goods-list">
      <div
        v-for="goodsItem in goods"
        :key="goodsItem.id"
        class="goods-card"
      >
        <div class="goods-header">
          <div class="goods-name">{{ goodsItem.name }}</div>
          <div class="goods-actions">
            <el-button size="small" type="primary" @click="showEditDialog(goodsItem)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(goodsItem)">删除</el-button>
          </div>
        </div>

        <div class="goods-body">
          <div class="goods-info">
            <div class="info-item">
              <span class="label">价格：</span>
              <span class="value">¥{{ goodsItem.price }}</span>
            </div>
            <div class="info-item">
              <span class="label">库存：</span>
              <span class="value">{{ goodsItem.inventory }}</span>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ goodsItem.createTime }}</span>
            </div>
          </div>
          <div v-if="goodsItem.pic" class="goods-image">
            <img :src="goodsItem.pic" :alt="goodsItem.name" />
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
        ref="goodsForm"
        :model="formData"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" :step="0.01" />
        </el-form-item>
        <el-form-item label="库存" prop="inventory">
          <el-input-number v-model="formData.inventory" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="商品图片" prop="pic">
          <el-input v-model="formData.pic" placeholder="请输入商品图片URL" />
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
import { listShopsRequest } from '@/api/shopApi'
import { getGoodsByShopIdRequest, addGoodsRequest, updateGoodsRequest, deleteGoodsRequest } from '@/api/goodsApi'

export default {
  name: 'ManageGoods',
  data: function () {
    return {
      shops: [],
      goods: [],
      selectedShopId: '',
      loading: false,
      dialogVisible: false,
      dialogTitle: '添加商品',
      formData: {
        id: '',
        name: '',
        price: 0,
        inventory: 0,
        pic: '',
        shopId: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入商品名称', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请输入价格', trigger: 'blur' }
        ],
        inventory: [
          { required: true, message: '请输入库存', trigger: 'blur' }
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
     * 获取商品列表
     */
    fetchGoods: function () {
      var self = this

      if (!self.selectedShopId) {
        self.goods = []
        return
      }

      self.loading = true

      getGoodsByShopIdRequest(self.selectedShopId)
        .then(function (res) {
          if (res && res.data) {
            self.goods = res.data
          }
        })
        .catch(function (err) {
          console.error('获取商品列表失败:', err)
          self.$message.error('获取商品列表失败')
        })
        .finally(function () {
          self.loading = false
        })
    },

    /**
     * 显示添加对话框
     */
    showAddDialog: function () {
      if (!this.selectedShopId) {
        this.$message.warning('请先选择商店')
        return
      }

      this.dialogTitle = '添加商品'
      this.dialogVisible = true
      this.formData = {
        id: '',
        name: '',
        price: 0,
        inventory: 0,
        pic: '',
        shopId: this.selectedShopId
      }
    },

    /**
     * 显示编辑对话框
     */
    showEditDialog: function (goodsItem) {
      this.dialogTitle = '编辑商品'
      this.dialogVisible = true
      this.formData = {
        id: goodsItem.id,
        name: goodsItem.name,
        price: goodsItem.price,
        inventory: goodsItem.inventory,
        pic: goodsItem.pic,
        shopId: goodsItem.shopId
      }
    },

    /**
     * 提交表单
     */
    handleSubmit: function () {
      var self = this

      self.$refs.goodsForm.validate(function (valid) {
        if (valid) {
          if (self.formData.id) {
            self.updateGoods()
          } else {
            self.addGoods()
          }
        }
      })
    },

    /**
     * 添加商品
     */
    addGoods: function () {
      var self = this

      addGoodsRequest(self.formData)
        .then(function (res) {
          if (res && res.statusCode === '200') {
            self.$message.success('添加成功')
            self.dialogVisible = false
            self.fetchGoods()
          } else {
            self.$message.error(res && res.message || '添加失败')
          }
        })
        .catch(function (err) {
          console.error('添加商品失败:', err)
          self.$message.error('添加商品失败')
        })
    },

    /**
     * 更新商品
     */
    updateGoods: function () {
      var self = this

      updateGoodsRequest(self.formData)
        .then(function (res) {
          if (res && res.statusCode === '200') {
            self.$message.success('更新成功')
            self.dialogVisible = false
            self.fetchGoods()
          } else {
            self.$message.error(res && res.message || '更新失败')
          }
        })
        .catch(function (err) {
          console.error('更新商品失败:', err)
          self.$message.error('更新商品失败')
        })
    },

    /**
     * 删除商品
     */
    handleDelete: function (goodsItem) {
      var self = this

      self.$confirm('确定要删除该商品吗？注意：如果该商品已有订单，则无法删除。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(function () {
          deleteGoodsRequest(goodsItem.id)
            .then(function (res) {
              if (res && res.statusCode === '200') {
                self.$message.success('删除成功')
                self.fetchGoods()
              } else {
                self.$message.error(res && res.message || '删除失败')
              }
            })
            .catch(function (err) {
              console.error('删除商品失败:', err)
              self.$message.error('删除商品失败')
            })
        })
        .catch(function () {})
    },

    /**
     * 重置表单
     */
    resetForm: function () {
      this.$refs.goodsForm.resetFields()
    }
  }
}
</script>

<style scoped>
.manage-goods {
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

.shop-selector {
  margin-bottom: 20px;
  padding: 12px;
  background: #f8f8f8;
  border-radius: 4px;
}

.shop-selector .label {
  margin-right: 8px;
  color: #333;
  font-weight: 500;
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

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.goods-card {
  border: 1px solid #eee;
  border-radius: 4px;
  overflow: hidden;
}

.goods-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8f8f8;
  border-bottom: 1px solid #eee;
}

.goods-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.goods-actions {
  display: flex;
  gap: 8px;
}

.goods-body {
  padding: 16px;
}

.goods-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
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

.goods-image {
  margin-top: 12px;
}

.goods-image img {
  max-width: 200px;
  max-height: 200px;
  object-fit: contain;
  border: 1px solid #eee;
  border-radius: 4px;
}

.dialog-footer {
  text-align: right;
}
</style>
