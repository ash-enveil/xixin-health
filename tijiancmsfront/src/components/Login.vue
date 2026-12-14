<template>
  <!-- ============================================================= -->
  <!-- 登录页模板：外层 .login-page 全屏深蓝渐变背景，内层 .login-card 白色登录卡片 -->
  <!-- ============================================================= -->
  <div class="login-page">
    <!-- 登录卡片：固定宽 400px、白底圆角带投影，页面居中显示（由样式 flex 实现） -->
    <div class="login-card">
      <!-- 系统标题："NEUSOFT" 单独包一层 .neusoft 的 span，是为了给它设置单独的主题蓝色 -->
      <div class="login-title">
        <span class="neusoft">NEUSOFT</span> 东软体检报告管理系统
      </div>
      <!-- ElementPlus 表单组件 el-form -->
      <!-- :model="doctor"：把表单绑定到 data 里的 doctor 对象，
           内部输入框通过 v-model 双向绑定 doctor 的字段，实现"数据驱动视图" -->
      <!-- label-width="0"：本页不使用 el-form 自带的左侧文字标签，所以宽度设为 0 -->
      <el-form :model="doctor" label-width="0">
        <!-- 表单项 1：医生编码输入框 -->
        <el-form-item>
          <!-- v-model 双向绑定 doctor.docCode（测试账号 doc001）；
               prefix-icon 输入框前缀图标；size="large" 大尺寸 -->
          <el-input v-model="doctor.docCode" placeholder="请输入医生编码" prefix-icon="User" size="large" />
        </el-form-item>
        <!-- 表单项 2：密码输入框 -->
        <el-form-item>
          <!-- type="password" 密文显示；show-password 提供小眼睛图标可切换明文/密文；
               @keyup.enter 在输入框内按回车键时触发 login 方法（快捷登录） -->
          <el-input v-model="doctor.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password @keyup.enter="login" />
        </el-form-item>
        <!-- 表单项 3：登录按钮，点击调用 methods 里的 login() -->
        <el-form-item>
          <el-button type="primary" size="large" style="width: 100%" @click="login">登 录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
// 导入 common.js 封装好的 axios 实例（baseURL 已指向后端 8083）
import request from '../common'
// 导入 ElementPlus 的消息提示组件（它是 js 方法而非模板组件，需在 script 中手动导入）
// ElMessage：页面顶部轻提示，有 success / warning / error 等类型
import { ElMessage } from 'element-plus'

// 登录页组件：采用 Vue3"选项式 API"写法（data、methods 等都是配置项）
export default {
  // 组件名
  name: 'CmsLogin',
  // data：组件的响应式数据（模板里用到的变量都定义在这里）
  data() {
    return {
      // doctor：登录表单对象，存放医生输入的登录凭据
      doctor: {
        // docCode：医生编码（对应登录输入框，测试账号 doc001）
        docCode: '',
        // password：登录密码（测试密码 123456）
        password: ''
      }
    }
  },
  // methods：组件的事件处理函数都写在这里
  methods: {
    // ========== 登录方法（点击"登 录"按钮或密码框内按回车时触发） ==========
    login() {
      // 第 1 步：前端非空校验 —— 编码或密码任一为空，弹黄色警告并 return，不发请求
      if (!this.doctor.docCode || !this.doctor.password) {
        ElMessage.warning('请输入医生编码和密码')
        return
      }
      // 第 2 步：调用后端登录接口（POST /doctor/getDoctorByCodeByPass）
      //  · 参数 this.doctor：{ docCode, password }，axios 自动转成 JSON 请求体
      //  · 后端按医生编码查库并比对密码：匹配返回医生对象，不匹配返回空
      //  · .then()：请求成功的回调；.catch()：请求失败的回调（后端未启动/网络异常）
      request.post('/doctor/getDoctorByCodeByPass', this.doctor).then((res) => {
        // 第 3 步：res.data 是后端返回的医生对象，有值说明账号密码正确
        if (res.data) {
          // 第 4 步：把医生信息存入 sessionStorage（会话级本地存储，关浏览器即清空）。
          // 本地存储只能存字符串，所以用 JSON.stringify 序列化；
          // 路由守卫（router/index.js）靠它判断"是否已登录"，
          // 订单页/报告页也靠它读取医生姓名显示在头栏
          sessionStorage.setItem('doctor', JSON.stringify(res.data))
          // 第 5 步：登录成功，编程式导航跳转到订单管理页
          this.$router.push('/orders')
        } else {
          // 后端返回空：医生编码或密码不正确，弹红色错误提示
          ElMessage.error('医生编码或密码错误')
        }
      }).catch(() => {
        // 请求本身失败（服务器没开、接口异常等），给出友好提示
        ElMessage.error('登录失败，请检查服务器是否启动')
      })
    }
  }
}
</script>

<style scoped>
/* ==================================================================
   登录页样式（scoped：样式只作用于本组件，不污染其他页面）
   .login-page 全屏深蓝渐变背景 + flex 水平垂直居中；
   .login-card 白色卡片（圆角/投影/内边距）；
   .login-title 标题居中加粗；.neusoft 主题蓝色 NEUSOFT 字样
   ================================================================== */
/* .login-page：全屏容器 —— 高度占满整个视口，深蓝渐变背景
   （linear-gradient 135deg：从左上到右下的对角线方向，0%→100% 两色渐变）；
   display:flex + align-items/justify-content:center 实现登录卡片水平+垂直居中 */
.login-page {
  height: 100%;
  background: linear-gradient(135deg, #1d3557 0%, #2a5a84 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

/* .login-card：白色登录卡片 —— 固定宽 400px、白底、10px 圆角、四周内边距留白；
   box-shadow 大范围柔和投影，让卡片从深蓝背景上"浮"起来更有层次感 */
.login-card {
  width: 400px;
  background: #fff;
  border-radius: 10px;
  padding: 36px 36px 24px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.25);
}

/* .login-title：系统标题文字 —— 水平居中、20px 加粗深灰色，
   下外边距 28px 把标题和下方表单拉开距离 */
.login-title {
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 28px;
}

/* .neusoft：标题里的"NEUSOFT"字样单独染主题蓝色
   （模板中用 span 单独包了一层，就是为了在这里单独设置颜色） */
.neusoft {
  color: #2a5a84;
}
</style>
