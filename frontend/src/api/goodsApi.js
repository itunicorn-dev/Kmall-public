import { get, post, postJson } from './index'

// 获取商品列表
export function listGoodsRequest(keyword) {
  return post('/kmall/goods/public/list', {
    keyword: (keyword || '').trim()
  })
}

// 添加商品
export function addGoodsRequest(goods) {
  return postJson('/kmall/goods/public/add', goods)
}

// 更新商品
export function updateGoodsRequest(goods) {
  return postJson('/kmall/goods/public/update', goods)
}

// 删除商品
export function deleteGoodsRequest(id) {
  return post('/kmall/goods/public/delete/' + id)
}

// 根据ID查询商品
export function getGoodsByIdRequest(id) {
  return get('/kmall/goods/public/getById/' + id)
}

// 根据商店ID查询商品
export function getGoodsByShopIdRequest(shopId) {
  return get('/kmall/goods/public/getByShopId/' + shopId)
}
