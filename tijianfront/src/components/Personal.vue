<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回上一页），中间标题"个人中心"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>个人中心</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 个人中心主体：上半部分是用户信息卡片，下半部分是功能菜单列表 -->
    <section>
      <!-- 用户信息卡片：头像 + 真实姓名 + 脱敏后的账号（计算属性 maskAccount） -->
      <div class="info">
        <div class="content">
          <!-- 用户头像（本地默认头像图） -->
          <img :src="img('user.png')" alt="" />
          <div>
            <p>{{ user.realName }}</p>
            <p>账号: {{ maskAccount }}</p>
          </div>
        </div>
      </div>
      <!-- 功能菜单列表：每项左侧图标+名称，右侧箭头，点击右侧区域触发对应动作 -->
      <ul>
        <li>
          <!-- 我的预约：跳转到预约列表页 /appointmentList（查看待体检订单、取消预约） -->
          <div class="left">
            <i class="fa fa-user-plus"></i>
            <p>我的预约</p>
          </div>
          <div class="right" @click="$router.push('/appointmentList')">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
        <li>
          <!-- 我的服务：占位功能，点击提示暂未开放 -->
          <div class="left">
            <i class="fa fa-volume-control-phone"></i>
            <p>我的服务</p>
          </div>
          <div class="right" @click="notOpen">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
        <li>
          <!-- 我的医生：占位功能，点击提示暂未开放 -->
          <div class="left">
            <i class="fa fa-bed"></i>
            <p>我的医生</p>
          </div>
          <div class="right" @click="notOpen">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
        <li>
          <!-- 问诊订单：占位功能，点击提示暂未开放 -->
          <div class="left">
            <i class="fa fa-sticky-note"></i>
            <p>问诊订单</p>
          </div>
          <div class="right" @click="notOpen">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
        <li>
          <!-- 商城订单：占位功能，点击提示暂未开放 -->
          <div class="left">
            <i class="fa fa-cart-plus"></i>
            <p>商城订单</p>
          </div>
          <div class="right" @click="notOpen">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
        <li>
          <!-- 退出登录：点击调用 logout 清除登录态并回登录页 -->
          <div class="left">
            <i class="fa fa-sign-out"></i>
            <p>退出登录</p>
          </div>
          <div class="right" @click="logout">
            <i class="fa fa-angle-right"></i>
          </div>
        </li>
      </ul>
    </section>

    <!-- 底部占位条：防止内容被固定定位的 footer 遮挡 -->
    <div class="bottom-ban"></div>
    <!-- 底部 tab 导航栏：云医院=首页 /index；商城、发现暂未开放；我=个人中心 /personal（当前页） -->
    <footer>
      <ul>
        <li @click="$router.push('/index')">
          <i class="fa fa-home"></i>
          <p>云医院</p>
        </li>
        <li @click="notOpen">
          <i class="fa fa-opencart"></i>
          <p>商城</p>
        </li>
        <li @click="notOpen">
          <i class="fa fa-compass"></i>
          <p>发现</p>
        </li>
        <li @click="$router.push('/personal')">
          <i class="fa fa-user"></i>
          <p>我</p>
        </li>
      </ul>
    </footer>
  </div>
</template>

<script>
// 导入轻量 toast 提示工具
import { toast } from '../utils/toast'

export default {
  // 组件名：Personal 个人中心页（路由 /personal，底部导航第四个 tab），
  // 展示登录用户信息与功能入口，登录态数据全部来自 sessionStorage('users')，不调后端接口
  name: 'Personal',
  data() {
    return {
      // user：当前登录用户对象——从 sessionStorage('users') 读出登录时存的 JSON 并 parse，
      // '|| {}' 兜底防止未登录时 JSON.parse 报错；页面用到 realName（姓名）和 userId（账号）
      user: JSON.parse(sessionStorage.getItem('users') || '{}')
    }
  },
  // computed：计算属性区
  computed: {
    // maskAccount：账号脱敏展示——手机号共 11 位时显示为"前 3 位 + **** + 后 4 位"
    // （如 138****5678），保护用户隐私；长度不是 11 位则原样返回
    maskAccount() {
      // 把账号转成字符串处理（user.userId 可能不存在，|| '' 兜底）
      const account = String(this.user.userId || '')
      // 手机号长度是 11 位时才做脱敏
      if (account.length === 11) {
        // slice(0,3) 取前 3 位 + 固定 **** + slice(7) 取后 4 位（如 138****5678）
        return account.slice(0, 3) + '****' + account.slice(7)
      }
      // 长度不是 11 位就不脱敏，原样返回
      return account
    }
  },
  // mounted：组件挂载完成后做登录态校验——
  // sessionStorage('users') 里没有用户信息说明未登录，toast 提示并强制跳回 /login
  mounted() {
    // 登录态校验：sessionStorage('users') 取不到值说明未登录
    if (!sessionStorage.getItem('users')) {
      // toast 提示用户先去登录
      toast('请先登录')
      // 强制跳回登录页 /login
      this.$router.push('/login')
    }
  },
  methods: {
    // img：图片路径辅助方法，把图片文件名拼成完整路径交给 webpack 打包（用于动态 :src 绑定）
    img(name) {
      // 字符串拼接完整图片路径后 require，交给 webpack 打包出真实资源地址
      return require('@/assets/prj/img/' + name)
    },
    // notOpen：占位功能的统一提示（我的服务/我的医生/问诊订单/商城订单/底部商城、发现等）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    },
    // logout：退出登录——
    // 1. sessionStorage.removeItem('users') 清除登录态（登录信息保存在 sessionStorage 里）；
    // 2. 跳转回登录页 /login
    logout() {
      // 第 1 步：sessionStorage.removeItem('users') 清除登录态（登录信息就存在这个 key 里）
      sessionStorage.removeItem('users')
      // 第 2 步：跳转回登录页 /login
      this.$router.push('/login')
    }
  }
}
</script>
<!-- 本页样式：引入评审框架的 personal.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/personal.css");
</style>
