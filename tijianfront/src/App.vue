<template>
  <!-- App.vue 是整个应用的"根组件"。
       这里只保留一个 <router-view />：
       它是 vue-router 提供的"路由出口"（占位容器），
       当前 URL 匹配到哪条路由，就把对应页面组件渲染到这里。
       例如 #/login 时这里渲染登录页，#/index 时渲染首页。
       注意：本应用是手机 H5 单页应用（SPA），整个页面只有一个出口，不做复杂布局包裹 -->
  <router-view />
</template>

<script>
// 根组件默认导出。
// name: 'App' 是组件名，主要用于调试工具（vue-devtools）里识别组件，
// 也可以在 <keep-alive> 递归场景中引用自身，本项目仅作标识使用
export default {
  name: 'App'
}
</script>
