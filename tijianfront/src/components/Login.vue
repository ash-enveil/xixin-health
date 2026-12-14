<template>
  <!-- 整体页面容器 wrapper：占满整屏，样式来自 login.css -->
  <div class="wrapper">
    <!-- 页面标题：项目名"熙心健康"（登录页顶部大标题区域） -->
    <h1>熙心健康</h1>
    <!-- 登录表单区域 -->
    <section>
      <!-- 手机号输入框：fa-mobile 图标 + 文本框，maxlength 限制最多 11 位，
           v-model 双向绑定到 data.users.userId -->
      <div class="input-box">
        <i class="fa fa-mobile"></i>
        <input type="text" v-model="users.userId" placeholder="请输入手机号码" maxlength="11" />
      </div>
      <!-- 密码输入框：fa-lock 图标 + 密码框（输入内容打点显示），
           @keyup.enter 表示按回车键也直接触发登录 -->
      <div class="input-box">
        <i class="fa fa-lock"></i>
        <input type="password" v-model="users.password" placeholder="请输入密码" @keyup.enter="login" />
      </div>
      <!-- 辅助链接区：左"注册账号"跳注册页，右"忘记密码"弹提示 -->
      <div class="reg-box">
        <p @click="$router.push('/register')">注册账号</p>
        <p @click="forgot">忘记密码?</p>
      </div>
      <!-- 登录按钮：点击调用 methods 里的 login 方法 -->
      <div class="button-box" @click="login">登录</div>
    </section>
    <!-- 页脚：客服电话展示区（左右两条装饰线夹着"客服电话"文字） -->
    <footer>
      <div>
        <div class="line"></div>
        <p>客服电话</p>
        <div class="line"></div>
      </div>
      <p>4008-XXX-XXX</p>
    </footer>
  </div>
</template>

<script>
// 导入统一的 axios 请求实例（baseURL 指向后端 http://localhost:8080）
import request from '../common'
// 导入轻量 toast 提示工具（黑色半透明小弹框，2 秒自动消失）
import { toast } from '../utils/toast'

export default {
  // 组件名：Login 登录页，也是项目默认打开的第一个页面（路由 '/' 就指向它）
  name: 'Login',
  data() {
    return {
      // users：登录表单数据对象，通过 v-model 与输入框双向绑定
      users: {
        userId: '',    // 用户输入的手机号（同时作为登录账号），提交给后端 /users/getUsersByUserIdByPass
        password: ''   // 用户输入的密码（明文传输，仅用于课程项目演示）
      }
    }
  },
  methods: {
    // login：登录方法（点击"登录"按钮或密码框按回车触发）
    // 业务逻辑分步：
    // 1. 前端校验：手机号或密码任一为空就 toast 提示并中断；
    // 2. 调用后端接口 POST /users/getUsersByUserIdByPass，请求体 { userId, password }，
    //    后端按账号+密码查用户表，查到返回用户对象，查不到返回 null；
    // 3. 登录成功：把返回的用户信息 JSON 字符串存入 sessionStorage('users')（本项目的"登录态"，
    //    关闭浏览器后失效），再通过 this.$router.push('/index') 跳转到首页；
    // 4. 登录失败：toast 提示"用户名或密码错误"；
    // 5. 请求异常（后端没启动/网络错误）：进入 catch，toast 提示检查服务器。
    login() {
      // 前端判空校验：手机号或密码任一为空（空串取反为 true）就进 if 分支
      if (!this.users.userId || !this.users.password) {
        // 弹 toast 提示用户把表单填写完整
        toast('请输入手机号和密码')
        // return 中断方法，不再向下发登录请求
        return
      }
      // 前端校验通过：调用后端登录接口 POST /users/getUsersByUserIdByPass，
      // 请求体就是表单对象 { userId, password }，Promise.then 里接收响应
      request.post('/users/getUsersByUserIdByPass', this.users).then((res) => {
        // res.data 是后端按"账号+密码"查到的用户对象；查无此人时为 null，走 else
        if (res.data) {
          // 登录成功：把用户对象序列化成 JSON 字符串存入 sessionStorage('users')，作为本项目的登录态
          sessionStorage.setItem('users', JSON.stringify(res.data))
          // 用编程式导航跳转到首页 /index
          this.$router.push('/index')
        } else {
          // 后端返回空：说明账号或密码不对，toast 提示
          toast('用户名或密码错误')
        }
      }).catch(() => {
        // 请求异常（后端没启动/网络不通）进入 catch：toast 提示检查服务器
        toast('登录失败，请检查服务器是否启动')
      })
    },
    // forgot：忘记密码（课程项目不做真实找回流程，仅 toast 提示拨打客服电话）
    forgot() {
      // 只弹 toast 提示拨打客服电话找回，课程项目不实现真实找回流程
      toast('请联系客服 4008-XXX-XXX 重置密码')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 login.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/login.css");
</style>
