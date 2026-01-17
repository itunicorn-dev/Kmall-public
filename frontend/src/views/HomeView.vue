<template>
  <div class="home">
    <div v-if="displayType === 'goods'" class="home-title">精选商品</div>
    <div v-else class="home-title">商店列表</div>

    <div v-if="displayType === 'goods'" class="product-grid">
      <div
        v-for="item in showGoods"
        :key="item.id"
        class="product-card"
      >
        <div class="thumb">
          <el-image :src="item.pic" fit="cover" style="width:100%;height:100%;" />
        </div>

        <div class="name">{{ item.name }}</div>

        <div class="row">
          <div class="price">￥{{ item.price }}</div>
          <div class="stock">库存 {{ item.inventory }}</div>
        </div>

        <div class="row">
          <el-button size="mini" type="primary" @click="addCart(item)">加入购物车</el-button>
        </div>
      </div>
    </div>

    <div v-if="displayType === 'goods' && showGoods.length === 0 && isSearched" class="empty">没有找到商品</div>

    <div v-if="displayType === 'shop'" class="shop-list">
      <div
        v-for="item in showShops"
        :key="item.id"
        class="shop-card"
      >
        <div class="shop-name">{{ item.shopname }}</div>
        <div class="shop-info">
          <div class="info-item">
            <span class="label">地址：</span>
            <span class="value">{{ item.address }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系电话：</span>
            <span class="value">{{ item.telephone }}</span>
          </div>
          <div class="info-item">
            <span class="label">管理员：</span>
            <span class="value">{{ item.username }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="searchType === 'shop' && showShops.length === 0 && isSearched" class="empty">没有找到商店</div>
  </div>
</template>

<script>
import { listGoodsRequest } from '@/api/goodsApi'
import { searchShopsRequest } from '@/api/shopApi'
import { addToShopCartRequest } from '@/api/shopCartApi'

export default {
  name: 'HomeView',
  props: {
    keyword: {
      type: String,
      default: ''
    },
    token: {
      type: String,
      default: ''
    },
    searchType: {
      type: String,
      default: 'goods'
    },
    searchCount: {
      type: Number,
      default: 0
    }
  },

  data: function () {
    return {
      goods: [],
      shops: [],
      isSearched: false,  // 标记是否已进行搜索
      displayType: 'goods',  // 当前显示的类型：goods 或 shop
      lastSearchType: 'goods'  // 上次搜索的类型
    }
  },

  created: function () {
    this.fetchGoods()
  },

  watch: {
    searchType: function () {
      // 切换搜索类型时，重置搜索状态
      this.isSearched = false // 重置搜索状态标记，这样就不会显示"没有找到商品/商店"的提示
      this.displayType = this.lastSearchType // 保持显示上次搜索的内容
    },
    searchCount: function () {
      // 搜索计数变化时，执行搜索
      this.fetchData()
    }
  },

  computed: {
    showGoods: function () {
      var kw = (this.keyword || '').trim().toLowerCase() // 处理搜索关键词
      if (!kw) return this.goods // 如果没有搜索关键词，返回所有商品
      return this.goods.filter(function (g) { // 过滤商品列表
        return (g.name || '').toLowerCase().indexOf(kw) >= 0
      })
    },
    showShops: function () {
      var kw = (this.keyword || '').trim().toLowerCase()
      if (!kw) return this.shops
      return this.shops.filter(function (s) {
        return (s.shopname || '').toLowerCase().indexOf(kw) >= 0
      })
    }
  },
  methods: {
    fetchData: function () {
      this.isSearched = true
      this.displayType = this.searchType  // 搜索时更新显示类型
      this.lastSearchType = this.searchType  // 记录上次搜索的类型
      if (this.searchType === 'goods') {
        this.fetchGoods()
      } else {
        this.fetchShops()
      }
    },

    fetchGoods: function () {
      var self = this
      listGoodsRequest(this.keyword).then(function (res) {
        if (res && res.data) {
          self.goods = res.data
        }
      }).catch(function (err) {
        console.error('获取商品列表失败:', err)
        self.$message.error('获取商品列表失败')
      })
    },

    fetchShops: function () {
      var self = this
      searchShopsRequest(this.keyword).then(function (res) {
        if (res && res.data) {
          self.shops = res.data
        }
      }).catch(function (err) {
        console.error('获取商店列表失败:', err)
        self.$message.error('获取商店列表失败')
      })
    },

    /**
     * 添加商品到购物车
     */
    addCart: function (item) {
      var self = this
      if (!self.token) {
        self.$message.warning('请先登录')
        self.$emit('need-login')
        return
      }
      
      // 调用API添加到购物车
      addToShopCartRequest({
        goodsId: item.id,
        number: 1
      }).then(function (result) {
        if (result && result.statusCode === '200') {
          self.$message.success('加入购物车：' + item.name)
        } else {
          self.$message.error(result && result.message || '加入购物车失败')
        }
      }).catch(function (error) {
        self.$message.error('加入购物车失败：' + error)
      })
    }

  }
}
</script>

<style scoped>
.home-title {
  font-weight: bold;
  margin: 6px 0 12px;
}

.product-grid {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -12px;
}

.product-card {
  width: calc(25% - 24px);
  border: 1px solid #eee;
  background: #fff;
  margin: 0 12px 12px;
  padding: 10px;
  box-sizing: border-box;
}

.thumb {
  width: 100%;
  padding-bottom: 100%;
  position: relative;
  background: #f5f5f5;
  margin-bottom: 8px;
}

.thumb .el-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.name {
  font-size: 13px;
  height: 36px;
  line-height: 18px;
  overflow: hidden;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}

.stock {
  color: #999;
  font-size: 12px;
}

.empty {
  color: #999;
  padding: 10px 0;
}

.shop-list {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -12px;
}

.shop-card {
  width: calc(33.33% - 24px);
  border: 1px solid #eee;
  background: #fff;
  margin: 0 12px 12px;
  padding: 15px;
  box-sizing: border-box;
}

.shop-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.shop-info {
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
</style>
