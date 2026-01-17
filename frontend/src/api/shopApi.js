import { get, post, postJson } from './index'

/**
 * 获取商店列表
 */
export function listShopsRequest() {
  return get('/kmall/shop/list')
}

/**
 * 根据ID获取商店信息
 */
export function getShopByIdRequest(id) {
  return get('/kmall/shop/getById/' + id)
}

/**
 * 添加商店
 */
export function addShopRequest(shop) {
  return postJson('/kmall/shop/add', shop)
}

/**
 * 更新商店
 */
export function updateShopRequest(shop) {
  return postJson('/kmall/shop/update', shop)
}

/**
 * 删除商店
 */
export function deleteShopRequest(id) {
  return post('/kmall/shop/delete/' + id)
}

/**
 * 获取所有商品列表（管理员查看）
 */
export function listAllGoodsRequest() {
  return get('/kmall/goods/public/list')
}

/**
 * 根据商店ID获取商品列表
 */
export function listGoodsByShopIdRequest(shopId) {
  return get('/kmall/goods/public/getByShopId/' + shopId)
}

/**
 * 添加商品
 */
export function addGoodsRequest(goods) {
  return postJson('/kmall/goods/public/add', goods)
}

/**
 * 更新商品
 */
export function updateGoodsRequest(goods) {
  return postJson('/kmall/goods/public/update', goods)
}

/**
 * 删除商品
 */
export function deleteGoodsRequest(id) {
  return post('/kmall/goods/public/delete/' + id)
}

/**
 * 搜索商店
 */
export function searchShopsRequest(keyword) {
  return get('/kmall/shop/search/' + keyword)
}
