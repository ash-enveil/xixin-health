<template>
  <!-- App.vue 是整个应用的"根组件/外壳"：模板里只放一个 <router-view> 路由出口 -->
  <!-- <router-view> 相当于"页面占位坑"：当前路由（如 #/login、#/orders、#/report）
       匹配到哪个页面组件，哪个组件就被渲染到这个位置，
       从而在不刷新浏览器的情况下完成页面切换（单页应用 SPA 的核心机制） -->
  <router-view />
</template>

<script>
// 根组件自身没有任何业务逻辑（登录/订单/报告才是具体页面组件），只声明组件名
export default {
  // 组件名：在浏览器调试工具 Vue Devtools 里用于识别当前组件
  name: 'App'
}
</script>

<style>
/* 全局样式（注意这里没有加 scoped，所以作用于整个项目所有页面）：
   ① 清除浏览器给 html/body 的默认外边距，避免页面四周出现白边；
   ② 设置全页浅灰背景 #f0f2f5；
   ③ 声明项目统一字体族（优先苹果/中文字体，最后回退到系统无衬线字体） */
html,
body {
  margin: 0;
  padding: 0;
  height: 100%;
  background: #f0f2f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica,
    'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

/* 挂载容器 #app 占满整个视口高度，保证登录页等需要"满屏"的页面能铺满浏览器 */
#app {
  height: 100%;
}
</style>
