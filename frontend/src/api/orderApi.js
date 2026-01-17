import { postJson } from './index'

// 订单相关接口

// 查询订单列表
// 后端：POST /kmall/order/list
export function listOrdersRequest(params) {
  return postJson('/kmall/order/list', params || {})
}

// 订单管理接口
// 后端：POST /kmall/order/manage
export function listManageOrdersRequest(params) {
  return postJson('/kmall/order/manage', params || {})
}

// 根据ID查询订单
// 后端：POST /kmall/order/getById
export function getOrderByIdRequest(orderId) {
  return postJson('/kmall/order/getById', {
    id: orderId
  })
}

// 添加订单
// 后端：POST /kmall/order/add
export function addOrderRequest(order) {
  return postJson('/kmall/order/add', order)
}

// 删除订单
// 后端：POST /kmall/order/delete
export function deleteOrderRequest(orderId) {
  return postJson('/kmall/order/delete', {
    id: orderId
  })
}
