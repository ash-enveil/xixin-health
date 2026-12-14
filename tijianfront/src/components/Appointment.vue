<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：三栏布局（左右空 div 夹中间标题），页面标题"体检预约" -->
    <header>
      <div></div>
      <p>体检预约</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 预约方式选择区（页面主体）：
         上方大 banner 图；下方两个选择卡片：
         "本人预约"（benrenyuyue.png，mode=0）和"家属预约"（jiashuyuyue.png，mode=1），
         点击任一个都会带着预约方式参数跳转到体检机构列表页 -->
    <section>
      <img :src="img('yuyue.png')" alt="" />
      <p>
        <img :src="img('benrenyuyue.png')" alt="" @click="toHospital(0)" />
        <img :src="img('jiashuyuyue.png')" alt="" @click="toHospital(1)" />
      </p>
    </section>

    <!-- 底部占位条：防止内容被固定定位的 footer 遮挡 -->
    <div class="bottom-ban"></div>
    <!-- 底部 tab 导航栏：云医院=首页 /index；商城、发现暂未开放；我=个人中心 /personal -->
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
  // 组件名：Appointment 体检预约页（底部导航第二个 tab，路由 /appointment），
  // 是"预约流程"的起点：选择本人/家属预约 → 选医院 → 选套餐 → 选日期 → 确认订单
  name: 'Appointment',
  methods: {
    // img：图片路径辅助方法，把图片文件名拼成完整路径交给 webpack 打包（用于动态 :src 绑定）
    img(name) {
      // 用字符串拼接出完整图片路径后 require，交给 webpack 打包出真实资源地址
      return require('@/assets/prj/img/' + name)
    },
    // toHospital：选择预约方式后跳转体检机构列表页
    // 参数 mode 表示预约对象：0=给本人预约，1=给家属预约；
    // 通过 this.$router.push 的 query 方式传参，跳转后地址形如 #/hospital?mode=0，
    // Hospital.vue 页面里用 this.$route.query.mode 就能取到该值
    toHospital(mode) {
      // 编程式导航跳转到医院列表页 /hospital，query 带上预约方式 mode（0=本人 1=家属），
      // 地址会变成 #/hospital?mode=0，Hospital 页面用 this.$route.query.mode 取值
      this.$router.push({ path: '/hospital', query: { mode: mode } })
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 appointment.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/appointment.css");
</style>
