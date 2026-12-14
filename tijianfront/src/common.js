// ============================================================
// common.js —— axios 网络请求的统一封装文件
// 作用：项目里所有组件请求后端接口时，都 import 这个文件拿到的 request 实例来发请求，
//       而不是各自直接用 axios，方便统一管理后端地址和超时时间
// ============================================================

// 导入 axios 库（需在 package.json 依赖里安装过，vue-cli 项目用 npm install axios 安装）
import axios from 'axios'

// 统一的axios实例, 所有接口请求走tijianserver(8080)
// 为什么这样封装：
// 1. baseURL 写成 'http://localhost:8080' —— 后端 SpringBoot(tijianserver) 运行在 8080 端口，
//    前端本身跑在 8081 端口，属于跨域请求，所以必须把完整地址写在 baseURL 里；
//    之后组件里调用 request.post('/users/getUsersByUserIdByPass', ...) 时，
//    实际请求地址会自动拼成 http://localhost:8080/users/getUsersByUserIdByPass，
//    好处是：如果以后换了服务器/端口，只需要改这一处，不用改每个组件
// 2. timeout: 10000 —— 全局超时时间 10 秒（单位毫秒），防止后端没响应时前端一直干等
const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 默认导出这个 axios 实例，组件里用法示例：
//   import request from '../common'
//   request.post('/users/getUsersByUserIdByPass', {...}).then(res => {...})
export default request
