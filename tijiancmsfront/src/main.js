// =====================================================================
// main.js —— 整个医生端前端项目的"入口文件"（webpack 打包从这里开始）
// 启动链路：浏览器访问 http://localhost:8082 → 执行本文件 → 渲染 App.vue
// =====================================================================

// ① 从 Vue3 框架导入 createApp 工厂函数：传入根组件即可创建一个应用实例
import { createApp } from 'vue'

// ② 导入 ElementPlus 组件库本体：页面上所有 el- 开头的组件（el-form、el-table、
//    el-button、el-pagination 等）都由它提供
import ElementPlus from 'element-plus'

// ③ 导入 ElementPlus 的全局样式表（不导入的话组件能运行但完全没有外观样式）
import 'element-plus/dist/index.css'

// ④ 导入根组件 App.vue（页面外壳，内部只有一个 <router-view> 路由出口）
import App from './App.vue'

// ⑤ 导入路由配置：./router 会自动解析到 router 文件夹下的 index.js，
//    负责 #/login、#/orders、#/report 这些地址与页面组件的映射
import router from './router'

// ---------- 全局错误拦截（评审重点，详细原理见下） ----------
// 屏蔽 ElementUI 表格自适应触发的浏览器无害警告，避免 webpack 弹红色遮罩
// 【为什么需要这段代码】
// 1. ElementPlus 的 el-table 表格自带"列宽自适应"能力，内部通过浏览器原生的
//    ResizeObserver API 持续监听表格尺寸变化来重新计算列宽；
// 2. 当同一个渲染周期内表格尺寸被反复改动时，浏览器会抛出
//    "ResizeObserver loop completed with undelivered notifications."（或
//    "ResizeObserver loop limit exceeded"）提示——这是无害警告：
//    只是本轮尺寸变化通知没来得及送达，浏览器下一轮会重新计算，
//    功能与数据完全不受影响；
// 3. 但 webpack-dev-server（8082 开发服务器）会把"未捕获的错误"当成严重问题，
//    在页面上盖一层红色报错遮罩把页面挡住，必须手动关闭才能继续看页面，
//    严重影响开发体验。
// 【解决思路】在 window 上监听 error 事件，一旦识别出是这两条 ResizeObserver 提示，
// 就调用 stopImmediatePropagation() 把错误"就地拦截"，阻止它继续向上传播，
// webpack 收不到它就不会弹红色遮罩；其它真正的报错不受影响，照常暴露。
window.addEventListener('error', (e) => {
  // e：浏览器抛出的错误事件对象；e.message：错误文案。
  // 这里精确匹配 ResizeObserver 的两种常见提示文案（不同浏览器内核文案略有差别）
  if (e.message === 'ResizeObserver loop completed with undelivered notifications.' || e.message === 'ResizeObserver loop limit exceeded') {
    // 立即拦截：停止该错误继续传播（webpack 收不到就不会弹红色遮罩）
    e.stopImmediatePropagation()
  }
})

// ---------- 项目启动的最后一行：创建应用 → 安装插件 → 挂载到页面 ----------
// createApp(App)：以 App.vue 为根组件创建 Vue 应用实例
// .use(router)：安装 vue-router 路由插件，页面才能用 <router-view> 切换组件
// .use(ElementPlus)：全局注册 ElementPlus 插件，所有 el- 组件无需逐个 import，
//                    在任何组件模板里都能直接使用
// .mount('#app')：把整个应用渲染到 public/index.html 中 id="app" 的 div 容器里
createApp(App).use(router).use(ElementPlus).mount('#app')
