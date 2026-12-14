// ============================================================
// main.js —— 整个前端项目的"入口文件"（webpack 打包的起点）
// 作用：创建 Vue 应用实例、注册路由、引入全局样式，最后挂载到页面上
// ============================================================

// 从 vue 框架里导入 createApp 工厂函数：
// Vue3 与 Vue2 的区别在于——Vue2 是 new Vue()，Vue3 统一改用 createApp() 创建应用实例，
// 这样做的好处是每个应用都是独立的实例，全局配置互不污染。
import { createApp } from 'vue'

// 导入根组件 App.vue（项目里所有页面都会渲染在它的 <router-view /> 里）
import App from './App.vue'

// 导入路由配置（./router 会自动找到 router 目录下的 index.js）
// 路由负责"URL 地址 -> 页面组件"的映射，例如 #/index 就显示首页
import router from './router'

// 引入评审提供的移动端框架里的 font-awesome 字体图标库（压缩版）
// 必须在 main.js 里全局引入一次，这样所有组件里都能直接用 <i class="fa fa-xxx"></i> 图标，
// 不需要每个组件重复引入
import './assets/prj/framework/font-awesome/css/font-awesome.min.css'

// 引入评审框架的 reset.css（CSS 重置样式表）：
// 作用是抹平不同浏览器对 margin/padding/字号等默认样式的差异，
// 保证页面在手机各浏览器上表现一致，所以也要在 main.js 全局引入一次
import './assets/prj/framework/reset.css'

// 三步启动应用（链式写法）：
// 1. createApp(App)：用根组件创建应用实例
// 2. use(router)：把路由插件注册进应用，让 <router-view>/<router-link> 和 this.$router 可用
// 3. mount('#app')：把应用挂载到 public/index.html 中 id 为 "app" 的 DOM 节点上
createApp(App).use(router).mount('#app')
