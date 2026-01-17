<template>
  <div class="cart-page">
    <div class="cart-title">我的购物车</div>
    
    <div v-if="loading" class="loading">加载中...</div>
    
    <div v-else-if="cartList.length === 0" class="empty">购物车为空</div>
    
    <div v-else class="cart-content">
      <div class="cart-header">
        <div class="col-checkbox">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
        </div>
        <div class="col-info">商品信息</div>
        <div class="col-price">单价</div>
        <div class="col-number">数量</div>
        <div class="col-total">小计</div>
        <div class="col-action">操作</div>
      </div>
      
      <div
        v-for="item in cartList"
        :key="item.id"
        class="cart-item"
      >
        <div class="col-checkbox">
          <el-checkbox v-model="item.selected" @change="handleSelectChange" />
        </div>
        
        <div class="col-info">
          <div class="goods-info">
            <img v-if="item.goods && item.goods.pic" :src="item.goods.pic" class="goods-pic" />
            <div class="goods-detail">
              <div class="goods-name">{{ item.goods ? item.goods.name : '' }}</div>
              <div class="goods-spec">规格: 标准版</div>
            </div>
          </div>
        </div>
        
        <div class="col-price">
          <span class="price">￥{{ item.goods ? item.goods.price : 0 }}</span>
        </div>
        
        <div class="col-number">
          <el-input-number
            v-model="item.number"
            :min="1"
            :max="99"
            size="small"
            @change="handleNumberChange(item)"
          />
        </div>
        
        <div class="col-total">
          <span class="price">￥{{ getItemTotal(item) }}</span>
        </div>
        
        <div class="col-action">
          <el-button type="text" @click="handleDelete(item)">删除</el-button>
        </div>
      </div>
      
      <div class="cart-footer">
        <div class="footer-left">
          <el-button size="small" @click="handleClearCart">清空购物车</el-button>
        </div>
        
        <div class="footer-right">
          <div class="total-info">
            <span>已选择 <span class="count">{{ selectedCount }}</span> 件商品</span>
            <span class="total">合计：<span class="price">￥{{ totalPrice }}</span></span>
          </div>
          <el-button type="primary" size="medium" @click="handleCheckout">去结算</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { listShopCartRequest, updateShopCartNumberRequest, deleteShopCartItemRequest, clearShopCartRequest } from '@/api/shopCartApi'
import { addOrderRequest } from '@/api/orderApi'

export default {
  name: 'CartView',
  data: function () {
    return {
      cartList: [],
      loading: false,
      selectAll: false
    }
  },
  computed: {
    // 计算选中的商品数量
    selectedCount: function () {
      var count = 0
      for (var i = 0; i < this.cartList.length; i++) {
        if (this.cartList[i].selected) {
          count += this.cartList[i].number
        }
      }
      return count
    },
    // 计算总价
    totalPrice: function () {
      var total = 0
      for (var i = 0; i < this.cartList.length; i++) {
        if (this.cartList[i].selected && this.cartList[i].goods) {
          total += this.cartList[i].goods.price * this.cartList[i].number
        }
      }
      return total.toFixed(2)
    }
  },
  created: function () {
    this.loadCartList()
  },
  methods: {
    // 加载购物车列表
    loadCartList: function () {
      var self = this
      self.loading = true
      listShopCartRequest()
        .then(function (result) {
          if (result && result.statusCode === '200') {
            // 为每个购物车项添加selected属性
            var list = result.data || []
            for (var i = 0; i < list.length; i++) {
              list[i].selected = false
            }
            self.cartList = list
          } else {
            self.$message.error(result && result.message || '加载失败')
          }
        })
        .catch(function (error) {
          self.$message.error('加载失败：' + error)
        })
        .finally(function () {
          self.loading = false
        })
    },
    
    // 计算单项总价
    getItemTotal: function (item) {
      if (item.goods) {
        return (item.goods.price * item.number).toFixed(2)
      }
      return '0.00'
    },
    
    // 全选/取消全选
    handleSelectAll: function () {
      var self = this
      for (var i = 0; i < self.cartList.length; i++) {
        self.cartList[i].selected = self.selectAll
      }
    },
    
    // 单项选择改变
    handleSelectChange: function () {
      var self = this
      // 检查是否全部选中
      var allSelected = true
      for (var i = 0; i < self.cartList.length; i++) {
        if (!self.cartList[i].selected) {
          allSelected = false
          break
        }
      }
      self.selectAll = allSelected
    },
    
    // 数量改变
    handleNumberChange: function (item) {
      var self = this
      updateShopCartNumberRequest(item.id, item.number)
        .then(function (result) {
          if (result && result.statusCode === '200') {
            // 更新成功
          } else {
            self.$message.error(result && result.message || '更新失败')
            // 恢复原数量
            self.loadCartList()
          }
        })
        .catch(function (error) {
          self.$message.error('更新失败：' + error)
          // 恢复原数量
          self.loadCartList()
        })
    },
    
    // 删除商品
    handleDelete: function (item) {
      var self = this
      self.$confirm('确定要删除该商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        deleteShopCartItemRequest(item.id)
          .then(function (result) {
            if (result && result.statusCode === '200') {
              self.$message.success('删除成功')
              self.loadCartList()
            } else {
              self.$message.error(result && result.message || '删除失败')
            }
          })
          .catch(function (error) {
            self.$message.error('删除失败：' + error)
          })
      }).catch(function () {})
    },
    
    // 清空购物车
    handleClearCart: function () {
      var self = this
      self.$confirm('确定要清空购物车吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        clearShopCartRequest()
          .then(function (result) {
            if (result && result.statusCode === '200') {
              self.$message.success('清空成功')
              self.loadCartList()
            } else {
              self.$message.error(result && result.message || '清空失败')
            }
          })
          .catch(function (error) {
            self.$message.error('清空失败：' + error)
          })
      }).catch(function () {})
    },
    
    // 去结算
    handleCheckout: function () {
      var self = this
      // 检查是否有选中的商品
      var selectedItems = []
      for (var i = 0; i < self.cartList.length; i++) {
        if (self.cartList[i].selected) {
          selectedItems.push(self.cartList[i])
        }
      }
      
      if (selectedItems.length === 0) {
        self.$message.warning('请选择要结算的商品')
        return
      }
      
      // 构建结算数据
      var checkoutData = {
        items: []
      }
      
      for (var j = 0; j < selectedItems.length; j++) {
        var item = selectedItems[j]
        checkoutData.items.push({
          id: item.id,
          goodsId: item.goodsId,
          number: item.number,
          shopId: item.goods ? item.goods.shopId : ''
        })
      }
      
      // 调用结算接口
      self.$confirm('确定要提交订单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        addOrderRequest(checkoutData)
          .then(function (result) {
            if (result && result.statusCode === '200') {
              self.$message.success('订单创建成功')
              // 重新加载购物车
              self.loadCartList()
              // 跳转到订单列表页面
              self.$router.push('/orders').catch(function (err) {
                if (err.name !== 'NavigationDuplicated') {
                  console.error(err)
                }
              })
            } else {
              self.$message.error(result && result.message || '订单创建失败')
            }
          })
          .catch(function (error) {
            self.$message.error('订单创建失败：' + error)
          })
      }).catch(function () {})
    }
  }
}
</script>

<style scoped>
.cart-page {
  background: #fff;
  padding: 20px;
}

.cart-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.loading, .empty {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.cart-content {
  border: 1px solid #eee;
}

.cart-header {
  display: flex;
  background: #f8f8f8;
  padding: 15px 20px;
  font-weight: bold;
  color: #666;
  border-bottom: 1px solid #eee;
}

.col-checkbox {
  width: 50px;
  text-align: center;
}

.col-info {
  flex: 1;
  padding-left: 20px;
}

.col-price {
  width: 120px;
  text-align: center;
}

.col-number {
  width: 150px;
  text-align: center;
}

.col-total {
  width: 120px;
  text-align: center;
}

.col-action {
  width: 100px;
  text-align: center;
}

.cart-item {
  display: flex;
  padding: 20px;
  border-bottom: 1px solid #eee;
  align-items: center;
}

.cart-item:hover {
  background: #fafafa;
}

.goods-info {
  display: flex;
  align-items: center;
}

.goods-pic {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border: 1px solid #eee;
  margin-right: 15px;
}

.goods-detail {
  flex: 1;
}

.goods-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.goods-spec {
  font-size: 12px;
  color: #999;
}

.price {
  color: #ff4400;
  font-weight: bold;
  font-size: 16px;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f8f8f8;
  border-top: 1px solid #eee;
}

.footer-right {
  display: flex;
  align-items: center;
}

.total-info {
  margin-right: 20px;
  font-size: 14px;
  color: #666;
}

.total-info .count {
  color: #ff4400;
  font-weight: bold;
  margin: 0 4px;
}

.total {
  margin-left: 20px;
}

.total .price {
  font-size: 20px;
}
</style>