<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回上一页），中间标题"我的预约"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>我的预约</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 预约订单列表：v-for 遍历 data.orderList 渲染，key 用订单主键 orderId；
         每项左侧显示预约日期 + 套餐名（订单对象内嵌的 setmeal），右侧"取消预约"按钮 -->
    <ul>
      <li v-for="order in orderList" :key="order.orderId">
        <!-- 左侧信息区：预约日期 order.orderDate、体检套餐名称（后端联表返回 order.setmeal.name） -->
        <div class="left">
          <p>预约日期：{{ order.orderDate }}</p>
          <p>{{ order.setmeal ? order.setmeal.name : '' }}</p>
        </div>
        <!-- 右侧操作：点击调用 cancel 发起取消（本页只查 state=1 待体检的订单，所以都可取消） -->
        <div class="right" @click="cancel(order)">取消预约</div>
      </li>
    </ul>
    <!-- 空状态提示：没有任何待体检预约时显示"暂无预约记录" -->
    <div class="empty" v-if="orderList.length === 0">暂无预约记录</div>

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
// 导入统一的 axios 请求实例（baseURL 指向后端 http://localhost:8080）
import request from '../common'
// 导入轻量 toast 提示工具
import { toast } from '../utils/toast'

export default {
  // 组件名：AppointmentList 我的预约列表页（路由 /appointmentList），
  // 展示当前登录用户"待体检"状态的订单，并支持取消预约
  name: 'AppointmentList',
  data() {
    return {
      // user：当前登录用户对象——从 sessionStorage('users') 读出登录时存的 JSON 并 parse，
      // '|| {}' 兜底防止未登录时 JSON.parse 报错；主要用其 userId 字段查询订单
      user: JSON.parse(sessionStorage.getItem('users') || '{}'),
      // orderList：订单列表数据，mounted 时调后端接口填充，初始为空数组；
      // 每个订单对象含 orderId（订单号）、orderDate（预约日期）、setmeal（联表查出的套餐对象）
      orderList: []
    }
  },
  // mounted：组件挂载完成后调用 loadOrders() 加载本用户的待体检订单列表
  mounted() {
    // 组件挂载完成后立即加载本用户的待体检订单列表
    this.loadOrders()
  },
  methods: {
    // loadOrders：查询我的待体检订单
    // 调用接口 POST /orders/listOrdersByUserId，
    // 参数 { userId 登录用户手机号, state: 1 } ——
    // state 是订单状态约定：1=待体检，2=已完成；本页固定传 1，只展示"待体检"的订单；
    // 返回的订单数组赋给 orderList，列表随响应式自动渲染
    loadOrders() {
      // 调后端接口 POST /orders/listOrdersByUserId：
      // 参数 userId（登录用户手机号）+ state: 1（1=待体检，本页固定只查待体检订单）
      request
        .post('/orders/listOrdersByUserId', { userId: this.user.userId, state: 1 })
        .then((res) => {
          // 把返回的订单数组赋给 orderList，列表随响应式自动渲染
          this.orderList = res.data
        })
    },
    // cancel：取消预约（点击订单右侧"取消预约"按钮）
    // 业务逻辑分步：
    // 1. 先弹浏览器原生 confirm 确认框，用户点"确定"才继续（防误触）；
    // 2. 调用接口 POST /orders/removeOrders，参数 { orderId 订单号 }，由后端删除/作废该订单；
    // 3. 返回影响行数 res.data > 0 视为取消成功：toast 提示并重新调 loadOrders() 刷新列表；
    //    否则 toast"取消预约失败"
    cancel(order) {
      // 第 1 步：弹浏览器原生 confirm 确认框，用户点"确定"返回 true 才继续（防误触）
      if (window.confirm('确定要取消该体检预约吗？')) {
        // 第 2 步：确认后调 POST /orders/removeOrders，参数 { orderId }，由后端删除/作废该订单
        request.post('/orders/removeOrders', { orderId: order.orderId }).then((res) => {
          // 第 3 步：后端返回影响行数 >0 视为取消成功
          if (res.data > 0) {
            // toast 提示成功，并重新调 loadOrders() 刷新列表（该订单不再显示）
            toast('取消预约成功')
            this.loadOrders()
          } else {
            // 影响行数为 0：取消失败，toast 提示
            toast('取消预约失败')
          }
        })
      }
    },
    // notOpen：占位功能的统一提示（底部"商城""发现"暂未开放）
    notOpen() {
      // 占位功能统一弹 toast 提示，不跳转任何页面
      toast('该功能暂未开放，敬请期待')
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 appointmentlist.css；font-awesome 与 reset.css 已在 main.js 全局引入；
     下面 .empty 是在评审框架基础上新增的"暂无数据"提示样式 -->
<style scoped>
    @import url("../assets/prj/css/appointmentlist.css");

    .empty {
        width: 100%;
        text-align: center;
        color: #999;
        font-size: 4vw;
        padding: 10vw 0;
    }
</style>
