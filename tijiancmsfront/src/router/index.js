// 导入 vue-router4 的两个核心 API：
// · createRouter：创建路由器实例（旧版 vue-router3 的写法是 new VueRouter()）
// · createWebHashHistory：使用"hash 模式"路由 —— 地址里带 # 号，
//   例如 http://localhost:8082/#/login；
//   hash 模式优点：不需要后端服务器做任何额外配置，刷新或直接访问都不会 404，
//   非常适合前后端分离的课程项目
import { createRouter, createWebHashHistory } from 'vue-router'

// 路由表：数组形式，每一项是一条"路由规则"，描述 URL 路径与页面组件的对应关系
// · path：浏览器地址栏 # 号后面的路径
// · name：路由名称（可用于命名跳转）
// · component：该路径对应渲染的页面组件
const routes = [
  // 规则1：访问根路径 #/ 时没有实际页面，用 redirect 重定向到登录页，
  //       保证用户打开系统第一眼看到的是登录页
  {
    path: '/',
    redirect: '/login'
  },
  // 规则2：登录页。component 写成箭头函数 + import() 是"路由懒加载"：
  //       只有真正跳转到该页面时才会下载并执行 Login.vue，可减小首屏加载体积
  {
    path: '/login',
    name: 'Login',
    component: () => import('../components/Login.vue')
  },
  // 规则3：订单管理页 —— 医生登录后的主工作台：多条件查询体检订单、进入报告编辑
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../components/Orders.vue')
  },
  // 规则4：体检报告编辑页 —— 编辑某个订单的分项检查结果与总检结论；
  //       从订单页跳转时通过 ?orderId=xxx 把订单号带过来
  {
    path: '/report',
    name: 'Report',
    component: () => import('../components/Report.vue')
  }
]

// 创建路由器实例：把路由表交给 vue-router 统一管理
const router = createRouter({
  // 指定使用 hash 历史模式（URL 带 #）
  history: createWebHashHistory(),
  // 挂载上面定义的路由表
  routes
})

// 未登录时跳转到登录页
// 全局前置守卫 beforeEach：每一次路由跳转前都会先经过这里，相当于系统的"门卫"
// 参数：to=要去的路由，from=要离开的路由，next=放行/改道函数（必须调用一次）
// 业务逻辑：登录成功后医生信息已存入 sessionStorage（JSON 字符串，见 Login.vue）；
// ① 要去的不是登录页 且 sessionStorage 里查不到医生信息 → 说明未登录，
//    强制改道 next('/login') 回到登录页；
// ② 否则（已登录，或本来就是要去登录页）→ next() 放行。
// 补充技术点：sessionStorage 是"会话级本地存储"，关闭浏览器/标签页自动清空，
// 与 localStorage（永久存储）不同，适合保存这种临时登录状态
router.beforeEach((to, from, next) => {
  // 读取本地存储中的登录医生信息（未登录时得到 null）
  const doctor = sessionStorage.getItem('doctor')
  // 目标页面不是登录页 且 未登录 → 拦截，改道回登录页
  if (to.path !== '/login' && !doctor) {
    next('/login')
  } else {
    // 已登录，或目标就是登录页 → 放行
    next()
  }
})

// 导出路由器实例，供 main.js 中 createApp(App).use(router) 安装到应用上
export default router
