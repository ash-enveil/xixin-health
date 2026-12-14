// ============================================================
// router/index.js —— vue-router 路由配置文件
// 作用：定义"URL 地址 -> 页面组件"的对照表，管理页面之间的跳转
// 本项目使用 hash 模式，地址栏形如：http://localhost:8081/#/index
// ============================================================

// 从 vue-router 4 导入两个核心函数：
// createRouter：创建路由器实例（Vue3 对应 vue-router@4 的写法）
// createWebHashHistory：创建 hash 模式的历史记录（URL 中带 #，不需要后端额外配置，
//                       刷新页面也不会 404，适合课程项目和静态部署）
import { createRouter, createWebHashHistory } from 'vue-router'

// 路由表：数组里的每个对象就是一条路由规则
// component 使用 () => import('...') 的"懒加载"写法：
// 只有真正访问该页面时才会下载对应组件的 js 代码，减小首屏加载体积
const routes = [
  {
    // 根路径 '/' —— 项目默认打开的就是登录页（第一眼看到的页面）
    path: '/',
    name: 'Login',
    component: () => import('../components/Login.vue')
  },
  {
    // /login —— 登录页（和 '/' 指向同一个组件，写两个路径是为了兼容跳转习惯）
    path: '/login',
    name: 'Login2',
    component: () => import('../components/Login.vue')
  },
  {
    // /register —— 注册页（新用户填写手机号/密码注册账号）
    path: '/register',
    name: 'Register',
    component: () => import('../components/Register.vue')
  },
  {
    // /index —— 首页（底部导航第一个 tab：轮播图、体检套餐入口、功能菜单等）
    path: '/index',
    name: 'Index',
    component: () => import('../components/Index.vue')
  },
  {
    // /appointment —— 预约页（底部导航第二个 tab：选择体检人信息提交预约）
    path: '/appointment',
    name: 'Appointment',
    component: () => import('../components/Appointment.vue')
  },
  {
    // /reportList —— 体检报告列表页（底部导航第三个 tab：展示历史报告）
    path: '/reportList',
    name: 'ReportList',
    component: () => import('../components/ReportList.vue')
  },
  {
    // /personal —— 个人中心页（底部导航第四个 tab：用户信息、我的预约等入口）
    path: '/personal',
    name: 'Personal',
    component: () => import('../components/Personal.vue')
  },
  {
    // /hospital —— 体检机构（医院）列表页，从首页菜单进入
    path: '/hospital',
    name: 'Hospital',
    component: () => import('../components/Hospital.vue')
  },
  {
    // /setmeal —— 体检套餐列表页（需带参数：医院 id 或套餐类型），从医院列表点进来
    path: '/setmeal',
    name: 'Setmeal',
    component: () => import('../components/Setmeal.vue')
  },
  {
    // /selectDate —— 选择体检日期页（日历展示每天可预约余量）
    path: '/selectDate',
    name: 'SelectDate',
    component: () => import('../components/SelectDate.vue')
  },
  {
    // /confirmOrder —— 确认订单页（核对体检人、套餐、日期后提交订单）
    path: '/confirmOrder',
    name: 'ConfirmOrder',
    component: () => import('../components/ConfirmOrder.vue')
  },
  {
    // /appointmentSuccess —— 预约成功页（下单成功后的结果展示）
    path: '/appointmentSuccess',
    name: 'AppointmentSuccess',
    component: () => import('../components/AppointmentSuccess.vue')
  },
  {
    // /appointmentList —— 我的预约列表页（查看已提交的体检订单，state 1=待体检 2=已完成）
    path: '/appointmentList',
    name: 'AppointmentList',
    component: () => import('../components/AppointmentList.vue')
  },
  {
    // /report —— 报告详情页（展示某份报告的明细项，isError=1 表示异常项）
    path: '/report',
    name: 'Report',
    component: () => import('../components/Report.vue')
  }
]

// 创建路由器实例：
// history：采用 hash 模式（带 # 的地址）
// routes：挂载上面定义的路由表
const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 默认导出路由器实例，供 main.js 里 createApp(App).use(router) 注册使用
export default router
