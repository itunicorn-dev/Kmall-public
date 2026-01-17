<template>
  <div class="manage-orders-page">
    <div class="orders-title">订单管理</div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="orders.length === 0" class="empty">暂无订单</div>

    <div v-else class="order-list">
      <div
        v-for="order in orders"
        :key="order.id"
        class="order-card"
      >
        <div class="order-header">
          <div class="order-no">订单编号：{{ order.no }}</div>
          <div class="order-status" :class="'status-' + order.status">
            {{ getStatusText(order.status) }}
          </div>
        </div>

        <div class="order-body">
            <div
              v-for="item in order.orderItems"
              :key="item.id"
              class="order-item-goods"
            >
              <img
                v-if="item.goodsPic"
                :src="item.goodsPic"
                :alt="item.goodsName"
                class="goods-image"
              />
              <div class="goods-info">
                <div class="goods-name">{{ item.goodsName }}</div>
                <div class="goods-shop">店铺：{{ item.shopName }}</div>
              </div>
              <div class="goods-detail">
                <div class="goods-price">￥{{ item.goodsPrice }}</div>
                <div class="goods-number">x{{ item.number }}</div>
              </div>
            </div>
            <div class="order-total">
              <span class="label">订单总价：</span>
              <span class="value price">￥{{ order.totalPrice }}</span>
            </div>
            <div class="order-time">
              <span class="label">创建时间：</span>
              <span class="value">{{ order.createTime }}</span>
            </div>
            <div class="order-user">
              <span class="label">购买用户：</span>
              <span class="value">{{ order.userName }}</span>
            </div>
          </div>

        <div class="order-footer">
        </div>
      </div>

      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          :current-page="currentPage"
          :page-sizes="[5, 10, 20, 50]"
          :page-size="pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { listManageOrdersRequest } from '@/api/orderApi'

export default {
  name: 'ManageOrdersView',
  data: function () {
    return {
      orders: [],
      loading: false,
      currentPage: 1,
      pageSize: 5,
      total: 0
    }
  },

  created: function () {
    this.fetchOrders()
  },

  methods: {
    // 获取订单管理列表
    fetchOrders: function () {
      var self = this
      self.loading = true
      listManageOrdersRequest({
        pageNum: self.currentPage,
        pageSize: self.pageSize
      })
        .then(function (res) {
          if (res && res.data) {
            self.orders = res.data.records || []
            self.total = res.data.total || 0
          }
        })
        .catch(function (err) {
          console.error('获取订单管理列表失败:', err)
          self.$message.error('获取订单管理列表失败')
        })
        .finally(function () {
          self.loading = false
        })
    },

    // 页码改变
    handlePageChange: function (pageNum) {
      this.currentPage = pageNum
      this.fetchOrders()
    },

    // 每页条数改变
    handleSizeChange: function (pageSize) {
      this.pageSize = pageSize
      this.currentPage = 1
      this.fetchOrders()
    },

    // 获取订单状态文本
    getStatusText: function (status) {
      switch (status) {
        case 0:
          return '待支付'
        case 1:
          return '已支付'
        case 2:
          return '已发货'
        case 3:
          return '已完成'
        case 4:
          return '已取消'
        default:
          return '未知状态'
      }
    }
  }
}
</script>

<style scoped>
.manage-orders-page {
  background: #fff;
  padding: 20px;
}

.orders-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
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

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  border: 1px solid #eee;
  border-radius: 4px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8f8f8;
  border-bottom: 1px solid #eee;
}

.order-no {
  font-size: 14px;
  color: #333;
}

.order-status {
  font-size: 14px;
  font-weight: bold;
}

.status-0 {
  color: #e6a23c;
}

.status-1 {
  color: #409eff;
}

.status-2 {
  color: #67c23a;
}

.status-3 {
  color: #909399;
}

.status-4 {
  color: #f56c6c;
}

.order-body {
  padding: 16px;
}

.order-item-goods {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.goods-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 12px;
}

.order-item-goods:last-child {
  border-bottom: none;
}

.goods-info {
  flex: 1;
}

.goods-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}

.goods-shop {
  font-size: 12px;
  color: #999;
}

.goods-detail {
  display: flex;
  align-items: center;
  gap: 12px;
}

.goods-price {
  font-size: 14px;
  color: #f56c6c;
  font-weight: bold;
}

.goods-number {
  font-size: 12px;
  color: #999;
}

.order-total {
  display: flex;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.order-time {
  display: flex;
  margin-top: 8px;
}

.order-user {
  display: flex;
  margin-top: 8px;
}

.label {
  color: #999;
  margin-right: 8px;
}

.value {
  color: #333;
}

.value.price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.order-footer {
  padding: 12px 16px;
  background: #f8f8f8;
  border-top: 1px solid #eee;
  text-align: right;
}

.pagination-wrapper {
  margin-top: 20px;
  text-align: center;
  padding: 20px 0;
}
</style>
