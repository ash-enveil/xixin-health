<template>
    <!-- 总容器 -->
    <div class="wrapper">
        <!-- 顶部导航栏：左侧返回箭头点击回到登录页；中间是页面标题"注册"；右侧占位空 div 保持标题居中 -->
        <header>
            <i class="fa fa-angle-left" @click="$router.push('/login')"></i>
            <p>注册</p>
            <div></div>
        </header>
        <!-- 顶部占位条（把内容往下推，避免被固定定位的 header 遮挡） -->
        <div class="top-ban"></div>
        <!-- 注册页欢迎语标题 -->
        <h1>欢迎注册</h1>
        <!-- 注册信息表单：用 table 布局，左列是字段名，右列是输入控件，
             所有输入框通过 v-model 双向绑定到 data 里的 users 对象 -->
        <table>
            <tr>
                <!-- 手机号码：作为登录账号，也是用户表主键，限 11 位 -->
                <td>手机号码</td>
                <td><input type="text" v-model="users.userId" placeholder="请输入手机号码" maxlength="11"></td>
            </tr>
            <tr>
                <!-- 真实姓名：用于体检报告展示 -->
                <td>真实姓名</td>
                <td><input type="text" v-model="users.realName" placeholder="真实姓名便于查看体检报告"></td>
            </tr>
            <tr>
                <!-- 生日：type="date" 会弹出系统日期选择器 -->
                <td>生日</td>
                <td><input type="date" v-model="users.birthday"></td>
            </tr>
            <tr>
                <!-- 性别：单选按钮，value="1" 男 / value="0" 女（与套餐 type 1=男 0=女 的业务约定一致） -->
                <td>性别</td>
                <td>
                    <input type="radio" value="1" v-model="users.sex" checked>男
                    <input type="radio" value="0" v-model="users.sex">女
                </td>
            </tr>
            <tr>
                <!-- 身份证号：体检实名制需要，限 18 位 -->
                <td>身份证号</td>
                <td><input type="text" v-model="users.identityCard" placeholder="请输入身份证号" maxlength="18"></td>
            </tr>
            <tr>
                <!-- 密码 -->
                <td>密码</td>
                <td><input type="password" v-model="users.password" placeholder="请输入密码"></td>
            </tr>
            <tr>
                <!-- 确认密码：单独存在 confirmPassword 里，不提交给后端，只用于比对两次输入是否一致 -->
                <td>确认密码</td>
                <td><input type="password" v-model="confirmPassword" placeholder="请再次输入密码"></td>
            </tr>
        </table>
        <!-- 提交按钮：点击调用 methods 里的 register 方法 -->
        <div class="btn" @click="register">完成</div>
    </div>
</template>
<script>
// 导入统一的 axios 请求实例（baseURL 指向后端 http://localhost:8080）
import request from '../common'
// 导入轻量 toast 提示工具
import { toast } from '../utils/toast'

export default {
  // 组件名：Register 注册页（从登录页点"注册账号"进入，路由 /register）
  name: 'Register',
  data() {
    return {
      // users：注册表单数据，提交给后端 /users/saveUsers 保存
      users: {
        userId: '',          // 手机号码（登录账号 / 用户主键）
        realName: '',        // 真实姓名（展示在体检报告中）
        birthday: '',        // 生日（日期选择器返回 yyyy-MM-dd 格式字符串）
        sex: '1',            // 性别，默认 '1' 男；提交前会 parseInt 转成数字 1=男 0=女
        identityCard: '',    // 身份证号
        password: '',        // 登录密码
        userType: 1          // 用户类型：1=普通用户（写死的默认值，预留的字段）
      },
      // confirmPassword：确认密码（仅前端校验用，不会提交给后端）
      confirmPassword: ''
    }
  },
  methods: {
    // register：提交注册（点击"完成"按钮触发）
    // 业务逻辑分步：
    // 1. 前端表单校验（全部通过才继续）：手机号必须 1 开头共 11 位（正则 /^1\d{10}$/）、
    //    姓名/生日/身份证/两次密码不能为空、两次密码必须一致，任何一项不过就 toast 提示并 return；
    // 2. 先调用 POST /users/getUsersById（参数 { userId }）查询该手机号是否已被注册：
    //    返回有数据 → toast "该手机号已被注册"，注册流程结束；
    // 3. 未注册：把 sex 由字符串 '1'/'0' 转成数字（parseInt），再调用 POST /users/saveUsers
    //    提交整个 users 对象给后端插入用户表；
    // 4. 后端返回影响的行数 res2.data > 0 视为插入成功：toast "注册成功，请登录" 并跳转 /login；
    //    否则 toast "注册失败"。
    register() {
      // 用局部变量 u 暂存表单对象，下面校验代码写起来更短
      const u = this.users
      // 校验①手机号：正则 /^1\d{10}$/ 要求 1 开头共 11 位数字，不匹配就提示并中断
      if (!/^1\d{10}$/.test(u.userId)) {
        toast('请输入正确的手机号码')
        return
      }
      // 校验②真实姓名：不能为空
      if (!u.realName) {
        toast('请输入真实姓名')
        return
      }
      // 校验③生日：type=date 选择器未选择时是空串，不能为空
      if (!u.birthday) {
        toast('请选择生日')
        return
      }
      // 校验④身份证号：不能为空
      if (!u.identityCard) {
        toast('请输入身份证号')
        return
      }
      // 校验⑤密码与确认密码：任一为空都提示"请输入密码"
      if (!u.password || !this.confirmPassword) {
        toast('请输入密码')
        return
      }
      // 校验⑥两次密码必须一致，不一致提示并中断
      if (u.password !== this.confirmPassword) {
        toast('两次输入的密码不一致')
        return
      }
      // 全部校验通过：先查该手机号是否已被注册，调 POST /users/getUsersById，参数 { userId }
      request.post('/users/getUsersById', { userId: u.userId }).then((res) => {
        // res.data 有值说明该手机号已注册过，提示后结束流程
        if (res.data) {
          toast('该手机号已被注册')
        } else {
          // 未注册：把性别从字符串 '1'/'0' 转成数字（后端数据库存整数，1=男 0=女）
          u.sex = parseInt(u.sex)
          // 调 POST /users/saveUsers 提交整个 users 对象，由后端插入用户表
          request.post('/users/saveUsers', u).then((res2) => {
            // res2.data 是后端返回的影响行数，>0 说明插入成功
            if (res2.data > 0) {
              // toast 提示成功，并跳转回登录页让用户用新账号登录
              toast('注册成功，请登录')
              this.$router.push('/login')
            } else {
              // 影响行数为 0：插入失败，toast 提示
              toast('注册失败')
            }
          })
        }
      })
    }
  }
}
</script>
<!-- 本页样式：引入评审框架的 register.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/register.css");
</style>
