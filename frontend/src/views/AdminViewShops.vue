<template>
  <div class="admin-view-shops">
    <div class="page-title">商店及对应商品管理</div>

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
          <div class="shop-id">ID: {{ shop.id }}</div>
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
              <span class="label">管理员：</span>
              <span class="value">{{ shop.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ shop.createTime }}</span>
            </div>
          </div>

          <div class="goods-section">
            <div class="goods-title">商品列表（{{ shop.goods.length }}件）</div>
            
            <div v-if="shop.goods.length === 0" class="goods-empty">暂无商品</div>
            
            <div v-else class="goods-list">
              <div
                v-for="goods in shop.goods"
                :key="goods.id"
                class="goods-item"
              >
                <div class="goods-pic">
                  <el-image
                    v-if="goods.pic"
                    :src="goods.pic"
                    fit="cover"
                    style="width: 60px; height: 60px;"
                  />
                </div>
                <div class="goods-info">
                  <div class="goods-name">{{ goods.name }}</div>
                  <div class="goods-price">￥{{ goods.price }}</div>
                  <div class="goods-stock">库存：{{ goods.inventory }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { listShopsRequest } from '@/api/shopApi'
import { getGoodsByShopIdRequest } from '@/api/goodsApi'

export default {
  name: 'AdminViewShops',
  data: function () {
    return {
      shops: [],
      loading: false
    }
  },

  created: function () {
    this.fetchData()
  },

  methods: {
    /**
     * 获取商店和商品数据
     */
    fetchData: function () {
      var self = this
      self.loading = true

      // 先获取所有商店
      listShopsRequest()
        .then(function (res) {
          if (res && res.data) {
            var shops = res.data
            var promises = []

            // 为每个商店获取商品列表
            shops.forEach(function (shop) {
              shop.goods = []
              promises.push(
                getGoodsByShopIdRequest(shop.id)
                  .then(function (goodsRes) {
                    if (goodsRes && goodsRes.data) {
                      shop.goods = goodsRes.data
                    }
                  })
                  .catch(function (err) {
                    console.error('获取商品列表失败:', err)
                  })
              )
            })

            // 等待所有商品数据加载完成
            Promise.all(promises)
              .then(function () {
                self.shops = shops
              })
              .finally(function () {
                self.loading = false
              })
          } else {
            self.loading = false
          }
        })
        .catch(function (err) {
          console.error('获取商店列表失败:', err)
          self.$message.error('获取商店列表失败')
          self.loading = false
        })
    }
  }
}
</script>

<style scoped>
.admin-view-shops {
  background: #fff;
  padding: 20px;
}

.page-title {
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

.shop-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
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

.shop-id {
  font-size: 12px;
  color: #999;
}

.shop-body {
  padding: 16px;
}

.shop-info {
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  margin-bottom: 8px;
}

.label {
  color: #999;
  margin-right: 8px;
  min-width: 80px;
}

.value {
  color: #333;
}

.goods-section {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.goods-title {
  font-size: 14px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.goods-empty {
  color: #999;
  padding: 20px 0;
  text-align: center;
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.goods-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  background: #fafafa;
}

.goods-pic {
  margin-right: 12px;
}

.goods-info {
  flex: 1;
}

.goods-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}

.goods-price {
  font-size: 14px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 4px;
}

.goods-stock {
  font-size: 12px;
  color: #999;
}
</style>
