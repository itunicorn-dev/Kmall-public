import { post, postJson } from './index'

// 购物车相关接口（module层）

// 查询购物车列表
// 后端：POST /kmall/shopcart/list
export function listShopCartRequest() {
  return post('/kmall/shopcart/list', {})
}

// 添加商品到购物车
// 后端：POST /kmall/shopcart/add
export function addToShopCartRequest(shopCart) {
  return postJson('/kmall/shopcart/add', shopCart)
}

// 更新购物车项数量
// 后端：POST /kmall/shopcart/updateNumber
export function updateShopCartNumberRequest(shopCartId, number) {
  return postJson('/kmall/shopcart/updateNumber', {
    id: shopCartId,
    number: number
  })
}

// 删除购物车项
// 后端：POST /kmall/shopcart/delete
export function deleteShopCartItemRequest(shopCartId) {
  return postJson('/kmall/shopcart/delete', {
    id: shopCartId
  })
}

// 清空购物车
// 后端：POST /kmall/shopcart/clear
export function clearShopCartRequest() {
  return post('/kmall/shopcart/clear', {})
}
