<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回确认订单页），中间标题"预约结果"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>预约结果</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 预约成功结果页（页面主体）：
         上半部分是成功状态展示（对勾图标+"预约成功"标题+副文案），
         中间两个操作按钮（查看订单 / 继续预约），
         下方是三条温馨提示（带身份证到院、短信通知、客服电话） -->
    <section>
      <!-- 成功状态区：绿色圆形对勾（fa-check 图标）+ 大标题 + 说明文字 -->
      <div class="success">
        <div class="icon-box">
          <div class="icon"><i class="fa fa-check"></i></div>
        </div>
        <h1>预约成功</h1>
        <p>您的预约信息已提交成功</p>
      </div>
      <!-- "查看订单"按钮：跳转到我的预约列表页 /appointmentList（可看到刚下的待体检订单） -->
      <div class="order-btn" @click="$router.push('/appointmentList')">查看订单</div>
      <!-- "继续预约"按钮：调用 again 方法回到预约流程起点 -->
      <div class="continue" @click="again">继续预约</div>
      <!-- 温馨提示区：三条静态提示文案（span 部分是强调样式） -->
      <div class="info">
        <p>预约成功后请携带<span>身份证</span>按时到院体检</p>
        <p>预约信息已发送至您的手机<span>请留意查收</span></p>
        <p>客服电话<span>4008-XXX-XXX</span></p>
      </div>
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
  // 组件名：AppointmentSuccess 预约成功页（路由 /appointmentSuccess），
  // 下单成功后由确认订单页跳转进来，纯结果展示页，不调后端接口；
  // 说明：确认订单页跳转时带了 orderId/hpId/smId 参数，本页暂未用到，留作扩展（如订单详情）
  name: 'AppointmentSuccess',
  methods: {
    // again：继续预约——回到预约流程起点（体检预约页 /appointment）重新走一遍选医院→选套餐→选日期流程
    again() {
      // 编程式导航回到预约流程起点（体检预约页 /appointment），重新走一遍流程
      this.$router.push('/appointment')
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 appointmentsuccess.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/appointmentsuccess.css");
</style>
