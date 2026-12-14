// 导入 axios：基于 Promise 的 HTTP 请求库，前端向后端发送 ajax 请求的常用工具
import axios from 'axios'

// 统一的axios实例, 所有接口请求走tijiancmsserver(8083)
// 【为什么要封装实例？】axios.create() 会基于 axios "复制"出一个带统一默认配置的实例：
// ① 本项目所有接口都发往同一个后端地址 —— SpringBoot 后端服务 tijiancmsserver（8083 端口）；
// ② 请求超时时间统一。两处配置在实例上写一次即可全局生效，
//    页面组件只需 import request 后直接 request.post('/xxx') 调用，
//    不必每处都写完整地址；将来后端地址变更也只需要改这一个文件。
// 【端口说明】前端开发服务器跑在 8082，后端跑在 8083，端口不同属于跨域请求，
//    需要后端允许跨域访问；例如组件里调用 request.post('/orders/listOrders')，
//    实际发出的完整地址就是 http://localhost:8083/orders/listOrders
const request = axios.create({
  // baseURL：基础地址 —— 请求路径会自动拼在该地址后面
  baseURL: 'http://localhost:8083',
  // timeout：超时时间（毫秒）。10 秒内后端还没响应就终止请求并进入 .catch 失败回调，
  // 避免后端未启动/卡死时页面一直干等、没有任何提示
  timeout: 10000
})

// 导出该实例：Login.vue、Orders.vue、Report.vue 都通过 import request from '../common' 引入使用
export default request
